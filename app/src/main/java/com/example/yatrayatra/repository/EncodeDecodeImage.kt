package com.example.yatrayatra.repository

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import java.io.ByteArrayOutputStream
import java.util.Base64

class EncodeDecodeImage {
     fun encodeImage(image: Drawable): String {
        val bitmapDrawableImage = image as BitmapDrawable
        val imageBitmap = bitmapDrawableImage.bitmap

        val byteArrayOutputStream = ByteArrayOutputStream()
        imageBitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)

        val imageByteArray = byteArrayOutputStream.toByteArray()

        val encodedImage = Base64.getEncoder().encodeToString(imageByteArray)


        return encodedImage
    }

    fun decodeProfileImage(imageString: String): Bitmap {
        val imageByteArray = Base64.getDecoder().decode(imageString)

        val profilePictureBitmap =
            BitmapFactory.decodeByteArray(imageByteArray, 0, imageByteArray.size)

        return profilePictureBitmap
    }
}