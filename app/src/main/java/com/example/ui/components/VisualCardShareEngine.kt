package com.example.ui.components

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.AppLanguage
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.Executors
import kotlin.math.max
import kotlin.math.min

/**
 * Structured text section rendered cleanly inside a shared visual card image.
 */
data class ShareCardSection(
    val label: String? = null,
    val body: String,
    val isRtl: Boolean = false,
    val isHighlighted: Boolean = false
)

/**
 * Full specification of an in-app card to be rendered and shared as a high-resolution PNG image
 * (with its 3D artwork, Rasm-e-Uthmani Arabic calligraphy, translation/content, and branding)
 * instead of plain text.
 */
data class ShareCardSpec(
    @DrawableRes val artworkRes: Int,
    val badgeText: String? = null,
    val title: String? = null,
    val subtitle: String? = null,
    val arabicText: String? = null,
    val sections: List<ShareCardSection> = emptyList(),
    val tableHeaders: List<String> = emptyList(),
    val tableRows: List<List<String>> = emptyList(),
    val referenceText: String? = null,
    val footerAppName: String = "Noor-e-Hidayat",
    val language: AppLanguage = AppLanguage.ENGLISH
)

/**
 * Renders any app card (Ayah, Dua, Hadith, 99 Names, Shifa, Hajj Dua, Prayer/Ramadan Timetable,
 * Seerah, Prophet Story, App Info) as a high-resolution dark-emerald & gold 3D visual card PNG
 * and shares it directly via Android FileProvider (`image/png`, zero storage permissions, no plain text).
 */
object VisualCardShareEngine {

    private const val TAG = "VisualCardShareEngine"
    private const val CARD_WIDTH_PX = 1080
    private const val OUTER_MARGIN = 36f
    private const val INNER_PAD = 44f
    private const val HERO_HEIGHT = 390f
    private const val CORNER_RADIUS = 38f
    private const val MAX_CARD_HEIGHT_PX = 4600
    private const val SHARED_CACHE_DIR = "shared_cards"
    private const val MAX_CACHED_FILES = 6

    private val bgExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun isRtlLanguage(language: AppLanguage): Boolean {
        return language == AppLanguage.URDU || language == AppLanguage.ARABIC
    }

    /**
     * Renders the visual card off the main thread and launches the Android Share Sheet
     * with the full PNG image (including Android 10+ Sharesheet rich thumbnail preview).
     */
    fun shareVisualCard(
        context: Context,
        spec: ShareCardSpec,
        chooserTitle: String
    ) {
        val appContext = context.applicationContext
        bgExecutor.execute {
            val intent = runCatching {
                createShareImageIntent(appContext, spec, chooserTitle)
            }.onFailure { err ->
                Log.w(TAG, "Failed to render visual share card", err)
            }.getOrNull() ?: return@execute

            mainHandler.post {
                val chooser = Intent.createChooser(intent, chooserTitle).apply {
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val launched = runCatching {
                    context.startActivity(chooser)
                    true
                }.getOrDefault(false)
                if (!launched) {
                    runCatching {
                        appContext.startActivity(chooser)
                    }.onFailure { err ->
                        Log.w(TAG, "Failed to start share chooser", err)
                    }
                }
            }
        }
    }

    /**
     * Renders the card PNG to app cache and constructs a pure `image/png` ACTION_SEND Intent
     * backed by FileProvider (no EXTRA_TEXT so recipient apps share the full visual card).
     */
    fun createShareImageIntent(
        context: Context,
        spec: ShareCardSpec,
        chooserTitle: String
    ): Intent {
        val pngFile = renderCardToPngFile(context, spec)
        val authority = "${context.packageName}.fileprovider"
        val contentUri = FileProvider.getUriForFile(context, authority, pngFile)
        return Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            clipData = ClipData.newRawUri(chooserTitle, contentUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    /**
     * Renders the visual card to a cached PNG file and cleans up older cached shares.
     */
    fun renderCardToPngFile(context: Context, spec: ShareCardSpec): File {
        val cacheDir = File(context.cacheDir, SHARED_CACHE_DIR).apply {
            if (!exists()) mkdirs()
        }
        pruneOldCacheFiles(cacheDir)

        val outFile = File(cacheDir, "noor_card_${System.currentTimeMillis()}.png")
        val bitmap = renderCardBitmap(context, spec)
        try {
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
                fos.flush()
            }
        } finally {
            bitmap.recycle()
        }
        return outFile
    }

    /**
     * Dynamically measures all card sections (3D hero artwork, Rasm-e-Uthmani Arabic text,
     * translations, explanations, timetables, references, and footer) and renders a crisp
     * 1080px-wide dark-emerald & gold Islamic visual card Bitmap.
     */
    fun renderCardBitmap(context: Context, spec: ShareCardSpec): Bitmap {
        val uthmaniTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.uthmanic_hafs)
        }.getOrNull() ?: runCatching {
            ResourcesCompat.getFont(context, R.font.amiri_quran)
        }.getOrNull() ?: Typeface.SERIF

        val naskhTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.noto_naskh_arabic)
        }.getOrNull() ?: Typeface.DEFAULT

        val nastaliqRegularTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.noto_nastaliq_urdu_bold)
        }.getOrNull() ?: runCatching {
            ResourcesCompat.getFont(context, R.font.noto_nastaliq_urdu)
        }.getOrNull() ?: naskhTypeface

        val nastaliqBoldTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.noto_nastaliq_urdu_bold)
        }.getOrNull() ?: nastaliqRegularTypeface

        val boldSans = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        val normalSans = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)

        val contentLeft = OUTER_MARGIN + INNER_PAD
        val contentWidth = (CARD_WIDTH_PX - 2f * (OUTER_MARGIN + INNER_PAD)).toInt()
        val isRtl = isRtlLanguage(spec.language)
        val isArabicLang = spec.language == AppLanguage.ARABIC
        val isUrduLang = spec.language == AppLanguage.URDU
        val rtlUiTypeface = when {
            isArabicLang -> uthmaniTypeface
            isUrduLang -> nastaliqRegularTypeface
            else -> naskhTypeface
        }
        val rtlBoldTypeface = when {
            isArabicLang -> uthmaniTypeface
            isUrduLang -> nastaliqBoldTypeface
            else -> naskhTypeface
        }
        val rtlUiLineSpacing = if (isUrduLang) 1.65f else 1.35f

        // Paints
        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FDE68A")
            textSize = if (isUrduLang) 24f else 26f
            typeface = if (isRtl) rtlBoldTypeface else boldSans
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = if (isUrduLang) 38f else 42f
            typeface = if (isRtl) rtlBoldTypeface else boldSans
            setShadowLayer(8f, 0f, 3f, Color.argb(210, 0, 0, 0))
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FEF3C7")
            textSize = if (isUrduLang) 25f else 28f
            typeface = if (isRtl) rtlUiTypeface else normalSans
            setShadowLayer(6f, 0f, 2f, Color.argb(190, 0, 0, 0))
        }
        val arabicLength = spec.arabicText?.length ?: 0
        val arabicFontSize = when {
            arabicLength > 450 -> 40f
            arabicLength > 220 -> 46f
            arabicLength < 25 -> 72f
            else -> 54f
        }
        val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFFDF5")
            textSize = arabicFontSize
            typeface = uthmaniTypeface
        }
        val sectionLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FDE68A")
            textSize = if (isUrduLang) 24f else 26f
            typeface = if (isRtl) rtlBoldTypeface else boldSans
        }
        val bodyPaintLtr = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F0FDF4")
            textSize = 31f
            typeface = normalSans
        }
        val bodyPaintRtl = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F0FDF4")
            textSize = if (isUrduLang) 30f else 33f
            typeface = rtlUiTypeface
        }
        val bodyPaintUrdu = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F0FDF4")
            textSize = 30f
            typeface = nastaliqRegularTypeface
        }
        val highlightBodyPaintLtr = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FEF3C7")
            textSize = 29f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
        }
        val referencePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D4AF37")
            textSize = if (isUrduLang) 23f else 25f
            typeface = if (isRtl) rtlBoldTypeface else boldSans
        }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A7F3D0")
            textSize = if (isUrduLang) 24f else 26f
            typeface = if (isRtl) rtlBoldTypeface else boldSans
        }

        // Pre-measure layouts so card height fits every piece of content cleanly
        val heroTextWidth = contentWidth - 16
        val titleLayout = spec.title?.takeIf { it.isNotBlank() }?.let {
            buildLayout(it, titlePaint, heroTextWidth, Layout.Alignment.ALIGN_CENTER, isRtl, rtlUiLineSpacing)
        }
        val subtitleLayout = spec.subtitle?.takeIf { it.isNotBlank() }?.let {
            buildLayout(it, subtitlePaint, heroTextWidth, Layout.Alignment.ALIGN_CENTER, isRtl, rtlUiLineSpacing)
        }
        val arabicBoxPadH = 34f
        val arabicBoxPadV = 30f
        val arabicLayout = spec.arabicText?.takeIf { it.isNotBlank() }?.let {
            buildLayout(
                text = it,
                paint = arabicPaint,
                width = (contentWidth - arabicBoxPadH * 2).toInt(),
                alignment = Layout.Alignment.ALIGN_CENTER,
                forceRtl = true,
                lineSpacingMult = 1.48f
            )
        }

        data class MeasuredSection(
            val section: ShareCardSection,
            val labelLayout: StaticLayout?,
            val bodyLayout: StaticLayout
        )

        val measuredSections = spec.sections
            .filter { it.body.isNotBlank() }
            .map { sec ->
                val secHasUrdu = isUrduLang || com.example.ui.theme.containsUrduScript(sec.body)
                val secRtl = sec.isRtl || secHasUrdu || containsArabicOrUrdu(sec.body)
                val align = if (secRtl) Layout.Alignment.ALIGN_OPPOSITE else Layout.Alignment.ALIGN_NORMAL
                val labelLayout = sec.label?.takeIf { it.isNotBlank() }?.let {
                    buildLayout(it, sectionLabelPaint, contentWidth - 40, align, secRtl, if (secHasUrdu) 1.6f else 1.25f)
                }
                val paint = when {
                    secHasUrdu -> bodyPaintUrdu
                    secRtl -> bodyPaintRtl
                    sec.isHighlighted -> highlightBodyPaintLtr
                    else -> bodyPaintLtr
                }
                val bodyLayout = buildLayout(
                    text = sec.body.trim(),
                    paint = paint,
                    width = contentWidth - 40,
                    alignment = align,
                    forceRtl = secRtl,
                    lineSpacingMult = when {
                        secHasUrdu -> 1.68f
                        secRtl -> 1.42f
                        else -> 1.32f
                    }
                )
                MeasuredSection(sec, labelLayout, bodyLayout)
            }

        val referenceLayout = spec.referenceText?.takeIf { it.isNotBlank() }?.let {
            buildLayout(it, referencePaint, contentWidth - 40, Layout.Alignment.ALIGN_CENTER, isRtl, 1.25f)
        }

        val tableRowHeight = 46f
        val tableHeaderHeight = 52f
        val hasTable = spec.tableHeaders.isNotEmpty() && spec.tableRows.isNotEmpty()
        val maxTableRows = if (hasTable) min(spec.tableRows.size, 31) else 0
        val tableTotalHeight = if (hasTable) {
            tableHeaderHeight + maxTableRows * tableRowHeight + 24f
        } else 0f

        // Compute total vertical height dynamically
        var yCursor = OUTER_MARGIN + HERO_HEIGHT + 34f
        if (arabicLayout != null) {
            yCursor += arabicLayout.height + arabicBoxPadV * 2f + 28f
        }
        measuredSections.forEach { ms ->
            val cardPadV = 24f
            val labelH = ms.labelLayout?.height?.plus(10f) ?: 0f
            yCursor += cardPadV * 2f + labelH + ms.bodyLayout.height + 20f
        }
        if (hasTable) {
            yCursor += tableTotalHeight + 24f
        }
        if (referenceLayout != null) {
            yCursor += referenceLayout.height + 34f
        }
        // Branded footer bar + outer bottom margin
        val footerHeight = 76f
        yCursor += footerHeight + OUTER_MARGIN + 16f

        val finalHeight = yCursor.toInt().coerceIn(720, MAX_CARD_HEIGHT_PX)
        val bitmap = Bitmap.createBitmap(CARD_WIDTH_PX, finalHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Deep Obsidian-Emerald Outer Canvas Backdrop
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, finalHeight.toFloat(),
                intArrayOf(
                    Color.parseColor("#02110C"),
                    Color.parseColor("#06231A"),
                    Color.parseColor("#031710")
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, CARD_WIDTH_PX.toFloat(), finalHeight.toFloat(), bgPaint)

        // 2. Main Elevated Card Container with Clipped Rounded Path
        val cardRect = RectF(
            OUTER_MARGIN,
            OUTER_MARGIN,
            CARD_WIDTH_PX - OUTER_MARGIN,
            finalHeight - OUTER_MARGIN
        )
        val cardClipPath = Path().apply {
            addRoundRect(cardRect, CORNER_RADIUS, CORNER_RADIUS, Path.Direction.CW)
        }

        canvas.save()
        canvas.clipPath(cardClipPath)

        // Card interior gradient
        val cardFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cardRect.left, cardRect.top, cardRect.left, cardRect.bottom,
                Color.parseColor("#07271D"),
                Color.parseColor("#041912"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(cardRect, cardFillPaint)

        // 3. Top 3D Contextual Artwork Hero Banner
        val heroRect = RectF(
            cardRect.left,
            cardRect.top,
            cardRect.right,
            cardRect.top + HERO_HEIGHT
        )
        drawCenterCroppedDrawable(context, canvas, spec.artworkRes, heroRect)

        // Hero emerald-obsidian vignette for crisp badge/title legibility
        val heroScrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                heroRect.left, heroRect.top, heroRect.left, heroRect.bottom,
                intArrayOf(
                    Color.argb(150, 3, 23, 16),
                    Color.argb(45, 3, 23, 16),
                    Color.argb(185, 4, 25, 18),
                    Color.argb(255, 7, 39, 29)
                ),
                floatArrayOf(0f, 0.35f, 0.78f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(heroRect, heroScrimPaint)

        // Top Gold Badge Pill inside Hero Banner
        spec.badgeText?.takeIf { it.isNotBlank() }?.let { badge ->
            val badgeTextW = badgePaint.measureText(badge).coerceAtMost(contentWidth - 80f)
            val pillW = badgeTextW + 52f
            val pillH = 52f
            val pillLeft = (CARD_WIDTH_PX - pillW) / 2f
            val pillTop = heroRect.top + 30f
            val pillRect = RectF(pillLeft, pillTop, pillLeft + pillW, pillTop + pillH)

            val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(215, 5, 34, 24)
            }
            val pillBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.2f
                color = Color.argb(190, 212, 175, 55)
            }
            canvas.drawRoundRect(pillRect, 26f, 26f, pillBg)
            canvas.drawRoundRect(pillRect, 26f, 26f, pillBorder)

            val fm = badgePaint.fontMetrics
            val textY = pillRect.centerY() - (fm.ascent + fm.descent) / 2f
            badgePaint.textAlign = Paint.Align.CENTER
            canvas.drawText(badge, pillRect.centerX(), textY, badgePaint)
        }

        // Title & Subtitle anchored at bottom of Hero 3D Artwork
        var heroBottomY = heroRect.bottom - 24f
        if (subtitleLayout != null) {
            heroBottomY -= subtitleLayout.height
            canvas.save()
            canvas.translate(contentLeft + 8f, heroBottomY)
            subtitleLayout.draw(canvas)
            canvas.restore()
            heroBottomY -= 8f
        }
        if (titleLayout != null) {
            heroBottomY -= titleLayout.height
            canvas.save()
            canvas.translate(contentLeft + 8f, heroBottomY)
            titleLayout.draw(canvas)
            canvas.restore()
        }

        // Subtle gold ornamental separator below Hero
        var drawY = heroRect.bottom + 24f
        drawGoldOrnamentalDivider(canvas, contentLeft, CARD_WIDTH_PX - contentLeft, drawY - 12f)

        // 4. Rasm-e-Uthmani Arabic Calligraphy Panel
        if (arabicLayout != null) {
            val boxHeight = arabicLayout.height + arabicBoxPadV * 2f
            val arabicBox = RectF(
                contentLeft,
                drawY,
                CARD_WIDTH_PX - contentLeft,
                drawY + boxHeight
            )
            val boxFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(185, 10, 52, 39)
            }
            val boxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.2f
                color = Color.argb(145, 212, 175, 55)
            }
            canvas.drawRoundRect(arabicBox, 26f, 26f, boxFill)
            canvas.drawRoundRect(arabicBox, 26f, 26f, boxStroke)

            canvas.save()
            canvas.translate(arabicBox.left + arabicBoxPadH, arabicBox.top + arabicBoxPadV)
            arabicLayout.draw(canvas)
            canvas.restore()

            drawY = arabicBox.bottom + 26f
        }

        // 5. Content Sections (Translation, Transliteration, Tafseer/Context, Lessons, etc.)
        val sectionFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(145, 8, 43, 32)
        }
        val sectionHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(165, 16, 60, 44)
        }
        val sectionBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
            color = Color.argb(95, 212, 175, 55)
        }

        for (ms in measuredSections) {
            val padV = 24f
            val labelH = ms.labelLayout?.height?.plus(10f) ?: 0f
            val blockH = padV * 2f + labelH + ms.bodyLayout.height
            if (drawY + blockH > cardRect.bottom - footerHeight - 60f) break

            val secRect = RectF(contentLeft, drawY, CARD_WIDTH_PX - contentLeft, drawY + blockH)
            canvas.drawRoundRect(
                secRect,
                22f,
                22f,
                if (ms.section.isHighlighted) sectionHighlightPaint else sectionFillPaint
            )
            canvas.drawRoundRect(secRect, 22f, 22f, sectionBorderPaint)

            var innerY = secRect.top + padV
            ms.labelLayout?.let { lbl ->
                canvas.save()
                canvas.translate(secRect.left + 20f, innerY)
                lbl.draw(canvas)
                canvas.restore()
                innerY += lbl.height + 10f
            }
            canvas.save()
            canvas.translate(secRect.left + 20f, innerY)
            ms.bodyLayout.draw(canvas)
            canvas.restore()

            drawY = secRect.bottom + 20f
        }

        // 6. Structured Visual Timetable (for Monthly Prayer & Ramadan Timetables)
        if (hasTable && drawY + tableHeaderHeight + tableRowHeight < cardRect.bottom - footerHeight - 20f) {
            val cols = spec.tableHeaders.size
            val colW = contentWidth.toFloat() / cols.toFloat()
            val tableRect = RectF(
                contentLeft,
                drawY,
                CARD_WIDTH_PX - contentLeft,
                min(drawY + tableTotalHeight, cardRect.bottom - footerHeight - 24f)
            )
            val tableBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(170, 6, 36, 27) }
            val tableHeaderBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(225, 16, 74, 54) }
            val tableAltRowBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(85, 212, 175, 55) }
            val tableHeaderTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FDE68A")
                textSize = 23f
                typeface = boldSans
                textAlign = Paint.Align.CENTER
            }
            val tableCellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 22f
                typeface = normalSans
                textAlign = Paint.Align.CENTER
            }

            canvas.drawRoundRect(tableRect, 20f, 20f, tableBg)
            canvas.drawRoundRect(
                RectF(tableRect.left, tableRect.top, tableRect.right, tableRect.top + tableHeaderHeight),
                20f, 20f, tableHeaderBg
            )
            val headerFm = tableHeaderTextPaint.fontMetrics
            val headerBaseline = tableRect.top + tableHeaderHeight / 2f - (headerFm.ascent + headerFm.descent) / 2f
            spec.tableHeaders.forEachIndexed { cIdx, h ->
                val cx = tableRect.left + cIdx * colW + colW / 2f
                canvas.drawText(h, cx, headerBaseline, tableHeaderTextPaint)
            }

            var rowY = tableRect.top + tableHeaderHeight
            val cellFm = tableCellPaint.fontMetrics
            for (rIdx in 0 until maxTableRows) {
                if (rowY + tableRowHeight > tableRect.bottom - 8f) break
                if (rIdx % 2 == 1) {
                    canvas.drawRect(tableRect.left + 4f, rowY, tableRect.right - 4f, rowY + tableRowHeight, tableAltRowBg)
                }
                val rowValues = spec.tableRows[rIdx]
                val baseline = rowY + tableRowHeight / 2f - (cellFm.ascent + cellFm.descent) / 2f
                for (cIdx in 0 until min(cols, rowValues.size)) {
                    val cx = tableRect.left + cIdx * colW + colW / 2f
                    tableCellPaint.color = if (cIdx == 0) Color.parseColor("#FDE68A") else Color.WHITE
                    canvas.drawText(rowValues[cIdx], cx, baseline, tableCellPaint)
                }
                rowY += tableRowHeight
            }
            canvas.drawRoundRect(tableRect, 20f, 20f, sectionBorderPaint)
            drawY = tableRect.bottom + 22f
        }

        // 7. Reference Citation Line
        if (referenceLayout != null && drawY + referenceLayout.height < cardRect.bottom - footerHeight) {
            canvas.save()
            canvas.translate(contentLeft + 20f, drawY + 6f)
            referenceLayout.draw(canvas)
            canvas.restore()
        }

        // 8. Branded Emerald-Gold Footer Strip
        val footerTop = cardRect.bottom - footerHeight
        val footerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(235, 3, 21, 15)
        }
        canvas.drawRect(cardRect.left, footerTop, cardRect.right, cardRect.bottom, footerBg)
        drawGoldOrnamentalDivider(canvas, cardRect.left + 40f, cardRect.right - 40f, footerTop)

        val footerText = "✦  ${spec.footerAppName}  ✦"
        val footerFm = footerPaint.fontMetrics
        val footerBaseline = footerTop + footerHeight / 2f - (footerFm.ascent + footerFm.descent) / 2f
        footerPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(footerText, cardRect.centerX(), footerBaseline, footerPaint)

        canvas.restore()

        // 9. Outer Double Gold Luxury Card Frame Border
        val outerGoldBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
            color = Color.argb(215, 212, 175, 55)
        }
        canvas.drawRoundRect(cardRect, CORNER_RADIUS, CORNER_RADIUS, outerGoldBorder)

        val innerGoldBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
            color = Color.argb(95, 253, 230, 138)
        }
        val innerRect = RectF(
            cardRect.left + 9f,
            cardRect.top + 9f,
            cardRect.right - 9f,
            cardRect.bottom - 9f
        )
        canvas.drawRoundRect(innerRect, CORNER_RADIUS - 7f, CORNER_RADIUS - 7f, innerGoldBorder)

        return bitmap
    }

    private fun drawCenterCroppedDrawable(
        context: Context,
        canvas: Canvas,
        @DrawableRes drawableRes: Int,
        dest: RectF
    ) {
        val opts = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bmp = runCatching {
            BitmapFactory.decodeResource(context.resources, drawableRes, opts)
        }.getOrNull()

        if (bmp == null || bmp.width <= 0 || bmp.height <= 0) {
            val fallback = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0B3B2B")
            }
            canvas.drawRect(dest, fallback)
            return
        }

        try {
            val destRatio = dest.width() / dest.height()
            val bmpRatio = bmp.width.toFloat() / bmp.height.toFloat()
            val srcRect = if (bmpRatio > destRatio) {
                val targetW = (bmp.height * destRatio).toInt().coerceIn(1, bmp.width)
                val left = (bmp.width - targetW) / 2
                Rect(left, 0, left + targetW, bmp.height)
            } else {
                val targetH = (bmp.width / destRatio).toInt().coerceIn(1, bmp.height)
                val top = (bmp.height - targetH) / 2
                Rect(0, top, bmp.width, top + targetH)
            }
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(bmp, srcRect, dest, paint)
        } finally {
            bmp.recycle()
        }
    }

    private fun drawGoldOrnamentalDivider(canvas: Canvas, startX: Float, endX: Float, y: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = 2f
            shader = LinearGradient(
                startX, y, endX, y,
                intArrayOf(
                    Color.TRANSPARENT,
                    Color.argb(180, 212, 175, 55),
                    Color.argb(230, 253, 230, 138),
                    Color.argb(180, 212, 175, 55),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.25f, 0.5f, 0.75f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawLine(startX, y, endX, y, paint)
    }

    private fun buildLayout(
        text: String,
        paint: TextPaint,
        width: Int,
        alignment: Layout.Alignment,
        forceRtl: Boolean,
        lineSpacingMult: Float = 1.25f
    ): StaticLayout {
        val safeWidth = max(120, width)
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, safeWidth)
            .setAlignment(alignment)
            .setLineSpacing(0f, lineSpacingMult)
            .setIncludePad(true)
            .setTextDirection(
                if (forceRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.FIRSTSTRONG_LTR
            )
            .build()
    }

    private fun containsArabicOrUrdu(text: String): Boolean {
        for (ch in text) {
            if (ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' || ch in '\uFB50'..'\uFDFF' || ch in '\uFE70'..'\uFEFF') {
                return true
            }
        }
        return false
    }

    private fun pruneOldCacheFiles(dir: File) {
        val files = dir.listFiles()?.sortedByDescending { it.lastModified() } ?: return
        if (files.size >= MAX_CACHED_FILES) {
            files.drop(MAX_CACHED_FILES - 1).forEach { runCatching { it.delete() } }
        }
    }
}
