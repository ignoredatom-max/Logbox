/**
 * Logbox Shared Search Engine (Zero-dependency pure ESM)
 * Used identically by Cloudflare Worker (KV-backed edge search) and local server.js.
 *
 * Implements:
 * - Diacritic/Unicode NFD folding + punctuation & leading-article normalization
 * - Bidirectional Roman <-> Arabic numeral normalization + letter-digit splitting
 * - Automatic multi-word acronym extraction + curated cross-media franchise nickname dictionary
 * - Indian-tuned phonetic key generator (zh/l/d, th/t, dh/d, bh/b, ph/f, v/w, aa/a, ee/i, oo/u, silent h, double letters)
 * - Trigram inverted index lookup over both clean titles and phonetic keys
 * - Damerau-Levenshtein + Jaro-Winkler fuzzy scoring + normalized TMDB/IGDB popularity blending
 */

export const TMDB_GENRES = {
  28: 'Action', 12: 'Adventure', 16: 'Animation', 35: 'Comedy', 80: 'Crime',
  99: 'Documentary', 18: 'Drama', 10751: 'Family', 14: 'Fantasy', 36: 'History',
  27: 'Horror', 10402: 'Music', 9648: 'Mystery', 10749: 'Romance', 878: 'Sci-Fi',
  10770: 'TV Movie', 53: 'Thriller', 10752: 'War', 37: 'Western',
  10759: 'Action & Adventure', 10762: 'Kids', 10763: 'News', 10764: 'Reality',
  10765: 'Sci-Fi & Fantasy', 10766: 'Soap', 10767: 'Talk', 10768: 'War & Politics',
};

export const STOPWORDS = new Set([
  'the', 'a', 'an', 'of', 'and', 'or', 'in', 'on', 'at', 'to', 'for', 'by', 'from', 'with', 'into', 'vs', 'v'
]);

const ROMAN_MAP = {
  ii: '2', iii: '3', iv: '4', v: '5', vi: '6', vii: '7', viii: '8', ix: '9',
  x: '10', xi: '11', xii: '12', xiii: '13', xiv: '14', xv: '15',
};

const ARABIC_TO_ROMAN = {
  '1': 'i', '2': 'ii', '3': 'iii', '4': 'iv', '5': 'v', '6': 'vi', '7': 'vii', '8': 'viii', '9': 'ix', '10': 'x',
};

export const NON_MAIN_GAME_TYPES = [1, 2, 3, 5, 6, 7, 11, 12, 13, 14];
export const DLC_NAME_REGEX = /\b(skins? pack|shark card|season pass|expansion pack|dlc pack|dlc|add-on|soundtrack)\b/i;
export const EDITION_REGEX = /\b(collector'?s(\s+box|\s+edition)?|special\s+edition|deluxe\s+edition|game of the year(\s+edition)?|goty(\s+edition)?|limited\s+edition|definitive\s+edition|anniversary\s+edition|complete\s+edition|premium\s+edition|gold\s+edition|ultimate\s+edition|digital\s+edition|remastered\s+bundle|starter\s+pack|collection\s+bundle)\b/i;

/**
 * Curated cross-media nickname / acronym / shortform aliases.
 * Used both as high-signal index terms and as live fallback expansion queries.
 */
export const CURATED_ALIASES = {
  'har': ['harry potter', 'hogwarts legacy'],
  'hp': ['harry potter'],
  'ark': ['ark survival evolved', 'batman arkham', 'ark survival ascended'],
  'gta': ['grand theft auto', 'grand theft auto v', 'grand theft auto san andreas', 'grand theft auto iv'],
  'gta 5': ['grand theft auto v', 'grand theft auto 5'],
  'gta5': ['grand theft auto v', 'grand theft auto 5'],
  'gtav': ['grand theft auto v', 'grand theft auto 5'],
  'gta 4': ['grand theft auto iv', 'grand theft auto 4'],
  'gta4': ['grand theft auto iv', 'grand theft auto 4'],
  'gtaiv': ['grand theft auto iv', 'grand theft auto 4'],
  'gta 6': ['grand theft auto vi', 'grand theft auto 6'],
  'gta6': ['grand theft auto vi', 'grand theft auto 6'],
  'gtavi': ['grand theft auto vi', 'grand theft auto 6'],
  'gta sa': ['grand theft auto san andreas'],
  'gta vc': ['grand theft auto vice city'],
  'rdr': ['red dead redemption', 'red dead redemption 2'],
  'rdr 2': ['red dead redemption 2'],
  'rdr2': ['red dead redemption 2'],
  'rdr 1': ['red dead redemption'],
  'rdr1': ['red dead redemption'],
  'cod': ['call of duty'],
  'mw': ['call of duty modern warfare'],
  'mw2': ['call of duty modern warfare 2'],
  'mw3': ['call of duty modern warfare 3'],
  'got': ['game of thrones'],
  'hotd': ['house of the dragon'],
  'lotr': ['the lord of the rings', 'lord of the rings'],
  'spider': ['spider man', 'spiderman', 'spider verse'],
  'spidey': ['spider man', 'spiderman'],
  'witch': ['the witcher', 'witcher 3', 'the witch'],
  'witcher': ['the witcher', 'the witcher 3 wild hunt'],
  'potc': ['pirates of the caribbean'],
  'tdk': ['the dark knight'],
  'tdkr': ['the dark knight rises'],
  'bvs': ['batman v superman'],
  'mcu': ['avengers', 'iron man', 'captain america'],
  'bb': ['breaking bad'],
  'bcs': ['better call saul'],
  'himym': ['how i met your mother'],
  'tbbt': ['the big bang theory'],
  'atla': ['avatar the last airbender'],
  'aot': ['attack on titan'],
  'snk': ['attack on titan', 'shingeki no kyojin'],
  'jjk': ['jujutsu kaisen'],
  'fmab': ['fullmetal alchemist brotherhood'],
  'hxh': ['hunter x hunter'],
  'tlou': ['the last of us'],
  'gow': ['god of war'],
  'botw': ['the legend of zelda breath of the wild', 'breath of the wild'],
  'totk': ['the legend of zelda tears of the kingdom', 'tears of the kingdom'],
  'bg3': ['baldurs gate 3', "baldur's gate 3"],
  'cp2077': ['cyberpunk 2077'],
  'er': ['elden ring'],
  'cs2': ['counter strike 2'],
  'ddlj': ['dilwale dulhania le jayenge'],
  'k3g': ['kabhi khushi kabhie gham'],
  'kkhh': ['kuch kuch hota hai'],
  'znmd': ['zindagi na milegi dobara'],
  'yjhd': ['yeh jawaani hai deewani'],
  'kgf': ['kgf', 'k g f'],
  'rrr': ['rrr'],
  'pushpa': ['pushpa the rise', 'pushpa 2'],
};

const LATIN_SPECIAL_MAP = {
  'ø': 'o', 'ð': 'd', 'đ': 'd', 'ł': 'l', 'ß': 'ss', 'æ': 'ae', 'œ': 'oe', 'ı': 'i', 'þ': 'th'
};

export function foldAccents(str) {
  if (!str) return '';
  return String(str)
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/[øðđłßæœıþØÐĐŁÆŒÞ]/g, ch => LATIN_SPECIAL_MAP[ch.toLowerCase()] || ch);
}

/**
 * Clean alphanumeric words array (preserving both raw tokens and numeral-normalized tokens).
 */
export function tokenizeText(str) {
  const folded = foldAccents(str)
    .toLowerCase()
    .replace(/['’`]/g, '')
    .replace(/&/g, ' and ')
    .replace(/([a-z])(\d)/g, '$1 $2')
    .replace(/(\d)([a-z])/g, '$1 $2')
    .replace(/[^a-z0-9]+/g, ' ')
    .trim();
  if (!folded) return { words: [], numWords: [], clean: '', cleanNum: '', compact: '', compactNum: '' };

  const words = folded.split(/\s+/).filter(Boolean);
  const numWords = words.map((w, idx) => {
    if (ROMAN_MAP[w]) {
      // Avoid rewriting "Batman v Superman" standalone 'v' in the middle unless followed by end/non-name or query matches
      if (w === 'v' && idx > 0 && idx < words.length - 1) return w;
      return ROMAN_MAP[w];
    }
    if (w === 'i' && idx > 0 && idx === words.length - 1) return '1';
    return w;
  });

  const clean = words.join(' ');
  const cleanNum = numWords.join(' ');
  return {
    words,
    numWords,
    clean,
    cleanNum,
    compact: words.join(''),
    compactNum: numWords.join(''),
  };
}

export function stripLeadingArticleTokens(words) {
  if (!words || words.length <= 1) return words || [];
  if (words[0] === 'the' || words[0] === 'a' || words[0] === 'an') {
    return words.slice(1);
  }
  return words;
}

/**
 * Automatically extract searchable acronyms from any title (e.g.
 * "Game of Thrones" -> ["got"],
 * "The Lord of the Rings: The Fellowship of the Ring" -> ["lotr", "tlotr", "lotrfotr"],
 * "Red Dead Redemption 2" -> ["rdr2", "rdr 2", "rdr", "rdrii"]).
 */
export function extractTitleAcronyms(title) {
  const out = new Set();
  if (!title) return [];
  const rawSegments = String(title).split(/[:\-–—]/).map(s => s.trim()).filter(Boolean);
  const candidates = [String(title), ...rawSegments];

  for (const seg of candidates) {
    const { words, numWords } = tokenizeText(seg);
    if (words.length < 2) continue;

    // 1. All word initials (preserving trailing/embedded digits cleanly)
    const addAcronymFromWords = (ws) => {
      if (ws.length < 2) return;
      const letters = ws.map(w => /^\d+$/.test(w) ? w : w[0]);
      const joined = letters.join('');
      if (joined.length >= 2 && joined.length <= 12) out.add(joined);

      // Spaced digit form e.g. "rdr 2", "gta 5"
      const spaced = letters.reduce((acc, ch, i) => {
        if (i === 0) return ch;
        const prevIsDigit = /^\d+$/.test(letters[i - 1]);
        const curIsDigit = /^\d+$/.test(ch);
        return acc + (curIsDigit || prevIsDigit ? ' ' + ch : ch);
      }, '');
      if (spaced.includes(' ')) out.add(spaced);

      // Base form without trailing number token ("Red Dead Redemption 2" -> "rdr", "Grand Theft Auto V" -> "gta")
      const last = ws[ws.length - 1];
      if ((/^\d+$/.test(last) || ROMAN_MAP[last]) && ws.length >= 3) {
        const base = ws.slice(0, -1).map(w => /^\d+$/.test(w) ? w : w[0]).join('');
        if (base.length >= 2) out.add(base);
      }

      // Roman variant of trailing Arabic numeral ("Red Dead Redemption 2" -> "rdrii")
      if (/^\d+$/.test(last) && ARABIC_TO_ROMAN[last]) {
        const romanForm = ws.slice(0, -1).map(w => w[0]).join('') + ARABIC_TO_ROMAN[last];
        out.add(romanForm);
      }
    };

    addAcronymFromWords(words);
    addAcronymFromWords(numWords);

    const contentWords = numWords.filter(w => !STOPWORDS.has(w) || /^\d+$/.test(w));
    if (contentWords.length >= 2 && contentWords.length !== numWords.length) {
      addAcronymFromWords(contentWords);
    }
    const contentRaw = words.filter(w => !STOPWORDS.has(w) || /^\d+$/.test(w));
    if (contentRaw.length >= 2 && contentRaw.length !== words.length) {
      addAcronymFromWords(contentRaw);
    }
  }

  return Array.from(out);
}

/**
 * Indian-tuned Phonetic Encoder:
 * Handles South Asian & English phonetic spellings:
 * - zh <-> l <-> d (Meiyazhagan -> miyalagan / miadagan / midagan -> matches "meidagan" & "meiyalagan")
 * - th -> t, dh -> d, bh -> b, ph -> f, kh -> k, gh -> g, jh -> j, sh -> s, chh -> c, ch -> c
 * - v <-> w (jawan / jawaan -> javan)
 * - aa -> a, ee / ei / ey / ie / ea / iy / ii -> i, oo / ou / uu -> u, ae -> e
 * - silent h (non-initial h removed: oppenheimer -> openimer, bahubali -> baubali)
 * - intervocalic y/iy elision variant (meiyazhagan -> midagan matches meidagan cleanly)
 * - collapsed double letters (pp->p, ll->l, tt->t, mm->m, aa->a, ...)
 */
function encodeSinglePhonetic(word, zhReplacement, elideIntervocalicGlide = false) {
  if (!word) return '';
  let w = word;
  // Keep digits verbatim
  if (/^\d+$/.test(w)) return w;

  // Ordered digraph & Indian aspirate consonant rules
  w = w
    .replace(/ph/g, 'f')
    .replace(/zh/g, zhReplacement)
    .replace(/bh/g, 'b')
    .replace(/dh/g, 'd')
    .replace(/gh/g, 'g')
    .replace(/jh/g, 'j')
    .replace(/kh/g, 'k')
    .replace(/th/g, 't')
    .replace(/sh/g, 's')
    .replace(/chh?/g, 'c')
    .replace(/ck/g, 'k')
    .replace(/qu/g, 'k')
    .replace(/w/g, 'v');

  // Drop silent 'h' (preserve initial h so "her"/"har" stay clean, remove all medial/trailing silent 'h')
  if (w.length > 1) {
    w = w[0] + w.slice(1).replace(/h/g, '');
  }

  // Optional glide elision for Indian speech ("meiyazhagan" -> "meidagan" / "meiazhagan" -> "miadagan" -> "midagan")
  if (elideIntervocalicGlide) {
    w = w
      .replace(/eiy|eiya|eya|iya/g, 'i')
      .replace(/([aeiu])y([aeiu])/g, '$1$2');
  }

  // Long & variant vowel normalization
  w = w
    .replace(/aa+/g, 'a')
    .replace(/(ee|ei|ey|ea|ie|iy|ii)/g, 'i')
    .replace(/(oo|ou|uu)/g, 'u')
    .replace(/ae/g, 'e');

  // Collapse repeated consecutive characters ("oppenheimer" -> "openimer", "jawaan" -> "javan")
  w = w.replace(/(.)\1+/g, '$1');

  // Collapse residual adjacent "ia"/"io" glide only in glide-elided variant
  if (elideIntervocalicGlide) {
    w = w.replace(/ia/g, 'i');
  }

  return w;
}

export function computePhoneticKeys(str) {
  const { numWords } = tokenizeText(str);
  if (!numWords.length) return { primary: '', variants: [], words: [] };

  const primaryWords = numWords.map(w => encodeSinglePhonetic(w, 'l', false));
  const primary = primaryWords.join('');

  const variantSet = new Set([primary]);

  // If word contains zh, l, d, or y-glides, emit zh->d and glide-elided variants so both
  // "meiyalagan" (zh->l) and "meidagan" (zh->d + glide elision) hit the exact same trigram & key space.
  const altDWords = numWords.map(w => encodeSinglePhonetic(w, 'd', true));
  const altD = altDWords.join('');
  if (altD) variantSet.add(altD);

  const altLGlide = numWords.map(w => encodeSinglePhonetic(w, 'l', true)).join('');
  if (altLGlide) variantSet.add(altLGlide);

  return {
    primary,
    variants: Array.from(variantSet),
    words: primaryWords,
  };
}

/**
 * Character 3-grams with boundary anchors for crisp short-string & typo recall.
 */
export function buildTrigrams(str) {
  if (!str) return [];
  const padded = `#${str}#`;
  if (padded.length <= 3) return [padded];
  const grams = new Set();
  for (let i = 0; i <= padded.length - 3; i++) {
    grams.add(padded.slice(i, i + 3));
  }
  return Array.from(grams);
}

/**
 * Damerau-Levenshtein (optimal string alignment) supporting single-char insert, delete, sub, and adjacent swap.
 */
export function damerauLevenshtein(a, b) {
  if (a === b) return 0;
  const la = a.length;
  const lb = b.length;
  if (!la) return lb;
  if (!lb) return la;

  const dp = Array.from({ length: la + 1 }, () => new Uint16Array(lb + 1));
  for (let i = 0; i <= la; i++) dp[i][0] = i;
  for (let j = 0; j <= lb; j++) dp[0][j] = j;

  for (let i = 1; i <= la; i++) {
    const ca = a.charCodeAt(i - 1);
    for (let j = 1; j <= lb; j++) {
      const cb = b.charCodeAt(j - 1);
      const cost = ca === cb ? 0 : 1;
      let val = Math.min(
        dp[i - 1][j] + 1,
        dp[i][j - 1] + 1,
        dp[i - 1][j - 1] + cost
      );
      if (i > 1 && j > 1 && ca === b.charCodeAt(j - 2) && a.charCodeAt(i - 2) === cb) {
        val = Math.min(val, dp[i - 2][j - 2] + cost);
      }
      dp[i][j] = val;
    }
  }
  return dp[la][lb];
}

/**
 * Jaro-Winkler similarity [0..1] favoring shared prefixes and transposition robustness.
 */
export function jaroWinkler(s1, s2) {
  if (s1 === s2) return 1;
  const len1 = s1.length;
  const len2 = s2.length;
  if (!len1 || !len2) return 0;

  const matchDist = Math.max(0, Math.floor(Math.max(len1, len2) / 2) - 1);
  const s1Matches = new Uint8Array(len1);
  const s2Matches = new Uint8Array(len2);

  let matches = 0;
  for (let i = 0; i < len1; i++) {
    const start = Math.max(0, i - matchDist);
    const end = Math.min(i + matchDist + 1, len2);
    for (let j = start; j < end; j++) {
      if (s2Matches[j] || s1.charCodeAt(i) !== s2.charCodeAt(j)) continue;
      s1Matches[i] = 1;
      s2Matches[j] = 1;
      matches++;
      break;
    }
  }
  if (!matches) return 0;

  let k = 0;
  let transpositions = 0;
  for (let i = 0; i < len1; i++) {
    if (!s1Matches[i]) continue;
    while (!s2Matches[k]) k++;
    if (s1.charCodeAt(i) !== s2.charCodeAt(k)) transpositions++;
    k++;
  }

  const jaro = (
    matches / len1 +
    matches / len2 +
    (matches - transpositions / 2) / matches
  ) / 3;

  let prefix = 0;
  const maxPrefix = Math.min(4, len1, len2);
  for (let i = 0; i < maxPrefix; i++) {
    if (s1.charCodeAt(i) === s2.charCodeAt(i)) prefix++;
    else break;
  }
  return jaro + prefix * 0.1 * (1 - jaro);
}

/**
 * Unified 0..1 Popularity Normalization across TMDB (vote_count + popularity) and IGDB (total_rating_count + hypes).
 * Empirically calibrated so:
 * - ~25,000 TMDB votes (Interstellar / Harry Potter / Dark Knight) ≈ ~5,500 IGDB ratings (GTA V / Witcher 3) ≈ 0.99-1.00
 * - 0-vote obscure entries stay <= 0.18
 * - Regional Indian hits (77-1000 TMDB votes) land meaningfully at ~0.43-0.70
 * - Upcoming major releases with high TMDB popularity / IGDB hypes stay competitive before votes accrue.
 */
export function computePopNorm(type, metrics = {}) {
  const denom = Math.log10(25000);
  if (type === 'game') {
    const trc = Number(metrics.total_rating_count ?? metrics.voteCount ?? metrics.rating_count ?? 0) || 0;
    const hypes = Number(metrics.hypes ?? 0) || 0;
    const ratingVal = Number(metrics.rating ?? 0) || 0;
    const trcScore = trc > 0 ? Math.log10(trc * 4.5 + 1) / denom : 0;
    const hypeScore = hypes > 0 ? (Math.log10(hypes * 22 + 1) / denom) * 0.88 : 0;
    const tinyRatingTie = (trc === 0 && hypes === 0 && ratingVal > 0) ? 0.08 : 0;
    return Math.min(1, Math.max(0, trcScore, hypeScore, tinyRatingTie));
  }

  const vc = Number(metrics.vote_count ?? metrics.voteCount ?? 0) || 0;
  const pop = Number(metrics.popularity ?? 0) || 0;
  const vcScore = vc > 0 ? Math.log10(vc + 1) / denom : 0;
  const popScore = pop > 0 ? (Math.log10(pop * 12 + 1) / denom) * 0.88 : 0;
  return Math.min(1, Math.max(0, vcScore, popScore));
}

export function isMainPlayableGame(game) {
  if (!game) return false;
  if (game.parent_game) return false;
  if (game.game_type && NON_MAIN_GAME_TYPES.includes(game.game_type)) return false;
  if (game.category && NON_MAIN_GAME_TYPES.includes(game.category)) return false;
  if (DLC_NAME_REGEX.test(game.name || game.title || '')) return false;
  return true;
}

export function isCleanAltTitle(s) {
  if (!s) return false;
  const trimmed = String(s).trim();
  if (/\.(exe|dll|bat|sh|app|dmg|msi)$/i.test(trimmed)) return false;
  const folded = foldAccents(trimmed).replace(/[^a-z0-9]/gi, '');
  return folded.length >= 2;
}

/**
 * Compile compact catalog record into in-memory searchable object.
 */
export function compileCatalogItem(raw) {
  const title = raw.ttl || raw.title || '';
  const type = raw.t || raw.type || 'movie';
  const orig = raw.ot || raw.originalTitle || '';
  const altList = (Array.isArray(raw.alt) ? raw.alt : (Array.isArray(raw.altTitles) ? raw.altTitles : []))
    .filter(isCleanAltTitle);

  const primaryTok = tokenizeText(title);
  const noArtWords = stripLeadingArticleTokens(primaryTok.numWords);
  const cleanNoArt = noArtWords.join(' ');
  const compactNoArt = noArtWords.join('');

  const altStrings = [orig, ...altList].filter(isCleanAltTitle);
  const altToks = altStrings.map(s => tokenizeText(s));

  const acronyms = new Set(extractTitleAcronyms(title));
  for (const s of altStrings) {
    for (const ac of extractTitleAcronyms(s)) acronyms.add(ac);
  }

  const phon = computePhoneticKeys(title);
  const noArtPhon = cleanNoArt ? computePhoneticKeys(cleanNoArt) : { primary: '', variants: [] };
  const phonVariants = new Set([...phon.variants, ...noArtPhon.variants]);
  for (const t of altToks) {
    if (t.clean) {
      const ap = computePhoneticKeys(t.clean);
      for (const v of ap.variants) phonVariants.add(v);
    }
  }

  const popNorm = typeof raw.pop === 'number'
    ? raw.pop
    : computePopNorm(type, raw);

  return {
    id: Number(raw.id),
    type,
    title,
    originalTitle: orig || '',
    altTitles: altStrings,
    year: String(raw.y || raw.year || ''),
    releaseDate: extractReleaseDateYmd(raw.rd || raw.releaseDate || raw.release_date || raw.first_air_date || raw.released),
    poster: raw.p || raw.poster || '',
    genre: raw.g || raw.genre || '',
    voteAverage: raw.va ?? raw.voteAverage ?? null,
    voteCount: Number(raw.vc ?? raw.voteCount ?? 0) || 0,
    popularity: Number(raw.rp ?? raw.popularity ?? 0) || 0,
    overview: raw.ov || raw.overview || '',
    popNorm,
    isEdition: EDITION_REGEX.test(title),
    tok: primaryTok,
    cleanNoArt,
    compactNoArt,
    noArtWords,
    acronyms: Array.from(acronyms),
    phonPrimary: phon.primary,
    phonWords: phon.words,
    phonVariants: Array.from(phonVariants),
  };
}

/**
 * Runtime Inverted Trigram Index built once from compiled catalog records (~10ms for 3,000 entries).
 */
export class SearchIndex {
  constructor(rawRecords = []) {
    this.items = rawRecords.map(compileCatalogItem);
    this.byKey = new Map();
    this.titleTrigrams = new Map();
    this.phonTrigrams = new Map();
    this.aliasExactMap = new Map();

    for (let i = 0; i < this.items.length; i++) {
      const item = this.items[i];
      this.byKey.set(`${item.type}:${item.id}`, i);

      // Register title + no-article trigrams + word trigrams
      const tGramSet = new Set();
      for (const g of buildTrigrams(item.tok.compactNum)) tGramSet.add(g);
      for (const g of buildTrigrams(item.compactNoArt)) tGramSet.add(g);
      for (const w of item.tok.numWords) {
        if (w.length >= 3) {
          for (const g of buildTrigrams(w)) tGramSet.add(g);
        }
      }
      for (const g of tGramSet) {
        let arr = this.titleTrigrams.get(g);
        if (!arr) { arr = []; this.titleTrigrams.set(g, arr); }
        arr.push(i);
      }

      // Register phonetic trigrams (full variants + phonetic word tokens)
      const pGramSet = new Set();
      for (const pv of item.phonVariants) {
        for (const g of buildTrigrams(pv)) pGramSet.add(g);
      }
      for (const pw of item.phonWords) {
        if (pw.length >= 3) {
          for (const g of buildTrigrams(pw)) pGramSet.add(g);
        }
      }
      for (const g of pGramSet) {
        let arr = this.phonTrigrams.get(g);
        if (!arr) { arr = []; this.phonTrigrams.set(g, arr); }
        arr.push(i);
      }

      // Index acronyms & aliases for O(1) lookup
      for (const ac of item.acronyms) {
        const key = ac.replace(/\s+/g, '');
        let arr = this.aliasExactMap.get(key);
        if (!arr) { arr = []; this.aliasExactMap.set(key, arr); }
        arr.push(i);
      }
    }
  }

  _collectTrigramCandidates(gramMap, grams, maxHits = 260) {
    const counts = new Map();
    for (const g of grams) {
      const list = gramMap.get(g);
      if (!list) continue;
      for (let k = 0; k < list.length; k++) {
        const idx = list[k];
        counts.set(idx, (counts.get(idx) || 0) + 1);
      }
    }
    return Array.from(counts.entries())
      .sort((a, b) => b[1] - a[1] || this.items[b[0]].popNorm - this.items[a[0]].popNorm)
      .slice(0, maxHits)
      .map(e => e[0]);
  }

  /**
   * Search indexed catalog using 3 stages:
   * 1. Exact / Acronym / Curated Nickname / Prefix / Token match
   * 2. Title Trigram + Damerau-Levenshtein & Jaro-Winkler typo layer
   * 3. Indian-tuned Phonetic Trigram + phonetic edit/JW layer
   */
  query(rawQ, { typeFilter = 'all', limit = 40 } = {}) {
    const qTok = tokenizeText(rawQ);
    if (!qTok.clean) return [];

    const qPhon = computePhoneticKeys(rawQ);
    const aliasExpansions = CURATED_ALIASES[qTok.cleanNum] || CURATED_ALIASES[qTok.clean] || CURATED_ALIASES[qTok.compactNum] || [];
    const aliasToks = aliasExpansions.map(tokenizeText);

    // Gather candidate indices from:
    // - exact acronym map (including space-stripped)
    // - title trigrams
    // - phonetic trigrams (when compact query >= 4 or any word >= 4)
    const candidateSet = new Set();

    const exactAcHits = this.aliasExactMap.get(qTok.compactNum) || this.aliasExactMap.get(qTok.compact);
    if (exactAcHits) for (const idx of exactAcHits) candidateSet.add(idx);

    const tGrams = new Set(buildTrigrams(qTok.compactNum));
    for (const w of qTok.numWords) {
      if (w.length >= 3) for (const g of buildTrigrams(w)) tGrams.add(g);
    }
    for (const ak of aliasToks) {
      for (const g of buildTrigrams(ak.compactNum)) tGrams.add(g);
      for (const w of ak.numWords) {
        if (w.length >= 3) for (const g of buildTrigrams(w)) tGrams.add(g);
      }
      const acHits = this.aliasExactMap.get(ak.compactNum);
      if (acHits) for (const idx of acHits) candidateSet.add(idx);
    }
    for (const idx of this._collectTrigramCandidates(this.titleTrigrams, Array.from(tGrams), 320)) {
      candidateSet.add(idx);
    }

    const allowFuzzyPhonetic = qTok.compactNum.length >= 4 || qTok.numWords.some(w => w.length >= 4);
    if (allowFuzzyPhonetic) {
      const pGrams = new Set();
      for (const pv of qPhon.variants) {
        for (const g of buildTrigrams(pv)) pGrams.add(g);
      }
      for (const pw of qPhon.words) {
        if (pw.length >= 3) for (const g of buildTrigrams(pw)) pGrams.add(g);
      }
      for (const idx of this._collectTrigramCandidates(this.phonTrigrams, Array.from(pGrams), 320)) {
        candidateSet.add(idx);
      }
    }

    // For very short queries (e.g. "har", "ark", "gta", "cod", "got"), ensure every prefix/word-prefix/alias match is checked cleanly
    if (qTok.compactNum.length <= 5 || aliasToks.length > 0) {
      for (let i = 0; i < this.items.length; i++) {
        const it = this.items[i];
        if (typeFilter !== 'all' && it.type !== typeFilter) continue;
        if (
          it.tok.words.some(w => w.startsWith(qTok.cleanNum) || w.startsWith(qTok.clean)) ||
          it.tok.numWords.some(w => w.startsWith(qTok.cleanNum)) ||
          aliasToks.some(ak => it.tok.cleanNum.includes(ak.cleanNum) || it.tok.compactNum.includes(ak.compactNum))
        ) {
          candidateSet.add(i);
        }
      }
    }

    const scored = [];
    for (const idx of candidateSet) {
      const item = this.items[idx];
      if (typeFilter !== 'all' && item.type !== typeFilter) continue;

      const res = scoreCandidate(item, rawQ, qTok, qPhon, aliasToks);
      if (res && res.finalScore > 0) {
        scored.push({
          ...item,
          score: res.finalScore,
          textTier: res.textTier,
          matchKind: res.matchKind,
        });
      }
    }

    scored.sort((a, b) => b.score - a.score || b.popNorm - a.popNorm || (b.year || '').localeCompare(a.year || ''));
    return scored.slice(0, limit);
  }
}

/**
 * Unified Candidate Scorer used for BOTH local KV catalog hits AND live TMDB/IGDB fallback items.
 */
export function scoreCandidate(itemOrRaw, rawQ, preQTok = null, preQPhon = null, preAliasToks = null) {
  const item = itemOrRaw.tok ? itemOrRaw : compileCatalogItem(itemOrRaw);
  const qTok = preQTok || tokenizeText(rawQ);
  if (!qTok.clean) return null;
  const qPhon = preQPhon || computePhoneticKeys(rawQ);
  const aliasToks = preAliasToks || (
    (CURATED_ALIASES[qTok.cleanNum] || CURATED_ALIASES[qTok.clean] || CURATED_ALIASES[qTok.compactNum] || []).map(tokenizeText)
  );

  const qClean = qTok.clean;
  const qNum = qTok.cleanNum;
  const qComp = qTok.compact;
  const qCompNum = qTok.compactNum;
  const qNoArtWords = stripLeadingArticleTokens(qTok.numWords);
  const qNoArt = qNoArtWords.join(' ');
  const qCompNoArt = qNoArtWords.join('');

  let textTier = 0;
  let matchKind = '';

  const tWords = item.tok.numWords;
  const tRawWords = item.tok.words;

  // ─ STAGE 1: EXACT / ACRONYM / PREFIX / WORD MATCH ────────────
  // 1a. Exact normalized title match
  if (
    item.tok.clean === qClean ||
    item.tok.cleanNum === qNum ||
    item.tok.compact === qComp ||
    item.tok.compactNum === qCompNum ||
    (qNoArt && (item.cleanNoArt === qNoArt || item.compactNoArt === qCompNoArt))
  ) {
    textTier = 1.00;
    matchKind = 'exact';
  }
  // 1b. Curated alias exact or exact phrase containment (e.g. "got" -> Game of Thrones, "gta 5" -> Grand Theft Auto V)
  else if (aliasToks.length > 0) {
    for (let aIdx = 0; aIdx < aliasToks.length; aIdx++) {
      const ak = aliasToks[aIdx];
      if (!ak.compactNum) continue;
      if (item.tok.cleanNum === ak.cleanNum || item.tok.compactNum === ak.compactNum || item.cleanNoArt === ak.cleanNum) {
        textTier = Math.max(textTier, aIdx === 0 ? 0.98 : 0.94);
        matchKind = 'alias_exact';
      } else if (item.tok.cleanNum.startsWith(ak.cleanNum) || item.cleanNoArt.startsWith(ak.cleanNum)) {
        textTier = Math.max(textTier, aIdx === 0 ? 0.90 : 0.85);
        matchKind = 'alias_prefix';
      } else if (item.tok.cleanNum.includes(ak.cleanNum)) {
        textTier = Math.max(textTier, aIdx === 0 ? 0.86 : 0.82);
        matchKind = 'alias_token';
      }
    }
  }

  // 1c. Title acronym match (e.g. "lotr" -> "The Lord of the Rings", "rdr2" -> "Red Dead Redemption 2", "cod" -> "Call of Duty")
  if (textTier < 0.96 && item.acronyms && item.acronyms.length) {
    for (const ac of item.acronyms) {
      const acComp = ac.replace(/\s+/g, '');
      if (acComp === qCompNum || acComp === qComp) {
        textTier = Math.max(textTier, 0.96);
        matchKind = 'acronym_exact';
        break;
      } else if (qCompNum.length >= 3 && acComp.startsWith(qCompNum)) {
        textTier = Math.max(textTier, 0.87);
        matchKind = 'acronym_prefix';
      }
    }
  }

  // 1d. Prefix of full title (with or without leading article)
  if (textTier < 0.93) {
    if (
      item.tok.cleanNum.startsWith(qNum) ||
      item.tok.clean.startsWith(qClean) ||
      (qNoArt && item.cleanNoArt.startsWith(qNoArt))
    ) {
      const ratio = qCompNum.length / Math.max(1, item.compactNoArt.length || item.tok.compactNum.length);
      textTier = Math.max(textTier, 0.80 + ratio * 0.14);
      matchKind = matchKind || 'prefix';
    }
  }

  // 1e. Exact word or word-prefix match ("har" -> "Harry Potter", "ark" -> "Batman: Arkham" & "ARK: Survival", "spider" -> "Spider-Man", "witch" -> "The Witcher")
  if (textTier < 0.89 && qTok.numWords.length === 1) {
    const qw = qTok.numWords[0];
    for (let wIdx = 0; wIdx < tWords.length; wIdx++) {
      const tw = tWords[wIdx];
      const trw = tRawWords[wIdx] || tw;
      if (tw === qw || trw === qTok.words[0]) {
        const posBoost = wIdx === 0 ? 0.05 : Math.max(0, 0.03 - wIdx * 0.01);
        textTier = Math.max(textTier, 0.84 + posBoost);
        matchKind = matchKind || 'word_exact';
      } else if (qw.length >= 3 && (tw.startsWith(qw) || trw.startsWith(qTok.words[0]))) {
        const posBoost = wIdx === 0 ? 0.03 : 0.01;
        const lenRatio = qw.length / Math.max(qw.length, tw.length);
        const titleCoverage = tw.length / Math.max(tw.length, (item.compactNoArt || item.tok.compactNum).length);
        textTier = Math.max(textTier, 0.72 + lenRatio * 0.05 + titleCoverage * 0.07 + posBoost);
        matchKind = matchKind || 'word_prefix';
      }
    }
  }

  // 1f. Alt title exact/prefix match
  if (textTier < 0.90 && item.altTitles && item.altTitles.length) {
    for (const alt of item.altTitles) {
      const at = tokenizeText(alt);
      if (!at.compactNum) continue;
      if (at.cleanNum === qNum || at.compactNum === qCompNum) {
        textTier = Math.max(textTier, 0.93);
        matchKind = matchKind || 'alt_exact';
      } else if (at.cleanNum.startsWith(qNum) || at.words.some(w => w === qNum)) {
        textTier = Math.max(textTier, 0.84);
        matchKind = matchKind || 'alt_prefix';
      }
    }
  }

  // 1g. Multi-word coverage or boundary phrase contains (never match random mid-word substring like "d-ark" for "ark")
  if (textTier < 0.82 && qTok.numWords.length >= 2) {
    let matchedWeight = 0;
    let totalWeight = 0;
    let allWeakOrExact = true;
    for (const qw of qTok.numWords) {
      const wWeight = qw.length <= 2 ? 0.5 : 1;
      totalWeight += wWeight;
      if (tWords.includes(qw)) {
        matchedWeight += wWeight;
      } else if (tWords.some(tw => tw.startsWith(qw))) {
        matchedWeight += wWeight * 0.88;
      } else if (qw.length >= 4) {
        const qpw = encodeSinglePhonetic(qw, 'l', false);
        let bestWordSim = 0;
        for (let wi = 0; wi < tWords.length; wi++) {
          const tw = tWords[wi];
          const tpw = item.phonWords[wi] || encodeSinglePhonetic(tw, 'l', false);
          if (qpw && tpw === qpw) {
            bestWordSim = Math.max(bestWordSim, 0.86);
          } else {
            const dist = damerauLevenshtein(qw, tw);
            if (dist <= 2 && Math.max(qw.length, tw.length) >= 4) {
              const jw = jaroWinkler(qw, tw);
              if (jw >= 0.82) bestWordSim = Math.max(bestWordSim, jw * 0.88);
            }
          }
        }
        if (bestWordSim > 0) matchedWeight += wWeight * bestWordSim;
        else allWeakOrExact = false;
      } else {
        allWeakOrExact = false;
      }
    }
    const cov = totalWeight > 0 ? matchedWeight / totalWeight : 0;
    if (cov >= 0.72) {
      const scoreVal = allWeakOrExact ? (0.76 + cov * 0.14) : (0.68 + cov * 0.10);
      if (scoreVal > textTier) {
        textTier = scoreVal;
        matchKind = cov >= 0.9 ? 'multiword_fuzzy' : 'multiword_partial';
      }
    }
  } else if (textTier < 0.72 && qCompNum.length >= 5 && (item.tok.cleanNum.includes(qNum) || item.tok.compactNum.includes(qCompNum))) {
    textTier = Math.max(textTier, 0.62);
    matchKind = matchKind || 'contains';
  }

  // ─ STAGE 2 & STAGE 3: FUZZY TYPO & INDIAN PHONETIC LAYER ────
  if (textTier < 0.72 && (qCompNum.length >= 4 || qTok.numWords.some(w => w.length >= 4))) {
    // 2a. Normal title typo similarity (check full title cleanly; single words inside long titles only on tight 1-edit >=6 char matches)
    const fullLen = Math.max(1, item.compactNoArt.length || item.tok.compactNum.length);
    const targetForms = [
      { target: item.compactNoArt, isSubWord: false },
      { target: item.tok.compactNum, isSubWord: false },
      ...item.tok.numWords.filter(w => w.length >= 6 && tWords.length <= 2).map(w => ({ target: w, isSubWord: true }))
    ];
    for (const { target, isSubWord } of targetForms) {
      if (!target) continue;
      const lenRatio = Math.min(qCompNum.length, target.length) / Math.max(qCompNum.length, target.length);
      if (lenRatio < 0.65) continue;
      const maxLen = Math.max(qCompNum.length, target.length);
      const maxEdits = isSubWord ? 1 : (maxLen >= 9 ? 2 : 1);
      const dist = damerauLevenshtein(qCompNum, target);
      const jw = jaroWinkler(qCompNum, target);
      if (dist <= maxEdits && jw >= 0.82) {
        const sim = Math.max(1 - dist / maxLen, jw);
        const coverageScale = isSubWord ? Math.max(0.78, target.length / fullLen) : 1;
        const typoScore = Math.min(0.71, (0.46 + sim * 0.25) * coverageScale);
        if (typoScore > textTier) {
          textTier = typoScore;
          matchKind = 'typo';
        }
      }
    }

    // 3a. Indian-tuned phonetic similarity across phonetic variants ("meidagan" -> "Meiyazhagan", "openhimer" -> "Oppenheimer", "jawaan" -> "Jawan")
    if (textTier < 0.72) {
      for (const qv of qPhon.variants) {
        if (!qv || qv.length < 4) continue;
        for (const tv of item.phonVariants) {
          if (!tv) continue;
          const lenRatio = Math.min(qv.length, tv.length) / Math.max(qv.length, tv.length);
          if (lenRatio < 0.62) continue;

          if (qv === tv) {
            const pScore = 0.72;
            if (pScore > textTier) {
              textTier = pScore;
              matchKind = 'phonetic_exact';
            }
          } else {
            const pDist = damerauLevenshtein(qv, tv);
            const pJw = jaroWinkler(qv, tv);
            const maxP = Math.max(qv.length, tv.length);
            const maxPEdits = maxP >= 8 ? 2 : 1;
            if (pDist <= maxPEdits && pJw >= 0.80) {
              const pSim = Math.max(1 - pDist / maxP, pJw);
              const pScore = Math.min(0.67, 0.38 + pSim * 0.28);
              if (pScore > textTier) {
                textTier = pScore;
                matchKind = 'phonetic_fuzzy';
              }
            }
          }
        }
      }
    }
  }

  if (textTier <= 0) return null;

  // Concise length closeness nudge (skipped for exact / canonical alias exact matches)
  const qLenRef = qCompNoArt.length || qCompNum.length;
  const tLenRef = item.compactNoArt.length || item.tok.compactNum.length;
  const lenDiff = Math.max(0, tLenRef - qLenRef);
  const lengthAdjustment = (matchKind === 'exact' || matchKind === 'alias_exact') ? 0 : Math.min(0.06, lenDiff * 0.0025);

  const editionPenalty = (item.isEdition && !qNum.includes('edition') && !qNum.includes('goty')) ? 0.22 : 0;

  // Unified blended rank: text match tier + continuous cross-API popularity
  const finalScore = Math.max(
    0.001,
    (textTier * 0.56) + (item.popNorm * 0.44) - lengthAdjustment - editionPenalty
  );

  return {
    finalScore: Number(finalScore.toFixed(4)),
    textTier: Number(textTier.toFixed(4)),
    matchKind,
  };
}

/**
 * Normalize TMDB / IGDB live API item into Logbox unified raw shape with popularity preserved.
 */
function extractReleaseDateYmd(val) {
  if (!val) return '';
  if (typeof val === 'number' && isFinite(val) && val > 0) {
    try { return new Date(val * 1000).toISOString().slice(0, 10); } catch (_) { return ''; }
  }
  const s = String(val).trim().slice(0, 10);
  return /^\d{4}-\d{2}-\d{2}$/.test(s) ? s : '';
}

export function normalizeExternalApiResult(x, type) {
  if (type === 'movie') {
    const genreIds = Array.isArray(x.genre_ids) ? x.genre_ids : [];
    const genreStr = x.genre || genreIds.slice(0, 2).map(id => TMDB_GENRES[id]).filter(Boolean).join(', ');
    const releaseDate = extractReleaseDateYmd(x.releaseDate || x.release_date);
    return {
      id: x.id,
      tmdbId: x.id,
      type: 'movie',
      title: x.title || x.original_title || '',
      originalTitle: x.original_title || '',
      altTitles: x.altTitles || [],
      year: x.year || (releaseDate ? releaseDate.slice(0, 4) : ''),
      releaseDate,
      poster: x.poster || (x.poster_path ? `https://image.tmdb.org/t/p/w200${x.poster_path}` : ''),
      genre: genreStr,
      voteAverage: x.vote_average ?? x.voteAverage ?? null,
      voteCount: Number(x.vote_count ?? x.voteCount ?? 0) || 0,
      popularity: Number(x.popularity ?? 0) || 0,
      overview: x.overview || '',
      popNorm: computePopNorm('movie', x),
    };
  }
  if (type === 'series') {
    const genreIds = Array.isArray(x.genre_ids) ? x.genre_ids : [];
    const genreStr = x.genre || genreIds.slice(0, 2).map(id => TMDB_GENRES[id]).filter(Boolean).join(', ');
    const releaseDate = extractReleaseDateYmd(x.releaseDate || x.first_air_date);
    return {
      id: x.id,
      tmdbId: x.id,
      type: 'series',
      title: x.name || x.original_name || x.title || '',
      originalTitle: x.original_name || '',
      altTitles: x.altTitles || [],
      year: x.year || (releaseDate ? releaseDate.slice(0, 4) : ''),
      releaseDate,
      poster: x.poster || (x.poster_path ? `https://image.tmdb.org/t/p/w200${x.poster_path}` : ''),
      genre: genreStr,
      voteAverage: x.vote_average ?? x.voteAverage ?? null,
      voteCount: Number(x.vote_count ?? x.voteCount ?? 0) || 0,
      popularity: Number(x.popularity ?? 0) || 0,
      overview: x.overview || '',
      popNorm: computePopNorm('series', x),
    };
  }
  // game (IGDB raw or already converted igdbToRawgSearchItem)
  const trc = Number(x.total_rating_count ?? x.voteCount ?? x.rating_count ?? 0) || 0;
  const hypes = Number(x.hypes ?? 0) || 0;
  const posterUrl = x.background_image
    || x.poster
    || (x.cover?.image_id ? `https://images.igdb.com/igdb/image/upload/t_cover_big/${x.cover.image_id}.jpg` : '');
  const genresArr = Array.isArray(x.genres) ? x.genres.map(g => typeof g === 'string' ? g : g.name).filter(Boolean) : [];
  const altNames = (Array.isArray(x.alternative_names)
    ? x.alternative_names.map(a => a.name).filter(Boolean)
    : (Array.isArray(x.altTitles) ? x.altTitles : [])
  ).filter(isCleanAltTitle);
  const releaseDate = extractReleaseDateYmd(x.releaseDate || x.released || x.first_release_date);
  const year = x.year || (releaseDate ? releaseDate.slice(0, 4) : '');
  return {
    id: x.id,
    igdbId: x.id,
    type: 'game',
    title: x.name || x.title || '',
    originalTitle: '',
    altTitles: altNames,
    year: String(year || ''),
    releaseDate,
    poster: posterUrl,
    genre: x.genre || genresArr.slice(0, 2).join(', '),
    voteAverage: x.rating ?? (x.total_rating ? Number((x.total_rating / 20).toFixed(1)) : null),
    voteCount: trc,
    popularity: trc || hypes,
    hypes,
    overview: x.overview || x.summary || '',
    popNorm: computePopNorm('game', { total_rating_count: trc, hypes, rating: x.rating }),
  };
}

/**
 * Compact serializable shape stored in KV / disk cache (~180 bytes per record).
 */
export function toCompactRecord(item) {
  const n = item.tok ? item : normalizeExternalApiResult(item, item.type);
  return {
    id: Number(n.id),
    t: n.type,
    ttl: n.title,
    ...(n.originalTitle && n.originalTitle !== n.title ? { ot: n.originalTitle } : {}),
    ...(n.altTitles && n.altTitles.length ? { alt: n.altTitles.slice(0, 5) } : {}),
    ...(n.year ? { y: n.year } : {}),
    ...(n.releaseDate ? { rd: n.releaseDate } : {}),
    ...(n.poster ? { p: n.poster } : {}),
    ...(n.genre ? { g: n.genre } : {}),
    ...(n.voteCount ? { vc: n.voteCount } : {}),
    ...(n.popularity ? { rp: Number(Number(n.popularity).toFixed(2)) } : {}),
    pop: Number(Number(n.popNorm ?? computePopNorm(n.type, n)).toFixed(4)),
    ...(n.overview ? { ov: n.overview.slice(0, 240) } : {}),
  };
}

/**
 * Fetch global + regional Indian (ta, te, ml, kn, hi, mr) + IGDB 2000-game daily catalog.
 * Designed strictly <= 42 external subrequests so it fits cleanly inside Cloudflare Worker's 50-subrequest limit.
 */
export async function buildDailyCatalog({ fetchTmdbJson, fetchIgdbGames }) {
  const recordMap = new Map();

  const addRecord = (item, type) => {
    if (!item || !item.id) return;
    if (type === 'game' && !isMainPlayableGame(item)) return;
    const norm = normalizeExternalApiResult(item, type);
    if (!norm.title) return;
    const key = `${type}:${norm.id}`;
    const prev = recordMap.get(key);
    if (!prev || norm.popNorm > prev.pop || (norm.altTitles.length && !(prev.alt && prev.alt.length))) {
      recordMap.set(key, toCompactRecord({
        ...norm,
        altTitles: prev?.alt ? Array.from(new Set([...norm.altTitles, ...prev.alt])) : norm.altTitles,
      }));
    }
  };

  // Run TMDB batches cleanly (keep total TMDB requests = 35)
  const tmdbTasks = [];
  // Global top-voted movies (pages 1..8 = 160) & popular (pages 1..2 = 40) -> 10 calls
  for (let p = 1; p <= 8; p++) {
    tmdbTasks.push(() => fetchTmdbJson(`/discover/movie?sort_by=vote_count.desc&page=${p}`).then(d => (d?.results || []).forEach(r => addRecord(r, 'movie'))));
  }
  for (let p = 1; p <= 2; p++) {
    tmdbTasks.push(() => fetchTmdbJson(`/movie/popular?page=${p}`).then(d => (d?.results || []).forEach(r => addRecord(r, 'movie'))));
  }

  // Global top-voted TV (pages 1..7 = 140) & popular (page 1 = 20) -> 8 calls
  for (let p = 1; p <= 7; p++) {
    tmdbTasks.push(() => fetchTmdbJson(`/discover/tv?sort_by=vote_count.desc&page=${p}`).then(d => (d?.results || []).forEach(r => addRecord(r, 'series'))));
  }
  tmdbTasks.push(() => fetchTmdbJson(`/tv/popular?page=1`).then(d => (d?.results || []).forEach(r => addRecord(r, 'series'))));

  // Regional Indian Cinema (ta, hi, te, ml, kn, mr) -> 15 movie calls + 2 TV calls = 17 calls
  for (let p = 1; p <= 4; p++) {
    tmdbTasks.push(() => fetchTmdbJson(`/discover/movie?with_original_language=ta&sort_by=vote_count.desc&page=${p}`).then(d => (d?.results || []).forEach(r => addRecord(r, 'movie'))));
  }
  tmdbTasks.push(() => fetchTmdbJson(`/discover/movie?with_original_language=ta&sort_by=popularity.desc&page=1`).then(d => (d?.results || []).forEach(r => addRecord(r, 'movie'))));

  for (let p = 1; p <= 3; p++) {
    tmdbTasks.push(() => fetchTmdbJson(`/discover/movie?with_original_language=hi&sort_by=vote_count.desc&page=${p}`).then(d => (d?.results || []).forEach(r => addRecord(r, 'movie'))));
  }
  tmdbTasks.push(() => fetchTmdbJson(`/discover/movie?with_original_language=hi&sort_by=popularity.desc&page=1`).then(d => (d?.results || []).forEach(r => addRecord(r, 'movie'))));

  for (const [lang, pages] of [['te', 2], ['ml', 2], ['kn', 1], ['mr', 1]]) {
    for (let p = 1; p <= pages; p++) {
      tmdbTasks.push(() => fetchTmdbJson(`/discover/movie?with_original_language=${lang}&sort_by=vote_count.desc&page=${p}`).then(d => (d?.results || []).forEach(r => addRecord(r, 'movie'))));
    }
  }
  for (let p = 1; p <= 2; p++) {
    tmdbTasks.push(() => fetchTmdbJson(`/discover/tv?with_original_language=ta|te|ml|kn|hi|mr&sort_by=vote_count.desc&page=${p}`).then(d => (d?.results || []).forEach(r => addRecord(r, 'series'))));
  }

  // Execute TMDB tasks in polite batches of 6
  for (let i = 0; i < tmdbTasks.length; i += 6) {
    await Promise.all(tmdbTasks.slice(i, i + 6).map(fn => fn().catch(() => null)));
  }

  // IGDB Games: 4 pages x 500 = 2,000 top main playable games + 1 upcoming/hype page
  const gameOffsets = [0, 500, 1000, 1500];
  for (const offset of gameOffsets) {
    try {
      const q = `fields id, name, category, game_type, parent_game, first_release_date, total_rating_count, hypes, rating, total_rating, cover.image_id, genres.name, alternative_names.name, summary; where parent_game = null & (category = 0 | game_type = 0 | (category = null & game_type = null)); sort total_rating_count desc; offset ${offset}; limit 500;`;
      const list = await fetchIgdbGames(q);
      for (const g of (list || [])) addRecord(g, 'game');
    } catch (_) {}
  }
  try {
    const nowUnix = Math.floor(Date.now() / 1000);
    const hypeQ = `fields id, name, category, game_type, parent_game, first_release_date, total_rating_count, hypes, rating, total_rating, cover.image_id, genres.name, alternative_names.name, summary; where parent_game = null & hypes > 15 & first_release_date > ${nowUnix - 86400 * 60}; sort hypes desc; limit 120;`;
    const hypeList = await fetchIgdbGames(hypeQ);
    for (const g of (hypeList || [])) addRecord(g, 'game');
  } catch (_) {}

  const records = Array.from(recordMap.values());
  const counts = { movie: 0, series: 0, game: 0 };
  for (const r of records) counts[r.t] = (counts[r.t] || 0) + 1;

  return {
    version: 1,
    updatedAt: new Date().toISOString(),
    counts,
    total: records.length,
    records,
  };
}

/**
 * Determine expanded query strings for live API fallback when query is a shortform/nickname.
 */
export function getLiveFallbackQueries(rawQ) {
  const qTok = tokenizeText(rawQ);
  const expansions = CURATED_ALIASES[qTok.cleanNum] || CURATED_ALIASES[qTok.clean] || CURATED_ALIASES[qTok.compactNum] || [];
  const out = [rawQ.trim()];
  if (qTok.cleanNum && qTok.cleanNum !== rawQ.trim().toLowerCase()) out.push(qTok.cleanNum);
  for (const e of expansions.slice(0, 2)) {
    if (!out.includes(e)) out.push(e);
  }
  return out;
}

/**
 * Merge local index hits + live API hits cleanly, deduplicate by (type, id), and sort globally.
 */
export function mergeAndRankUniversalResults({ rawQ, indexHits = [], liveRawItems = [], typeFilter = 'all', limit = 30 }) {
  const qTok = tokenizeText(rawQ);
  const qPhon = computePhoneticKeys(rawQ);
  const aliasToks = (CURATED_ALIASES[qTok.cleanNum] || CURATED_ALIASES[qTok.clean] || CURATED_ALIASES[qTok.compactNum] || []).map(tokenizeText);

  const merged = new Map();

  for (const hit of indexHits) {
    if (typeFilter !== 'all' && hit.type !== typeFilter) continue;
    const key = `${hit.type}:${hit.id}`;
    merged.set(key, {
      id: hit.id,
      tmdbId: hit.type !== 'game' ? hit.id : null,
      igdbId: hit.type === 'game' ? hit.id : null,
      type: hit.type,
      title: hit.title,
      originalTitle: hit.originalTitle || '',
      year: hit.year || '',
      releaseDate: hit.releaseDate || '',
      poster: hit.poster || '',
      genre: hit.genre || '',
      voteAverage: hit.voteAverage ?? null,
      voteCount: hit.voteCount || 0,
      popularity: hit.popularity || 0,
      popNorm: hit.popNorm || 0,
      overview: hit.overview || '',
      score: hit.score,
      textTier: hit.textTier,
      matchKind: hit.matchKind,
      source: 'index',
    });
  }

  for (const raw of liveRawItems) {
    const type = raw.type;
    if (typeFilter !== 'all' && type !== typeFilter) continue;
    const norm = raw.tok ? raw : normalizeExternalApiResult(raw, type);
    const key = `${type}:${norm.id}`;
    const existing = merged.get(key);
    const scored = scoreCandidate(norm, rawQ, qTok, qPhon, aliasToks);

    if (existing) {
      if (!existing.poster && norm.poster) existing.poster = norm.poster;
      if (!existing.year && norm.year) existing.year = norm.year;
      if (!existing.releaseDate && norm.releaseDate) existing.releaseDate = norm.releaseDate;
      if (!existing.genre && norm.genre) existing.genre = norm.genre;
      if (!existing.overview && norm.overview) existing.overview = norm.overview;
      if (norm.popNorm > existing.popNorm) {
        existing.popNorm = norm.popNorm;
        existing.voteCount = Math.max(existing.voteCount, norm.voteCount);
      }
      if (scored && scored.finalScore > existing.score) {
        existing.score = scored.finalScore;
        existing.textTier = scored.textTier;
        existing.matchKind = scored.matchKind;
      }
    } else if (scored && scored.finalScore > 0) {
      merged.set(key, {
        id: norm.id,
        tmdbId: type !== 'game' ? norm.id : null,
        igdbId: type === 'game' ? norm.id : null,
        type,
        title: norm.title,
        originalTitle: norm.originalTitle || '',
        year: norm.year || '',
        releaseDate: norm.releaseDate || '',
        poster: norm.poster || '',
        genre: norm.genre || '',
        voteAverage: norm.voteAverage ?? null,
        voteCount: norm.voteCount || 0,
        popularity: norm.popularity || 0,
        popNorm: norm.popNorm || 0,
        overview: norm.overview || '',
        score: scored.finalScore,
        textTier: scored.textTier,
        matchKind: scored.matchKind,
        source: 'live',
      });
    }
  }

  const results = Array.from(merged.values());
  results.sort((a, b) => b.score - a.score || b.popNorm - a.popNorm || (b.year || '').localeCompare(a.year || ''));
  return results.slice(0, limit);
}

/**
 * Shared universal search orchestrator across KV Worker and local server.
 */
export async function executeUniversalSearch({ index, rawQ, typeFilter = 'all', limit = 30, fetchLiveFallback }) {
  const startTime = Date.now();
  const indexHits = index.query(rawQ, { typeFilter, limit: 45 });
  const topTextTier = indexHits[0]?.textTier || 0;
  const needLiveFallback =
    indexHits.length < 8 ||
    topTextTier < 0.80 ||
    rawQ.length >= 6;

  let liveRawItems = [];
  if (needLiveFallback && typeof fetchLiveFallback === 'function') {
    const fallbackQueries = getLiveFallbackQueries(rawQ);
    liveRawItems = await fetchLiveFallback(fallbackQueries, typeFilter);
  }

  const results = mergeAndRankUniversalResults({
    rawQ,
    indexHits,
    liveRawItems,
    typeFilter,
    limit,
  });

  return {
    results,
    liveFallbackUsed: needLiveFallback,
    latencyMs: Date.now() - startTime,
  };
}

/**
 * Convert unified search item to backwards-compatible TMDB / RAWG API shape.
 */
export function toLegacySearchShape(item) {
  const posterPath = item.poster && item.poster.includes('/t/p/')
    ? '/' + item.poster.split('/t/p/')[1].replace(/^[^/]+\//, '')
    : null;
  if (item.type === 'game') {
    return {
      id: item.id,
      name: item.title,
      year: item.year || '',
      released: item.releaseDate || '',
      background_image: item.poster || '',
      genres: (item.genre || '').split(',').map(s => s.trim()).filter(Boolean).map(name => ({ name })),
      rating: item.voteAverage,
      total_rating_count: item.voteCount || 0,
      popNorm: item.popNorm,
      score: item.score,
    };
  }
  if (item.type === 'series') {
    return {
      id: item.id,
      name: item.title,
      original_name: item.originalTitle || item.title,
      year: item.year || '',
      first_air_date: item.releaseDate || '',
      poster_path: posterPath,
      poster: item.poster || '',
      genre: item.genre || '',
      vote_average: item.voteAverage,
      vote_count: item.voteCount || 0,
      popularity: item.popularity || 0,
      overview: item.overview || '',
      popNorm: item.popNorm,
      score: item.score,
    };
  }
  return {
    id: item.id,
    title: item.title,
    original_title: item.originalTitle || item.title,
    year: item.year || '',
    release_date: item.releaseDate || '',
    poster_path: posterPath,
    poster: item.poster || '',
    genre: item.genre || '',
    vote_average: item.voteAverage,
    vote_count: item.voteCount || 0,
    popularity: item.popularity || 0,
    overview: item.overview || '',
    popNorm: item.popNorm,
    score: item.score,
  };
}

/**
 * Pure telemetry reducer shared between KV and local disk telemetry logs.
 */
export function applyTelemetryEvent(current, evt) {
  const state = current && typeof current === 'object' ? { ...current } : {};
  state.totalSearches = state.totalSearches || 0;
  state.emptyCount = state.emptyCount || 0;
  state.clickCount = state.clickCount || 0;
  state.failedQueries = state.failedQueries && typeof state.failedQueries === 'object' ? { ...state.failedQueries } : {};
  state.recentClicks = Array.isArray(state.recentClicks) ? [...state.recentClicks] : [];

  const qKey = String(evt?.query || '').trim().toLowerCase().slice(0, 80);
  const nowIso = new Date().toISOString();

  if (evt?.kind === 'search') {
    state.totalSearches += 1;
  } else if (evt?.kind === 'empty' && qKey) {
    state.emptyCount += 1;
    state.failedQueries[qKey] = {
      count: (state.failedQueries[qKey]?.count || 0) + 1,
      lastSeen: nowIso,
    };
    const entries = Object.entries(state.failedQueries);
    if (entries.length > 150) {
      entries.sort((a, b) => b[1].count - a[1].count);
      state.failedQueries = Object.fromEntries(entries.slice(0, 120));
    }
  } else if (evt?.kind === 'click') {
    state.clickCount += 1;
    state.recentClicks.unshift({
      q: qKey,
      title: String(evt.title || '').slice(0, 80),
      type: String(evt.type || ''),
      id: evt.id || null,
      rank: Number(evt.rank || 0) || null,
      ts: nowIso,
    });
    state.recentClicks = state.recentClicks.slice(0, 100);
  }
  state.updatedAt = nowIso;
  return state;
}
