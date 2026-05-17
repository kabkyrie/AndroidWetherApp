package com.example.weatherapp.presentation

fun getWeatherIconAndDescription(code: Int): String {
    return when (code) {
        0 -> "☀️ Ясно"
        1, 2, 3 -> "⛅ Облачно"
        45, 48 -> "🌫 Туман"
        51, 53, 55, 56, 57 -> "🌧 Морось"
        61, 63, 65, 66, 67 -> "🌧 Дождь"
        71, 73, 75, 77 -> "❄️ Снег"
        80, 81, 82 -> "☔ Ливень"
        85, 86 -> "🌨 Снегопад"
        95, 96, 99 -> "⛈ Гроза"
        else -> "❓ Неизвестно"
    }
}
