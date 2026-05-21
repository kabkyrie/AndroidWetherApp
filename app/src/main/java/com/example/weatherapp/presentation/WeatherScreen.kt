package com.example.weatherapp.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun WeatherScreen(viewModel: WeatherViewModel = hiltViewModel()) {
    val state by viewModel.weatherState.collectAsState()
    val cityName by viewModel.cityName.collectAsState()

    var isDayMode by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableStateOf(DayTab.TODAY) }

    val backgroundColor = if (isDayMode) Color(0xFFF5F5F5) else Color(0xFF0D1B2A)
    val surfaceColor = if (isDayMode) Color.White else Color(0xFF1B2A3B)
    val textColor = if (isDayMode) Color.Black else Color.White
    val activeBtnColor = if (isDayMode) Color(0xFFE0E0E0) else Color(0xFF2C3E50)

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                      permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) viewModel.loadWeatherForCurrentLocation()
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(top = 48.dp, bottom = 32.dp)
    ) {
        if (state == null) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = textColor)
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = cityName, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = textColor)
                Text(text = viewModel.currentDate, fontSize = 16.sp, color = textColor.copy(alpha = 0.7f))

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier
                        .background(surfaceColor, RoundedCornerShape(24.dp))
                        .padding(4.dp)
                ) {
                    Button(
                        onClick = { isDayMode = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDayMode) activeBtnColor else Color.Transparent,
                            contentColor = textColor
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) { Text("День", fontWeight = FontWeight.Medium) }

                    Button(
                        onClick = { isDayMode = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isDayMode) activeBtnColor else Color.Transparent,
                            contentColor = textColor
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) { Text("Ночь", fontWeight = FontWeight.Medium) }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedTab == DayTab.WEEK) {
                        val weeklyData = state!!.getWeeklyWeather()
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(weeklyData) { day ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(surfaceColor, RoundedCornerShape(16.dp))
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = day.dateString, color = textColor, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = day.emoji, fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Text(text = "${day.minTemp.toInt()}° ... ${day.maxTemp.toInt()}°", color = textColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        val filteredList = state!!.getFilteredWeather(isDayMode, selectedTab)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = surfaceColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                        ) {
                            Box(modifier = Modifier.padding(vertical = 24.dp)) {
                                HorizontalDivider(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.Center),
                                    color = textColor.copy(alpha = 0.1f),
                                    thickness = 2.dp
                                )

                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 24.dp),
                                    horizontalArrangement = Arrangement.spacedBy(32.dp)
                                ) {
                                    items(filteredList) { item ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.background(surfaceColor)
                                        ) {
                                            Text(text = item.emoji, fontSize = 24.sp)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(text = "${item.temperature.toInt()}°C", color = textColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(24.dp))
                                            Text(text = item.timeString, color = textColor, fontSize = 14.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TextButton(onClick = { selectedTab = DayTab.TODAY }) {
                        Text("Сегодня", color = if (selectedTab == DayTab.TODAY) textColor else textColor.copy(alpha = 0.4f), fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { selectedTab = DayTab.TOMORROW }) {
                        Text("Завтра", color = if (selectedTab == DayTab.TOMORROW) textColor else textColor.copy(alpha = 0.4f), fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { selectedTab = DayTab.WEEK }) {
                        Text("Неделя", color = if (selectedTab == DayTab.WEEK) textColor else textColor.copy(alpha = 0.4f), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
