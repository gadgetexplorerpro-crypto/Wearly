package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.local.ClothingItem
import com.example.data.local.OutfitDetailed
import com.example.data.local.WearHistory
import com.example.data.model.WardrobeCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class StoredPhotoResult(
    val originalPath: String,
    val thumbnailPath: String
)

object ImageStorageManager {

    private fun getPhotosDir(context: Context): File {
        val dir = File(context.filesDir, "wardrobe_photos")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun getThumbsDir(context: Context): File {
        val dir = File(getPhotosDir(context), "thumbs")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun getExportsDir(context: Context): File {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun createTempCameraCaptureUri(context: Context): Pair<File, Uri> {
        val cameraDir = File(context.cacheDir, "camera")
        if (!cameraDir.exists()) cameraDir.mkdirs()
        val tempFile = File(cameraDir, "capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        return tempFile to uri
    }

    /**
     * Copies an image from a Photo Picker Uri or Camera file into private offline app storage
     * and generates a compact 360px thumbnail for fast grid scrolling.
     */
    suspend fun importAndCreateThumbnail(context: Context, sourceUri: Uri): StoredPhotoResult? =
        withContext(Dispatchers.IO) {
            runCatching {
                val id = UUID.randomUUID().toString()
                val originalFile = File(getPhotosDir(context), "item_$id.jpg")
                val thumbFile = File(getThumbsDir(context), "thumb_$id.jpg")

                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(originalFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@runCatching null

                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(originalFile.absolutePath, options)

                val sampleSize = calculateInSampleSize(options, 360, 360)
                val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = BitmapFactory.decodeFile(originalFile.absolutePath, decodeOptions)

                if (decoded != null) {
                    FileOutputStream(thumbFile).use { out ->
                        decoded.compress(Bitmap.CompressFormat.JPEG, 82, out)
                    }
                    decoded.recycle()
                } else {
                    originalFile.copyTo(thumbFile, overwrite = true)
                }

                StoredPhotoResult(
                    originalPath = originalFile.absolutePath,
                    thumbnailPath = thumbFile.absolutePath
                )
            }.getOrNull()
        }

    suspend fun importFromCapturedFile(context: Context, capturedFile: File): StoredPhotoResult? =
        withContext(Dispatchers.IO) {
            if (!capturedFile.exists() || capturedFile.length() == 0L) return@withContext null
            val uri = Uri.fromFile(capturedFile)
            importAndCreateThumbnail(context, uri)
        }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height: Int, width: Int) = options.outHeight to options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight: Int = height / 2
            val halfWidth: Int = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    /**
     * Generates an editorial outfit lookbook collage PNG locally (without any AI or external API)
     * so users can save or share their outfit as an image.
     */
    suspend fun renderOutfitLookbookImage(
        context: Context,
        outfitDetailed: OutfitDetailed
    ): File = withContext(Dispatchers.IO) {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Editorial warm ivory background
        canvas.drawColor(Color.parseColor("#FAF8F5"))

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#E3DDD3")
            strokeWidth = 3f
        }
        canvas.drawRect(36f, 36f, width - 36f, height - 36f, borderPaint)

        // Header branding
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#7D728D")
            textSize = 28f
            letterSpacing = 0.25f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("WEARLY • DIGITAL LOOKBOOK", 80f, 110f, brandPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1C1917")
            textSize = 54f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText(outfitDetailed.outfit.title.take(28), 80f, 180f, titlePaint)

        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6B6661")
            textSize = 28f
        }
        canvas.drawText(
            "${outfitDetailed.outfit.occasion.uppercase()}  •  ${outfitDetailed.outfit.season.uppercase()}",
            80f,
            230f,
            metaPaint
        )

        // Grid of items (up to 6 pieces)
        val items = outfitDetailed.items.take(6)
        val cols = 2
        val cardWidth = 430f
        val cardHeight = 290f
        val startX = 80f
        val startY = 280f
        val gapX = 60f
        val gapY = 36f

        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val itemTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1C1917")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val itemRolePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#7D728D")
            textSize = 22f
        }

        items.forEachIndexed { index, (link, clothing) ->
            val col = index % cols
            val row = index / cols
            val left = startX + col * (cardWidth + gapX)
            val top = startY + row * (cardHeight + gapY)
            val rect = RectF(left, top, left + cardWidth, top + cardHeight)

            canvas.drawRoundRect(rect, 24f, 24f, cardBgPaint)
            canvas.drawRoundRect(rect, 24f, 24f, borderPaint)

            val photoFile = File(clothing.thumbnailPath.ifEmpty { clothing.mainPhotoPath })
            if (photoFile.exists()) {
                val itemBmp = BitmapFactory.decodeFile(photoFile.absolutePath)
                if (itemBmp != null) {
                    val dstRect = RectF(left + 20f, top + 20f, left + 190f, top + cardHeight - 20f)
                    canvas.drawBitmap(itemBmp, null, dstRect, null)
                    itemBmp.recycle()
                }
            } else {
                // Draw swatch circle
                val colorHex = WardrobeCatalog.colorOptionForName(clothing.color).hex
                val swatchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor(colorHex)
                    style = Paint.Style.FILL
                }
                canvas.drawCircle(left + 105f, top + cardHeight / 2f, 65f, swatchPaint)
                canvas.drawCircle(left + 105f, top + cardHeight / 2f, 65f, borderPaint)
            }

            canvas.drawText(link.slotRole.uppercase(), left + 210f, top + 85f, itemRolePaint)
            canvas.drawText(clothing.name.take(14), left + 210f, top + 130f, itemTitlePaint)
            canvas.drawText("${clothing.color} • ${clothing.subcategory}".take(18), left + 210f, top + 170f, metaPaint)
            if (clothing.brand.isNotEmpty()) {
                canvas.drawText(clothing.brand.take(16), left + 210f, top + 210f, metaPaint)
            }
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8C857B")
            textSize = 24f
        }
        canvas.drawText("Your Wardrobe. Your Style. Your Everyday. — Wearly", 80f, height - 70f, footerPaint)

        val outFile = File(getExportsDir(context), "wearly_outfit_${outfitDetailed.outfit.id}_${System.currentTimeMillis()}.png")
        FileOutputStream(outFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bitmap.recycle()
        outFile
    }

    /**
     * Generates a multi-section PDF Wardrobe & Outfit Report locally using Android's PdfDocument API.
     */
    suspend fun generateWardrobePdfReport(
        context: Context,
        clothingItems: List<ClothingItem>,
        outfits: List<OutfitDetailed>,
        history: List<WearHistory>,
        currencySymbol: String
    ): File = withContext(Dispatchers.IO) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1C1917")
            textSize = 22f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6E5F82")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2E2A27")
            textSize = 10.5f
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DDD6CC")
            strokeWidth = 1f
        }

        var y = 52f
        canvas.drawText("WEARLY — DIGITAL WARDROBE REPORT", 44f, y, titlePaint)
        y += 20f
        canvas.drawText("Your Wardrobe. Your Style. Your Everyday.", 44f, y, bodyPaint)
        y += 16f
        canvas.drawLine(44f, y, 551f, y, linePaint)
        y += 26f

        val totalValue = clothingItems.sumOf { it.purchasePrice }
        val wornItems = clothingItems.count { it.wearCount > 0 }
        val usagePct = if (clothingItems.isNotEmpty()) (wornItems * 100) / clothingItems.size else 0

        canvas.drawText("PORTFOLIO SUMMARY", 44f, y, sectionPaint)
        y += 18f
        canvas.drawText("Total Clothing Pieces: ${clothingItems.size}   |   Saved Outfits: ${outfits.size}   |   Wear Logs: ${history.size}", 44f, y, bodyPaint)
        y += 16f
        canvas.drawText(
            "Total Wardrobe Purchase Value: $currencySymbol${String.format("%.2f", totalValue)}   |   Active Usage Rate: $usagePct%",
            44f,
            y,
            bodyPaint
        )
        y += 24f
        canvas.drawLine(44f, y, 551f, y, linePaint)
        y += 24f

        canvas.drawText("WARDROBE INVENTORY (TOP PIECES & COST-PER-WEAR)", 44f, y, sectionPaint)
        y += 18f

        clothingItems.take(22).forEach { item ->
            val cpw = String.format("%.2f", item.costPerWear)
            val line = "• ${item.name} (${item.category} / ${item.subcategory}) — ${item.color} | Worn: ${item.wearCount}x | CPW: $currencySymbol$cpw"
            canvas.drawText(line.take(92), 48f, y, bodyPaint)
            y += 15f
        }

        y += 12f
        canvas.drawLine(44f, y, 551f, y, linePaint)
        y += 22f
        canvas.drawText("SAVED OUTFITS", 44f, y, sectionPaint)
        y += 18f

        outfits.take(10).forEach { detailed ->
            if (y < 790f) {
                val pieces = detailed.items.joinToString(", ") { it.second.name }
                canvas.drawText("• ${detailed.outfit.title} [${detailed.outfit.occasion} / ${detailed.outfit.season}]: $pieces".take(92), 48f, y, bodyPaint)
                y += 15f
            }
        }

        document.finishPage(page)

        val outFile = File(getExportsDir(context), "wearly_wardrobe_report_${System.currentTimeMillis()}.pdf")
        FileOutputStream(outFile).use { out ->
            document.writeTo(out)
        }
        document.close()
        outFile
    }

    fun shareFileViaIntent(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    suspend fun saveOutfitImageToGallery(
        context: Context,
        outfitDetailed: OutfitDetailed
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val renderedFile = renderOutfitLookbookImage(context, outfitDetailed)
            val fileName = "Wearly_${outfitDetailed.outfit.title.replace(Regex("[^A-Za-z0-9]"), "_").take(24)}_${System.currentTimeMillis()}.png"
            val values = android.content.ContentValues().apply {
                put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    put(
                        android.provider.MediaStore.Images.Media.RELATIVE_PATH,
                        android.os.Environment.DIRECTORY_PICTURES + "/Wearly"
                    )
                    put(android.provider.MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Unable to create MediaStore entry for image.")

            resolver.openOutputStream(uri)?.use { out ->
                renderedFile.inputStream().use { input ->
                    input.copyTo(out)
                }
            } ?: throw IllegalStateException("Unable to write image to MediaStore.")

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                values.clear()
                values.put(android.provider.MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            fileName
        }
    }

    suspend fun clearImageExportCache(context: Context): Long = withContext(Dispatchers.IO) {
        val dir = getExportsDir(context)
        var freedBytes = 0L
        dir.listFiles()?.forEach { file ->
            freedBytes += file.length()
            file.delete()
        }
        freedBytes
    }

    suspend fun clearAllStoredPhotos(context: Context) = withContext(Dispatchers.IO) {
        runCatching {
            getThumbsDir(context).deleteRecursively()
            getPhotosDir(context).deleteRecursively()
            getExportsDir(context).deleteRecursively()
        }
    }
}
