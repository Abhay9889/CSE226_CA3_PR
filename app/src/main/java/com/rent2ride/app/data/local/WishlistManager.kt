package com.rent2ride.app.data.local

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WishlistManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("rent2ride_wishlist", Context.MODE_PRIVATE)

    private val _savedIds = MutableStateFlow(loadSavedIds())
    val savedIds = _savedIds.asStateFlow()

    private fun loadSavedIds(): Set<String> =
        prefs.getStringSet("saved_vehicle_ids", emptySet())?.toSet() ?: emptySet()

    fun toggle(vehicleId: String) {
        val updated = _savedIds.value.toMutableSet()
        if (!updated.add(vehicleId)) {
            updated.remove(vehicleId)
        }
        prefs.edit().putStringSet("saved_vehicle_ids", updated).apply()
        _savedIds.value = updated
    }

    fun isSaved(vehicleId: String): Boolean = _savedIds.value.contains(vehicleId)
}
