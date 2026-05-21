package com.example.weatherapp

import com.example.weatherapp.presentation.getWeatherEmoji
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherHelperTest {

    @Test
    fun `getWeatherEmoji returns sun for code 0`() {
        val result = getWeatherEmoji(0)
        assertEquals("\u2600\uFE0F", result)
    }

    @Test
    fun `getWeatherEmoji returns rain for code 61`() {
        val result = getWeatherEmoji(61)
        assertEquals("\uD83C\uDF27", result)
    }

    @Test
    fun `getWeatherEmoji returns unknown for invalid code`() {
        val result = getWeatherEmoji(999)
        assertEquals("\u2753", result)
    }
}
