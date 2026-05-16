package com.example.weatherapp.data.repository

import android.util.Log
import com.example.weatherapp.data.local.dao.WeatherDao
import com.example.weatherapp.data.local.entity.WeatherEntity
import com.example.weatherapp.data.mapper.toWeatherEntity
import com.example.weatherapp.data.remote.WeatherApi
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor(
    private val api: WeatherApi,
    private val dao: WeatherDao
) {
    val weatherFlow: Flow<WeatherEntity?> = dao.getWeatherFlow()

    suspend fun fetchWeather(latitude: Double = 59.9386, longitude: Double = 30.3141) {
        try {
            val response = api.getWeatherForecast(latitude = latitude, longitude = longitude)
            dao.insertWeather(response.toWeatherEntity())
        } catch (e: Exception) {
            Log.e("WeatherRepository", "Ошибка загрузки погоды: ${e.message}")
        }
    }
}
