package com.example.weatherapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// El UiState ahora también guardará el nombre de la ciudad
sealed interface WeatherUiState {
    object Loading : WeatherUiState
    data class Success(
        val data: WeatherResponse,
        val cityName: String // <-- CAMBIO: Añadimos el nombre
    ) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

class WeatherViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val apiKey = "9107a1ed1f68674824f2592e283aadba"

    init {
        // Carga el clima de Madrid al iniciar
        fetchWeatherByCityName(cityName =  "Madrid")
    }

    fun fetchWeatherByCityName(cityName: String) {
        _uiState.value = WeatherUiState.Loading
        viewModelScope.launch {
            try {
                // 1. Obtener coordenadas de la ciudad
                val geoResponse = RetrofitInstance.api.getCoordinates(
                    cityName = cityName,
                    apiKey = apiKey
                )

                if (geoResponse.isNotEmpty()) {
                    val city = geoResponse.first()

                    // 2. Usar esas coordenadas para obtener el clima
                    // (Llamamos a la función que ya teníamos)
                    fetchWeather(city.lat, city.lon, city.name)

                } else {
                    _uiState.value = WeatherUiState.Error("Ciudad no encontrada")
                }
            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    // --- Esta función ahora es privada y acepta el nombre ---
    private fun fetchWeather(lat: Double, lon: Double, cityName: String) {
        // No ponemos "Loading" aquí, porque ya lo hizo la función de búsqueda
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getWeather(
                    lat = lat,
                    lon = lon,
                    apiKey = apiKey
                )
                // Actualizamos el estado con los datos Y el nombre
                _uiState.value = WeatherUiState.Success(response, cityName)

            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error(e.message ?: "Error desconocido")
            }
        }
    }
}