package com.hardbasych.app.feature.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hardbasych.app.data.backup.DatabaseBackupManager
import com.hardbasych.app.data.preferences.AppBaseTheme
import com.hardbasych.app.data.preferences.UserPreferences
import com.hardbasych.app.data.preferences.UserPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val isBusy: Boolean = false,
    val statusMessage: String? = null,
    val isError: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesManager: UserPreferencesManager,
    private val backupManager: DatabaseBackupManager
) : ViewModel() {

    private val isBusy = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<Pair<String, Boolean>?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesManager.preferences,
        isBusy,
        statusMessage
    ) { prefs, busy, status ->
        SettingsUiState(
            preferences = prefs,
            isBusy = busy,
            statusMessage = status?.first,
            isError = status?.second ?: false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun setSlangMode(enabled: Boolean) {
        preferencesManager.setSlangMode(enabled)
    }

    fun setDynamicColor(enabled: Boolean) {
        preferencesManager.setDynamicColor(enabled)
    }

    fun setAccentColor(hex: String) {
        preferencesManager.setAccentColor(hex)
    }

    fun setBaseTheme(theme: AppBaseTheme) {
        preferencesManager.setBaseTheme(theme)
    }

    fun clearStatus() {
        statusMessage.value = null
    }

    fun exportJsonToUri(uri: Uri) {
        viewModelScope.launch {
            isBusy.value = true
            runCatching {
                val (json, stats) = backupManager.exportToJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Не удалось открыть файл для записи")
                }
                stats
            }.onSuccess { stats ->
                statusMessage.value =
                    "JSON сохранён: ${stats.exercisesCount} упр., ${stats.poolsCount} пулов, ${stats.sessionsCount} трен." to false
            }.onFailure { e ->
                statusMessage.value = "Ошибка экспорта JSON: ${e.message}" to true
            }
            isBusy.value = false
        }
    }

    fun importJsonFromUri(uri: Uri) {
        viewModelScope.launch {
            isBusy.value = true
            runCatching {
                val content = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        stream.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Не удалось прочитать файл")
                }
                backupManager.importFromJson(content)
            }.onSuccess { stats ->
                statusMessage.value =
                    "База восстановлена: ${stats.exercisesCount} упр., ${stats.poolsCount} пулов, ${stats.sessionsCount} трен." to false
            }.onFailure { e ->
                statusMessage.value = "Ошибка импорта: ${e.message}" to true
            }
            isBusy.value = false
        }
    }

    fun exportCsvToUri(uri: Uri) {
        viewModelScope.launch {
            isBusy.value = true
            runCatching {
                val (csv, rowsCount) = backupManager.exportToCsv()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(csv.toByteArray(Charsets.UTF_8))
                    } ?: error("Не удалось открыть файл для записи")
                }
                rowsCount
            }.onSuccess { rows ->
                statusMessage.value = "CSV сохранён (записано строк подходов: $rows)" to false
            }.onFailure { e ->
                statusMessage.value = "Ошибка экспорта CSV: ${e.message}" to true
            }
            isBusy.value = false
        }
    }
}
