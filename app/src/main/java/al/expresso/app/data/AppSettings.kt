package al.expresso.app.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppSettings(context: Context) {

    private val prefs = context.getSharedPreferences("expresso_settings", Context.MODE_PRIVATE)

    private val _taxiChance = MutableStateFlow(prefs.getFloat(KEY_TAXI_CHANCE, DEFAULT_TAXI_CHANCE))
    val taxiChance: StateFlow<Float> = _taxiChance.asStateFlow()

    private val _nextTripTaxi = MutableStateFlow(prefs.getBoolean(KEY_NEXT_TRIP_TAXI, false))
    val nextTripTaxi: StateFlow<Boolean> = _nextTripTaxi.asStateFlow()

    fun setTaxiChance(value: Float) {
        _taxiChance.value = value
        prefs.edit { putFloat(KEY_TAXI_CHANCE, value) }
    }

    fun setNextTripTaxi(value: Boolean) {
        _nextTripTaxi.value = value
        prefs.edit { putBoolean(KEY_NEXT_TRIP_TAXI, value) }
    }

    companion object {
        const val DEFAULT_TAXI_CHANCE = 0.10f
        const val MAX_TAXI_CHANCE = 0.50f
        private const val KEY_TAXI_CHANCE = "taxi_chance"
        private const val KEY_NEXT_TRIP_TAXI = "next_trip_taxi"
    }
}
