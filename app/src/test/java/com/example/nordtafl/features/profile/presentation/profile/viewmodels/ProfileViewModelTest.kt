package com.example.nordtafl.features.profile.presentation.profile.viewmodels

import com.example.nordtafl.core.network.ApiException
import com.example.nordtafl.core.testing.MainDispatcherRule
import com.example.nordtafl.features.profile.domain.exception.ProfileException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

/**
 * Tests de caracterización del ProfileViewModel.
 *
 * Fase 2: el ViewModel ya no depende de TokenManager y consume Result<T>.
 * Los mensajes de error ahora provienen de ProfileException (mensaje del backend),
 * no de strings hardcodeados en el ViewModel.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val profileRepository = FakeProfileRepository()
    private val authRepository = FakeAuthRepository()

    private fun createViewModel() =
        ProfileViewModel(profileRepository, authRepository)

    // ---------------------------------------------------------------- loadProfile

    @Test
    fun `init carga el perfil y la preferencia biometrica del repositorio`() =
        runTest(mainDispatcherRule.testDispatcher) {
            profileRepository.biometricPreference = true
            val viewModel = createViewModel()

            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals("Ragnar", state.nombre)
            assertEquals("vikingo@nordtafl.com", state.correo)
            assertTrue(state.isBiometricsEnabled)
            assertFalse(state.isLoading)
            assertEquals(1, profileRepository.getProfileCalls)
        }

    @Test
    fun `loadProfile con error de dominio expone el mensaje tipado`() =
        runTest(mainDispatcherRule.testDispatcher) {
            profileRepository.profileResult =
                Result.failure(ProfileException.Network(IOException("timeout")))
            val viewModel = createViewModel()

            advanceUntilIdle()

            assertEquals(
                "No pudimos conectar con el servidor. Revisa tu conexión.",
                viewModel.uiState.value.errorMessage
            )
            assertFalse(viewModel.uiState.value.isLoading)
        }

    // ---------------------------------------------------------------- updateName

    @Test
    fun `updateName con nombre en blanco falla sin llamar al repositorio`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.updateName("   ")

            assertEquals("El nombre no puede estar vacío", viewModel.uiState.value.errorMessage)
            assertTrue(profileRepository.updateProfileCalls.isEmpty())
        }

    @Test
    fun `updateName exitoso actualiza el nombre y la bandera de exito`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.updateName("Aragorn")
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals("Aragorn", state.nombre)
            assertTrue(state.nameUpdatedSuccess)
            assertFalse(state.isLoading)
            assertEquals(listOf("Aragorn"), profileRepository.updateProfileCalls)
        }

    @Test
    fun `updateName fallido muestra el mensaje del backend`() =
        runTest(mainDispatcherRule.testDispatcher) {
            profileRepository.updateProfileResult = Result.failure(
                ProfileException.Server(ApiException("El nombre ya está en uso", "NAME_TAKEN"))
            )
            val viewModel = createViewModel()

            viewModel.updateName("Aragorn")
            advanceUntilIdle()

            assertEquals("El nombre ya está en uso", viewModel.uiState.value.errorMessage)
            assertFalse(viewModel.uiState.value.nameUpdatedSuccess)
        }

    // ------------------------------------------------------------- changePassword

    @Test
    fun `changePassword con campos en blanco falla sin llamar al repositorio`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.changePassword("", "")

            assertEquals("Llena todos los campos", viewModel.uiState.value.errorMessage)
            assertTrue(profileRepository.changePasswordCalls.isEmpty())
        }

    @Test
    fun `changePassword rechazado muestra el mensaje del backend`() =
        runTest(mainDispatcherRule.testDispatcher) {
            profileRepository.changePasswordResult = Result.failure(
                ProfileException.Server(
                    ApiException("La contraseña actual no coincide", "INVALID_PASSWORD")
                )
            )
            val viewModel = createViewModel()

            viewModel.changePassword("actual", "nueva")
            advanceUntilIdle()

            assertEquals("La contraseña actual no coincide", viewModel.uiState.value.errorMessage)
            assertFalse(viewModel.uiState.value.passwordChangedSuccess)
            assertEquals(listOf("actual" to "nueva"), profileRepository.changePasswordCalls)
        }

    // ------------------------------------------------------------ flujo de borrado

    @Test
    fun `onDeleteOtpChanged filtra no digitos y limita a 6 caracteres`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onDeleteOtpChanged("12a34b5678")

            assertEquals("123456", viewModel.uiState.value.deleteOtpInput)
        }

    @Test
    fun `verifyDeleteOtp con menos de 6 digitos falla sin llamar al repositorio`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            viewModel.onDeleteOtpChanged("123")

            viewModel.verifyDeleteOtp()

            assertEquals("El código debe tener 6 dígitos", viewModel.uiState.value.deleteOtpError)
            assertTrue(profileRepository.verifyDeleteOtpCalls.isEmpty())
        }

    @Test
    fun `verifyDeleteOtp exitoso guarda el confirmationToken`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            advanceUntilIdle()
            viewModel.onDeleteOtpChanged("123456")

            viewModel.verifyDeleteOtp()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state.isOtpVerified)
            assertEquals("confirmation-token", state.confirmationToken)
        }

    @Test
    fun `confirmDeleteAccount sin token falla sin llamar al repositorio`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.confirmDeleteAccount(onDeleted = { error("No debería navegar") })

            assertEquals("Debes verificar el OTP primero", viewModel.uiState.value.deleteOtpError)
            assertTrue(profileRepository.deleteAccountCalls.isEmpty())
        }

    @Test
    fun `requestDeleteOtp exitoso arranca el cooldown en 30 segundos`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            advanceUntilIdle() // deja asentar el loadProfile del init

            viewModel.requestDeleteOtp()
            runCurrent()

            assertTrue(viewModel.uiState.value.deleteOtpSent)
            assertEquals(30, viewModel.uiState.value.deleteCooldownSeconds)
            // Pendiente Fase 4: el correo sale del UiState (vacío si loadProfile falló).
            assertEquals(listOf("vikingo@nordtafl.com"), profileRepository.requestDeleteOtpCalls)

            advanceTimeBy(1_000)
            runCurrent()
            assertEquals(29, viewModel.uiState.value.deleteCooldownSeconds)

            advanceTimeBy(29_000)
            runCurrent()
            assertEquals(0, viewModel.uiState.value.deleteCooldownSeconds)
        }

    // ---------------------------------------------------------------- biometría

    @Test
    fun `toggleBiometrics delega en el repositorio y actualiza el estado`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            advanceUntilIdle() // el init deja isBiometricsEnabled en false

            viewModel.toggleBiometrics(true)
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.isBiometricsEnabled)
            assertEquals(listOf(true), profileRepository.toggleBiometricsCalls)
        }

    @Test
    fun `toggleBiometrics fallido no actualiza el estado y muestra el error`() =
        runTest(mainDispatcherRule.testDispatcher) {
            profileRepository.toggleBiometricsResult = Result.failure(
                ProfileException.Unexpected("No se pudo guardar la preferencia de biometría")
            )
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.toggleBiometrics(true)
            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.isBiometricsEnabled)
            assertEquals(
                "No se pudo guardar la preferencia de biometría",
                viewModel.uiState.value.errorMessage
            )
        }

    // ---------------------------------------------------------------- avatar

    @Test
    fun `uploadAvatar exitoso actualiza la url`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.uploadAvatar(byteArrayOf(1, 2, 3), "avatar.jpg")
            advanceUntilIdle()

            assertEquals(
                "https://cdn.nordtafl.com/avatar.png",
                viewModel.uiState.value.avatarUrl
            )
            assertFalse(viewModel.uiState.value.isUploadingAvatar)
        }

    // ---------------------------------------------------------------- logout

    @Test
    fun `logout exitoso notifica a la UI`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            var loggedOut = false

            viewModel.logout { loggedOut = true }
            advanceUntilIdle()

            assertTrue(loggedOut)
            assertTrue(viewModel.uiState.value.isLoggingOut)
            assertEquals(1, authRepository.logoutCalls)
        }
}
