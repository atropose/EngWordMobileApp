package com.example.engwordmobileapp.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File

object ImageUtils {
    fun loadBitmap(imageFile: File): Bitmap? = BitmapFactory.decodeFile(imageFile.absolutePath)

    fun cropTop75Percent(bitmap: Bitmap): Bitmap {
        val cropHeight = (bitmap.height * 0.75f).toInt().coerceAtLeast(1)
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, cropHeight)
    }
}
