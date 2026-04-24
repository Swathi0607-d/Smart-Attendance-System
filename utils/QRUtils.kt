package com.attendance.tracker.utils

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.util.UUID

object QRUtils {
    fun generateToken(code: String): String =
        "SAT_${code}_${UUID.randomUUID().toString().replace("-","").take(10).uppercase()}"

    fun generateQrBitmap(content: String, size: Int = 512): Bitmap {
        val writer = QRCodeWriter()
        val matrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size,
            mapOf(EncodeHintType.MARGIN to 1))
        return Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565).also { bmp ->
            for (x in 0 until size)
                for (y in 0 until size)
                    bmp.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
        }
    }

    fun remainingSeconds(expiryMs: Long) = ((expiryMs - System.currentTimeMillis()) / 1000).coerceAtLeast(0)
    fun formatTimer(s: Long) = "%02d:%02d".format(s / 60, s % 60)
    fun isExpired(expiryMs: Long) = System.currentTimeMillis() > expiryMs
}
