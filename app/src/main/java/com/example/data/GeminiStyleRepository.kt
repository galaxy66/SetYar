package com.example.data

import android.util.Log
import com.example.model.BetterOutfitSuggestion
import com.example.model.GarmentItem
import com.example.model.GarmentType
import com.example.model.OutfitIdeaPreset
import com.example.model.StyleAnalysisResult
import com.example.model.StyleOccasion
import com.example.model.StyleSeason
import com.example.model.SuggestedSwatch
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiStyleRepo"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class GeminiStyleRepository {

    private val analysisSchema = Schema.obj(
        properties = mapOf(
            "score" to Schema.integer(description = "Overall style & color harmony score from 0 to 100"),
            "scoreTitle" to Schema.string(description = "Short expressive verdict title in Persian"),
            "harmonyType" to Schema.string(description = "Color harmony classification in Persian"),
            "overallCritique" to Schema.string(description = "2-3 sentences of warm, constructive critique in Persian"),
            "strengths" to Schema.array(
                items = Schema.string(),
                description = "2-3 strengths of the current outfit color combination in Persian"
            ),
            "improvements" to Schema.array(
                items = Schema.string(),
                description = "2-3 actionable tips to improve the outfit colors in Persian"
            ),
            "betterCombinations" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Catchy Persian title for the suggested outfit"),
                        "description" to Schema.string(description = "Why this palette works better, in Persian"),
                        "styleTag" to Schema.string(description = "Short style tag in Persian e.g. مینیمال، کلاسیک"),
                        "swatches" to Schema.array(
                            items = Schema.obj(
                                properties = mapOf(
                                    "itemRole" to Schema.string(description = "Garment role in Persian matching user items"),
                                    "colorName" to Schema.string(description = "Color name in Persian"),
                                    "hex" to Schema.string(description = "Valid 6-digit hex color starting with # e.g. #1D2B44")
                                )
                            ),
                            description = "Colors for each garment piece in this suggested outfit"
                        )
                    )
                ),
                description = "Exactly 3 better or elevated outfit color combination ideas"
            ),
            "accessoryIdea" to Schema.string(description = "Specific accessory, bag, watch or scarf color advice in Persian")
        )
    )

    private val ideasSchema = Schema.obj(
        properties = mapOf(
            "ideas" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Short stylish Persian title"),
                        "vibe" to Schema.string(description = "Style mood tag in Persian e.g. اولد مانی، اسپرت"),
                        "seasonLabel" to Schema.string(description = "Suitable season in Persian"),
                        "description" to Schema.string(description = "1-2 sentences explaining why this palette shines in Persian"),
                        "items" to Schema.array(
                            items = Schema.obj(
                                properties = mapOf(
                                    "roleId" to Schema.enumeration(
                                        values = listOf("top", "outerwear", "bottom", "shoes", "accessory"),
                                        description = "Garment type id"
                                    ),
                                    "colorName" to Schema.string(description = "Color name in Persian"),
                                    "hex" to Schema.string(description = "Valid 6-digit hex color starting with #")
                                )
                            ),
                            description = "3 to 5 garment items with harmonious colors"
                        )
                    )
                ),
                description = "Exactly 4 creative outfit color ideas"
            )
        )
    )

    private val stylistInstruction = content {
        text(
            "تو یک استایلیست حرفه‌ای و متخصص تئوری رنگ لباس هستی. " +
                "به زبان فارسی روان، صمیمی، دقیق و کاربردی پاسخ می‌دهی. " +
                "در ارزیابی استایل، به قانون سه‌رنگ، تعادل رنگ‌های خنثی و تاکیدی، ته‌مایه گرم و سرد، تضاد روشنایی، فصل و موقعیت دقت می‌کنی. " +
                "همیشه کد رنگ‌های هگز واقعی و دقیق به فرمت #RRGGBB (مثل #1D2B44 یا #EFE6D5) ارائه بده."
        )
    }

    private fun createAnalysisModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = analysisSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = stylistInstruction
        )

    private fun createIdeasModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = ideasSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = stylistInstruction
        )

    private val primaryAnalysisModel by lazy {
        createAnalysisModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackAnalysisModel by lazy {
        createAnalysisModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val primaryIdeasModel by lazy {
        createIdeasModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackIdeasModel by lazy {
        createIdeasModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun analyzeOutfitStyle(
        items: List<GarmentItem>,
        occasion: StyleOccasion,
        season: StyleSeason
    ): StyleAnalysisResult {
        val outfitDescription = items.joinToString(separator = "\n") { item ->
            "- ${item.type.labelFa}: ${item.colorName} (${item.colorHex})"
        }
        val rolesList = items.joinToString("، ") { it.type.shortLabelFa }

        val prompt = """
            لطفاً ترکیب رنگ لباس‌های زیر را بررسی کن، به آن از ۰ تا ۱۰۰ نمره بده و پیشنهادهای بهتری برای ست کردن بده:
            
            موقعیت: ${occasion.labelFa}
            فصل: ${season.labelFa}
            تکه‌های انتخاب‌شده:
            $outfitDescription
            
            نکات مهم:
            1. نمره‌دهی واقع‌بینانه و منصفانه باشد (مثلاً اگر ترکیب ناهماهنگ یا شلوغ است نمره پایین‌تر بده و دلیلش را بگو، اگر شیک و متعادل است نمره بالا بده).
            2. در بخش betterCombinations دقیقاً ۳ ترکیب پیشنهادی بهتر و جذاب‌تر بده که هر کدام شامل swatches برای نقش‌های ($rolesList) با کد رنگ #RRGGBB معتبر و اسم رنگ فارسی باشد.
            3. حداقل یکی از ۳ پیشنهاد بهتر، نسخه اصلاح‌شده و ارتقایافته همین استایل کاربر باشد (با تغییر ۱ یا ۲ تکه) و دو تای دیگر ایده‌های خلاقانه‌تر باشند.
        """.trimIndent()

        val jsonString = runWithFallback(primaryAnalysisModel, fallbackAnalysisModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("پاسخی از هوش مصنوعی دریافت نشد.")
        }

        val root = JSONObject(jsonString)
        val strengthsArr = root.optJSONArray("strengths")
        val strengths = buildList {
            if (strengthsArr != null) {
                for (i in 0 until strengthsArr.length()) {
                    val s = strengthsArr.optString(i).trim()
                    if (s.isNotEmpty()) add(s)
                }
            }
        }

        val improvementsArr = root.optJSONArray("improvements")
        val improvements = buildList {
            if (improvementsArr != null) {
                for (i in 0 until improvementsArr.length()) {
                    val s = improvementsArr.optString(i).trim()
                    if (s.isNotEmpty()) add(s)
                }
            }
        }

        val combosArr = root.optJSONArray("betterCombinations")
        val betterCombinations = buildList {
            if (combosArr != null) {
                for (i in 0 until combosArr.length()) {
                    val obj = combosArr.optJSONObject(i) ?: continue
                    val swatchesArr = obj.optJSONArray("swatches")
                    val swatches = buildList {
                        if (swatchesArr != null) {
                            for (j in 0 until swatchesArr.length()) {
                                val sw = swatchesArr.optJSONObject(j) ?: continue
                                add(
                                    SuggestedSwatch(
                                        itemRole = sw.optString("itemRole", "لباس"),
                                        colorName = sw.optString("colorName", "رنگ پیشنهادی"),
                                        hex = normalizeHex(sw.optString("hex", "#D7C3A5"))
                                    )
                                )
                            }
                        }
                    }
                    add(
                        BetterOutfitSuggestion(
                            title = obj.optString("title", "پیشنهاد ست ${i + 1}"),
                            description = obj.optString("description", ""),
                            styleTag = obj.optString("styleTag", "شیک"),
                            swatches = swatches
                        )
                    )
                }
            }
        }

        return StyleAnalysisResult(
            score = root.optInt("score", 75).coerceIn(0, 100),
            scoreTitle = root.optString("scoreTitle", "تحلیل استایل"),
            harmonyType = root.optString("harmonyType", "ترکیب متعادل"),
            overallCritique = root.optString("overallCritique", ""),
            strengths = strengths,
            improvements = improvements,
            betterCombinations = betterCombinations,
            accessoryIdea = root.optString("accessoryIdea", "")
        )
    }

    suspend fun generateOutfitIdeas(
        anchorRole: GarmentType,
        anchorColorName: String,
        anchorHex: String,
        occasion: StyleOccasion,
        season: StyleSeason
    ): List<OutfitIdeaPreset> {
        val prompt = """
            کاربر می‌خواهد یک استایل شیک بسازد که محور اصلی آن این تکه لباس باشد:
            - تکه محور: ${anchorRole.labelFa} به رنگ $anchorColorName ($anchorHex)
            - موقعیت: ${occasion.labelFa}
            - فصل: ${season.labelFa}
            
            لطفاً دقیقاً ۴ ایده ست لباس متنوع و الهام‌بخش پیشنهاد بده (مثلاً یکی مینیمال، یکی گرم و پاییزی/صمیمی، یکی کلاسیک، یکی خاص و جسورانه).
            در هر ایده، رنگ تکه ${anchorRole.id} همان رنگ محور ($anchorHex) یا نزدیک به آن باشد و بقیه تکه‌های مکمل (مثل top، bottom، shoes، outerwear یا accessory) را با کد رنگ #RRGGBB دقیق و اسم رنگ فارسی بچین.
        """.trimIndent()

        val jsonString = runWithFallback(primaryIdeasModel, fallbackIdeasModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("ایده‌ای از هوش مصنوعی دریافت نشد.")
        }

        val root = JSONObject(jsonString)
        val ideasArr = root.optJSONArray("ideas") ?: return emptyList()
        return buildList {
            for (i in 0 until ideasArr.length()) {
                val obj = ideasArr.optJSONObject(i) ?: continue
                val itemsArr = obj.optJSONArray("items") ?: continue
                val items = buildList {
                    for (j in 0 until itemsArr.length()) {
                        val itemObj = itemsArr.optJSONObject(j) ?: continue
                        val roleId = itemObj.optString("roleId", "top")
                        val type = GarmentType.entries.firstOrNull { it.id == roleId } ?: GarmentType.TOP
                        add(
                            GarmentItem(
                                type = type,
                                colorName = itemObj.optString("colorName", type.defaultColorName),
                                colorHex = normalizeHex(itemObj.optString("hex", type.defaultHex))
                            )
                        )
                    }
                }.distinctBy { it.type }

                if (items.size >= 2) {
                    add(
                        OutfitIdeaPreset(
                            id = "ai_${System.currentTimeMillis()}_$i",
                            title = obj.optString("title", "ایده استایل ${i + 1}"),
                            vibe = obj.optString("vibe", "پیشنهاد هوشمند"),
                            seasonLabel = obj.optString("seasonLabel", season.labelFa),
                            description = obj.optString("description", ""),
                            items = items,
                            isAiGenerated = true
                        )
                    )
                }
            }
        }
    }

    private fun normalizeHex(raw: String): String {
        val cleaned = raw.trim().removePrefix("#")
        return if (cleaned.matches(Regex("^[0-9A-Fa-f]{6}$"))) {
            "#${cleaned.uppercase()}"
        } else {
            "#D7C3A5"
        }
    }
}
