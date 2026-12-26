package bi.bss.mobile

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import bi.bss.mobile.R
import bi.bss.mobile.core.i18n.AppLocaleManager
import bi.bss.mobile.core.network.ServerWakeMonitor
import bi.bss.mobile.core.security.SessionManager
import bi.bss.mobile.feature.auth.AuthViewModel
import bi.bss.mobile.feature.auth.LoginScreen
import bi.bss.mobile.feature.auth.RegisterScreen
import bi.bss.mobile.feature.auth.RegisterViewModel
import bi.bss.mobile.feature.home.RoleShell
import bi.bss.mobile.feature.landing.LandingScreen
import bi.bss.mobile.feature.landing.LanguageScreen
import bi.bss.mobile.navigation.Routes
import bi.bss.mobile.ui.theme.BssmobileTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        sessionManager.selectedLanguage
            .takeIf { it.isNotBlank() }
            ?.let(AppLocaleManager::changerLangue)

        val authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        setContent {
            BssmobileTheme {
                val navController = rememberNavController()
                val authState by authViewModel.uiState.collectAsState()
                val slowNetwork by ServerWakeMonitor.slow.collectAsState()
                val session = sessionManager.session.value
                var selectedLanguage by remember {
                    mutableStateOf(sessionManager.selectedLanguage.ifBlank { "fr" })
                }

                val startDestination = when {
                    sessionManager.isLoggedIn() -> Routes.HOME
                    else -> Routes.LANDING
                }

                val applyLanguage: (String) -> Unit = { language ->
                    selectedLanguage = language
                    sessionManager.selectedLanguage = language
                    AppLocaleManager.changerLangue(language)
                }

                LaunchedEffect(authState.isAuthenticated) {
                    val currentRoute = navController.currentDestination?.route
                    if (authState.isAuthenticated && currentRoute != Routes.HOME) {
                        navController.navigate(Routes.HOME) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    } else if (!authState.isAuthenticated && currentRoute == Routes.HOME) {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }

                // Purge de session déclenchée par AuthInterceptor sur 401/403
                LaunchedEffect(session) {
                    if (session == null && navController.currentDestination?.route == Routes.HOME) {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }

                Column(Modifier.fillMaxSize()) {
                    if (slowNetwork) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                Text(
                                    stringResource(R.string.server_wake_notice),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 6.dp))
                            }
                        }
                    }
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(Routes.LANGUAGE) {
                            LanguageScreen(
                                selected = selectedLanguage,
                                onSelect = applyLanguage,
                                onContinue = {
                                    navController.navigate(Routes.LANDING) {
                                        popUpTo(Routes.LANGUAGE) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Routes.LANDING) {
                            LandingScreen(
                                onLogin = { navController.navigate(Routes.LOGIN) },
                                onRegister = { navController.navigate(Routes.REGISTER) },
                                selectedLanguage = selectedLanguage,
                                onLanguageSelected = applyLanguage
                            )
                        }

                        composable(Routes.LOGIN) {
                            LoginScreen(
                                state = authState,
                                selectedLanguage = selectedLanguage,
                                onLanguageSelected = applyLanguage,
                                onEmailChanged = authViewModel::onEmailChanged,
                                onPasswordChanged = authViewModel::onPasswordChanged,
                                onLogin = authViewModel::login,
                                onRegisterClick = { navController.navigate(Routes.REGISTER) }
                            )
                        }

                        composable(Routes.REGISTER) {
                            val registerViewModel: RegisterViewModel = hiltViewModel()
                            RegisterScreen(
                                onBack = { navController.popBackStack() },
                                onDone = {
                                    authViewModel.clearRegistrationState()
                                    navController.popBackStack(Routes.LANDING, inclusive = false)
                                },
                                onSubmit = authViewModel::register,
                                references = registerViewModel,
                                language = selectedLanguage,
                                isLoading = authState.isLoading,
                                submissionError = authState.errorMessage,
                                submissionSuccess = authState.registrationCompleted,
                                submissionDemandeId = authState.registrationDemandeId
                            )
                        }

                        composable(Routes.HOME) {
                            RoleShell(
                                session = session,
                                onChangeLanguage = applyLanguage,
                                onLogout = authViewModel::logout
                            )
                        }
                    }
                }
            }
        }
    }
}
