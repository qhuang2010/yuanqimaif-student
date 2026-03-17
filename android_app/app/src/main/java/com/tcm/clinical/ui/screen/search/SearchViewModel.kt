package com.tcm.clinical.ui.screen.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tcm.clinical.data.remote.dto.Patient
import com.tcm.clinical.data.repository.PatientRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel(
    private val repository: PatientRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Initial)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _patients = MutableStateFlow<List<Patient>>(emptyList())
    val patients: StateFlow<List<Patient>> = _patients.asStateFlow()

    fun searchPatients(query: String) {
        if (query.isBlank()) {
            _patients.value = emptyList()
            return
        }

        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            repository.searchPatients(query)
                .onSuccess { patientList ->
                    _patients.value = patientList
                    _uiState.value = SearchUiState.Success
                }
                .onFailure { error ->
                    _uiState.value = SearchUiState.Error(error.message ?: "搜索失败")
                }
        }
    }

    fun getPatientsByDate(startDate: String?, endDate: String?) {
        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            repository.getPatientsByDate(startDate, endDate)
                .onSuccess { patientList ->
                    _patients.value = patientList
                    _uiState.value = SearchUiState.Success
                }
                .onFailure { error ->
                    _uiState.value = SearchUiState.Error(error.message ?: "获取患者列表失败")
                }
        }
    }
}

sealed class SearchUiState {
    object Initial : SearchUiState()
    object Loading : SearchUiState()
    object Success : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}
