package com.example.pawmate.navigation

import com.example.pawmate.ui.adopter.AdoptionDetailScreen
import com.example.pawmate.ui.adopter.MyAdoptionsScreen
import com.example.pawmate.ui.adopter.AdoptionFormScreen
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pawmate.data.model.Profile
import com.example.pawmate.ui.adopter.AdopterHomeScreen
import com.example.pawmate.ui.adopter.AnimalCatalogScreen
import com.example.pawmate.ui.adopter.AnimalDetailScreen
import com.example.pawmate.ui.auth.WelcomeScreen
import com.example.pawmate.ui.auth.LoginScreen
import com.example.pawmate.ui.auth.RegisterScreen
import com.example.pawmate.ui.components.PawLoading
import com.example.pawmate.ui.profile.ProfileScreen
import com.example.pawmate.ui.volunteer.VolunteerDashboardScreen
import com.example.pawmate.ui.volunteer.ManageAnimalScreen
import com.example.pawmate.ui.volunteer.AddAnimalScreen
import com.example.pawmate.ui.theme.PawBackground
import com.example.pawmate.viewmodel.AuthViewModel

@Composable
fun PawNavigation(
    authViewModel: AuthViewModel = viewModel()
) {

    val context = LocalContext.current

    val preferences = remember(context) {

        context.getSharedPreferences(
            "pawmate_preferences",
            Context.MODE_PRIVATE
        )
    }

    val state = authViewModel.uiState

    val profile = state.profile

    var sessionChecked by rememberSaveable {

        mutableStateOf(!state.isLoading)
    }

    LaunchedEffect(state.isLoading) {

        if (!state.isLoading) {

            sessionChecked = true
        }
    }

    when {

        // PEMERIKSAAN SESI

        !sessionChecked -> {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PawBackground),

                contentAlignment =
                    Alignment.Center
            ) {

                PawLoading(
                    message = "Memeriksa sesi..."
                )
            }
        }

        // PENGGUNA SUDAH LOGIN

        state.isLoggedIn && profile != null -> {

            key(profile.id, profile.activeRole) {

                AuthenticatedNavigation(
                    profile = profile,

                    authViewModel = authViewModel
                )
            }
        }

        // PENGGUNA BELUM LOGIN

        else -> {

            val navController =
                rememberNavController()

            val welcomeCompleted = remember {

                preferences.getBoolean(
                    "welcome_completed",
                    false
                )
            }

            NavHost(
                navController = navController,

                startDestination =
                    if (welcomeCompleted) {

                        "login"

                    } else {

                        "welcome"
                    }
            ) {

                // WELCOME SCREEN

                composable("welcome") {

                    WelcomeScreen(
                        onGetStarted = {

                            preferences.edit()
                                .putBoolean(
                                    "welcome_completed",
                                    true
                                )
                                .apply()

                            navController.navigate("login") {

                                popUpTo("welcome") {

                                    inclusive = true
                                }
                            }
                        }
                    )
                }

                // LOGIN SCREEN

                composable("login") {

                    LoginScreen(
                        authViewModel = authViewModel,

                        onRegisterClick = {

                            authViewModel.clearMessage()

                            navController.navigate(
                                "register"
                            ) {

                                launchSingleTop = true
                            }
                        }
                    )
                }

                // REGISTER SCREEN

                composable("register") {

                    RegisterScreen(
                        authViewModel = authViewModel,

                        onLoginClick = {

                            authViewModel.clearMessage()

                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}

// NAVIGASI SETELAH LOGIN

@Composable
private fun AuthenticatedNavigation(
    profile: Profile,
    authViewModel: AuthViewModel
) {

    val navController =
        rememberNavController()

    val isVolunteer =
        profile.activeRole == "volunteer"

    val startDestination =
        if (isVolunteer) {

            "volunteer_home"

        } else {

            "adopter_home"
        }

    // Kembali ke halaman utama sesuai role

    val goHome: () -> Unit = {

        navController.popBackStack(
            startDestination,
            inclusive = false
        )

        Unit
    }

    // Membuka profil

    val goProfile: () -> Unit = {

        authViewModel.clearMessage()

        navController.navigate("profile") {

            launchSingleTop = true
        }
    }

    // Membuka halaman Adopsi Saya

    val goAdoptions: () -> Unit = {

        navController.navigate("my_adoptions") {

            popUpTo("adopter_home") {
                inclusive = false
            }

            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,

        startDestination = startDestination
    ) {

        // =====================================
        // NAVIGASI ADOPTER
        // =====================================

        if (!isVolunteer) {

            // BERANDA ADOPTER

            composable("adopter_home") {

                AdopterHomeScreen(
                    profile = profile,

                    onCatalogClick = { species ->

                        navController.navigate(
                            "catalog/$species"
                        ) {

                            launchSingleTop = true
                        }
                    },

                    onAnimalClick = { animalId ->

                        navController.navigate(
                            "animal_detail/$animalId"
                        ) {

                            launchSingleTop = true
                        }
                    },

                    onProfileClick = goProfile,
                    onAdoptionClick = goAdoptions
                )
            }

            // KATALOG HEWAN

            composable(
                "catalog/{species}"
            ) { entry ->

                val species = entry.arguments
                    ?.getString("species")
                    ?: "all"

                AnimalCatalogScreen(
                    initialSpecies = species,

                    onBack = {

                        navController.popBackStack()
                    },

                    onAnimalClick = { animalId ->

                        navController.navigate(
                            "animal_detail/$animalId"
                        ) {

                            launchSingleTop = true
                        }
                    },

                    onProfileClick = goProfile,
                    onAdoptionClick = goAdoptions,
                    onHomeClick = goHome
                )
            }


            // DETAIL HEWAN

            composable(
                "animal_detail/{animalId}"
            ) { entry ->

                val animalId = entry.arguments
                    ?.getString("animalId")
                    .orEmpty()

                AnimalDetailScreen(
                    animalId = animalId,

                    onBack = {
                        navController.popBackStack()
                    },

                    onAdoptionClick = { selectedAnimalId ->
                        navController.navigate(
                            "adoption_form/$selectedAnimalId"
                        ) {
                            launchSingleTop = true
                        }
                    }
                )
            }


            // FORMULIR PENGAJUAN ADOPSI

            composable(
                "adoption_form/{animalId}"
            ) { entry ->

                val animalId = entry.arguments
                    ?.getString("animalId")
                    .orEmpty()

                AdoptionFormScreen(
                    animalId = animalId,

                    onBack = {
                        navController.popBackStack()
                    },

                    onSubmitted = goAdoptions
                )
            }




        // ADOPSI SAYA

            composable("my_adoptions") {

                MyAdoptionsScreen(

                    onFindAnimal = {

                        navController.navigate("catalog/all") {

                            launchSingleTop = true
                        }
                    },

                    onRequestClick = { requestId ->

                        navController.navigate(
                            "adoption_detail/$requestId"
                        ) {

                            launchSingleTop = true
                        }
                    },

                    onHomeClick = goHome,

                    onProfileClick = goProfile
                )
            }

            // DETAIL PENGAJUAN ADOPSI

            composable(
                "adoption_detail/{requestId}"
            ) { entry ->

                val requestId = entry.arguments
                    ?.getString("requestId")
                    .orEmpty()

                AdoptionDetailScreen(

                    requestId = requestId,

                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

        }


        // =====================================
        // NAVIGASI RELAWAN
        // =====================================

        if (isVolunteer) {

            // DASHBOARD RELAWAN

            composable("volunteer_home") {

                VolunteerDashboardScreen(
                    profile = profile,

                    onAddAnimal = {

                        navController.navigate(
                            "add_animal"
                        ) {

                            launchSingleTop = true
                        }
                    },

                    onManageAnimals = {

                        navController.navigate(
                            "manage_animals"
                        ) {

                            launchSingleTop = true
                        }
                    },

                    onProfileClick = goProfile
                )
            }

            // KELOLA HEWAN

            composable("manage_animals") {

                ManageAnimalScreen(
                    onHomeClick = goHome,

                    onAddAnimal = {

                        navController.navigate(
                            "add_animal"
                        ) {

                            launchSingleTop = true
                        }
                    },

                    onEditAnimal = { animalId ->

                        navController.navigate(
                            "edit_animal/$animalId"
                        ) {

                            launchSingleTop = true
                        }
                    },

                    onProfileClick = goProfile
                )
            }

            // TAMBAH HEWAN

            composable("add_animal") {

                AddAnimalScreen(
                    ownerId = profile.id,

                    animalId = null,

                    onBack = {

                        navController.popBackStack()
                    },

                    onSaved = {

                        navController.popBackStack()
                    }
                )
            }

            // EDIT HEWAN

            composable(
                "edit_animal/{animalId}"
            ) { entry ->

                val animalId = entry.arguments
                    ?.getString("animalId")
                    .orEmpty()

                AddAnimalScreen(
                    ownerId = profile.id,

                    animalId = animalId,

                    onBack = {

                        navController.popBackStack()
                    },

                    onSaved = {

                        navController.popBackStack()
                    }
                )
            }
        }


        // =====================================
        // PROFIL UNTUK KEDUA ROLE
        // =====================================

        composable("profile") {

            ProfileScreen(
                profile = profile,

                authViewModel = authViewModel,

                onHomeClick = goHome,

                onAdoptionClick = if (isVolunteer) {
                    null
                } else {
                    goAdoptions
                }
            )
        }
    }
}
