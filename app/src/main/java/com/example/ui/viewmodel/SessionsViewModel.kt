package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SessionEntity
import com.example.data.model.SessionLoginStep
import com.example.data.model.TelegramValidation
import com.example.data.remote.SendCodeResult
import com.example.data.remote.SignInResult
import com.example.data.repository.BcfRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddSessionUiState(
    val isSheetOpen: Boolean = false,
    val step: SessionLoginStep = SessionLoginStep.CREDENTIALS,
    val sessionName: String = "",
    val apiIdInput: String = "",
    val apiHashInput: String = "",
    val phoneInput: String = "",
    val otpInput: String = "",
    val twoFactorInput: String = "",
    val phoneCodeHash: String = "",
    val simulateTwoFactorPrompt: Boolean = false,
    val isLoading: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class SessionsViewModel(
    private val repository: BcfRepository
) : ViewModel() {

    val sessions: StateFlow<List<SessionEntity>> = repository.sessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _addState = MutableStateFlow(AddSessionUiState())
    val addState: StateFlow<AddSessionUiState> = _addState.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    fun openAddSessionSheet() {
        _addState.value = AddSessionUiState(isSheetOpen = true)
    }

    fun closeAddSessionSheet() {
        _addState.update { it.copy(isSheetOpen = false, isLoading = false, errorMessage = null) }
    }

    fun updateSessionName(value: String) {
        _addState.update { it.copy(sessionName = value, errorMessage = null) }
    }

    fun updateApiId(value: String) {
        _addState.update { it.copy(apiIdInput = value.filter { ch -> ch.isDigit() }, errorMessage = null) }
    }

    fun updateApiHash(value: String) {
        _addState.update { it.copy(apiHashInput = value.trim(), errorMessage = null) }
    }

    fun updatePhone(value: String) {
        _addState.update { it.copy(phoneInput = value.trim(), errorMessage = null) }
    }

    fun updateOtp(value: String) {
        _addState.update { it.copy(otpInput = value.filter { ch -> ch.isDigit() }, errorMessage = null) }
    }

    fun updateTwoFactor(value: String) {
        _addState.update { it.copy(twoFactorInput = value, errorMessage = null) }
    }

    fun toggleSimulateTwoFactor(enabled: Boolean) {
        _addState.update { it.copy(simulateTwoFactorPrompt = enabled) }
    }

    fun backToCredentialsStep() {
        _addState.update {
            it.copy(
                step = SessionLoginStep.CREDENTIALS,
                otpInput = "",
                twoFactorInput = "",
                statusMessage = null,
                errorMessage = null
            )
        }
    }

    fun submitCredentials() {
        val current = _addState.value
        val nameErr = TelegramValidation.validateSessionName(current.sessionName)
        if (nameErr != null) {
            _addState.update { it.copy(errorMessage = nameErr) }
            return
        }
        val (apiId, apiIdErr) = TelegramValidation.validateApiId(current.apiIdInput)
        if (apiId == null || apiIdErr != null) {
            _addState.update { it.copy(errorMessage = apiIdErr ?: "Invalid api_id") }
            return
        }
        val hashErr = TelegramValidation.validateApiHash(current.apiHashInput)
        if (hashErr != null) {
            _addState.update { it.copy(errorMessage = hashErr) }
            return
        }
        val phoneErr = TelegramValidation.validatePhone(current.phoneInput)
        if (phoneErr != null) {
            _addState.update { it.copy(errorMessage = phoneErr) }
            return
        }

        viewModelScope.launch {
            _addState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    statusMessage = "[*] sending login code to ${current.phoneInput}..."
                )
            }
            if (repository.sessionExists(current.sessionName)) {
                _addState.update {
                    it.copy(
                        isLoading = false,
                        statusMessage = null,
                        errorMessage = "Session '${current.sessionName.trim()}' already exists"
                    )
                }
                return@launch
            }

            when (val res = repository.requestLoginCode(apiId, current.apiHashInput, current.phoneInput)) {
                is SendCodeResult.CodeSent -> {
                    _addState.update {
                        it.copy(
                            isLoading = false,
                            step = SessionLoginStep.OTP,
                            phoneCodeHash = res.phoneCodeHash,
                            statusMessage = "[*] OTP dispatched to ${current.phoneInput}. Enter code from Telegram."
                        )
                    }
                }
                is SendCodeResult.Error -> {
                    _addState.update {
                        it.copy(
                            isLoading = false,
                            statusMessage = null,
                            errorMessage = "[X] ${res.errorType} — ${res.detail}"
                        )
                    }
                }
            }
        }
    }

    fun submitOtp() {
        val current = _addState.value
        val apiId = current.apiIdInput.toIntOrNull() ?: return
        if (current.otpInput.isBlank()) {
            _addState.update { it.copy(errorMessage = "Enter OTP code") }
            return
        }

        viewModelScope.launch {
            _addState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val res = repository.completeOtpLogin(
                    sessionName = current.sessionName,
                    apiId = apiId,
                    apiHash = current.apiHashInput,
                    phone = current.phoneInput,
                    phoneCodeHash = current.phoneCodeHash,
                    otpCode = current.otpInput,
                    requires2Fa = current.simulateTwoFactorPrompt
                )
            ) {
                is SignInResult.Authorized -> {
                    _addState.value = AddSessionUiState(isSheetOpen = false)
                    _feedbackMessage.value = "[+] session saved: ${current.sessionName.trim()}.session"
                }
                is SignInResult.PasswordNeeded -> {
                    _addState.update {
                        it.copy(
                            isLoading = false,
                            step = SessionLoginStep.TWO_FACTOR,
                            statusMessage = "[*] 2FA cloud password required for this account"
                        )
                    }
                }
                is SignInResult.Error -> {
                    _addState.update {
                        it.copy(isLoading = false, errorMessage = "[!] ${res.errorType}: ${res.detail}")
                    }
                }
            }
        }
    }

    fun submitTwoFactor() {
        val current = _addState.value
        val apiId = current.apiIdInput.toIntOrNull() ?: return
        if (current.twoFactorInput.isBlank()) {
            _addState.update { it.copy(errorMessage = "2FA password is required") }
            return
        }

        viewModelScope.launch {
            _addState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val res = repository.completeTwoFactorLogin(
                    sessionName = current.sessionName,
                    apiId = apiId,
                    apiHash = current.apiHashInput,
                    phone = current.phoneInput,
                    password = current.twoFactorInput
                )
            ) {
                is SignInResult.Authorized -> {
                    _addState.value = AddSessionUiState(isSheetOpen = false)
                    _feedbackMessage.value = "[+] session saved: ${current.sessionName.trim()}.session"
                }
                is SignInResult.PasswordNeeded -> Unit
                is SignInResult.Error -> {
                    _addState.update {
                        it.copy(isLoading = false, errorMessage = "[!] ${res.errorType}: ${res.detail}")
                    }
                }
            }
        }
    }

    fun deleteSession(session: SessionEntity) {
        viewModelScope.launch {
            repository.deleteSession(session.id)
            _feedbackMessage.value = "Removed session '${session.name}'"
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    class Factory(private val repository: BcfRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SessionsViewModel(repository) as T
        }
    }
}
