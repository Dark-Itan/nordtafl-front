package com.example.nordtafl.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.nordtafl.features.onboarding.presentation.TutorialScreen
import com.example.nordtafl.features.auth.presentation.login.screen.LoginScreen
import com.example.nordtafl.features.auth.presentation.register.screen.RegisterScreen
import com.example.nordtafl.features.auth.presentation.otp.screen.OtpScreen
import com.example.nordtafl.features.lobby.presentation.home.LobbyScreen
import com.example.nordtafl.features.game.presentation.board.screen.GameScreen
import com.example.nordtafl.features.game.presentation.board.viewmodels.GameViewModel
import com.example.nordtafl.features.game.presentation.board.viewmodels.GameViewModelFactory
import com.example.nordtafl.features.history.data.datasource.HistoryRemoteDataSource
import com.example.nordtafl.features.history.presentation.historyList.HistoryScreen
import com.example.nordtafl.features.history.presentation.historyList.HistoryViewModel
import com.example.nordtafl.features.history.presentation.historyList.HistoryViewModelFactory
import com.example.nordtafl.features.ranking.presentation.leaderboard.screen.RankingScreen
import com.example.nordtafl.features.profile.presentation.profile.screen.ProfileScreen
import com.example.nordtafl.core.network.RetrofitClient
import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.auth.data.datasource.AuthRemoteDataSource
import com.example.nordtafl.features.auth.presentation.login.viewmodels.LoginViewModel
import com.example.nordtafl.features.auth.presentation.login.viewmodels.LoginViewModelFactory
import com.example.nordtafl.features.auth.presentation.register.viewmodels.RegisterViewModel
import com.example.nordtafl.features.auth.presentation.register.viewmodels.RegisterViewModelFactory
import com.example.nordtafl.features.auth.presentation.otp.viewmodels.OtpViewModel
import com.example.nordtafl.features.auth.presentation.otp.viewmodels.OtpViewModelFactory
import com.example.nordtafl.features.splash.presentation.screen.SplashScreen
import com.example.nordtafl.features.splash.presentation.viewmodels.SplashViewModel
import com.example.nordtafl.features.splash.presentation.viewmodels.SplashViewModelFactory
import com.example.nordtafl.features.auth.presentation.register.screen.TerminosScreen
import com.example.nordtafl.features.lobby.presentation.viewmodels.LobbyViewModel
import com.example.nordtafl.features.lobby.presentation.viewmodels.LobbyViewModelFactory
import com.example.nordtafl.features.profile.presentation.profile.viewmodels.ProfileViewModel
import com.example.nordtafl.features.profile.presentation.profile.viewmodels.ProfileViewModelFactory
import com.example.nordtafl.features.ranking.data.datasource.RankingRemoteDataSource
import com.example.nordtafl.features.ranking.presentation.leaderboard.screen.RankingScreen
import com.example.nordtafl.features.ranking.presentation.leaderboard.viewmodels.RankingViewModel
import com.example.nordtafl.features.ranking.presentation.leaderboard.viewmodels.RankingViewModelFactory

@Composable
fun NordTaflNavGraph() {
    val navController = rememberNavController()

    // Herramientas compartidas
    val context = LocalContext.current
    val tokenManager = TokenManager(context)
    val dataSource = AuthRemoteDataSource(RetrofitClient.authApiService)

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {

        composable("splash") {
            val factory = SplashViewModelFactory(tokenManager)
            val splashViewModel: SplashViewModel = viewModel(factory = factory)

            SplashScreen(
                viewModel = splashViewModel,
                onNavigateToLobby = {
                    navController.navigate("lobby") {
                        // Borra el Splash del historial para que al presionar "Atrás" no regrese
                        popUpTo("splash") { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true }
                    }
                },
                onNavigateToTutorial = {
                    navController.navigate("tutorial") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        composable("tutorial") {
            TutorialScreen(
                onFinishTutorial = {
                    navController.navigate("login") {
                        popUpTo("tutorial") { inclusive = true }
                    }
                }
            )
        }

        // RUTA DEL LOGIN (Con su propio ViewModel)
        composable("login") {
            val factory = LoginViewModelFactory(tokenManager, dataSource)
            val loginViewModel: LoginViewModel = viewModel(factory = factory)

            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = { navController.navigate("lobby") },
                onNavigateToOtp = { navController.navigate("otp/") },
                onNavigateToRegister = { navController.navigate("register") }
            )
        }

        // RUTA DEL REGISTRO (Con su propio ViewModel)
        composable("register") {
            val factory = RegisterViewModelFactory(tokenManager, dataSource)
            val registerViewModel: RegisterViewModel = viewModel(factory = factory)

            RegisterScreen(
                viewModel = registerViewModel,
                onRegisterSuccess = { correo ->
                    navController.navigate("otp/$correo")
                },
                onNavigateToLogin = { navController.popBackStack() },
                onNavigateToTerminos = { navController.navigate("terminos") },
            )
        }

        composable("terminos") {
            TerminosScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // RUTA DEL OTP (Con su propio ViewModel)
        composable("otp/{correo}") { backStackEntry ->
            val correo = backStackEntry.arguments?.getString("correo") ?: ""

            val factory = OtpViewModelFactory(tokenManager, dataSource)
            val otpViewModel: OtpViewModel = viewModel(factory = factory)

            OtpScreen(
                viewModel = otpViewModel,
                correo = correo,
                onOtpVerified = {
                    navController.navigate("lobby") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("lobby") {
            val factory = LobbyViewModelFactory(tokenManager)
            val lobbyViewModel: LobbyViewModel = viewModel(factory = factory)

            LobbyScreen(
                viewModel = lobbyViewModel,
                onNavigateToGame = { gameId -> navController.navigate("game/$gameId") },
                onNavigateToHistory = { navController.navigate("history") },
                onNavigateToRanking = { navController.navigate("ranking") },
                onNavigateToProfile = { navController.navigate("profile") },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("lobby") { inclusive = true }
                    }
                }
            )
        }
        composable("game/{gameId}") { backStackEntry ->
            val gameId = backStackEntry.arguments?.getString("gameId") ?: ""

            val factory = GameViewModelFactory(tokenManager, gameId)
            val gameViewModel: GameViewModel = viewModel(factory = factory)

            GameScreen(
                viewModel = gameViewModel,
                onLeaveGame = {
                    navController.navigate("lobby") {
                        popUpTo("lobby") { inclusive = true }
                    }
                },
                onNavigateToRanking = {
                    navController.navigate("ranking") {
                        popUpTo("lobby") { inclusive = true }
                    }
                }
            )
        }
        composable("history") {
            val factory = HistoryViewModelFactory(
                context = context,
                tokenManager = tokenManager,
                dataSource = HistoryRemoteDataSource(RetrofitClient.historyApiService)
            )
            val historyViewModel: HistoryViewModel = viewModel(factory = factory)

            HistoryScreen(
                viewModel = historyViewModel,
                onBackToLobby = { navController.popBackStack() }
            )
        }

        composable("ranking") {
            val factory = RankingViewModelFactory(
                tokenManager = tokenManager,
                dataSource = RankingRemoteDataSource(RetrofitClient.rankingApiService)
            )
            val rankingViewModel: RankingViewModel = viewModel(factory = factory)

            RankingScreen(
                viewModel = rankingViewModel,
                onBackToLobby = {
                    navController.navigate("lobby") {
                        popUpTo("lobby") { inclusive = true }
                    }
                }
            )
        }

        composable("profile") {
            val factory = ProfileViewModelFactory(tokenManager)
            val profileViewModel: ProfileViewModel = viewModel(factory = factory)

            ProfileScreen(
                viewModel = profileViewModel,
                onBackToLobby = { navController.popBackStack() },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("lobby") { inclusive = true }
                    }
                }
            )
        }
    }
}