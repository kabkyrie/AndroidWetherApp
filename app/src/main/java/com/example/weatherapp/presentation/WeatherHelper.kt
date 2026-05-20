package com.example.weatherapp.presentation

import com.example.weatherapp.data.local.entity.WeatherEntity

enum class DayTab { TODAY, TOMORROW, WEEK }

data class HourlyWeatherUi(
    val timeString: String,
    val temperature: Double,
    val emoji: String
)

fun getWeatherEmoji(code: Int): String {
    return when (code) {
        0 -> "☀️"
        1, 2, 3 -> "⛅"
        45, 48 -> "🌫"
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67 -> "🌧"
        71, 73, 75, 77, 85, 86 -> "❄️"
        80, 81, 82 -> "☔"
        95, 96, 99 -> "⛈"
        else -> "❓"
    }
}

fun WeatherEntity.getFilteredWeather(isDayMode: Boolean, tab: DayTab): List<HourlyWeatherUi> {
    val result = mutableListOf<HourlyWeatherUi>()

    val startIndex = when(tab) {
        DayTab.TODAY -> 0
        DayTab.TOMORROW -> 24
        DayTab.WEEK -> 0
    }
    val endIndex = when(tab) {
        DayTab.TODAY -> 23
        DayTab.TOMORROW -> 47
        DayTab.WEEK -> 167
    }

    for (i in startIndex..endIndex) {
        if (i >= time.size) break
        val rawTime = time[i]
        if (rawTime.length >= 16) {
            val hourString = rawTime.substring(11, 13)
            val hourInt = hourString.toIntOrNull() ?: 0
            val timeFormatted = rawTime.substring(11, 16)

            val isDay = hourInt in 7..18
            if (isDay == isDayMode) {
                result.add(HourlyWeatherUi(timeFormatted, temperature2m[i], getWeatherEmoji(weatherCode[i])))
            }
        }
    }
    return result
}
