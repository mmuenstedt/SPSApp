package com.example.spstest

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MainUiState(
    val items: List<DataItem> = emptyList(),
    val isConnected: Boolean = false,
    val isRefreshing: Boolean = false,
    val isAutoRefreshing: Boolean = true,
    val useMock: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val settingsRepo = SettingsRepository(application)
    private var lastConfig: ConnectionConfig = settingsRepo.loadConnectionConfig()
    private var repository: PlcRepository = buildRepository(lastConfig)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        SPSManager.repository = repository
        startAutoRefreshLoop()
    }

    private fun buildRepository(config: ConnectionConfig): PlcRepository =
        if (config.useMock) MockPlcRepository() else RealPlcRepository()

    private fun startAutoRefreshLoop() {
        viewModelScope.launch {
            while (true) {
                if (_uiState.value.isAutoRefreshing) {
                    refreshInternal()
                }
                val intervalMs = settingsRepo.loadConnectionConfig().refreshIntervalSeconds
                    .coerceAtLeast(1) * 1000L
                delay(intervalMs)
            }
        }
    }

    fun refresh() {
        viewModelScope.launch { refreshInternal() }
    }

    fun toggleAutoRefresh() {
        _uiState.update { it.copy(isAutoRefreshing = !it.isAutoRefreshing) }
    }

    fun reloadRepository() {
        viewModelScope.launch(Dispatchers.IO) {
            val newConfig = settingsRepo.loadConnectionConfig()
            val connectionChanged = newConfig.host != lastConfig.host ||
                    newConfig.mpiAddress != lastConfig.mpiAddress ||
                    newConfig.useMock != lastConfig.useMock
            if (connectionChanged) {
                repository.disconnect()
                repository = buildRepository(newConfig)
                SPSManager.repository = repository
            }
            lastConfig = newConfig
        }
        refresh()
    }
    private suspend fun refreshInternal() {
        _uiState.update { it.copy(isRefreshing = true) }
        val config = withContext(Dispatchers.IO) { settingsRepo.loadConnectionConfig() }
        val settings = withContext(Dispatchers.IO) { settingsRepo.loadSettings() }

        if (!repository.isConnected()) {
            withContext(Dispatchers.IO) {
                try { repository.connect(config) } catch (e: Exception) { /* Verbindung fehlgeschlagen */ }
            }
        }

        val items = withContext(Dispatchers.IO) {
            settings.map { setting ->
                val value = if (repository.isConnected()) {
                    try {
                        repository.readValue(setting) + if (setting.unit.isNotBlank()) " ${setting.unit}" else ""
                    } catch (e: Exception) {
                        "Lesefehler"
                    }
                } else {
                    "Keine Verbindung"
                }
                DataItem(setting.name, value)
            }
        }

        _uiState.update {
            it.copy(
                items = items,
                isConnected = repository.isConnected(),
                isRefreshing = false,
                useMock = config.useMock
            )
        }
    }
}
