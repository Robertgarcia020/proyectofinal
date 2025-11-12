package com.example.weatherapp

import com.google.gson.annotations.SerializedName

// Contenedor principal
data class WeatherResponse(
    @SerializedName("current") val current: CurrentWeather,
    @SerializedName("hourly") val hourly: List<HourlyWeather>,
    @SerializedName("daily") val daily: List<DailyWeather>
)

// Clima Actual
data class CurrentWeather(
    @SerializedName("temp") val temp: Double,
    @SerializedName("weather") val weather: List<WeatherDescription>,
    @SerializedName("humidity") val humidity: Int,
    @SerializedName("wind_speed") val windSpeed: Double,
    @SerializedName("visibility") val visibility: Int
)

// Pronóstico por Hora
data class HourlyWeather(
    @SerializedName("dt") val timestamp: Long,
    @SerializedName("temp") val temp: Double,
    @SerializedName("weather") val weather: List<WeatherDescription>
)

// Pronóstico por Día
data class DailyWeather(
    @SerializedName("dt") val timestamp: Long,
    @SerializedName("temp") val temp: DailyTemp,
    @SerializedName("weather") val weather: List<WeatherDescription>
)

// Clases de ayuda
data class WeatherDescription(
    @SerializedName("description") val description: String,
    @SerializedName("icon") val icon: String
)

data class DailyTemp(
    @SerializedName("min") val min: Double,
    @SerializedName("max") val max: Double
)
data class GeoResponse(
    val name: String,
    val lat: Double,
    val lon: Double
)