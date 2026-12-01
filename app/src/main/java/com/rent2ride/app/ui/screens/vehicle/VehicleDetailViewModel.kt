package com.rent2ride.app.ui.screens.vehicle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rent2ride.app.data.local.WishlistManager
import com.rent2ride.app.domain.model.Feedback
import com.rent2ride.app.domain.model.Vehicle
import com.rent2ride.app.domain.repository.AuthRepository
import com.rent2ride.app.domain.repository.FeedbackRepository
import com.rent2ride.app.domain.repository.VehicleRepository
import com.rent2ride.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VehicleDetailViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository,
    private val feedbackRepository: FeedbackRepository,
    private val authRepository: AuthRepository,
    private val wishlistManager: WishlistManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val vehicleId: String = savedStateHandle.get<String>("vehicleId") ?: ""
    private val _vehicleState = MutableStateFlow<Resource<Vehicle>>(Resource.Loading())
    val vehicleState = _vehicleState.asStateFlow()

    private val _feedbackState = MutableStateFlow<Resource<List<Feedback>>>(Resource.Success(emptyList()))
    val feedbackState = _feedbackState.asStateFlow()

    private val _selectedColor = MutableStateFlow<String?>(null)
    val selectedColor = _selectedColor.asStateFlow()

    val savedWishlistIds = wishlistManager.savedIds
    val isLoggedIn: Boolean get() = authRepository.isLoggedIn()

    init { loadVehicle() }

    fun loadVehicle() {
        viewModelScope.launch {
            _vehicleState.value = Resource.Loading()
            val res = vehicleRepository.getVehicleById(vehicleId)
            _vehicleState.value = res
            val v = (res as? Resource.Success)?.data
            if (v != null) {
                if (_selectedColor.value == null && v.colors.isNotEmpty()) {
                    _selectedColor.value = v.colors.first().colorName
                }
                if (isLoggedIn) {
                    _feedbackState.value = feedbackRepository.getVehicleFeedback(v.model)
                }
            }
        }
    }

    fun selectColor(color: String) {
        _selectedColor.value = color
    }

    fun toggleWishlist() {
        if (vehicleId.isNotBlank()) wishlistManager.toggle(vehicleId)
    }
}
