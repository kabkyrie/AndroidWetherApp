package com.example.weatherapp.data.mapper

import com.example.weatherapp.data.local.entity.WeatherEntity
import com.example.weatherapp.data.remote.dto.WeatherResponseDto

fun WeatherResponseDto.toWeatherEntity(): WeatherEntity {
    return WeatherEntity(
        id = 1,
        time = this.daily.time,
        weatherCode = this.daily.weatherCode,
        temperature2mMax = this.daily.temperature2mMax,
        temperature2mMin = this.daily.temperature2mMin
    )
}
