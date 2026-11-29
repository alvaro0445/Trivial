package es.upm.etsiinf.triviaapp.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.FileOutputStream;

public class ImageStorageUtils {

    public static String saveImage(Context context, Bitmap bitmap, int categoryId) {
        String nombre = "cat_" + categoryId + ".jpg";

        try (FileOutputStream fos = context.openFileOutput(nombre, Context.MODE_PRIVATE)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            return nombre;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Bitmap loadImage(Context context, String path) {
        if (path == null || path.isEmpty()) {
            return null;
        }

        return BitmapFactory.decodeFile(context.getFilesDir() + "/" + path);
    }
}