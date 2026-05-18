package com.example.weatherapp.presentation

import com.example.weatherapp.data.local.entity.WeatherEntity

data class HourlyWeatherUi(
    val timeString: String,
    val temperature: Double
)

fun WeatherEntity.getFilteredWeather(isDayMode: Boolean): List<HourlyWeatherUi> {
    val result = mutableListOf<HourlyWeatherUi>()

    for (i in time.indices) {
        val rawTime = time[i]
        if (rawTime.length >= 16) {
            val hourString = rawTime.substring(11, 13)
            val hourInt = hourString.toIntOrNull() ?: 0
            val timeFormatted = rawTime.substring(11, 16)

            val isDay = hourInt in 7..18

            if (isDay == isDayMode) {
                result.add(HourlyWeatherUi(timeFormatted, temperature2m[i]))
            }
        }
    }
    return result.take(24)
}
