package com.example.pawmate.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.pawmate.data.remote.SupabaseClient

// ---------- State ----------
data class ReportFormState(
    val animalType: String = "Kucing",
    val description: String = "",
    val location: String = "",
    val photoUri: String? = null,
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

data class ReportListState(
    val reports: List<AnimalReport> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class ReportDetailState(
    val report: AnimalReport? = null,
    val isLoading: Boolean = false,
    val isDeleted: Boolean = false,
    val error: String? = null
)

// ---------- Event ----------
sealed interface ReportFormEvent {
    data class AnimalTypeChanged(val value: String) : ReportFormEvent
    data class DescriptionChanged(val value: String) : ReportFormEvent
    data class LocationChanged(val value: String) : ReportFormEvent
    class PhotoSelected(val uri: String, val bytes: ByteArray) : ReportFormEvent
    object PhotoRemoved : ReportFormEvent
    object Submit : ReportFormEvent
    object Reset : ReportFormEvent
}

class ReportViewModel(
    private val repository: ReportRepository = ReportRepository(SupabaseClient.client)
) : ViewModel() {

    private val maxPhotoBytes = 5 * 1024 * 1024
    private var photoBytes: ByteArray? = null

    private val _form = MutableStateFlow(ReportFormState())
    val form: StateFlow<ReportFormState> = _form.asStateFlow()

    private val _list = MutableStateFlow(ReportListState())
    val list: StateFlow<ReportListState> = _list.asStateFlow()

    private val _detail = MutableStateFlow(ReportDetailState())
    val detail: StateFlow<ReportDetailState> = _detail.asStateFlow()

    fun currentUserId() = repository.currentUserId()

    // ---------- Form ----------
    fun onFormEvent(event: ReportFormEvent) {
        when (event) {
            is ReportFormEvent.AnimalTypeChanged ->
                _form.update { it.copy(animalType = event.value, error = null) }
            is ReportFormEvent.DescriptionChanged ->
                _form.update { it.copy(description = event.value, error = null) }
            is ReportFormEvent.LocationChanged ->
                _form.update { it.copy(location = event.value, error = null) }
            is ReportFormEvent.PhotoSelected -> onPhotoSelected(event)
            ReportFormEvent.PhotoRemoved -> {
                photoBytes = null
                _form.update { it.copy(photoUri = null) }
            }
            ReportFormEvent.Submit -> submit()
            ReportFormEvent.Reset -> {
                photoBytes = null
                _form.value = ReportFormState()
            }
        }
    }

    private fun onPhotoSelected(event: ReportFormEvent.PhotoSelected) {
        val b = event.bytes
        val isJpg = b.size > 2 && b[0] == 0xFF.toByte() && b[1] == 0xD8.toByte()
        val isPng = b.size > 4 && b[0] == 0x89.toByte() && b[1] == 0x50.toByte()
        when {
            b.size > maxPhotoBytes ->
                _form.update { it.copy(error = "Ukuran foto maksimal 5 MB") }
            !isJpg && !isPng ->
                _form.update { it.copy(error = "Format foto harus JPG atau PNG") }
            else -> {
                photoBytes = b
                _form.update { it.copy(photoUri = event.uri, error = null) }
            }
        }
    }

    private fun submit() {
        val s = _form.value
        if (s.animalType.isBlank() || s.description.isBlank() || s.location.isBlank()) {
            _form.update { it.copy(error = "Jenis hewan, deskripsi, dan lokasi wajib diisi") }
            return
        }
        viewModelScope.launch {
            _form.update { it.copy(isSubmitting = true, error = null) }
            repository.createReport(s.animalType, s.description.trim(), s.location.trim(), photoBytes)
                .onSuccess {
                    _form.update { it.copy(isSubmitting = false, isSuccess = true) }
                    loadReports()
                }
                .onFailure { e ->
                    _form.update { it.copy(isSubmitting = false, error = e.message ?: "Gagal mengirim laporan") }
                }
        }
    }

    // ---------- List ----------
    fun loadReports() {
        viewModelScope.launch {
            _list.update { it.copy(isLoading = true, error = null) }
            repository.getMyReports()
                .onSuccess { data -> _list.update { it.copy(reports = data, isLoading = false) } }
                .onFailure { e -> _list.update { it.copy(isLoading = false, error = e.message ?: "Gagal memuat laporan") } }
        }
    }

    // ---------- Detail ----------
    fun loadDetail(id: String) {
        viewModelScope.launch {
            _detail.value = ReportDetailState(isLoading = true)
            repository.getReportById(id)
                .onSuccess { r -> _detail.value = ReportDetailState(report = r) }
                .onFailure { e -> _detail.value = ReportDetailState(error = e.message ?: "Gagal memuat detail") }
        }
    }

    fun updateStatus(id: String, status: String) {
        viewModelScope.launch {
            repository.updateStatus(id, status)
                .onSuccess {
                    loadDetail(id)
                    loadReports()
                }
                .onFailure { e -> _detail.update { it.copy(error = e.message ?: "Gagal update status") } }
        }
    }

    fun deleteReport(id: String) {
        viewModelScope.launch {
            repository.deleteReport(id)
                .onSuccess {
                    _detail.update { it.copy(isDeleted = true) }
                    loadReports()
                }
                .onFailure { e -> _detail.update { it.copy(error = e.message ?: "Gagal menghapus laporan") } }
        }
    }

    fun clearDetail() { _detail.value = ReportDetailState() }
}