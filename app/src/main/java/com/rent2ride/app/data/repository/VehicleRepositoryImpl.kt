package com.rent2ride.app.data.repository

import com.rent2ride.app.data.remote.api.VehicleApi
import com.rent2ride.app.domain.model.Brand
import com.rent2ride.app.domain.model.Vehicle
import com.rent2ride.app.domain.repository.VehicleRepository
import com.rent2ride.app.util.ApiErrorParser
import com.rent2ride.app.util.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VehicleRepositoryImpl @Inject constructor(
    private val api: VehicleApi
) : VehicleRepository {

    override suspend fun getVehicles(type: String?, brand: String?, category: String?, search: String?): Resource<List<Vehicle>> {
        return try {
            val vehicles = api.getVehicles(type, brand, category, search)
            Resource.Success(vehicles.map { it.toVehicle() })
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to load vehicles"))
        }
    }

    override suspend fun getVehicleById(id: String): Resource<Vehicle> {
        return try {
            val vehicle = api.getVehicleById(id)
            Resource.Success(vehicle.toVehicle())
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to load vehicle details"))
        }
    }

    override suspend fun getBrands(): Resource<List<Brand>> {
        return try {
            val brands = api.getBrands()
            Resource.Success(brands.map { it.toBrand() })
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to load brands"))
        }
    }
}
