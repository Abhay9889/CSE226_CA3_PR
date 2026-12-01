package com.rent2ride.app.ui.screens.profile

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
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _profileState = MutableStateFlow<Resource<User>>(Resource.Loading())
    val profileState = _profileState.asStateFlow()

    private val _updateState = MutableStateFlow<Resource<User>?>(null)
    val updateState = _updateState.asStateFlow()

    val isLoggedIn: Boolean get() = authRepository.isLoggedIn()
    val isOwner: Boolean get() = authRepository.isOwner()

    init { loadProfile() }

    fun loadProfile() {
        if (!isLoggedIn) return
        viewModelScope.launch {
            _profileState.value = Resource.Loading()
            _profileState.value = authRepository.getProfile()
        }
    }

    fun updateProfile(
        fullName: String?,
        phone: String?,
        email: String?,
        cityHub: String?,
        address: String?,
        emergencyContact: String?,
        licenseNumber: String?,
        aadhaarMasked: String? = null
    ) {
        viewModelScope.launch {
            _updateState.value = Resource.Loading()
            val res = authRepository.updateProfile(fullName, phone, email, cityHub, address, emergencyContact, licenseNumber, aadhaarMasked)
            _updateState.value = res
            if (res is Resource.Success) {
                _profileState.value = res
            }
        }
    }

    fun resetUpdateState() {
        _updateState.value = null
    }

    fun logout() { authRepository.logout() }
}
