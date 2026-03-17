package com.tcm.clinical

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.tcm.clinical.data.api.ApiRuntimeConfig
import com.tcm.clinical.data.repository.LocalAuthRepository
import com.tcm.clinical.ui.screen.auth.AuthScreen
import com.tcm.clinical.ui.screen.home.HomeScreen
import com.tcm.clinical.ui.screen.patients.PatientListScreen
import com.tcm.clinical.ui.screen.prescription.PrescriptionImportData
import com.tcm.clinical.ui.screen.prescription.PrescriptionRecognitionScreen
import com.tcm.clinical.ui.theme.TcmTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ApiRuntimeConfig.initialize(applicationContext)
        setContent {
            TcmTheme {
                val context = LocalContext.current.applicationContext
                val authRepository = remember { LocalAuthRepository(context) }
                val isLoggedIn by authRepository.isLoggedIn
                    .collectAsState(initial = null)
                var currentScreen by remember { mutableStateOf("auth") }
                var importedPrescriptionData by remember { mutableStateOf<PrescriptionImportData?>(null) }
                val scope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    authRepository.hydrateSession()
                }

                LaunchedEffect(isLoggedIn) {
                    currentScreen = if (isLoggedIn == true) {
                        if (currentScreen == "patients") "patients" else "home"
                    } else {
                        "auth"
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (isLoggedIn) {
                        null -> {
                            Box(modifier = Modifier.fillMaxSize()) {
                                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                            }
                        }
                        false -> {
                            AuthScreen(
                                onLogin = { username, password -> authRepository.login(username, password) },
                                onRegister = { username, password -> authRepository.register(username, password) }
                            )
                        }
                        true -> when (currentScreen) {
                            "patients" -> PatientListScreen(
                                onBack = { currentScreen = "home" }
                            )
                            "prescription" -> PrescriptionRecognitionScreen(
                                onBack = { currentScreen = "home" },
                                onApplyToHome = { importedPrescriptionData = it }
                            )
                            else -> HomeScreen(
                                onNavigateToPatients = { currentScreen = "patients" },
                                onNavigateToPrescriptionRecognition = { currentScreen = "prescription" },
                                importedPrescriptionData = importedPrescriptionData,
                                onImportedPrescriptionConsumed = { importedPrescriptionData = null },
                                onLogout = {
                                    scope.launch {
                                        authRepository.logout()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
