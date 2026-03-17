package com.tcm.clinical.ui.screen.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tcm.clinical.data.remote.dto.MedicalRecord
import com.tcm.clinical.data.repository.PatientRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(
    private val repository: PatientRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun loadPatientRecord(patientId: Int) {
        viewModelScope.launch {
            _uiState.value = DetailUiState.Loading
            repository.getPatientLatestRecord(patientId)
                .onSuccess { record ->
                    _uiState.value = DetailUiState.Success(record)
                }
                .onFailure { error ->
                    _uiState.value = DetailUiState.Error(error.message ?: "加载失败")
                }
        }
    }
}

sealed class DetailUiState {
    object Loading : DetailUiState()
    data class Success(val record: MedicalRecord) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}
