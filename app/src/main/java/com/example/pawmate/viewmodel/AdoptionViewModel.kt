package com.example.pawmate.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmate.data.model.AdoptionRequest
import com.example.pawmate.data.model.Animal
import com.example.pawmate.data.repository.AdoptionRepository
import com.example.pawmate.data.repository.AnimalRepository
import com.example.pawmate.data.repository.StorageRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class AdoptionUiState(
    val isLoading: Boolean = false,
    val myRequests: List<AdoptionRequest> = emptyList(),
    val incomingRequests: List<AdoptionRequest> = emptyList(),
    val selectedRequest: AdoptionRequest? = null,
    val animals: Map<String, Animal> = emptyMap(),
    val imageUrls: Map<String, String> = emptyMap(),
    val selectedStatus: String = "all",
    val error: String? = null,
    val message: String? = null
) {
    val filteredMyRequests: List<AdoptionRequest>
        get() = myRequests.filter {
            selectedStatus == "all" ||
                    it.status == selectedStatus
        }

    val filteredIncomingRequests: List<AdoptionRequest>
        get() = incomingRequests.filter {
            selectedStatus == "all" ||
                    it.status == selectedStatus
        }
}

class AdoptionViewModel : ViewModel() {

    private val adoptionRepository = AdoptionRepository()
    private val animalRepository = AnimalRepository()
    private val storageRepository = StorageRepository()

    var uiState by mutableStateOf(AdoptionUiState())
        private set

    // Menampilkan pengajuan milik Adopter
    fun loadMyRequests() {
        execute {
            refreshMyRequests()
        }
    }

    // Menampilkan pengajuan masuk Relawan
    fun loadIncomingRequests() {
        execute {
            refreshIncomingRequests()
        }
    }

    // Menampilkan detail pengajuan
    fun loadRequestDetail(requestId: String) {
        execute {
            uiState = uiState.copy(selectedRequest = null)

            val request =
                adoptionRepository.getRequestById(requestId)

            uiState = uiState.copy(
                selectedRequest = request
            )

            loadAnimalData(listOf(request))
        }
    }

    // Filter status pengajuan
    fun setStatus(status: String) {
        uiState = uiState.copy(
            selectedStatus = status
        )
    }

    // Mengajukan adopsi
    fun submitAdoption(
        animalId: String,
        reason: String,
        experience: String
    ) {
        val validationError = when {
            reason.trim().length < 20 ->
                "Alasan adopsi minimal 20 karakter"

            experience.isBlank() ->
                "Pengalaman wajib diisi"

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
            adoptionRepository.submitAdoption(
                animalId,
                reason,
                experience
            )

            refreshMyRequests()

            uiState = uiState.copy(
                message = "Pengajuan adopsi berhasil dikirim"
            )
        }
    }

    // Menyetujui pengajuan
    fun approveAdoption(requestId: String) {
        execute {
            adoptionRepository.approveAdoption(requestId)

            refreshIncomingRequests()
            refreshSelectedRequest(requestId)

            uiState = uiState.copy(
                message = "Pengajuan adopsi berhasil disetujui"
            )
        }
    }

    // Menolak pengajuan
    fun rejectAdoption(
        requestId: String,
        rejectionReason: String
    ) {
        if (rejectionReason.isBlank()) {
            uiState = uiState.copy(
                error = "Alasan penolakan wajib diisi",
                message = null
            )
            return
        }

        execute {
            adoptionRepository.rejectAdoption(
                requestId,
                rejectionReason
            )

            refreshIncomingRequests()
            refreshSelectedRequest(requestId)

            uiState = uiState.copy(
                message = "Pengajuan adopsi berhasil ditolak"
            )
        }
    }

    // Membatalkan pengajuan
    fun cancelAdoption(requestId: String) {
        execute {
            adoptionRepository.cancelAdoption(requestId)

            refreshMyRequests()
            refreshSelectedRequest(requestId)

            uiState = uiState.copy(
                message = "Pengajuan adopsi berhasil dibatalkan"
            )
        }
    }

    // Memperbarui daftar pengajuan Adopter
    private suspend fun refreshMyRequests() {
        val requests = adoptionRepository.getMyRequests()

        uiState = uiState.copy(
            myRequests = requests
        )

        loadAnimalData(requests)
    }

    // Memperbarui daftar pengajuan Relawan
    private suspend fun refreshIncomingRequests() {
        val requests =
            adoptionRepository.getIncomingRequests()

        uiState = uiState.copy(
            incomingRequests = requests
        )

        loadAnimalData(requests)
    }

    // Memperbarui detail pengajuan
    private suspend fun refreshSelectedRequest(
        requestId: String
    ) {
        if (uiState.selectedRequest?.id == requestId) {
            val request =
                adoptionRepository.getRequestById(requestId)

            uiState = uiState.copy(
                selectedRequest = request
            )
        }
    }

    // Mengambil informasi dan foto hewan
    private suspend fun loadAnimalData(
        requests: List<AdoptionRequest>
    ) {
        val animals = uiState.animals.toMutableMap()
        val urls = uiState.imageUrls.toMutableMap()

        val animalIds = requests
            .map { it.animalId }
            .distinct()

        animalIds.forEach { animalId ->
            try {
                val animal =
                    animalRepository.getAnimalById(animalId)

                animals[animalId] = animal

                urls.remove(animalId)

                urls[animalId] =
                    storageRepository.getImageUrl(
                        bucket = StorageRepository.ANIMAL_IMAGES,
                        path = animal.photoPath
                    )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                urls.remove(animalId)
            }
        }

        uiState = uiState.copy(
            animals = animals,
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
                    error = "Proses gagal. Muat ulang data dan periksa koneksi."
                )
            } finally {
                uiState = uiState.copy(
                    isLoading = false
                )
            }
        }
    }
}