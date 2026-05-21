package com.example.weatherapp

import android.content.Context
import com.example.weatherapp.data.location.LocationTracker
import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.presentation.WeatherViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: WeatherRepository
    private lateinit var locationTracker: LocationTracker
    private lateinit var context: Context
    private lateinit var viewModel: WeatherViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        repository = mockk(relaxed = true)
        locationTracker = mockk()
        context = mockk(relaxed = true)

        coEvery { repository.weatherFlow } returns MutableStateFlow(null)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadWeather without GPS calls default fetchWeather and sets default city`() = runTest(testDispatcher) {
        coEvery { locationTracker.getCurrentLocation() } returns null

        viewModel = WeatherViewModel(repository, locationTracker, context)
        viewModel.loadWeatherForCurrentLocation()

        advanceUntilIdle()

        coVerify { repository.fetchWeather() }

        assertEquals("Санкт-Петербург", viewModel.cityName.value)
    }
}
