
package com.example.pawmate.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmate.data.model.AdoptionRequest
import com.example.pawmate.data.model.Animal
import com.example.pawmate.data.repository.AdoptionRepository
import com.example.pawmate.data.repository.AnimalRepository
import com.example.pawmate.data.repository.StorageRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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

    private val _uiState = MutableStateFlow(AdoptionUiState())

    val uiState: StateFlow<AdoptionUiState> =
        _uiState.asStateFlow()

    private var state: AdoptionUiState
        get() = _uiState.value
        set(value) {
            _uiState.value = value
        }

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
            state = state.copy(selectedRequest = null)

            val request =
                adoptionRepository.getRequestById(requestId)

            state = state.copy(
                selectedRequest = request
            )

            loadAnimalData(listOf(request))
        }
    }

    // Filter status pengajuan
    fun setStatus(status: String) {
        state = state.copy(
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
            state = state.copy(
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

            state = state.copy(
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

            state = state.copy(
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
            state = state.copy(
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

            state = state.copy(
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

            state = state.copy(
                message = "Pengajuan adopsi berhasil dibatalkan"
            )
        }
    }

    // Memperbarui daftar pengajuan Adopter
    private suspend fun refreshMyRequests() {
        val requests = adoptionRepository.getMyRequests()

        state = state.copy(
            myRequests = requests
        )

        loadAnimalData(requests)
    }

    // Memperbarui daftar pengajuan Relawan
    private suspend fun refreshIncomingRequests() {
        val requests =
            adoptionRepository.getIncomingRequests()

        state = state.copy(
            incomingRequests = requests
        )

        loadAnimalData(requests)
    }

    // Memperbarui detail pengajuan
    private suspend fun refreshSelectedRequest(
        requestId: String
    ) {
        if (state.selectedRequest?.id == requestId) {
            val request =
                adoptionRepository.getRequestById(requestId)

            state = state.copy(
                selectedRequest = request
            )
        }
    }

    // Mengambil informasi dan foto hewan
    private suspend fun loadAnimalData(
        requests: List<AdoptionRequest>
    ) {
        val animals = state.animals.toMutableMap()
        val urls = state.imageUrls.toMutableMap()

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

        state = state.copy(
            animals = animals,
            imageUrls = urls
        )
    }

    // Menghapus pesan notifikasi
    fun clearMessage() {
        state = state.copy(
            error = null,
            message = null
        )
    }

    // Menangani loading dan error
    private fun execute(
        action: suspend () -> Unit
    ) {
        if (state.isLoading) return

        state = state.copy(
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
                state = state.copy(
                    error = "Proses gagal. Muat ulang data dan periksa koneksi."
                )
            } finally {
                state = state.copy(
                    isLoading = false
                )
            }
        }
    }
}