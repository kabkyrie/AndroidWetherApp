package com.example.weatherapp.presentation

import android.content.Context
import android.location.Geocoder
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.location.LocationTracker
import com.example.weatherapp.data.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val repository: WeatherRepository,
    private val locationTracker: LocationTracker,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val weatherState = repository.weatherFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _cityName = MutableStateFlow("Загрузка...")
    val cityName = _cityName.asStateFlow()

    val currentDate: String
        get() {
            val date = LocalDate.now()
            val formatter = DateTimeFormatter.ofPattern("d MMMM", Locale("ru"))
            return date.format(formatter)
        }

    fun loadWeatherForCurrentLocation() {
        viewModelScope.launch {
            val location = locationTracker.getCurrentLocation()
            if (location != null) {
                repository.fetchWeather(latitude = location.latitude, longitude = location.longitude)
                updateCityName(location.latitude, location.longitude)
            } else {
                repository.fetchWeather()
                _cityName.value = "Санкт-Петербург"
            }
        }
    }

    private suspend fun updateCityName(lat: Double, lon: Double) {
        withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale("ru"))
                val addresses = geocoder.getFromLocation(lat, lon, 1)
                if (!addresses.isNullOrEmpty()) {
                    _cityName.value = addresses[0].locality ?: "Ваша локация"
                }
            } catch (e: Exception) {
                _cityName.value = "Геолокация найдена"
            }
        }
    }
}
