package com.example.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.model.ColorCategory
import com.example.model.ColorHarmonySummary
import com.example.model.GarmentItem
import com.example.model.GarmentType
import com.example.model.NamedColor
import com.example.model.OutfitIdeaPreset
import com.example.model.StyleSeason
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object FashionColorCatalog {

    val curatedColors: List<NamedColor> = listOf(
        // Neutrals
        NamedColor("سفید شیری", "#FAF8F5", ColorCategory.NEUTRALS),
        NamedColor("کرم استخوانی", "#EFE6D5", ColorCategory.NEUTRALS),
        NamedColor("طوسی یخی", "#D6D8DC", ColorCategory.NEUTRALS),
        NamedColor("خاکستری متوسط", "#8E9299", ColorCategory.NEUTRALS),
        NamedColor("ذغالی", "#3B3F46", ColorCategory.NEUTRALS),
        NamedColor("مشکی", "#19191C", ColorCategory.NEUTRALS),

        // Earthy & Warm
        NamedColor("بژ شنی", "#D7C3A5", ColorCategory.EARTHY),
        NamedColor("شتری", "#C19A6B", ColorCategory.EARTHY),
        NamedColor("نسکافه‌ای", "#9E7B60", ColorCategory.EARTHY),
        NamedColor("کاراملی", "#B06C3B", ColorCategory.EARTHY),
        NamedColor("آجری", "#B85D3B", ColorCategory.EARTHY),
        NamedColor("قهوه‌ای اسپرسو", "#4A3228", ColorCategory.EARTHY),

        // Blues & Denim
        NamedColor("آبی آسمانی", "#9BC2E6", ColorCategory.BLUES),
        NamedColor("جین روشن", "#6B92B9", ColorCategory.BLUES),
        NamedColor("جین کلاسیک", "#3C5E87", ColorCategory.BLUES),
        NamedColor("آبی کاربنی", "#1C4496", ColorCategory.BLUES),
        NamedColor("سرمه‌ای", "#1D2B44", ColorCategory.BLUES),
        NamedColor("آبی نفتی", "#1B4D5C", ColorCategory.BLUES),

        // Greens & Olives
        NamedColor("سبز نعنایی", "#9FD0B9", ColorCategory.GREENS),
        NamedColor("مریم‌گلی", "#8DA897", ColorCategory.GREENS),
        NamedColor("سبز پسته ای", "#A5B57D", ColorCategory.GREENS),
        NamedColor("سبز زیتونی", "#6B7A4B", ColorCategory.GREENS),
        NamedColor("سبز ارتشی", "#4A5638", ColorCategory.GREENS),
        NamedColor("سبز یشمی", "#1F5E4D", ColorCategory.GREENS),

        // Soft & Pastels
        NamedColor("صورتی پودری", "#ECC6CE", ColorCategory.SOFT),
        NamedColor("صورتی چرک", "#C98D9A", ColorCategory.SOFT),
        NamedColor("یاسی", "#BEB0D9", ColorCategory.SOFT),
        NamedColor("هلویی ملایم", "#F0B99E", ColorCategory.SOFT),
        NamedColor("زرد کره‌ای", "#F2E2A4", ColorCategory.SOFT),
        NamedColor("آبی پاستلی", "#BBD8EB", ColorCategory.SOFT),

        // Bold & Statement
        NamedColor("خردلی", "#D49B27", ColorCategory.BOLD),
        NamedColor("نارنجی سوخته", "#C85A28", ColorCategory.BOLD),
        NamedColor("قرمز کلاسیک", "#B82934", ColorCategory.BOLD),
        NamedColor("زرشکی", "#7D2034", ColorCategory.BOLD),
        NamedColor("بنفش بادمجانی", "#542E52", ColorCategory.BOLD),
        NamedColor("فیروزه‌ای", "#288994", ColorCategory.BOLD)
    )

    val presetIdeas: List<OutfitIdeaPreset> = listOf(
        OutfitIdeaPreset(
            id = "old_money",
            title = "اولد مانی کرم و سرمه‌ای",
            vibe = "کلاسیک و باوقار",
            seasonLabel = "چهارفصل",
            description = "ترکیب اصیل سرمه‌ای عمیق با کرم استخوانی و شتری که همیشه شیک و مرتب دیده می‌شود.",
            items = listOf(
                GarmentItem(GarmentType.TOP, "کرم استخوانی", "#EFE6D5"),
                GarmentItem(GarmentType.OUTERWEAR, "شتری", "#C19A6B"),
                GarmentItem(GarmentType.BOTTOM, "سرمه‌ای", "#1D2B44"),
                GarmentItem(GarmentType.SHOES, "سفید شیری", "#FAF8F5")
            )
        ),
        OutfitIdeaPreset(
            id = "earth_sage",
            title = "طبیعت آرام (زیتونی و بژ)",
            vibe = "روزمره و مینیمال",
            seasonLabel = "بهار و پاییز",
            description = "هماهنگی ملایم سبز مریم‌گلی و بژ شنی با نقطه تاکیدی آجری برای یک استایل خاکی مدرن.",
            items = listOf(
                GarmentItem(GarmentType.TOP, "سفید شیری", "#FAF8F5"),
                GarmentItem(GarmentType.OUTERWEAR, "مریم‌گلی", "#8DA897"),
                GarmentItem(GarmentType.BOTTOM, "بژ شنی", "#D7C3A5"),
                GarmentItem(GarmentType.SHOES, "نسکافه‌ای", "#9E7B60"),
                GarmentItem(GarmentType.ACCESSORY, "آجری", "#B85D3B")
            )
        ),
        OutfitIdeaPreset(
            id = "autumn_espresso",
            title = "پاییز گرم و اسپرسو",
            vibe = "پاییزی و شیک",
            seasonLabel = "پاییز و زمستان",
            description = "لایه‌سازی رنگ‌های هم‌خانواده قهوه‌ای اسپرسو، کاراملی و کرم استخوانی با عمق رنگی بالا.",
            items = listOf(
                GarmentItem(GarmentType.TOP, "کرم استخوانی", "#EFE6D5"),
                GarmentItem(GarmentType.OUTERWEAR, "قهوه‌ای اسپرسو", "#4A3228"),
                GarmentItem(GarmentType.BOTTOM, "ذغالی", "#3B3F46"),
                GarmentItem(GarmentType.SHOES, "کاراملی", "#B06C3B")
            )
        ),
        OutfitIdeaPreset(
            id = "monochrome_urban",
            title = "مونوکروم شهری ذغالی",
            vibe = "مدرن و رسمی",
            seasonLabel = "چهارفصل",
            description = "بازی با طیف خاکستری و مشکی در کنار سفید شیری؛ تمیز، کشیده‌تر نشان‌دهنده قد و بی‌دردسر.",
            items = listOf(
                GarmentItem(GarmentType.TOP, "طوسی یخی", "#D6D8DC"),
                GarmentItem(GarmentType.OUTERWEAR, "ذغالی", "#3B3F46"),
                GarmentItem(GarmentType.BOTTOM, "مشکی", "#19191C"),
                GarmentItem(GarmentType.SHOES, "سفید شیری", "#FAF8F5")
            )
        ),
        OutfitIdeaPreset(
            id = "spring_denim",
            title = "جین و پاستل بهاری",
            vibe = "جوان‌پسند و شاداب",
            seasonLabel = "بهار و تابستان",
            description = "آبی جین کلاسیک در کنار صورتی پودری و سفید شیری، لطافت و طراوت خاصی به استایل روزمره می‌دهد.",
            items = listOf(
                GarmentItem(GarmentType.TOP, "صورتی پودری", "#ECC6CE"),
                GarmentItem(GarmentType.BOTTOM, "جین کلاسیک", "#3C5E87"),
                GarmentItem(GarmentType.SHOES, "سفید شیری", "#FAF8F5"),
                GarmentItem(GarmentType.ACCESSORY, "بژ شنی", "#D7C3A5")
            )
        ),
        OutfitIdeaPreset(
            id = "bold_burgundy",
            title = "تاکید جسورانه زرشکی",
            vibe = "مهمانی و خاص",
            seasonLabel = "پاییز و زمستان",
            description = "وقتی پایه استایل مشکی و طوسی است، یک قطعه زرشکی تمام نگاه‌ها را هوشمندانه جذب می‌کند.",
            items = listOf(
                GarmentItem(GarmentType.TOP, "مشکی", "#19191C"),
                GarmentItem(GarmentType.OUTERWEAR, "زرشکی", "#7D2034"),
                GarmentItem(GarmentType.BOTTOM, "ذغالی", "#3B3F46"),
                GarmentItem(GarmentType.SHOES, "مشکی", "#19191C")
            )
        )
    )

    fun parseHexToColor(hex: String): Color {
        val cleaned = hex.trim().removePrefix("#")
        return try {
            val value = cleaned.toLong(16)
            when (cleaned.length) {
                6 -> Color(0xFF000000L or value)
                8 -> Color(value)
                else -> Color(0xFFD7C3A5)
            }
        } catch (_: Exception) {
            Color(0xFFD7C3A5)
        }
    }

    fun colorToHex(color: Color): String {
        val r = (color.red * 255f).toInt().coerceIn(0, 255)
        val g = (color.green * 255f).toInt().coerceIn(0, 255)
        val b = (color.blue * 255f).toInt().coerceIn(0, 255)
        return String.format("#%02X%02X%02X", r, g, b)
    }

    fun isLightColor(color: Color): Boolean = color.luminance() > 0.52f

    fun findClosestColorName(hex: String): String {
        val exact = curatedColors.firstOrNull { it.hex.equals(hex.trim(), ignoreCase = true) }
        if (exact != null) return exact.nameFa

        val target = parseHexToColor(hex)
        val tr = target.red
        val tg = target.green
        val tb = target.blue

        var best = curatedColors.first()
        var bestDist = Float.MAX_VALUE
        for (candidate in curatedColors) {
            val c = parseHexToColor(candidate.hex)
            val dist = (c.red - tr) * (c.red - tr) +
                (c.green - tg) * (c.green - tg) +
                (c.blue - tb) * (c.blue - tb)
            if (dist < bestDist) {
                bestDist = dist
                best = candidate
            }
        }
        return if (bestDist < 0.015f) best.nameFa else "طیف ${best.nameFa}"
    }

    fun rgbToHsl(color: Color): FloatArray {
        val r = color.red
        val g = color.green
        val b = color.blue
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val l = (maxC + minC) / 2f
        val d = maxC - minC

        if (d < 0.001f) {
            return floatArrayOf(0f, 0f, l)
        }

        val s = if (l > 0.5f) d / (2f - maxC - minC) else d / (maxC + minC)
        val h = when (maxC) {
            r -> ((g - b) / d + (if (g < b) 6f else 0f)) * 60f
            g -> ((b - r) / d + 2f) * 60f
            else -> ((r - g) / d + 4f) * 60f
        }
        return floatArrayOf(h, s, l)
    }

    fun hslToColor(h: Float, s: Float, l: Float): Color {
        val hue = ((h % 360f) + 360f) % 360f
        val sat = s.coerceIn(0f, 1f)
        val light = l.coerceIn(0f, 1f)
        val c = (1f - abs(2f * light - 1f)) * sat
        val x = c * (1f - abs((hue / 60f) % 2f - 1f))
        val m = light - c / 2f

        val (r1, g1, b1) = when {
            hue < 60f -> Triple(c, x, 0f)
            hue < 120f -> Triple(x, c, 0f)
            hue < 180f -> Triple(0f, c, x)
            hue < 240f -> Triple(0f, x, c)
            hue < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return Color(
            red = (r1 + m).coerceIn(0f, 1f),
            green = (g1 + m).coerceIn(0f, 1f),
            blue = (b1 + m).coerceIn(0f, 1f)
        )
    }

    fun analyzeColorHarmony(
        items: List<GarmentItem>,
        season: StyleSeason
    ): ColorHarmonySummary {
        if (items.isEmpty()) {
            return ColorHarmonySummary("بدون انتخاب", 0, "حداقل دو تکه لباس انتخاب کن.")
        }
        val hslList = items.map { item ->
            val color = parseHexToColor(item.colorHex)
            val maxC = max(color.red, max(color.green, color.blue))
            val minC = min(color.red, min(color.green, color.blue))
            val hsvS = if (maxC > 0.001f) (maxC - minC) / maxC else 0f
            val hsl = rgbToHsl(color)
            floatArrayOf(hsl[0], hsl[1], hsl[2], hsvS)
        }
        val isNeutral: (FloatArray) -> Boolean = { v ->
            v[3] < 0.18f || v[1] < 0.16f || v[2] < 0.14f || v[2] > 0.91f
        }
        val neutrals = hslList.count(isNeutral)
        val chromatic = hslList.filterNot(isNeutral)

        val lightnessSpread = (hslList.maxOf { it[2] } - hslList.minOf { it[2] })
        val boldSaturatedCount = hslList.count { it[1] > 0.65f && it[3] > 0.45f }

        var harmonyLabel = "متعادل و کلاسیک"
        var score = 78
        var tip = "ترکیب قابل قبولی است؛ دکمه بررسی را بزن تا جزئیات و ایده‌های بهتر را ببینی."

        when {
            chromatic.isEmpty() -> {
                harmonyLabel = "مونوکروم خنثی"
                score = if (lightnessSpread > 0.25f) 90 else 79
                tip = if (lightnessSpread > 0.25f) {
                    "تضاد روشن و تیره بین رنگ‌های خنثی بسیار شیک و مدرن است."
                } else {
                    "اضافه کردن یک رنگ روشن‌تر یا یک اکسسوری گرم جلوه تیپ را بیشتر می‌کند."
                }
            }
            chromatic.size == 1 -> {
                harmonyLabel = "خنثی + رنگ تاکیدی"
                score = if (lightnessSpread > 0.22f) 91 else 84
                tip = "استفاده از رنگ‌های خنثی در کنار یک رنگ شاخص، فرمول طلایی خوش‌پوشی است."
            }
            else -> {
                val hueDiffs = mutableListOf<Float>()
                for (i in chromatic.indices) {
                    for (j in i + 1 until chromatic.size) {
                        val raw = abs(chromatic[i][0] - chromatic[j][0])
                        hueDiffs.add(min(raw, 360f - raw))
                    }
                }
                val maxDiff = hueDiffs.maxOrNull() ?: 0f
                val avgDiff = hueDiffs.average().toFloat()

                when {
                    maxDiff <= 38f -> {
                        harmonyLabel = "هم‌خانواده (آنالوگ)"
                        score = if (lightnessSpread > 0.2f) 88 else 81
                        tip = "رنگ‌ها از یک خانواده هستند و حس آرامش و یکپارچگی می‌دهند."
                    }
                    avgDiff in 140f..180f && chromatic.size == 2 && neutrals >= 1 -> {
                        harmonyLabel = "تضاد مکمل هوشمند"
                        score = 86
                        tip = "دو رنگ روبه‌روی چرخه رنگ در کنار رنگ خنثی تعادل جذابی ساخته‌اند."
                    }
                    boldSaturatedCount >= 3 -> {
                        harmonyLabel = "کنتراست زیاد و شلوغ"
                        score = 62
                        tip = "تعداد رنگ‌های تند زیاد است؛ خنثی کردن یکی از تکه‌ها تعادل را برمی‌گرداند."
                    }
                    chromatic.size >= 3 && maxDiff > 75f -> {
                        harmonyLabel = "چندرنگی پرریسک"
                        score = 68
                        tip = "برای انسجام بیشتر، بهتر است شلوار یا کفش را از طیف خنثی انتخاب کنی."
                    }
                    else -> {
                        harmonyLabel = "ترکیب متعادل"
                        score = 80
                        tip = "توازن بین رنگ‌ها خوب است؛ با بررسی هوش مصنوعی ایده‌های دقیق‌تری بگیر."
                    }
                }
            }
        }

        // Gentle seasonal touch
        val avgLightness = hslList.map { it[2] }.average().toFloat()
        if (season == StyleSeason.SPRING_SUMMER && avgLightness < 0.24f) {
            score = (score - 4).coerceAtLeast(45)
        } else if (season == StyleSeason.AUTUMN_WINTER && avgLightness > 0.80f && boldSaturatedCount == 0) {
            score = (score - 3).coerceAtLeast(45)
        }

        return ColorHarmonySummary(
            harmonyLabel = harmonyLabel,
            heuristicScore = score.coerceIn(40, 96),
            quickTip = tip
        )
    }
}
