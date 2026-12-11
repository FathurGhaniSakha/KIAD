package com.example.kiad

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kiad.data.model.Facility
import com.example.kiad.ui.admin.AdminDashboardScreen
import com.example.kiad.ui.auth.AuthViewModel
import com.example.kiad.ui.auth.LoginScreen
import com.example.kiad.ui.auth.RegisterScreen
import com.example.kiad.ui.detail.DetailFacilityScreen
import com.example.kiad.ui.home.HomeScreen
import com.example.kiad.ui.profile.ProfileScreen
import com.example.kiad.ui.saved.SavedScreen
import com.example.kiad.ui.theme.KIADTheme
import com.example.kiad.utils.LocationUtils
import kotlinx.coroutines.launch

sealed class ScreenRoute {
    object Home : ScreenRoute()
    data class Detail(val facility: Facility) : ScreenRoute()
    object Profile : ScreenRoute()
    object Login : ScreenRoute()
    object Register : ScreenRoute()
    object Admin : ScreenRoute()
    object Saved : ScreenRoute()
}

class MainActivity : ComponentActivity() {

    private var userLatState by mutableStateOf(-7.9542)
    private var userLonState by mutableStateOf(112.6143)

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { _ ->
            fetchUserLocation()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        checkAndRequestLocationPermission()

        setContent {
            KIADTheme {
                val authViewModel: AuthViewModel = viewModel()
                val currentUser by authViewModel.currentUser.collectAsState()
                var currentRoute by remember { mutableStateOf<ScreenRoute>(ScreenRoute.Home) }

                Surface(modifier = Modifier.fillMaxSize()) {
                    when (val route = currentRoute) {
                        is ScreenRoute.Home -> {
                            // Di Home, tombol Back fisik akan menjalankan perilaku default (keluar dari app)
                            HomeScreen(
                                userLat = userLatState,
                                userLon = userLonState,
                                currentUser = currentUser,
                                onRefreshLocation = { fetchUserLocation() },
                                onFacilityClick = { facility ->
                                    currentRoute = ScreenRoute.Detail(facility)
                                },
                                onProfileClick = {
                                    if (currentUser != null) {
                                        currentRoute = ScreenRoute.Profile
                                    } else {
                                        currentRoute = ScreenRoute.Login
                                    }
                                },
                                onSavedClick = {
                                    currentRoute = ScreenRoute.Saved
                                }
                            )
                        }

                        is ScreenRoute.Detail -> {
                            // Tekan Back di Detail -> Kembali ke Home
                            BackHandler { currentRoute = ScreenRoute.Home }

                            DetailFacilityScreen(
                                facility = route.facility,
                                onBackClick = { currentRoute = ScreenRoute.Home }
                            )
                        }

                        is ScreenRoute.Profile -> {
                            // Tekan Back di Profil -> Kembali ke Home
                            BackHandler { currentRoute = ScreenRoute.Home }

                            ProfileScreen(
                                viewModel = authViewModel,
                                onLoggedOut = { currentRoute = ScreenRoute.Home },
                                onOpenAdmin = { currentRoute = ScreenRoute.Admin },
                                onHomeClick = { currentRoute = ScreenRoute.Home },
                                onSavedClick = { currentRoute = ScreenRoute.Saved }
                            )
                        }

                        is ScreenRoute.Saved -> {
                            BackHandler { currentRoute = ScreenRoute.Home }

                            SavedScreen(
                                onFacilityClick = { facility ->
                                    currentRoute = ScreenRoute.Detail(facility)
                                },
                                onHomeClick = { currentRoute = ScreenRoute.Home },
                                onProfileClick = {
                                    if (currentUser != null) {
                                        currentRoute = ScreenRoute.Profile
                                    } else {
                                        currentRoute = ScreenRoute.Login
                                    }
                                }
                            )
                        }

                        is ScreenRoute.Login -> {
                            // Tekan Back di Login -> Kembali ke Home
                            BackHandler { currentRoute = ScreenRoute.Home }

                            LoginScreen(
                                viewModel = authViewModel,
                                onLoginSuccess = { currentRoute = ScreenRoute.Home },
                                onNavigateToRegister = { currentRoute = ScreenRoute.Register }
                            )
                        }

                        is ScreenRoute.Register -> {
                            // Tekan Back di Register -> Kembali ke Login
                            BackHandler { currentRoute = ScreenRoute.Login }

                            RegisterScreen(
                                viewModel = authViewModel,
                                onRegisterSuccess = { currentRoute = ScreenRoute.Home },
                                onNavigateToLogin = { currentRoute = ScreenRoute.Login }
                            )
                        }

                        is ScreenRoute.Admin -> {
                            // Tekan Back di Panel Admin -> Kembali ke Profil
                            BackHandler { currentRoute = ScreenRoute.Profile }

                            AdminDashboardScreen(
                                onBackClick = { currentRoute = ScreenRoute.Profile }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun checkAndRequestLocationPermission() {
        val fineGranted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            fetchUserLocation()
        } else {
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun fetchUserLocation() {
        lifecycleScope.launch {
            val loc = LocationUtils.getCurrentOrLastLocation(this@MainActivity)
            if (loc != null) {
                userLatState = loc.latitude
                userLonState = loc.longitude
            }
        }
    }
}
