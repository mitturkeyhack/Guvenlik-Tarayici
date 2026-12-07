package com.erkamyazilim.guvenliktarayici.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.erkamyazilim.guvenliktarayici.GuvenlikTarayiciApp
import com.erkamyazilim.guvenliktarayici.analyzer.ApkAnalyzer
import com.erkamyazilim.guvenliktarayici.analyzer.ScanFindings
import com.erkamyazilim.guvenliktarayici.data.ScanDao
import com.erkamyazilim.guvenliktarayici.data.ScanEntity
import com.erkamyazilim.guvenliktarayici.data.toEntity
import com.erkamyazilim.guvenliktarayici.data.toFindings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ScanStep { ZARARLI_YAZILIM, IZIN_KONTROLU, REKLAM_SDK, IMZA_KONTROLU, TAMAMLANDI }

sealed class ScanUiState {
    data object Idle : ScanUiState()
    data class Scanning(val fileName: String, val currentStep: ScanStep) : ScanUiState()
    data class Done(val findings: ScanFindings, val historyId: Long) : ScanUiState()
    data class Error(val message: String) : ScanUiState()
}

class ScanViewModel(
    private val analyzer: ApkAnalyzer,
    private val scanDao: ScanDao,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    val history: kotlinx.coroutines.flow.Flow<List<ScanEntity>> = scanDao.observeAll()

    fun startScan(uri: Uri, displayName: String) {
        _uiState.value = ScanUiState.Scanning(displayName, ScanStep.ZARARLI_YAZILIM)
        viewModelScope.launch {
            try {
                val findings = analyzer.analyze(uri, displayName) { progress ->
                    val step = when (progress) {
                        is ApkAnalyzer.Progress.ZararliYazilimTaramasi -> ScanStep.ZARARLI_YAZILIM
                        is ApkAnalyzer.Progress.IzinKontrolu -> ScanStep.IZIN_KONTROLU
                        is ApkAnalyzer.Progress.ReklamSdkAnalizi -> ScanStep.REKLAM_SDK
                        is ApkAnalyzer.Progress.ImzaKontrolu -> ScanStep.IMZA_KONTROLU
                    }
                    _uiState.value = ScanUiState.Scanning(displayName, step)
                }
                val id = scanDao.insert(findings.toEntity())
                _uiState.value = ScanUiState.Done(findings, id)
            } catch (e: Exception) {
                _uiState.value = ScanUiState.Error(e.message ?: "Dosya analiz edilemedi")
            }
        }
    }

    suspend fun loadHistoryItem(id: Long): ScanFindings? = scanDao.getById(id)?.toFindings()

    fun reset() {
        _uiState.value = ScanUiState.Idle
    }

    companion object {
        fun factory(app: GuvenlikTarayiciApp) = viewModelFactory {
            initializer {
                ScanViewModel(ApkAnalyzer(app), app.database.scanDao())
            }
        }
    }
}
