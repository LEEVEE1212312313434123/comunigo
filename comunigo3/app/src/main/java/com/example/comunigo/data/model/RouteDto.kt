package com.example.comunigo.data.model

import com.google.gson.annotations.SerializedName

/**
 * Representa una ruta de transporte en el mapa.
 */
data class RouteDto(
    @SerializedName("id")
    val id: String = "",
    
    @SerializedName("routeName")
    val routeName: String = "",
    
    @SerializedName("originLat")
    val originLat: Double = 0.0,
    
    @SerializedName("originLng")
    val originLng: Double = 0.0,
    
    @SerializedName("destinationLat")
    val destinationLat: Double = 0.0,
    
    @SerializedName("destinationLng")
    val destinationLng: Double = 0.0,
    
    @SerializedName("currentLat")
    val currentLat: Double? = null,
    
    @SerializedName("currentLng")
    val currentLng: Double? = null
)
