package com.example.weatherapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_table")
data class WeatherEntity(
    @PrimaryKey
    val id: Int = 1,
    val time: List<String>,
    val weatherCode: List<Int>,
    val temperature2mMax: List<Double>,
    val temperature2mMin: List<Double>
)
