package com.example.model

enum class GarmentType(
    val id: String,
    val labelFa: String,
    val shortLabelFa: String,
    val defaultHex: String,
    val defaultColorName: String
) {
    TOP("top", "بالاپوش / پیراهن", "بالاپوش", "#FAF8F5", "سفید شیری"),
    OUTERWEAR("outerwear", "کت / مانتو / ژاکت", "کت / مانتو", "#C19A6B", "شتری"),
    BOTTOM("bottom", "شلوار / دامن", "شلوار", "#1D2B44", "سرمه‌ای"),
    SHOES("shoes", "کفش", "کفش", "#EFE6D5", "کرم استخوانی"),
    ACCESSORY("accessory", "کیف / شال / اکسسوری", "اکسسوری", "#B85D3B", "آجری")
}

data class GarmentItem(
    val type: GarmentType,
    val colorName: String,
    val colorHex: String
)

enum class StyleOccasion(val labelFa: String) {
    CASUAL("روزمره و کژوال"),
    WORK("محل کار و رسمی"),
    PARTY("مهمانی و قرار"),
    SPORT("اسپرت و راحت")
}

enum class StyleSeason(val labelFa: String) {
    ALL("چهارفصل"),
    SPRING_SUMMER("بهار و تابستان"),
    AUTUMN_WINTER("پاییز و زمستان")
}

enum class ColorCategory(val labelFa: String) {
    NEUTRALS("خنثی‌های کلاسیک"),
    EARTHY("خاکی و گرم"),
    BLUES("آبی و جین"),
    GREENS("سبز و زیتونی"),
    SOFT("پاستلی و ملایم"),
    BOLD("جسورانه و خاص")
}

data class NamedColor(
    val nameFa: String,
    val hex: String,
    val category: ColorCategory
)

data class ColorHarmonySummary(
    val harmonyLabel: String,
    val heuristicScore: Int,
    val quickTip: String
)

data class SuggestedSwatch(
    val itemRole: String,
    val colorName: String,
    val hex: String
)

data class BetterOutfitSuggestion(
    val title: String,
    val description: String,
    val styleTag: String,
    val swatches: List<SuggestedSwatch>
)

data class StyleAnalysisResult(
    val score: Int,
    val scoreTitle: String,
    val harmonyType: String,
    val overallCritique: String,
    val strengths: List<String>,
    val improvements: List<String>,
    val betterCombinations: List<BetterOutfitSuggestion>,
    val accessoryIdea: String
)

data class OutfitIdeaPreset(
    val id: String,
    val title: String,
    val vibe: String,
    val seasonLabel: String,
    val description: String,
    val items: List<GarmentItem>,
    val isAiGenerated: Boolean = false
)

data class CheckedOutfitRecord(
    val id: Long,
    val items: List<GarmentItem>,
    val occasion: StyleOccasion,
    val score: Int,
    val scoreTitle: String
)

sealed interface AnalysisUiState {
    data object Idle : AnalysisUiState
    data object Loading : AnalysisUiState
    data class Success(val result: StyleAnalysisResult) : AnalysisUiState
    data class Error(val message: String) : AnalysisUiState
}

sealed interface IdeasUiState {
    data object Idle : IdeasUiState
    data object Loading : IdeasUiState
    data class Success(val ideas: List<OutfitIdeaPreset>) : IdeasUiState
    data class Error(val message: String) : IdeasUiState
}
