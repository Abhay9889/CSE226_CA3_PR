package com.rent2ride.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rent2ride.app.domain.model.User
import com.rent2ride.app.domain.repository.AuthRepository
import com.rent2ride.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<Resource<User>?>(null)
    val loginState = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<Resource<User>?>(null)
    val registerState = _registerState.asStateFlow()

    private val _otpSentState = MutableStateFlow<Resource<Unit>?>(null)
    val otpSentState = _otpSentState.asStateFlow()

    val isLoggedIn: Boolean get() = authRepository.isLoggedIn()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = Resource.Loading()
            _loginState.value = authRepository.login(email.trim(), password)
        }
    }

    fun ownerLogin(email: String) {
        viewModelScope.launch {
            _loginState.value = Resource.Loading()
            _loginState.value = authRepository.ownerLogin(email.trim())
        }
    }

    fun sendOtp(phone: String) {
        viewModelScope.launch {
            _otpSentState.value = Resource.Loading()
            _otpSentState.value = authRepository.sendOtp(phone.trim())
        }
    }

    fun verifyOtp(phone: String, otp: String) {
        viewModelScope.launch {
            _loginState.value = Resource.Loading()
            _loginState.value = authRepository.verifyOtp(phone.trim(), otp.trim())
        }
    }

    fun socialLogin(provider: String, providerToken: String, providerId: String? = null, email: String? = null, fullName: String? = null, avatarUrl: String? = null) {
        viewModelScope.launch {
            _loginState.value = Resource.Loading()
            _loginState.value = authRepository.socialLogin(provider, providerToken, providerId, email, fullName, avatarUrl)
        }
    }

    fun register(fullName: String, email: String, password: String, phone: String, licenseNumber: String? = null) {
        viewModelScope.launch {
            _registerState.value = Resource.Loading()
            _registerState.value = authRepository.signup(fullName.trim(), email.trim(), password, phone.trim(), licenseNumber?.trim())
        }
    }

    fun resetStates() {
        _loginState.value = null
        _registerState.value = null
        _otpSentState.value = null
    }
}
