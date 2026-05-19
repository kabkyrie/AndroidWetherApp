package com.example.weatherapp.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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

    var isDayMode by remember { mutableStateOf(true) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                      permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.loadWeatherForCurrentLocation()
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    val backgroundColor = if (isDayMode) Color.White else Color(0xFF0D1B2A)
    val textColor = if (isDayMode) Color.Black else Color.White
    val activeBtnColor = if (isDayMode) Color.LightGray else Color(0xFF1E3A5F)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(top = 64.dp)
    ) {
        if (state == null) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = textColor)
        } else {
            Column(modifier = Modifier.fillMaxSize()) {

                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { isDayMode = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDayMode) activeBtnColor else Color.Transparent,
                            contentColor = textColor
                        ),
                        elevation = ButtonDefaults.buttonElevation(if (isDayMode) 4.dp else 0.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("День", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Button(
                        onClick = { isDayMode = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isDayMode) activeBtnColor else Color.Transparent,
                            contentColor = textColor
                        ),
                        elevation = ButtonDefaults.buttonElevation(if (!isDayMode) 4.dp else 0.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Ночь", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(64.dp))

                val filteredList = state!!.getFilteredWeather(isDayMode)

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(),
                        color = textColor.copy(alpha = 0.3f),
                        thickness = 1.dp
                    )

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(32.dp)
                    ) {
                        items(filteredList) { item ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.background(backgroundColor)
                            ) {
                                Text(
                                    text = "${item.temperature.toInt()}°C",
                                    color = textColor,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    text = item.timeString,
                                    color = textColor,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
