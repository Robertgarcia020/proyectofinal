package com.example.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.Icons.Filled
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.weatherapp.ui.theme.WeatherAppTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- Colores actualizados ---
// Tonos suaves y modernos para una app de clima
val darkBlue = Color(0xFF0A2E4D)      // Azul oscuro elegante (para fondos)
val midBlue = Color(0xFF1E88E5)       // Azul medio vibrante (elementos destacados)
val lightBlue = Color(0x8029B6F6)     // Azul claro translúcido (detalles o fondo suave)


class MainActivity : ComponentActivity() {

    private val weatherViewModel: WeatherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WeatherAppTheme {

                val uiState by weatherViewModel.uiState.collectAsState()

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(darkPurple, midPurple)))
                ) {
                    when (val state = uiState) {
                        is WeatherUiState.Loading -> {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.Center),
                                color = Color.White
                            )
                        }
                        is WeatherUiState.Success -> {
                            // Pasamos los datos, el nombre Y la acción de búsqueda
                            WeatherScreen(
                                data = state.data,
                                cityName = state.cityName,
                                onSearch = { newCity ->
                                    weatherViewModel.fetchWeatherByCityName(newCity)
                                }
                            )
                        }
                        is WeatherUiState.Error -> {
                            Text(
                                text = "Error: ${state.message}",
                                color = Color.Red,
                                modifier = Modifier.align(Alignment.Center).padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- PANTALLA PRINCIPAL (Ahora recibe onSearch) ---
@Composable
fun WeatherScreen(
    data: WeatherResponse,
    cityName: String,
    onSearch: (String) -> Unit // <-- Acción de búsqueda
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 24.dp)
    ) {
        Header()
        Spacer(modifier = Modifier.height(24.dp))
        SearchBar(onSearch = onSearch) // <-- Le pasamos la acción
        Spacer(modifier = Modifier.height(24.dp))
        CurrentWeatherCard(data.current, cityName) // <-- Le pasamos el nombre
        Spacer(modifier = Modifier.height(24.dp))
        HourlyForecastSection(data.hourly)
        Spacer(modifier = Modifier.height(24.dp))
        DailyForecastSection(data.daily)
    }
}

// --- COMPONENTES DE LA UI ---

@Composable
fun Header() {
    // ... (Sin cambios)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.WbSunny, contentDescription = "Logo", tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("AERIS WEATHER", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        Icon(Icons.Default.Send, contentDescription = "Location", tint = Color.White)
    }
}

@Composable
fun SearchBar(onSearch: (String) -> Unit) {
    // 1. Estado local para guardar lo que el usuario escribe
    var text by remember { mutableStateOf("") }

    // 2. Control para ocultar el teclado
    val keyboardController = LocalSoftwareKeyboardController.current

    TextField(
        value = text,
        onValueChange = { text = it }, // Actualiza el estado local
        placeholder = { Text("Buscar ciudad...", color = Color.Gray) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray) },

        // 3. Icono de búsqueda al final
        trailingIcon = {
            IconButton(onClick = {
                onSearch(text) // Llama al ViewModel
                keyboardController?.hide() // Oculta el teclado
            }) {
                Icon(Icons.Default.Done, contentDescription = "Buscar", tint = Color.Gray)
            }
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color(0x33FFFFFF),
            unfocusedContainerColor = Color(0x33FFFFFF),
            disabledContainerColor = Color(0x33FFFFFF),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
        ),
        singleLine = true,
        // 4. Acción para el botón "Enter" del teclado
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {
            onSearch(text) // Llama al ViewModel
            keyboardController?.hide() // Oculta el teclado
        })
    )
}

// --- ESTAS FUNCIONES USAN COIL (AsyncImage) ---

@Composable
fun CurrentWeatherCard(current: CurrentWeather, cityName: String) {
    val tempCelsius = current.temp.toInt()
    val weatherDesc = current.weather.firstOrNull()?.description?.replaceFirstChar { it.uppercase() } ?: "N/D"
    val windKmh = (current.windSpeed * 3.6).toInt()
    val visibilityKm = (current.visibility / 1000)

    val iconCode = current.weather.firstOrNull()?.icon
    val iconUrl = "https://openweathermap.org/img/wn/$iconCode@4x.png"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(lightPurple, lightPurple.copy(alpha = 0.5f))))
            .padding(vertical = 24.dp, horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("AHORA EN", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
            Text(
                cityName.uppercase(),
                fontSize = 24.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            AsyncImage(
                model = iconUrl,
                contentDescription = weatherDesc,
                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text("$tempCelsius°", fontSize = 72.sp, color = Color.White, fontWeight = FontWeight.Light)
            Text(weatherDesc, fontSize = 18.sp, color = Color.White.copy(alpha = 0.9f))
            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                InfoColumn("HUMEDAD", "${current.humidity}%", Filled.WaterDrop)
                InfoColumn("VIENTO", "$windKmh km/h", Filled.Air)
                InfoColumn("VISIBILIDAD", "$visibilityKm km", Filled.Visibility)
            }
        }
    }
}

@Composable
fun InfoColumn(title: String, value: String, icon: ImageVector) {
    // ... (Sin cambios)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = title, tint = Color.White.copy(alpha = 0.8f))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, color = Color.White, fontWeight = FontWeight.Bold)
        Text(title, fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
    }
}

@Composable
fun HourlyForecastSection(hourlyData: List<HourlyWeather>) {
    // ... (Sin cambios)
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("HOY", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(16.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(hourlyData.take(12)) { forecast ->
                HourlyItem(forecast)
            }
        }
    }
}

@Composable
fun HourlyItem(forecast: HourlyWeather) {
    val time = timestampToHour(forecast.timestamp)
    val temp = forecast.temp.toInt()
    val iconCode = forecast.weather.firstOrNull()?.icon
    val iconUrl = "https://openweathermap.org/img/wn/$iconCode@2x.png"

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x33FFFFFF))
            .padding(vertical = 12.dp, horizontal = 16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(time, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
            Spacer(modifier = Modifier.height(8.dp))
            AsyncImage(
                model = iconUrl,
                contentDescription = null,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("${temp}°", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DailyForecastSection(dailyData: List<DailyWeather>) {
    // ... (Sin cambios)
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("PRÓXIMOS DÍAS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            dailyData.drop(1).forEach { forecast ->
                DailyItem(forecast)
            }
        }
    }
}

@Composable
fun DailyItem(forecast: DailyWeather) {
    val day = timestampToDayOfWeek(forecast.timestamp)
    val desc = forecast.weather.firstOrNull()?.description?.replaceFirstChar { it.uppercase() } ?: "N/D"
    val tempHigh = forecast.temp.max.toInt()
    val tempLow = forecast.temp.min.toInt()
    val iconCode = forecast.weather.firstOrNull()?.icon
    val iconUrl = "https://openweathermap.org/img/wn/$iconCode@2x.png"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x33FFFFFF))
            .padding(vertical = 12.dp, horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = iconUrl,
                contentDescription = desc,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(day, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(desc, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            }
            Text("$tempHigh°", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text("$tempLow°", color = Color.White.copy(alpha = 0.7f), fontSize = 16.sp)
        }
    }
}

// --- Funciones de Ayuda (sin cambios) ---
@Composable
private fun timestampToHour(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    val date = Date(timestamp * 1000)
    return sdf.format(date)
}

@Composable
private fun timestampToDayOfWeek(timestamp: Long): String {
    val sdf = SimpleDateFormat("EEEE", Locale("es", "ES"))
    val date = Date(timestamp * 1000)
    return sdf.format(date).replaceFirstChar { it.uppercase() }
}