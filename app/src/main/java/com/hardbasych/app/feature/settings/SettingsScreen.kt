package com.hardbasych.app.feature.settings

import android.content.Context
import android.os.BatteryManager
import android.os.PowerManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hardbasych.app.BuildConfig
import com.hardbasych.app.R
import com.hardbasych.app.data.preferences.AppAccentPresets
import com.hardbasych.app.data.preferences.AppBaseTheme
import com.hardbasych.app.feature.workout.PlateCalculatorSheetContent
import com.hardbasych.app.ui.components.GlassCard
import com.hardbasych.app.ui.components.GlassFilterChip
import com.hardbasych.app.ui.components.HardbasychBackdrop
import com.hardbasych.app.ui.theme.GlassBorderLight
import com.hardbasych.app.ui.theme.HardbasychRadii
import com.hardbasych.app.ui.theme.SuccessGreen
import com.hardbasych.app.ui.theme.SurfaceDark
import com.hardbasych.app.ui.theme.parseHexColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onHapticTick: () -> Unit,
    onHapticClick: () -> Unit,
    onHapticConfirm: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showPlateCalc by remember { mutableStateOf(false) }

    val dateStamp = remember {
        SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { viewModel.exportJsonToUri(it) }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.importJsonFromUri(it) }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let { viewModel.exportCsvToUri(it) }
    }

    HardbasychBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                IconButton(
                    onClick = {
                        onHapticTick()
                        onBackClick()
                    },
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Назад",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                Text(
                    text = "Настройки",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Status feedback banner
                uiState.statusMessage?.let { msg ->
                    GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (uiState.isError) MaterialTheme.colorScheme.error else SuccessGreen
                        )
                    }
                }

                // Slang Mode ("Пацанский режим") & Material You
                GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Персонализация",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Пацанский режим",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (uiState.preferences.slangModeEnabled) {
                                    "Включён: «Жим на грудак», «Становая», «Бицуха на Скотте»"
                                } else {
                                    "Показывать разговорные названия упражнений вместо официальных"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.preferences.slangModeEnabled,
                            onCheckedChange = {
                                onHapticTick()
                                viewModel.setSlangMode(it)
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Material You",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Динамический акцент из обоев Android (с безопасным контрастом)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.preferences.dynamicColorEnabled,
                            onCheckedChange = {
                                onHapticTick()
                                viewModel.setDynamicColor(it)
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Manual Accent Color Picker
                    Text(
                        text = "Цветовой акцент",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AppAccentPresets.forEach { hex ->
                            val swatch = parseHexColor(hex)
                            val isSelected = !uiState.preferences.dynamicColorEnabled &&
                                uiState.preferences.accentColorHex.equals(hex, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) Color.White else GlassBorderLight,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        onHapticTick()
                                        viewModel.setAccentColor(hex)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color(0xFF090D16),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Manual Base Background Theme Picker
                    Text(
                        text = "Базовый цвет (фон)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppBaseTheme.entries.forEach { theme ->
                            GlassFilterChip(
                                label = theme.labelRu,
                                selected = uiState.preferences.baseTheme == theme,
                                onClick = {
                                    onHapticTick()
                                    viewModel.setBaseTheme(theme)
                                }
                            )
                        }
                    }
                }

                // Gym Utility: Plate Calculator
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Инструменты зала",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            onHapticClick()
                            showPlateCalc = true
                        },
                        shape = RoundedCornerShape(HardbasychRadii.Button),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FitnessCenter,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Калькулятор блинов на гриф",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Offline Backup & Export
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Резервная копия (100% оффлайн)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Все данные хранятся только на устройстве. Выгружай полную базу в JSON или таблицу подходов в CSV.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        enabled = !uiState.isBusy,
                        onClick = {
                            onHapticClick()
                            viewModel.clearStatus()
                            exportJsonLauncher.launch("hardbasych_backup_$dateStamp.json")
                        },
                        shape = RoundedCornerShape(HardbasychRadii.Button),
                        border = BorderStroke(1.dp, GlassBorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Экспорт всей БД (.json)")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        enabled = !uiState.isBusy,
                        onClick = {
                            onHapticClick()
                            viewModel.clearStatus()
                            importJsonLauncher.launch(arrayOf("application/json", "*/*"))
                        },
                        shape = RoundedCornerShape(HardbasychRadii.Button),
                        border = BorderStroke(1.dp, GlassBorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Импорт БД (.json)")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        enabled = !uiState.isBusy,
                        onClick = {
                            onHapticClick()
                            viewModel.clearStatus()
                            exportCsvLauncher.launch("hardbasych_workouts_$dateStamp.csv")
                        },
                        shape = RoundedCornerShape(HardbasychRadii.Button),
                        border = BorderStroke(1.dp, GlassBorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Экспорт тренировок (.csv)")
                    }
                }

                // App Info & Battery-First Status
                val context = LocalContext.current
                val isPowerSaving = remember(context) {
                    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                    val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
                    val level = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: 100
                    (pm?.isPowerSaveMode == true) || (level in 1..19)
                }
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_hardbasych_logo),
                            contentDescription = "Хардбасыч",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, GlassBorderLight, RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Хардбасыч v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isPowerSaving) {
                                    "Режим энергосбережения активен (0 шейдеров, статичный фон)"
                                } else {
                                    "100% Offline • Battery-First Glass UI (0 шейдеров, без облаков)"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showPlateCalc) {
        ModalBottomSheet(
            onDismissRequest = { showPlateCalc = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceDark
        ) {
            PlateCalculatorSheetContent(
                initialWeightKg = 80f,
                onApplyWeight = null,
                onHapticTick = onHapticTick,
                onHapticConfirm = onHapticConfirm
            )
        }
    }
}
