package com.example.comunigo.data.model

data class RouteEntity(
    val id: Int? = null,
    val metadata: RouteMetadata,
    val created_at: String? = null
)

data class RouteMetadata(
    val name: String,
    val points: List<RoutePoint>,
    val distance_meters: Double,
    val duration_seconds: Long,
    val type: String = "track" // 'track', 'location', 'manual_route'
)

data class RoutePoint(
    val lat: Double,
    val lng: Double
)
