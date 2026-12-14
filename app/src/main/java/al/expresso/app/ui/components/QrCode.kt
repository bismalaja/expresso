package al.expresso.app.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import al.expresso.app.R
import al.expresso.app.ui.theme.ExpressoTheme
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

@Composable
fun QrCode(content: String, modifier: Modifier = Modifier) {
    val dark = ExpressoTheme.colors.qrDark.toArgb()
    val light = ExpressoTheme.colors.qrLight.toArgb()
    val bitmap = remember(content, dark, light) { createQrBitmap(content, dark, light) }
    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = stringResource(R.string.qr_description, content),
        filterQuality = FilterQuality.None,
        modifier = modifier,
    )
}

private fun createQrBitmap(content: String, dark: Int, light: Int, size: Int = 512): Bitmap {
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size)
    val pixels = IntArray(size * size) { i -> if (matrix.get(i % size, i / size)) dark else light }
    return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
}
