package com.rent2ride.app.domain.repository

import com.rent2ride.app.domain.model.Vehicle
import com.rent2ride.app.domain.model.Brand
import com.rent2ride.app.util.Resource

interface VehicleRepository {
    suspend fun getVehicles(type: String? = null, brand: String? = null, category: String? = null, search: String? = null): Resource<List<Vehicle>>
    suspend fun getVehicleById(id: String): Resource<Vehicle>
    suspend fun getBrands(): Resource<List<Brand>>
}
