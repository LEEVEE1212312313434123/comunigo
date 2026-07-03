package com.example.comunigo.ui.maps

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.comunigo.data.model.RouteEntity
import com.example.comunigo.data.model.RouteMetadata
import com.example.comunigo.data.model.RoutePoint
import com.example.comunigo.repository.MapsRepository
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class MapsState {
    object Idle : MapsState()
    object Loading : MapsState()
    data class RoutesLoaded(val routes: List<RouteEntity>) : MapsState()
    data class Error(val message: String) : MapsState()
    object RouteSaved : MapsState()
}

class MapsViewModel : ViewModel() {

    private var mapsRepository: MapsRepository? = null

    private val _mapsState = MutableStateFlow<MapsState>(MapsState.Idle)
    val mapsState: StateFlow<MapsState> = _mapsState.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _isManualRouting = MutableStateFlow(false)
    val isManualRouting: StateFlow<Boolean> = _isManualRouting.asStateFlow()

    private val _currentRoutePoints = MutableStateFlow<List<LatLng>>(emptyList())
    val currentRoutePoints: StateFlow<List<LatLng>> = _currentRoutePoints.asStateFlow()

    private var startTime: Long = 0

    fun initRepository(context: Context) {
        if (mapsRepository == null) {
            mapsRepository = MapsRepository(context)
        }
    }

    fun loadSavedRoutes() {
        _mapsState.value = MapsState.Loading
        viewModelScope.launch {
            val result = mapsRepository?.getSavedRoutes()
            result?.onSuccess { routes ->
                _mapsState.value = MapsState.RoutesLoaded(routes)
            }?.onFailure { error ->
                _mapsState.value = MapsState.Error(error.message ?: "Error al cargar rutas")
            }
        }
    }

    fun startRecording() {
        _isRecording.value = true
        _isManualRouting.value = false
        _currentRoutePoints.value = emptyList()
        startTime = System.currentTimeMillis()
    }

    fun toggleManualRouting() {
        if (_isManualRouting.value) {
            _isManualRouting.value = false
        } else {
            _isManualRouting.value = true
            _isRecording.value = false
            _currentRoutePoints.value = emptyList()
            startTime = System.currentTimeMillis()
        }
    }

    fun addPoint(latLng: LatLng) {
        if (_isRecording.value || _isManualRouting.value) {
            val list = _currentRoutePoints.value.toMutableList()
            list.add(latLng)
            _currentRoutePoints.value = list
        }
    }

    fun stopRecordingAndSave(routeName: String) {
        val points = _currentRoutePoints.value
        
        if (points.isEmpty()) {
            _mapsState.value = MapsState.Error("La ruta está vacía")
            return
        }

        val type = if (_isManualRouting.value) "manual_route" else "track"
        _isRecording.value = false
        _isManualRouting.value = false

        savePoints(routeName, points, type)
    }

    fun saveFavoriteLocation(name: String, latLng: LatLng) {
        savePoints(name, listOf(latLng), "location")
    }

    private fun savePoints(name: String, points: List<LatLng>, type: String) {
        val durationSeconds = (System.currentTimeMillis() - startTime) / 1000

        val routePoints = points.map { RoutePoint(it.latitude, it.longitude) }
        
        var distance = 0.0
        for (i in 0 until points.size - 1) {
            val p1 = points[i]
            val p2 = points[i+1]
            val results = FloatArray(1)
            android.location.Location.distanceBetween(p1.latitude, p1.longitude, p2.latitude, p2.longitude, results)
            distance += results[0]
        }

        val metadata = RouteMetadata(
            name = name,
            points = routePoints,
            distance_meters = distance,
            duration_seconds = durationSeconds,
            type = type
        )

        _mapsState.value = MapsState.Loading
        viewModelScope.launch {
            val result = mapsRepository?.saveRoute(metadata)
            result?.onSuccess {
                _mapsState.value = MapsState.RouteSaved
            }?.onFailure { error ->
                _mapsState.value = MapsState.Error(error.message ?: "Error al guardar")
            }
        }
    }
}
