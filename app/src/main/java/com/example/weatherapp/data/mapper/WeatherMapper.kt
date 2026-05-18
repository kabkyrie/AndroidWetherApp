package com.example.weatherapp.data.mapper

import com.example.weatherapp.data.local.entity.WeatherEntity
import com.example.weatherapp.data.remote.dto.WeatherResponseDto

fun WeatherResponseDto.toWeatherEntity(): WeatherEntity {
    return WeatherEntity(
        id = 1,
        time = this.hourly.time,
        weatherCode = this.hourly.weatherCode,
        temperature2m = this.hourly.temperature2m
    )
}
