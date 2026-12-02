package com.android.scansantri.helper;

import android.content.Context;
import android.net.Uri;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * PDF dibuat dulu di cache internal aplikasi, lalu disalin ke lokasi yang dipilih
 * pengguna lewat Storage Access Framework. Dengan begitu aplikasi tidak perlu izin
 * penyimpanan dan tidak menulis ke penyimpanan publik secara langsung.
 */
public final class PdfFileHelper {

    private PdfFileHelper() {
    }

    /** Folder sementara di penyimpanan internal (tidak bisa dibaca aplikasi lain). */
    public static File getTempPdfDir(Context context) {
        File dir = new File(context.getCacheDir(), "pdf");
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        return dir;
    }

    /** Menyalin file sementara ke Uri tujuan, lalu menghapus file sementaranya. */
    public static boolean copyToUri(Context context, File source, Uri destination) {
        try (InputStream in = new FileInputStream(source);
             OutputStream out = context.getContentResolver().openOutputStream(destination)) {
            if (out == null) {
                return false;
            }
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
            return true;
        } catch (IOException e) {
            return false;
        } finally {
            deleteQuietly(source);
        }
    }

    public static void deleteQuietly(File file) {
        if (file != null && file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }
}
