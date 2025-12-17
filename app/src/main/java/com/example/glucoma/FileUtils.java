package com.example.glucoma;

import android.content.Context;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class FileUtils {

    public static File getFileFromUri(Context context, Uri uri) throws Exception {

        InputStream inputStream =
                context.getContentResolver().openInputStream(uri);

        File tempFile =
                File.createTempFile("upload_", ".jpg", context.getCacheDir());

        FileOutputStream out = new FileOutputStream(tempFile);

        byte[] buffer = new byte[4096];
        int read;

        while ((read = inputStream.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }

        out.flush();
        out.close();
        inputStream.close();

        return tempFile;
    }
}
