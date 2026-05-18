package com.example.weatherapp.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun WeatherScreen(viewModel: WeatherViewModel = hiltViewModel()) {
    val state by viewModel.weatherState.collectAsState()

    if (state == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val weather = state!!
            items(weather.time.size) { index ->
                WeatherCard(
                    date = weather.time[index],
                    code = weather.weatherCode[index],
                    minTemp = weather.temperature2mMin[index],
                    maxTemp = weather.temperature2mMax[index]
                )
            }
        }
    }
}

@Composable
fun WeatherCard(date: String, code: Int, minTemp: Double, maxTemp: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = date, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = getWeatherIconAndDescription(code),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 20.sp
                )
            }
            Text(
                text = "${minTemp}°C ... ${maxTemp}°C",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
