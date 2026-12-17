package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.configureAppCheck
import com.example.model.GarmentItem
import com.example.ui.StyleViewModel
import com.example.ui.components.ColorPickerSheet
import com.example.ui.screens.StyleCheckerScreen
import com.example.ui.screens.StyleIdeasScreen
import com.example.ui.theme.SetYarTheme
import kotlinx.coroutines.launch

private enum class AppTab {
    CHECKER,
    IDEAS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SetYarTheme {
                    SetYarApp()
                }
            }
        }
    }
}

@Composable
fun SetYarApp(
    viewModel: StyleViewModel = viewModel()
) {
    val selectedItems by viewModel.selectedItems.collectAsStateWithLifecycle()
    val selectedOccasion by viewModel.selectedOccasion.collectAsStateWithLifecycle()
    val selectedSeason by viewModel.selectedSeason.collectAsStateWithLifecycle()
    val liveHarmony by viewModel.liveHarmony.collectAsStateWithLifecycle()
    val analysisState by viewModel.analysisState.collectAsStateWithLifecycle()
    val ideasState by viewModel.ideasState.collectAsStateWithLifecycle()
    val recentRecords by viewModel.recentRecords.collectAsStateWithLifecycle()
    val anchorRole by viewModel.ideasAnchorRole.collectAsStateWithLifecycle()
    val anchorColorName by viewModel.ideasAnchorColorName.collectAsStateWithLifecycle()
    val anchorHex by viewModel.ideasAnchorHex.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(AppTab.CHECKER) }
    var editingPiece by remember { mutableStateOf<GarmentItem?>(null) }
    var pickingAnchorColor by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    BackHandler(enabled = currentTab != AppTab.CHECKER) {
        currentTab = AppTab.CHECKER
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = currentTab == AppTab.CHECKER,
                    onClick = { currentTab = AppTab.CHECKER },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.CHECKER) {
                                Icons.Rounded.Checkroom
                            } else {
                                Icons.Outlined.Checkroom
                            },
                            contentDescription = stringResource(R.string.tab_checker)
                        )
                    },
                    label = { Text(stringResource(R.string.tab_checker)) },
                    modifier = Modifier.testTag("nav_checker")
                )
                NavigationBarItem(
                    selected = currentTab == AppTab.IDEAS,
                    onClick = { currentTab = AppTab.IDEAS },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.IDEAS) {
                                Icons.Rounded.AutoAwesome
                            } else {
                                Icons.Outlined.AutoAwesome
                            },
                            contentDescription = stringResource(R.string.tab_ideas)
                        )
                    },
                    label = { Text(stringResource(R.string.tab_ideas)) },
                    modifier = Modifier.testTag("nav_ideas")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (currentTab) {
                AppTab.CHECKER -> {
                    StyleCheckerScreen(
                        items = selectedItems,
                        selectedOccasion = selectedOccasion,
                        selectedSeason = selectedSeason,
                        liveHarmony = liveHarmony,
                        analysisState = analysisState,
                        recentRecords = recentRecords,
                        onPickPieceColor = { piece -> editingPiece = piece },
                        onAddPiece = viewModel::addPiece,
                        onRemovePiece = viewModel::removePiece,
                        onSelectOccasion = viewModel::selectOccasion,
                        onSelectSeason = viewModel::selectSeason,
                        onRandomize = viewModel::randomizeOutfit,
                        onCheckStyle = viewModel::analyzeCurrentStyle,
                        onApplySuggestion = { suggestion ->
                            viewModel.applySuggestion(suggestion)
                            scope.launch {
                                snackbarHostState.showSnackbar("پالت پیشنهادی روی استایلت اعمال شد! می‌تونی دوباره امتیاز بگیری.")
                            }
                        },
                        onApplyHistory = { rec ->
                            viewModel.applyHistoryRecord(rec)
                        }
                    )
                }

                AppTab.IDEAS -> {
                    StyleIdeasScreen(
                        anchorRole = anchorRole,
                        anchorColorName = anchorColorName,
                        anchorHex = anchorHex,
                        ideasState = ideasState,
                        onSelectAnchorRole = { role ->
                            viewModel.updateIdeasAnchor(role, anchorColorName, anchorHex)
                        },
                        onPickAnchorColor = { pickingAnchorColor = true },
                        onGenerateAiIdeas = viewModel::generateFreshIdeas,
                        onApplyPreset = { preset ->
                            viewModel.applyIdeaPreset(preset)
                            currentTab = AppTab.CHECKER
                            scope.launch {
                                snackbarHostState.showSnackbar("ترکیب «${preset.title}» روی استایلت چیده شد.")
                            }
                        }
                    )
                }
            }
        }
    }

    editingPiece?.let { piece ->
        ColorPickerSheet(
            titleLabel = piece.type.shortLabelFa,
            initialHex = piece.colorHex,
            initialColorName = piece.colorName,
            onColorSelected = { colorName, hex ->
                viewModel.updateItemColor(piece.type, colorName, hex)
                editingPiece = null
            },
            onDismiss = { editingPiece = null }
        )
    }

    if (pickingAnchorColor) {
        ColorPickerSheet(
            titleLabel = anchorRole.shortLabelFa,
            initialHex = anchorHex,
            initialColorName = anchorColorName,
            onColorSelected = { colorName, hex ->
                viewModel.updateIdeasAnchor(anchorRole, colorName, hex)
                pickingAnchorColor = false
            },
            onDismiss = { pickingAnchorColor = false }
        )
    }
}
