package com.tencent.demo.beautify.effects;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class ImageSaveUtils {

    public static String saveRGBAByteArrayAsImage(Context context, byte[] rgbaData, int width, int height, String fileName) {
        if (rgbaData == null || rgbaData.length != width * height * 4) {
            Log.e("ImageSaveUtils", "Invalid RGBA data or dimensions");
            return null;
        }

        // 1. 创建 Bitmap（ARGB_8888 格式每像素4字节）
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

        // 2. 把 RGBA byte[] 填入 IntArray（每像素一个 int：0xAARRGGBB）
        int[] pixels = new int[width * height];
        for (int i = 0; i < pixels.length; i++) {
            int r = rgbaData[i * 4] & 0xFF;
            int g = rgbaData[i * 4 + 1] & 0xFF;
            int b = rgbaData[i * 4 + 2] & 0xFF;
            int a = rgbaData[i * 4 + 3] & 0xFF;

            pixels[i] = (a << 24) | (r << 16) | (g << 8) | b; // 转为 ARGB int
        }

        // 3. 设置像素到 Bitmap
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);

        // 4. 保存 Bitmap 到文件
        return saveBitmapToFile(context, bitmap, fileName);
    }

    private static String saveBitmapToFile(Context context, Bitmap bitmap, String fileName) {
        File sdCardDir = context.getExternalFilesDir(null);
        File saveDir = new File(sdCardDir, "MyAppImages");
        if (!saveDir.exists()) saveDir.mkdirs();

        File file = new File(saveDir, fileName);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            return file.getAbsolutePath();
        } catch (IOException e) {
            Log.e("ImageSaveUtils", "Error saving bitmap", e);
            return null;
        }
    }

}
