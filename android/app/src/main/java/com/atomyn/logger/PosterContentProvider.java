package com.atomyn.logger;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Read-only ContentProvider serving cached high-resolution widget posters
 * strictly from filesDir/widget_posters so launchers receive full-resolution
 * artwork without hitting Android's RemoteViews Binder bitmap limits.
 */
public class PosterContentProvider extends ContentProvider {
    public static final String AUTHORITY = "com.atomyn.logger.widgetposters";
    private static final Pattern SAFE_FILENAME = Pattern.compile("^[a-zA-Z0-9_-]+\\.(jpg|jpeg|png|webp)$");

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (uri == null) {
            throw new FileNotFoundException("Missing URI");
        }
        String normalizedMode = (mode == null) ? "r" : mode.toLowerCase(Locale.US);
        if (!"r".equals(normalizedMode)) {
            throw new SecurityException("Read-only provider");
        }
        String name = uri.getLastPathSegment();
        if (name == null || !SAFE_FILENAME.matcher(name).matches()) {
            throw new FileNotFoundException("Invalid poster name");
        }
        Context ctx = getContext();
        if (ctx == null) {
            throw new FileNotFoundException("Missing context");
        }
        File dir = new File(ctx.getFilesDir(), PosterWidgetManager.POSTER_DIR);
        File target = new File(dir, name);
        try {
            String dirPath = dir.getCanonicalPath() + File.separator;
            String filePath = target.getCanonicalPath();
            if (!filePath.startsWith(dirPath)) {
                throw new SecurityException("Path escapes poster cache");
            }
        } catch (IOException e) {
            throw new FileNotFoundException("Cannot resolve poster path");
        }
        if (!target.isFile() || !target.exists()) {
            throw new FileNotFoundException("Poster not cached yet");
        }
        return ParcelFileDescriptor.open(target, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public String getType(Uri uri) {
        if (uri != null) {
            String name = uri.getLastPathSegment();
            if (name != null) {
                String lower = name.toLowerCase(Locale.US);
                if (lower.endsWith(".png")) {
                    return "image/png";
                }
                if (lower.endsWith(".webp")) {
                    return "image/webp";
                }
            }
        }
        return "image/jpeg";
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("Read-only provider");
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("Read-only provider");
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("Read-only provider");
    }
}
