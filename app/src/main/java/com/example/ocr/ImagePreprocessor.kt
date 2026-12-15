package com.example.ocr

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint

/**
 * Lightweight on-device preprocessing to improve ML Kit OCR legibility on uneven mobile photos
 * without modifying the original display Bitmap.
 */
object ImagePreprocessor {

    private const val MIN_WIDTH_PX = 160
    private const val MIN_HEIGHT_PX = 160
    private const val TARGET_MIN_OCR_WIDTH = 900

    fun isBitmapUsableForOcr(bitmap: Bitmap): Boolean {
        return bitmap.width >= MIN_WIDTH_PX && bitmap.height >= MIN_HEIGHT_PX
    }

    fun prepareForOcr(source: Bitmap): Bitmap {
        val scaled = if (source.width < TARGET_MIN_OCR_WIDTH) {
            val scale = TARGET_MIN_OCR_WIDTH.toFloat() / source.width.toFloat()
            Bitmap.createScaledBitmap(
                source,
                (source.width * scale).toInt(),
                (source.height * scale).toInt(),
                true
            )
        } else {
            source
        }

        val processed = Bitmap.createBitmap(scaled.width, scaled.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(processed)

        // Desaturate and apply moderate contrast stretch to separate printed ink from paper noise
        val grayscaleMatrix = ColorMatrix().apply { setSaturation(0f) }
        val contrast = 1.25f
        val translate = (-0.5f * contrast + 0.5f) * 255f
        val contrastMatrix = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, translate,
                0f, contrast, 0f, 0f, translate,
                0f, 0f, contrast, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
        grayscaleMatrix.postConcat(contrastMatrix)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(grayscaleMatrix)
        }
        canvas.drawBitmap(scaled, 0f, 0f, paint)
        if (scaled != source) {
            scaled.recycle()
        }
        return processed
    }
}
