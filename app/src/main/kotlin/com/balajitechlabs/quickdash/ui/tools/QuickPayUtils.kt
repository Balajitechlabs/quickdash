package com.balajitechlabs.quickdash.ui.tools

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.balajitechlabs.quickdash.R
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.io.File
import java.io.FileOutputStream

fun buildUpiUri(
    upiId: String,
    name: String,
    note: String,
    amount: String,
): String {
    val builder = Uri.Builder()
        .scheme("upi")
        .authority("pay")
        .appendQueryParameter("pa", upiId.trim())
        .appendQueryParameter("cu", "INR")
    if (name.isNotBlank()) {
        builder.appendQueryParameter("pn", name.trim())
    }
    val cleanAmount = amount.trim().toDoubleOrNull()
    if (cleanAmount != null && cleanAmount > 0.0) {
        builder.appendQueryParameter("am", amount.trim())
    }
    if (note.isNotBlank()) {
        builder.appendQueryParameter("tn", note.trim())
    }
    return builder.build().toString()
}

fun generateQrBitmap(content: String, sizePx: Int): Bitmap? = runCatching {
    val hints = mapOf(EncodeHintType.MARGIN to 1)
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
    val pixels = IntArray(sizePx * sizePx)
    for (y in 0 until sizePx) {
        val offset = y * sizePx
        for (x in 0 until sizePx) {
            pixels[offset + x] = if (matrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE
        }
    }
    Bitmap.createBitmap(pixels, sizePx, sizePx, Bitmap.Config.ARGB_8888)
}.getOrNull()

fun generateQuickPayShareBitmap(
    context: Context,
    upiId: String,
    name: String,
    amount: String,
    upiUri: String,
): Bitmap? {
    val qr = generateQrBitmap(upiUri, 640) ?: return null
    val width = 900
    val height = 1140
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)

    // Clean light card background
    canvas.drawColor(AndroidColor.parseColor("#F5F6FA"))

    val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
    }
    canvas.drawRoundRect(RectF(48f, 48f, width - 48f, height - 48f), 56f, 56f, cardPaint)

    // App logo badge at top
    val logoDrawable = ContextCompat.getDrawable(context, R.mipmap.ic_launcher_round)
        ?: ContextCompat.getDrawable(context, R.mipmap.ic_launcher)
    val logoSize = 96
    val logoLeft = (width - logoSize) / 2
    val logoTop = 92
    logoDrawable?.let {
        it.setBounds(logoLeft, logoTop, logoLeft + logoSize, logoTop + logoSize)
        it.draw(canvas)
    }

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#111318")
        textSize = 44f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText(name.ifBlank { "QuickDash Quick Pay" }, width / 2f, 242f, titlePaint)

    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#5A6070")
        textSize = 30f
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText(upiId, width / 2f, 288f, subPaint)

    val cleanAmt = amount.trim().toDoubleOrNull()
    if (cleanAmt != null && cleanAmt > 0.0) {
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#E6F4EA")
        }
        val pillText = "₹${amount.trim()}"
        val pillPaintText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#137333")
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val pillWidth = pillPaintText.measureText(pillText) + 72f
        val left = (width - pillWidth) / 2f
        canvas.drawRoundRect(RectF(left, 316f, left + pillWidth, 384f), 34f, 34f, pillPaint)
        canvas.drawText(pillText, width / 2f, 363f, pillPaintText)
    }

    val qrLeft = (width - qr.width) / 2f
    val qrTop = 412f
    canvas.drawBitmap(qr, qrLeft, qrTop, null)

    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#737A8A")
        textSize = 26f
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("Scan with any UPI app · Powered by QuickDash", width / 2f, height - 86f, footerPaint)

    return bmp
}

fun shareQuickPayQr(
    context: Context,
    upiId: String,
    name: String,
    amount: String,
    note: String,
) {
    val upiUri = buildUpiUri(upiId, name, note, amount)
    val shareBmp = generateQuickPayShareBitmap(context, upiId, name, amount, upiUri)
    val shareDir = File(context.cacheDir, "shared").apply { mkdirs() }
    val outFile = File(shareDir, "quickpay_qr.png")
    if (shareBmp != null) {
        FileOutputStream(outFile).use { fos ->
            shareBmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
        }
    }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    val amtText = amount.trim().toDoubleOrNull()?.takeIf { it > 0.0 }?.let { " ₹${amount.trim()}" } ?: ""
    val label = name.ifBlank { upiId }
    val shareText = "Pay$amtText to $label ($upiId)\nTap to pay with UPI apps:\n$upiUri"

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, shareText)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(intent, "Share Quick Pay QR").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
}

fun openWithUpiApp(
    context: Context,
    upiUri: String,
) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(upiUri)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val chooser = Intent.createChooser(intent, "Pay with").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(chooser)
    }.onFailure {
        Toast.makeText(context, "No UPI app found on this device", Toast.LENGTH_SHORT).show()
    }
}
