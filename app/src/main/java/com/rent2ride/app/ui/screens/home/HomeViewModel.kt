package com.rent2ride.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rent2ride.app.data.local.WishlistManager
import com.rent2ride.app.domain.model.Brand
import com.rent2ride.app.domain.model.Feedback
import com.rent2ride.app.domain.model.Vehicle
import com.rent2ride.app.domain.repository.AuthRepository
import com.rent2ride.app.domain.repository.FeedbackRepository
import com.rent2ride.app.domain.repository.VehicleRepository
import com.rent2ride.app.util.DateUtils
import com.rent2ride.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository,
    private val authRepository: AuthRepository,
    private val feedbackRepository: FeedbackRepository,
    private val wishlistManager: WishlistManager
) : ViewModel() {
    private val _vehiclesState = MutableStateFlow<Resource<List<Vehicle>>>(Resource.Loading())
    val vehiclesState = _vehiclesState.asStateFlow()

    private val _brandsState = MutableStateFlow<Resource<List<Brand>>>(Resource.Loading())
    val brandsState = _brandsState.asStateFlow()

    private val _feedbackState = MutableStateFlow<Resource<List<Feedback>>>(Resource.Success(emptyList()))
    val feedbackState = _feedbackState.asStateFlow()

    private val _selectedQuickType = MutableStateFlow<String?>(null)
    val selectedQuickType = _selectedQuickType.asStateFlow()

    private val _startDate = MutableStateFlow(DateUtils.todayString())
    val startDate = _startDate.asStateFlow()

    private val _endDate = MutableStateFlow(DateUtils.tomorrowString())
    val endDate = _endDate.asStateFlow()

    val savedWishlistIds = wishlistManager.savedIds
    val userName: String get() = authRepository.getUserName()
    val isLoggedIn: Boolean get() = authRepository.isLoggedIn()

    init { loadData() }

    fun loadData() {
        viewModelScope.launch {
            _vehiclesState.value = Resource.Loading()
            _vehiclesState.value = vehicleRepository.getVehicles()
        }
        viewModelScope.launch {
            _brandsState.value = vehicleRepository.getBrands()
        }
        if (isLoggedIn) {
            viewModelScope.launch {
                _feedbackState.value = feedbackRepository.getRecentFeedback()
            }
        }
    }

    fun selectQuickType(type: String?) {
        _selectedQuickType.value = type
    }

    fun updateDates(start: String, end: String) {
        _startDate.value = start
        _endDate.value = if (end < start) start else end
    }

    fun setTripDays(days: Long) {
        val start = java.time.LocalDate.parse(_startDate.value)
        _endDate.value = DateUtils.localDateToString(start.plusDays(days))
    }

    fun toggleWishlist(vehicleId: String) {
        wishlistManager.toggle(vehicleId)
    }
}
