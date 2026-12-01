package com.rent2ride.app.ui.screens.fleet

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rent2ride.app.data.local.WishlistManager
import com.rent2ride.app.domain.model.Brand
import com.rent2ride.app.domain.model.Vehicle
import com.rent2ride.app.domain.repository.AuthRepository
import com.rent2ride.app.domain.repository.VehicleRepository
import com.rent2ride.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FleetViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository,
    private val authRepository: AuthRepository,
    private val wishlistManager: WishlistManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val initialType = savedStateHandle.get<String>("type")?.takeIf { it.isNotBlank() }
    private val initialCategory = savedStateHandle.get<String>("category")?.takeIf { it.isNotBlank() }

    private val _vehiclesState = MutableStateFlow<Resource<List<Vehicle>>>(Resource.Loading())
    val vehiclesState = _vehiclesState.asStateFlow()

    private val _brandsState = MutableStateFlow<Resource<List<Brand>>>(Resource.Loading())
    val brandsState = _brandsState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedType = MutableStateFlow(initialType)
    val selectedType = _selectedType.asStateFlow()

    private val _selectedBrand = MutableStateFlow<String?>(null)
    val selectedBrand = _selectedBrand.asStateFlow()

    private val _selectedCategory = MutableStateFlow(initialCategory)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _savedOnly = MutableStateFlow(false)
    val savedOnly = _savedOnly.asStateFlow()

    val savedWishlistIds = wishlistManager.savedIds
    val isLoggedIn: Boolean get() = authRepository.isLoggedIn()

    init {
        loadVehicles()
        loadBrands()
    }

    fun loadVehicles() {
        viewModelScope.launch {
            _vehiclesState.value = Resource.Loading()
            _vehiclesState.value = vehicleRepository.getVehicles(
                type = _selectedType.value,
                brand = _selectedBrand.value,
                category = _selectedCategory.value,
                search = _searchQuery.value.ifBlank { null }
            )
        }
    }

    fun loadBrands() {
        viewModelScope.launch {
            _brandsState.value = vehicleRepository.getBrands()
        }
    }

    fun updateSearch(q: String) {
        _searchQuery.value = q
        loadVehicles()
    }

    fun selectType(t: String?) {
        _selectedType.value = t
        _selectedBrand.value = null
        _selectedCategory.value = null
        loadVehicles()
    }

    fun selectBrand(b: String?) {
        _selectedBrand.value = if (_selectedBrand.value == b) null else b
        loadVehicles()
    }

    fun selectCategory(c: String?) {
        _selectedCategory.value = if (_selectedCategory.value == c) null else c
        loadVehicles()
    }

    fun toggleSavedOnly() {
        _savedOnly.value = !_savedOnly.value
    }

    fun toggleWishlist(vehicleId: String) {
        wishlistManager.toggle(vehicleId)
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedType.value = null
        _selectedBrand.value = null
        _selectedCategory.value = null
        _savedOnly.value = false
        loadVehicles()
    }
}
