package com.example.pawmate.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmate.data.model.Animal
import com.example.pawmate.data.repository.AnimalRepository
import com.example.pawmate.data.repository.StorageRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnimalUiState(
    val isLoading: Boolean = false,
    val animals: List<Animal> = emptyList(),
    val myAnimals: List<Animal> = emptyList(),
    val selectedAnimal: Animal? = null,
    val imageUrls: Map<String, String> = emptyMap(),
    val searchQuery: String = "",
    val selectedSpecies: String = "all",
    val error: String? = null,
    val message: String? = null
) {

    // Filter dan pencarian katalog
    val filteredAnimals: List<Animal>
        get() = animals.filter { animal ->

            val matchesSpecies =
                selectedSpecies == "all" ||
                        animal.species == selectedSpecies

            val matchesSearch =
                animal.name.contains(
                    searchQuery,
                    ignoreCase = true
                ) ||
                        animal.breed.orEmpty().contains(
                            searchQuery,
                            ignoreCase = true
                        ) ||
                        animal.location.contains(
                            searchQuery,
                            ignoreCase = true
                        )

            matchesSpecies && matchesSearch
        }
}

class AnimalViewModel : ViewModel() {

    private val animalRepository = AnimalRepository()
    private val storageRepository = StorageRepository()

    // State internal ViewModel
    private val _uiState =
        MutableStateFlow(AnimalUiState())

    // State yang dapat diamati oleh UI
    val uiState: StateFlow<AnimalUiState> =
        _uiState.asStateFlow()

    // READ: daftar hewan tersedia
    fun loadAnimals() {
        execute {
            val animals =
                animalRepository.getAvailableAnimals()

            _uiState.update {
                it.copy(animals = animals)
            }

            loadImageUrls(animals)
        }
    }

    // READ: daftar hewan milik relawan
    fun loadMyAnimals() {
        execute {
            refreshMyAnimals()
        }
    }

    // READ: detail hewan
    fun loadAnimalDetail(animalId: String) {
        execute {
            _uiState.update {
                it.copy(selectedAnimal = null)
            }

            val animal =
                animalRepository.getAnimalById(animalId)

            _uiState.update {
                it.copy(selectedAnimal = animal)
            }

            loadImageUrls(listOf(animal))
        }
    }

    // Pencarian hewan
    fun setSearchQuery(query: String) {
        _uiState.update {
            it.copy(searchQuery = query)
        }
    }

    // Filter kategori hewan
    fun setSpecies(species: String) {
        _uiState.update {
            it.copy(selectedSpecies = species)
        }
    }

    // CREATE: menambahkan informasi hewan
    fun addAnimal(
        name: String,
        species: String,
        breed: String?,
        ageMonths: Int,
        gender: String,
        location: String,
        description: String,
        imageBytes: ByteArray,
        mimeType: String
    ) {

        if (
            name.isBlank() ||
            location.isBlank() ||
            description.isBlank() ||
            ageMonths < 0 ||
            species !in listOf("cat", "dog", "other") ||
            gender !in listOf("male", "female") ||
            imageBytes.isEmpty()
        ) {
            showError("Lengkapi seluruh data dan foto hewan")
            return
        }

        execute {

            // Upload foto ke Supabase Storage
            val photoPath =
                storageRepository.uploadImage(
                    bucket = StorageRepository.ANIMAL_IMAGES,
                    imageBytes = imageBytes,
                    mimeType = mimeType
                )

            // Simpan informasi hewan ke database
            val animal = try {
                animalRepository.addAnimal(
                    name = name.trim(),
                    species = species,
                    breed = breed?.trim()?.ifBlank { null },
                    ageMonths = ageMonths,
                    gender = gender,
                    location = location.trim(),
                    description = description.trim(),
                    photoPath = photoPath
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                // Mencoba membersihkan foto yang tidak terpakai
                deleteUnusedPhoto(photoPath)
                throw e
            }

            _uiState.update {
                it.copy(
                    myAnimals =
                        listOf(animal) +
                                it.myAnimals.filter { item ->
                                    item.id != animal.id
                                },

                    animals = if (animal.status == "available") {
                        listOf(animal) +
                                it.animals.filter { item ->
                                    item.id != animal.id
                                }
                    } else {
                        it.animals
                    }
                )
            }

            loadImageUrls(listOf(animal))

            _uiState.update {
                it.copy(
                    message = "Hewan berhasil ditambahkan"
                )
            }
        }
    }

    // UPDATE: memperbarui informasi hewan
    fun updateAnimal(
        animalId: String,
        name: String,
        species: String,
        breed: String?,
        ageMonths: Int,
        gender: String,
        location: String,
        description: String,
        imageBytes: ByteArray? = null,
        mimeType: String = "image/jpeg"
    ) {

        if (
            name.isBlank() ||
            location.isBlank() ||
            description.isBlank() ||
            ageMonths < 0 ||
            species !in listOf("cat", "dog", "other") ||
            gender !in listOf("male", "female")
        ) {
            showError("Lengkapi seluruh data hewan")
            return
        }

        execute {

            val oldAnimal =
                animalRepository.getAnimalById(animalId)

            val photoPath = if (imageBytes != null) {
                storageRepository.uploadImage(
                    bucket = StorageRepository.ANIMAL_IMAGES,
                    imageBytes = imageBytes,
                    mimeType = mimeType
                )
            } else {
                oldAnimal.photoPath
            }

            val updatedAnimal = try {

                animalRepository.updateAnimal(
                    animalId = animalId,
                    name = name.trim(),
                    species = species,
                    breed = breed?.trim()?.ifBlank { null },
                    ageMonths = ageMonths,
                    gender = gender,
                    location = location.trim(),
                    description = description.trim(),
                    photoPath = photoPath
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                if (photoPath != oldAnimal.photoPath) {
                    deleteUnusedPhoto(photoPath)
                }

                throw e
            }

            if (oldAnimal.photoPath != photoPath) {
                deleteUnusedPhoto(oldAnimal.photoPath)
            }

            _uiState.update { state ->
                state.copy(

                    selectedAnimal = updatedAnimal,

                    myAnimals = state.myAnimals.map {
                        if (it.id == animalId) {
                            updatedAnimal
                        } else {
                            it
                        }
                    },

                    animals = state.animals.map {
                        if (it.id == animalId) {
                            updatedAnimal
                        } else {
                            it
                        }
                    }
                )
            }

            loadImageUrls(listOf(updatedAnimal))

            _uiState.update {
                it.copy(
                    message = "Data hewan berhasil diperbarui"
                )
            }
        }
    }

    // DELETE: menghapus informasi hewan
    fun deleteAnimal(animalId: String) {
        execute {

            val animal =
                animalRepository.getAnimalById(animalId)

            animalRepository.deleteAnimal(animalId)

            deleteUnusedPhoto(animal.photoPath)

            _uiState.update { state ->
                state.copy(

                    animals = state.animals.filter {
                        it.id != animalId
                    },

                    myAnimals = state.myAnimals.filter {
                        it.id != animalId
                    },

                    selectedAnimal =
                        if (state.selectedAnimal?.id == animalId) {
                            null
                        } else {
                            state.selectedAnimal
                        },

                    imageUrls = state.imageUrls - animalId,

                    message = "Hewan berhasil dihapus"
                )
            }
        }
    }

    // Refresh daftar hewan milik relawan
    private suspend fun refreshMyAnimals() {

        val animals =
            animalRepository.getMyAnimals()

        _uiState.update {
            it.copy(myAnimals = animals)
        }

        loadImageUrls(animals)
    }

    // Mengambil Signed URL gambar
    private suspend fun loadImageUrls(
        animals: List<Animal>
    ) {

        val urls =
            _uiState.value.imageUrls.toMutableMap()

        animals.forEach { animal ->

            try {
                urls[animal.id] =
                    storageRepository.getImageUrl(
                        bucket = StorageRepository.ANIMAL_IMAGES,
                        path = animal.photoPath
                    )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                urls.remove(animal.id)
            }
        }

        _uiState.update {
            it.copy(imageUrls = urls)
        }
    }

    // Menghapus foto yang tidak digunakan
    private suspend fun deleteUnusedPhoto(
        path: String
    ) {

        try {

            storageRepository.deleteImage(
                bucket = StorageRepository.ANIMAL_IMAGES,
                path = path
            )

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {

            // Penghapusan mengikuti kebijakan RLS
        }
    }

    // Menampilkan pesan error
    private fun showError(message: String) {
        _uiState.update {
            it.copy(
                error = message,
                message = null
            )
        }
    }

    // Menghapus pesan notifikasi
    fun clearMessage() {
        _uiState.update {
            it.copy(
                error = null,
                message = null
            )
        }
    }

    // Menangani loading dan error
    private fun execute(
        action: suspend () -> Unit
    ) {

        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                isLoading = true,
                error = null,
                message = null
            )
        }

        viewModelScope.launch {

            try {

                action()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                showError(
                    "Proses gagal. Periksa data dan koneksi, lalu coba lagi."
                )

            } finally {

                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }
}