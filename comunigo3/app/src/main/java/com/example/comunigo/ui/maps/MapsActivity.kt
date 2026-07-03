package com.example.comunigo.ui.maps

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.comunigo.data.model.RouteEntity
import com.example.comunigo3.databinding.ActivityMapsBinding
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.material.bottomsheet.BottomSheetBehavior
import kotlinx.coroutines.launch

class MapsActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMapsBinding
    private val viewModel: MapsViewModel by viewModels()
    
    private lateinit var mMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private var currentPolyline: Polyline? = null
    
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<*>
    private lateinit var routeAdapter: RouteAdapter

    // Manejador de solicitud de permisos
    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) -> {
                enableMyLocation()
            }
            permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false) -> {
                enableMyLocation()
            }
            else -> {
                Toast.makeText(this, "Permisos de ubicación denegados", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel.initRepository(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        bottomSheetBehavior = BottomSheetBehavior.from(binding.bottomSheet)
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN

        routeAdapter = RouteAdapter(emptyList()) { selectedRoute ->
            drawSavedRouteOnMap(selectedRoute)
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
        }
        binding.rvRoutes.layoutManager = LinearLayoutManager(this)
        binding.rvRoutes.adapter = routeAdapter

        val mapFragment = supportFragmentManager
            .findFragmentById(com.example.comunigo3.R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

        setupListeners()
        setupLocationCallback()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.fabMyLocation.setOnClickListener {
            enableMyLocation()
        }

        binding.fabRecordRoute.setOnClickListener {
            if (viewModel.isRecording.value) {
                stopLocationUpdates()
                showSaveRouteDialog()
            } else {
                startLocationUpdates()
                viewModel.startRecording()
            }
        }

        binding.fabManualRoute.setOnClickListener {
            if (viewModel.isManualRouting.value) {
                binding.fabManualRoute.setImageResource(android.R.drawable.ic_menu_edit)
                showSaveRouteDialog()
            } else {
                binding.fabManualRoute.setImageResource(android.R.drawable.ic_menu_save)
                viewModel.toggleManualRouting()
                Toast.makeText(this, "Toca el mapa para añadir puntos", Toast.LENGTH_SHORT).show()
            }
        }

        binding.fabMyRoutes.setOnClickListener {
            if (bottomSheetBehavior.state == BottomSheetBehavior.STATE_EXPANDED) {
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
            } else {
                viewModel.loadSavedRoutes()
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
            }
        }
    }

    private fun setupLocationCallback() {
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                for (location in locationResult.locations) {
                    val latLng = LatLng(location.latitude, location.longitude)
                    viewModel.addPoint(latLng)
                    mMap.animateCamera(CameraUpdateFactory.newLatLng(latLng))
                }
            }
        }
    }

    private fun startLocationUpdates() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
                .setMinUpdateIntervalMillis(2000)
                .build()

            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
            binding.fabRecordRoute.setImageResource(android.R.drawable.ic_media_pause)
            val msg = "Grabando ruta GPS..."
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            binding.root.announceForAccessibility(msg)
        } else {
            checkLocationPermission()
        }
    }

    private fun stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
        binding.fabRecordRoute.setImageResource(android.R.drawable.ic_media_play)
    }

    private fun showSaveRouteDialog() {
        val input = EditText(this)
        input.hint = "Nombre"

        AlertDialog.Builder(this)
            .setTitle("Guardar")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val name = input.text.toString()
                if (name.isNotBlank()) {
                    viewModel.stopRecordingAndSave(name)
                } else {
                    Toast.makeText(this, "Nombre inválido", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Descartar") { _, _ ->
                viewModel.stopRecordingAndSave("")
            }
            .show()
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        checkLocationPermission()

        mMap.setOnMapLongClickListener { latLng ->
            if (viewModel.isManualRouting.value) {
                viewModel.addPoint(latLng)
            } else {
                showMapOptionsDialog(latLng)
            }
        }
    }

    private fun showMapOptionsDialog(latLng: LatLng) {
        val options = arrayOf("Navegar Aquí (Google Maps)", "Guardar como Ubicación Favorita")
        AlertDialog.Builder(this)
            .setTitle("Opciones")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> navigateToLocation(latLng)
                    1 -> promptSaveLocation(latLng)
                }
            }
            .show()
    }

    private fun navigateToLocation(latLng: LatLng) {
        val gmmIntentUri = Uri.parse("google.navigation:q=${latLng.latitude},${latLng.longitude}")
        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
        mapIntent.setPackage("com.google.android.apps.maps")
        if (mapIntent.resolveActivity(packageManager) != null) {
            startActivity(mapIntent)
        } else {
            Toast.makeText(this, "Google Maps no está instalado", Toast.LENGTH_SHORT).show()
        }
    }

    private fun promptSaveLocation(latLng: LatLng) {
        val input = EditText(this)
        input.hint = "Nombre de la ubicación"

        AlertDialog.Builder(this)
            .setTitle("Guardar Ubicación")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val name = input.text.toString()
                if (name.isNotBlank()) {
                    viewModel.saveFavoriteLocation(name, latLng)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation()
        } else {
            locationPermissionRequest.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    private fun enableMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.isMyLocationEnabled = true
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val currentLatLng = LatLng(location.latitude, location.longitude)
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
                }
            }
        }
    }

    private fun drawPolyline(points: List<LatLng>) {
        currentPolyline?.remove()
        val polylineOptions = PolylineOptions()
            .addAll(points)
            .color(Color.BLUE)
            .width(10f)
        currentPolyline = mMap.addPolyline(polylineOptions)
    }

    private fun drawSavedRouteOnMap(route: RouteEntity) {
        mMap.clear()
        val latLngs = route.metadata.points.map { LatLng(it.lat, it.lng) }
        
        if (route.metadata.type == "location" && latLngs.isNotEmpty()) {
            mMap.addMarker(MarkerOptions().position(latLngs.first()).title(route.metadata.name))
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLngs.first(), 16f))
        } else {
            drawPolyline(latLngs)
            if (latLngs.isNotEmpty()) {
                mMap.addMarker(MarkerOptions().position(latLngs.first()).title("Inicio: ${route.metadata.name}"))
                mMap.addMarker(MarkerOptions().position(latLngs.last()).title("Fin: ${route.metadata.name}"))
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLngs.first(), 14f))
            }
        }
        
        showShareRouteDialog(route)
    }

    private fun showShareRouteDialog(route: RouteEntity) {
        AlertDialog.Builder(this)
            .setTitle(route.metadata.name)
            .setMessage("¿Deseas compartir esto con alguien?")
            .setPositiveButton("Compartir") { _, _ ->
                shareRoute(route)
            }
            .setNegativeButton("Cerrar", null)
            .show()
    }

    private fun shareRoute(route: RouteEntity) {
        val points = route.metadata.points
        if (points.isEmpty()) return

        val url = if (route.metadata.type == "location" || points.size == 1) {
            "https://www.google.com/maps/search/?api=1&query=${points.first().lat},${points.first().lng}"
        } else {
            val origin = "${points.first().lat},${points.first().lng}"
            val dest = "${points.last().lat},${points.last().lng}"
            "https://www.google.com/maps/dir/?api=1&origin=$origin&destination=$dest"
        }

        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, "¡Mira '${route.metadata.name}' en Comunigo!\n$url")
            type = "text/plain"
        }

        val shareIntent = Intent.createChooser(sendIntent, "Compartir mediante...")
        startActivity(shareIntent)
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.currentRoutePoints.collect { points ->
                        if (points.isNotEmpty()) {
                            drawPolyline(points)
                        }
                    }
                }
                
                launch {
                    viewModel.mapsState.collect { state ->
                        when (state) {
                            is MapsState.Idle -> {}
                            is MapsState.Loading -> { }
                            is MapsState.RoutesLoaded -> {
                                routeAdapter.updateData(state.routes)
                            }
                            is MapsState.Error -> {
                                Toast.makeText(this@MapsActivity, state.message, Toast.LENGTH_SHORT).show()
                                binding.root.announceForAccessibility(state.message)
                            }
                            is MapsState.RouteSaved -> {
                                val msg = "Guardado exitosamente"
                                Toast.makeText(this@MapsActivity, msg, Toast.LENGTH_SHORT).show()
                                binding.root.announceForAccessibility(msg)
                                currentPolyline?.remove()
                                mMap.clear()
                            }
                        }
                    }
                }
            }
        }
    }
}
