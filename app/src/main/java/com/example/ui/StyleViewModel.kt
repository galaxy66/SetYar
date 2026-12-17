package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FashionColorCatalog
import com.example.data.GeminiStyleRepository
import com.example.model.AnalysisUiState
import com.example.model.BetterOutfitSuggestion
import com.example.model.CheckedOutfitRecord
import com.example.model.ColorHarmonySummary
import com.example.model.GarmentItem
import com.example.model.GarmentType
import com.example.model.IdeasUiState
import com.example.model.OutfitIdeaPreset
import com.example.model.StyleOccasion
import com.example.model.StyleSeason
import com.google.firebase.ai.type.QuotaExceededException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "StyleViewModel"

class StyleViewModel(
    private val repository: GeminiStyleRepository
) : ViewModel() {

    constructor() : this(GeminiStyleRepository())

    private val _selectedItems = MutableStateFlow(
        listOf(
            GarmentItem(GarmentType.TOP, "سفید شیری", "#FAF8F5"),
            GarmentItem(GarmentType.BOTTOM, "سرمه‌ای", "#1D2B44"),
            GarmentItem(GarmentType.SHOES, "کرم استخوانی", "#EFE6D5")
        )
    )
    val selectedItems: StateFlow<List<GarmentItem>> = _selectedItems.asStateFlow()

    private val _selectedOccasion = MutableStateFlow(StyleOccasion.CASUAL)
    val selectedOccasion: StateFlow<StyleOccasion> = _selectedOccasion.asStateFlow()

    private val _selectedSeason = MutableStateFlow(StyleSeason.ALL)
    val selectedSeason: StateFlow<StyleSeason> = _selectedSeason.asStateFlow()

    private val _analysisState = MutableStateFlow<AnalysisUiState>(AnalysisUiState.Idle)
    val analysisState: StateFlow<AnalysisUiState> = _analysisState.asStateFlow()

    private val _ideasState = MutableStateFlow<IdeasUiState>(IdeasUiState.Idle)
    val ideasState: StateFlow<IdeasUiState> = _ideasState.asStateFlow()

    private val _recentRecords = MutableStateFlow<List<CheckedOutfitRecord>>(emptyList())
    val recentRecords: StateFlow<List<CheckedOutfitRecord>> = _recentRecords.asStateFlow()

    // Anchor color for AI ideas tab
    private val _ideasAnchorRole = MutableStateFlow(GarmentType.BOTTOM)
    val ideasAnchorRole: StateFlow<GarmentType> = _ideasAnchorRole.asStateFlow()

    private val _ideasAnchorColorName = MutableStateFlow("کرم استخوانی")
    val ideasAnchorColorName: StateFlow<String> = _ideasAnchorColorName.asStateFlow()

    private val _ideasAnchorHex = MutableStateFlow("#EFE6D5")
    val ideasAnchorHex: StateFlow<String> = _ideasAnchorHex.asStateFlow()

    val liveHarmony: StateFlow<ColorHarmonySummary> = combine(
        _selectedItems,
        _selectedSeason
    ) { items, season ->
        FashionColorCatalog.analyzeColorHarmony(items, season)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FashionColorCatalog.analyzeColorHarmony(
            _selectedItems.value,
            _selectedSeason.value
        )
    )

    fun updateItemColor(type: GarmentType, colorName: String, hex: String) {
        _selectedItems.value = _selectedItems.value.map { item ->
            if (item.type == type) item.copy(colorName = colorName, colorHex = hex) else item
        }
    }

    fun addPiece(type: GarmentType) {
        if (_selectedItems.value.any { it.type == type }) return
        val newItem = GarmentItem(type, type.defaultColorName, type.defaultHex)
        val ordered = (_selectedItems.value + newItem).sortedBy { it.type.ordinal }
        _selectedItems.value = ordered
    }

    fun removePiece(type: GarmentType) {
        if (_selectedItems.value.size <= 2) return
        _selectedItems.value = _selectedItems.value.filterNot { it.type == type }
    }

    fun selectOccasion(occasion: StyleOccasion) {
        _selectedOccasion.value = occasion
    }

    fun selectSeason(season: StyleSeason) {
        _selectedSeason.value = season
    }

    fun randomizeOutfit() {
        val randomPreset = FashionColorCatalog.presetIdeas.random()
        _selectedItems.value = randomPreset.items.sortedBy { it.type.ordinal }
        _analysisState.value = AnalysisUiState.Idle
    }

    fun applySuggestion(suggestion: BetterOutfitSuggestion) {
        val current = _selectedItems.value
        val updated = current.mapIndexed { index, existing ->
            val matched = suggestion.swatches.firstOrNull { swatch ->
                swatch.itemRole.contains(existing.type.shortLabelFa) ||
                    existing.type.labelFa.contains(swatch.itemRole)
            } ?: suggestion.swatches.getOrNull(index)

            if (matched != null) {
                existing.copy(
                    colorName = matched.colorName,
                    colorHex = matched.hex
                )
            } else {
                existing
            }
        }
        _selectedItems.value = updated
        _analysisState.value = AnalysisUiState.Idle
    }

    fun applyIdeaPreset(preset: OutfitIdeaPreset) {
        _selectedItems.value = preset.items.sortedBy { it.type.ordinal }
        _analysisState.value = AnalysisUiState.Idle
    }

    fun applyHistoryRecord(record: CheckedOutfitRecord) {
        _selectedItems.value = record.items.sortedBy { it.type.ordinal }
        _selectedOccasion.value = record.occasion
        _analysisState.value = AnalysisUiState.Idle
    }

    fun updateIdeasAnchor(role: GarmentType, colorName: String, hex: String) {
        _ideasAnchorRole.value = role
        _ideasAnchorColorName.value = colorName
        _ideasAnchorHex.value = hex
    }

    fun analyzeCurrentStyle() {
        val itemsSnapshot = _selectedItems.value
        val occasionSnapshot = _selectedOccasion.value
        val seasonSnapshot = _selectedSeason.value
        if (itemsSnapshot.size < 2) return

        viewModelScope.launch {
            _analysisState.value = AnalysisUiState.Loading
            try {
                val result = repository.analyzeOutfitStyle(
                    items = itemsSnapshot,
                    occasion = occasionSnapshot,
                    season = seasonSnapshot
                )
                _analysisState.value = AnalysisUiState.Success(result)
                val record = CheckedOutfitRecord(
                    id = System.currentTimeMillis(),
                    items = itemsSnapshot,
                    occasion = occasionSnapshot,
                    score = result.score,
                    scoreTitle = result.scoreTitle
                )
                _recentRecords.value = (listOf(record) + _recentRecords.value).take(6)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Style analysis timed out", e)
                _analysisState.value = AnalysisUiState.Error(
                    "زمان بررسی استایل به پایان رسید. لطفاً اینترنت خود را چک کرده و دوباره امتحان کنید."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: QuotaExceededException) {
                Log.e(TAG, "Quota exceeded during style analysis", e)
                _analysisState.value = AnalysisUiState.Error(
                    "سقف استفاده موقت هوش مصنوعی پر شده است. کمی بعد دوباره تلاش کنید."
                )
            } catch (e: Exception) {
                Log.e(TAG, "Style analysis failed", e)
                val msg = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "خطا در ارتباط با سرویس تحلیل استایل."
                _analysisState.value = AnalysisUiState.Error(msg)
            }
        }
    }

    fun generateFreshIdeas() {
        val role = _ideasAnchorRole.value
        val colorName = _ideasAnchorColorName.value
        val hex = _ideasAnchorHex.value
        val occasion = _selectedOccasion.value
        val season = _selectedSeason.value

        viewModelScope.launch {
            _ideasState.value = IdeasUiState.Loading
            try {
                val generated = repository.generateOutfitIdeas(
                    anchorRole = role,
                    anchorColorName = colorName,
                    anchorHex = hex,
                    occasion = occasion,
                    season = season
                )
                if (generated.isEmpty()) {
                    _ideasState.value = IdeasUiState.Error("پیشنهادی دریافت نشد. دوباره تلاش کنید.")
                } else {
                    _ideasState.value = IdeasUiState.Success(generated)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Idea generation timed out", e)
                _ideasState.value = IdeasUiState.Error(
                    "زمان دریافت ایده‌ها به پایان رسید. دوباره امتحان کنید."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Idea generation failed", e)
                val msg = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "خطا در دریافت ایده‌های جدید."
                _ideasState.value = IdeasUiState.Error(msg)
            }
        }
    }
}
