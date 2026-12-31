package app.jadepass.data

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Exports a captured Compose GraphicsLayer bitmap to cacheDir/share/ and opens
 * the native Android Share Sheet via FileProvider (zero storage permissions needed!).
 */
object ShareCardExporter {
    internal fun resolveChooserFlags(isActivityContext: Boolean): Int =
        if (isActivityContext) 0 else Intent.FLAG_ACTIVITY_NEW_TASK

    internal fun buildShareChooserIntent(
        context: Context,
        uri: Uri,
        title: String = "Share JadePass Card"
    ): Intent {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri("JadePass Bridge Card", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, title).apply {
            val extraFlags = resolveChooserFlags(context is Activity)
            if (extraFlags != 0) addFlags(extraFlags)
        }
    }

    suspend fun exportAndShare(
        context: Context,
        bitmap: Bitmap,
        fileNamePrefix: String = "jadepass_bridge"
    ) {
        val pngFile = withContext(Dispatchers.IO) {
            val dir = File(context.cacheDir, "share").apply { mkdirs() }
            // Keep cache lean by pruning stale PNGs
            dir.listFiles()?.filter { System.currentTimeMillis() - it.lastModified() > 86_400_000L }?.forEach { it.delete() }

            // Guard against HARDWARE bitmaps on API 26–28 before PNG compression
            val exportBitmap = if (bitmap.config == Bitmap.Config.HARDWARE) {
                bitmap.copy(Bitmap.Config.ARGB_8888, false)
            } else {
                bitmap
            }
            val file = File(dir, "${fileNamePrefix}_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                exportBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            if (exportBitmap !== bitmap) exportBitmap.recycle()
            file
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pngFile
        )
        val chooser = buildShareChooserIntent(context, uri)
        context.startActivity(chooser)
    }
}
