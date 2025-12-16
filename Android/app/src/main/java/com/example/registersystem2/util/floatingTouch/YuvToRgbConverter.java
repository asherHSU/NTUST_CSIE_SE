package com.example.registersystem2.util.floatingTouch;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.ImageFormat;
import android.media.Image;
import android.renderscript.Allocation;
import android.renderscript.Element;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicYuvToRGB;
import android.renderscript.Type;

import java.nio.ByteBuffer;

/**
 * 將 CameraX 提供的 YUV_420_888 Image 格式高效轉換為 ARGB_8888 Bitmap 的輔助類別。
 * 這段程式碼使用了 RenderScript，它利用 GPU 進行計算，速度遠快於在 CPU 上手動轉換。
 */
public class YuvToRgbConverter {

    private final RenderScript renderScript;
    private final ScriptIntrinsicYuvToRGB scriptYuvToRgb;
    private int yuvImageWidth;
    private int yuvImageHeight;
    private Allocation yuvIn;
    private Allocation argbOut;
    private byte[] yuvBuffer;

    public YuvToRgbConverter(Context context) {
        // 1. 初始化 RenderScript 和內建的轉換腳本
        renderScript = RenderScript.create(context);
        scriptYuvToRgb = ScriptIntrinsicYuvToRGB.create(renderScript, Element.U8_4(renderScript));
    }

    // YuvToRgbConverter.java

    /**
     * 將 YUV 格式的 Image 物件轉換並填入一個已存在的 Bitmap 物件。
     * @param image 來源影像，必須是 YUV_420_888 格式。
     * @param outputBitmap 目標 Bitmap，必須是 ARGB_8888 格式，且尺寸與 image 相同。
     */
    public synchronized void yuvToRgb(Image image, Bitmap outputBitmap) {
        // 確保來源影像格式正確
        if (image.getFormat() != ImageFormat.YUV_420_888) {
            throw new IllegalArgumentException("Input image is not in YUV_420_888 format");
        }

        int imageWidth = image.getWidth();
        int imageHeight = image.getHeight();

        // 如果影像尺寸發生變化，或這是第一次執行，則重新建立 RenderScript 的 Allocations。
        if (yuvIn == null || imageWidth != yuvImageWidth || imageHeight != yuvImageHeight) {
            yuvImageWidth = imageWidth;
            yuvImageHeight = imageHeight;

            // 建立 YUV 輸入 Allocation
            Type.Builder yuvType = new Type.Builder(renderScript, Element.U8(renderScript))
                    .setX(imageWidth)
                    .setY(imageHeight)
                    .setYuvFormat(ImageFormat.YUV_420_888);
            yuvIn = Allocation.createTyped(renderScript, yuvType.create(), Allocation.USAGE_SCRIPT);

            // 建立 ARGB 輸出 Allocation
            Type.Builder argbType = new Type.Builder(renderScript, Element.RGBA_8888(renderScript))
                    .setX(imageWidth)
                    .setY(imageHeight);
            argbOut = Allocation.createTyped(renderScript, argbType.create(), Allocation.USAGE_SCRIPT);

            // 【修正 1】: 刪除這一行，因為 setOutput 方法已不再需要
            // scriptYuvToRgb.setOutput(argbOut);
        }

        // 從 Image 物件中提取 Y, U, V 三個平面的數據到一個 byte 陣列中。
        yuvBuffer = imageToByteArray(image, yuvBuffer);
        // 將 byte 陣列的數據複製到輸入 Allocation
        yuvIn.copyFrom(yuvBuffer);

        // 設定腳本的輸入
        scriptYuvToRgb.setInput(yuvIn);

        // 【修正 2】: 執行轉換，並將輸出 Allocation 作為參數傳入 forEach 方法
        scriptYuvToRgb.forEach(argbOut);

        // 將轉換後的結果從輸出 Allocation 複製到我們的 Bitmap 中
        argbOut.copyTo(outputBitmap);
    }

// ... imageToByteArray 方法保持不變 ...

    /**
     * 從 YUV_420_888 格式的 Image 中提取所有像素數據到一個 byte 陣列。
     */
    private byte[] imageToByteArray(Image image, byte[] outputBuffer) {
        assert (image.getFormat() == ImageFormat.YUV_420_888);

        int width = image.getWidth();
        int height = image.getHeight();
        Image.Plane[] planes = image.getPlanes();

        // 計算 YUV 數據總大小
        int ySize = planes[0].getBuffer().remaining();
        int uSize = planes[1].getBuffer().remaining();
        int vSize = planes[2].getBuffer().remaining();
        int totalSize = ySize + uSize + vSize;

        // 如果傳入的 buffer 為 null 或大小不對，則重新建立
        if (outputBuffer == null || outputBuffer.length != totalSize) {
            outputBuffer = new byte[totalSize];
        }

        int offset = 0;
        // 處理 Y 平面 (亮度)
        planes[0].getBuffer().get(outputBuffer, offset, ySize);
        offset += ySize;

        // 處理 U/V 平面 (色度)
        // YUV_420_888 格式保證 U 和 V 平面的 pixelStride 是 2，所以我們可以這樣處理
        // 但 V 平面可能在 U 平面之前，所以需要檢查
        Image.Plane uPlane, vPlane;
        if (planes[1].getPixelStride() == 2) { // semi-planar (NV21/NV12)
            uPlane = planes[1];
            vPlane = planes[2];
        } else {
            uPlane = planes[2];
            vPlane = planes[1];
        }

        // 獲取 U 和 V 的 rowStride
        int uRowStride = uPlane.getRowStride();
        int vRowStride = vPlane.getRowStride();
        ByteBuffer uBuffer = uPlane.getBuffer();
        ByteBuffer vBuffer = vPlane.getBuffer();

        // 遍歷 U/V 平面的每一行
        for (int row = 0; row < height / 2; row++) {
            for (int col = 0; col < width / 2; col++) {
                int uIndex = row * uRowStride + col * uPlane.getPixelStride();
                int vIndex = row * vRowStride + col * vPlane.getPixelStride();
                // 根據 YUV420 semi-planar 格式，將 U 和 V 交錯放入
                outputBuffer[offset++] = vBuffer.get(vIndex);
                outputBuffer[offset++] = uBuffer.get(uIndex);
            }
        }
        return outputBuffer;
    }
}
