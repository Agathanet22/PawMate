package com.example.pawmate.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmate.data.model.StrayReport
import com.example.pawmate.data.repository.ReportRepository
import com.example.pawmate.data.repository.StorageRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class ReportUiState(
    val isLoading: Boolean = false,
    val myReports: List<StrayReport> = emptyList(),
    val incomingReports: List<StrayReport> = emptyList(),
    val handledReports: List<StrayReport> = emptyList(),
    val selectedReport: StrayReport? = null,
    val imageUrls: Map<String, String> = emptyMap(),
    val selectedStatus: String = "all",
    val error: String? = null,
    val message: String? = null
) {
    val filteredMyReports: List<StrayReport>
        get() = myReports.filter {
            selectedStatus == "all" ||
                    it.status == selectedStatus
        }

    val filteredVolunteerReports: List<StrayReport>
        get() = (incomingReports + handledReports)
            .distinctBy { it.id }
            .filter {
                selectedStatus == "all" ||
                        it.status == selectedStatus
            }
}

class ReportViewModel : ViewModel() {

    private val reportRepository = ReportRepository()
    private val storageRepository = StorageRepository()

    var uiState by mutableStateOf(ReportUiState())
        private set

    // Menampilkan laporan milik Adopter
    fun loadMyReports() {
        execute {
            refreshMyReports()
        }
    }

    // Menampilkan laporan untuk Relawan
    fun loadVolunteerReports() {
        execute {
            refreshVolunteerReports()
        }
    }

    // Menampilkan detail laporan
    fun loadReportDetail(reportId: String) {
        execute {
            uiState = uiState.copy(
                selectedReport = null
            )

            val report =
                reportRepository.getReportById(reportId)

            uiState = uiState.copy(
                selectedReport = report
            )

            loadImageUrls(listOf(report))
        }
    }

    // Filter status laporan
    fun setStatus(status: String) {
        uiState = uiState.copy(
            selectedStatus = status
        )
    }

    // Mengirim laporan hewan terlantar
    fun submitReport(
        species: String,
        description: String,
        location: String,
        imageBytes: ByteArray? = null,
        mimeType: String = "image/jpeg"
    ) {
        val validationError = when {
            species !in listOf("cat", "dog", "other") ->
                "Jenis hewan wajib dipilih"

            description.isBlank() ->
                "Deskripsi wajib diisi"

            location.isBlank() ->
                "Lokasi wajib diisi"

            else -> null
        }

        if (validationError != null) {
            uiState = uiState.copy(
                error = validationError,
                message = null
            )
            return
        }

        execute {
            // Upload foto jika pengguna memilih gambar
            val photoPath = if (imageBytes != null) {
                storageRepository.uploadImage(
                    bucket = StorageRepository.REPORT_IMAGES,
                    imageBytes = imageBytes,
                    mimeType = mimeType
                )
            } else {
                null
            }

            reportRepository.submitReport(
                species = species,
                description = description,
                location = location,
                photoPath = photoPath
            )

            refreshMyReports()

            uiState = uiState.copy(
                message = "Laporan berhasil dikirim"
            )
        }
    }

    // Menandai laporan sudah ditangani
    fun handleReport(reportId: String) {
        execute {
            reportRepository.handleReport(reportId)

            refreshVolunteerReports()

            if (uiState.selectedReport?.id == reportId) {
                val report =
                    reportRepository.getReportById(reportId)

                uiState = uiState.copy(
                    selectedReport = report
                )

                loadImageUrls(listOf(report))
            }

            uiState = uiState.copy(
                message = "Laporan berhasil ditangani"
            )
        }
    }

    // Memperbarui daftar laporan Adopter
    private suspend fun refreshMyReports() {
        val reports = reportRepository.getMyReports()

        uiState = uiState.copy(
            myReports = reports
        )

        loadImageUrls(reports)
    }

    // Memperbarui daftar laporan Relawan
    private suspend fun refreshVolunteerReports() {
        val incomingReports =
            reportRepository.getIncomingReports()

        val handledReports =
            reportRepository.getHandledReports()

        uiState = uiState.copy(
            incomingReports = incomingReports,
            handledReports = handledReports
        )

        loadImageUrls(
            incomingReports + handledReports
        )
    }

    // Mengambil signed URL foto laporan
    private suspend fun loadImageUrls(
        reports: List<StrayReport>
    ) {
        val urls = uiState.imageUrls.toMutableMap()

        reports.forEach { report ->
            urls.remove(report.id)

            val photoPath = report.photoPath

            if (photoPath != null) {
                try {
                    urls[report.id] =
                        storageRepository.getImageUrl(
                            bucket = StorageRepository.REPORT_IMAGES,
                            path = photoPath
                        )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    urls.remove(report.id)
                }
            }
        }

        uiState = uiState.copy(
            imageUrls = urls
        )
    }

    // Menghapus pesan notifikasi
    fun clearMessage() {
        uiState = uiState.copy(
            error = null,
            message = null
        )
    }

    // Menangani loading dan error
    private fun execute(
        action: suspend () -> Unit
    ) {
        if (uiState.isLoading) return

        uiState = uiState.copy(
            isLoading = true,
            error = null,
            message = null
        )

        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiState = uiState.copy(
                    error = "Proses gagal. Periksa koneksi dan muat ulang data."
                )
            } finally {
                uiState = uiState.copy(
                    isLoading = false
                )
            }
        }
    }
}