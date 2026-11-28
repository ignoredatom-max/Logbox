param(
  [switch]$SkipCommit
)

$ErrorActionPreference = 'Stop'

$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot'
$sdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
$bt = Join-Path $sdk 'build-tools\36.0.0'
$env:ANDROID_HOME = $sdk
$env:ANDROID_SDK_ROOT = $sdk
$env:Path = "$env:JAVA_HOME\bin;$sdk\platform-tools;$env:Path"
$gh = Join-Path $env:LOCALAPPDATA 'Programs\gh\gh.exe'

$pkg = Get-Content 'package.json' -Raw | ConvertFrom-Json
$ver = $pkg.version
$tag = "v$ver"
$apkName = "Logger-$tag.apk"
$distApk = "dist\$apkName"

Write-Host "Building $apkName..."
node scripts/sync-www.js
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

& 'C:\Program Files\nodejs\npx.cmd' cap sync android
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Push-Location android
try {
  & .\gradlew.bat assembleRelease --no-daemon --console=plain
  if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
} finally {
  Pop-Location
}

New-Item -ItemType Directory -Force -Path dist | Out-Null
Get-ChildItem dist -Filter '*.apk' -ErrorAction SilentlyContinue | Remove-Item -Force
Copy-Item 'android\app\build\outputs\apk\release\app-release.apk' $distApk -Force

& "$bt\apksigner.bat" verify --print-certs $distApk
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

if (-not $SkipCommit) {
  git add -A -- ':!LOGGER-VAULT/.obsidian/appearance.json'
  if (git diff --cached --name-only) {
    git commit -m "chore(release): $tag"
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
  }
  if (-not (git tag -l $tag)) {
    git tag -a $tag -m "Logger $tag Android APK release"
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
  }
  git push origin main $tag
  if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

$notesFile = Join-Path $env:TEMP "logger-$tag-notes.md"
@"
Official Android release **$tag** for Logger (`com.atomyn.logger`).
Install or update cleanly via F-Droid Custom Repo, Obtainium, or the in-app updater.
"@ | Set-Content -Path $notesFile -Encoding UTF8

& $gh release create $tag $distApk --repo 'ignoredatom-max/Project-FlickShelft' --verify-tag --latest --title "Logger $tag Android APK" --notes-file $notesFile
$relExit = $LASTEXITCODE
Remove-Item $notesFile -ErrorAction SilentlyContinue
if ($relExit -ne 0) { exit $relExit }

$oldTags = & $gh release list --repo 'ignoredatom-max/Project-FlickShelft' --limit 50 --json tagName,createdAt,isDraft | ConvertFrom-Json |
  Where-Object { -not $_.isDraft -and $_.tagName -ne $tag } |
  Select-Object -ExpandProperty tagName
foreach ($old in $oldTags) {
  Write-Host "Pruning superseded release $old..."
  & $gh release delete $old --repo 'ignoredatom-max/Project-FlickShelft' --yes
}
