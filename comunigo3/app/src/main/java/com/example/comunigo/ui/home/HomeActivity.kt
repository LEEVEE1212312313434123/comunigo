package com.example.comunigo.ui.home

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.comunigo.ui.chat.ChatFragment
import com.example.comunigo.ui.profile.ProfileFragment
import com.example.comunigo.ui.sos.SosFragment
import com.example.comunigo.ui.contacts.ContactsFragment
import com.example.comunigo.ui.debug.DebugFragment
import com.example.comunigo.ui.settings.SettingsFragment
import com.example.comunigo3.R
import android.content.Intent
import android.view.Menu
import android.view.MenuItem
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ImageView
import androidx.appcompat.widget.Toolbar
import android.widget.Toast
import com.example.comunigo.data.api.ApiClient
import com.example.comunigo.data.api.ApiService
import com.example.comunigo.data.api.ProfileUpdateRequest
import com.example.comunigo.data.api.ChatActionResponse
import com.example.comunigo.utils.ThemeManager
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class HomeActivity : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels()
    private val sharedActionViewModel: SharedActionViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission granted
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        
        askNotificationPermission()

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        
        setupCustomBottomNav()

        // Cargar el fragmento inicial o desde notificación
        handleIntent(intent)
    }

    private fun setupCustomBottomNav() {
        findViewById<LinearLayout>(R.id.nav_home_btn).setOnClickListener {
            switchFragment(HomeFragment())
            updateNavUI(R.id.nav_home_btn)
        }
        findViewById<LinearLayout>(R.id.nav_chat_btn).setOnClickListener {
            switchFragment(ChatFragment())
            updateNavUI(R.id.nav_chat_btn)
        }
        findViewById<LinearLayout>(R.id.nav_listen_btn).setOnClickListener {
            switchFragment(ListenFragment())
            updateNavUI(R.id.nav_listen_btn)
        }
        findViewById<LinearLayout>(R.id.nav_sos_btn).setOnClickListener {
            switchFragment(SosFragment())
            updateNavUI(R.id.nav_sos_btn)
        }
        findViewById<LinearLayout>(R.id.nav_contacts_btn).setOnClickListener {
            switchFragment(ContactsFragment())
            updateNavUI(R.id.nav_contacts_btn)
        }
        findViewById<LinearLayout>(R.id.nav_profile_btn).setOnClickListener {
            switchFragment(ProfileFragment())
            updateNavUI(R.id.nav_profile_btn)
        }
    }

    private fun switchFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
    
    private fun updateNavUI(selectedId: Int) {
        // Reset all
        val buttons = listOf(
            R.id.nav_home_btn, R.id.nav_chat_btn, R.id.nav_listen_btn,
            R.id.nav_sos_btn, R.id.nav_contacts_btn, R.id.nav_profile_btn
        )
        for (id in buttons) {
            val btn = findViewById<LinearLayout>(id)
            val icon = btn.getChildAt(0) as ImageView
            val text = btn.getChildAt(1) as TextView
            
            if (id == selectedId) {
                icon.setColorFilter(android.graphics.Color.parseColor("#1976D2"))
                text.setTextColor(android.graphics.Color.parseColor("#1976D2"))
            } else {
                icon.setColorFilter(android.graphics.Color.GRAY)
                text.setTextColor(android.graphics.Color.GRAY)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        val openSos = intent.getBooleanExtra("open_sos_fragment", false) || intent.hasExtra("sender_name")
        val sosTimestamp = intent.getStringExtra("sos_timestamp") ?: intent.getStringExtra("timestamp")
        
        if (openSos && sosTimestamp != null) {
            val fragment = com.example.comunigo.ui.contacts.FriendProfileFragment().apply {
                arguments = Bundle().apply {
                    putString("sos_timestamp", sosTimestamp)
                    if (intent.hasExtra("sender_name")) {
                        putString("sender_name", intent.getStringExtra("sender_name"))
                        putString("sender_phone", intent.getStringExtra("sender_phone"))
                        putString("sender_email", intent.getStringExtra("sender_email"))
                        putString("lat", intent.getStringExtra("lat"))
                        putString("lng", intent.getStringExtra("lng"))
                    }
                }
            }
            switchFragment(fragment)
            // Quitar la selección visual para indicar que estamos en una pantalla especial
            updateNavUI(-1)
        } else if (supportFragmentManager.findFragmentById(R.id.fragment_container) == null) {
            findViewById<LinearLayout>(R.id.nav_home_btn).performClick()
        }
        
        syncFcmToken()
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                // Ya concedido
            } else if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                // UI educativa si el usuario lo rechazó previamente
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun syncFcmToken() {
        com.google.firebase.messaging.FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                return@addOnCompleteListener
            }
            val token = task.result
            
            lifecycleScope.launch {
                try {
                    val api = ApiClient.getClient(this@HomeActivity).create(ApiService::class.java)
                    val updateRequest = ProfileUpdateRequest(firebaseToken = token)
                    api.updateProfile(updateRequest)
                } catch (e: Exception) {
                    // Ignorar errores silenciosamente para no interrumpir el flujo principal
                }
            }
        }
    }

    fun handleAiAction(response: ChatActionResponse) {
        if (!response.message.isNullOrEmpty()) {
            Toast.makeText(this, response.message, Toast.LENGTH_LONG).show()
        }

        when (response.action) {
            "CHANGE_THEME" -> {
                val themeManager = ThemeManager(this)
                val newTheme = when (response.target?.lowercase()) {
                    "dark", "oscuro" -> ThemeManager.THEME_DARK
                    "light", "claro" -> ThemeManager.THEME_LIGHT
                    else -> ThemeManager.THEME_CUSTOM
                }
                themeManager.saveTheme(newTheme)
                ThemeManager.applyThemeSettings(newTheme)
                recreate()
            }
            "OPEN_SETTINGS" -> {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, SettingsFragment())
                    .addToBackStack(null)
                    .commit()
                updateNavUI(-1)
            }
            "NAVIGATE_TAB" -> {
                when (response.target?.lowercase()) {
                    "home", "inicio" -> findViewById<LinearLayout>(R.id.nav_home_btn).performClick()
                    "chat", "ia" -> findViewById<LinearLayout>(R.id.nav_chat_btn).performClick()
                    "listen", "escucha" -> findViewById<LinearLayout>(R.id.nav_listen_btn).performClick()
                    "sos", "emergencia" -> findViewById<LinearLayout>(R.id.nav_sos_btn).performClick()
                    "contacts", "contactos", "amigos" -> findViewById<LinearLayout>(R.id.nav_contacts_btn).performClick()
                    "profile", "perfil" -> findViewById<LinearLayout>(R.id.nav_profile_btn).performClick()
                }
            }
            "SEND_CHAT_MESSAGE" -> {
                findViewById<LinearLayout>(R.id.nav_chat_btn).performClick()
                lifecycleScope.launch { sharedActionViewModel.emitAction(response) }
            }
            "SEARCH_CONTACT", "MANAGE_CONTACT" -> {
                findViewById<LinearLayout>(R.id.nav_contacts_btn).performClick()
                lifecycleScope.launch { sharedActionViewModel.emitAction(response) }
            }
            "UPDATE_PROFILE" -> {
                findViewById<LinearLayout>(R.id.nav_profile_btn).performClick()
                lifecycleScope.launch { sharedActionViewModel.emitAction(response) }
            }
            "OPEN_SCANNER" -> {
                startActivity(Intent(this, com.example.comunigo.ui.scanner.ScannerActivity::class.java))
            }
            "TRIGGER_SOS" -> {
                findViewById<LinearLayout>(R.id.nav_sos_btn).performClick()
                com.example.comunigo.utils.LocationHelper.getLastLocation(this@HomeActivity) { location ->
                    val userId = com.example.comunigo.utils.TokenManager(this@HomeActivity).getUserId() ?: ""
                    if (location != null) {
                        val alert = com.example.comunigo.data.model.SosAlertDto(
                            userId = userId,
                            latitude = location.latitude,
                            longitude = location.longitude,
                            status = "sent"
                        )
                        lifecycleScope.launch {
                            val repo = com.example.comunigo.repository.SosRepository(this@HomeActivity)
                            repo.sendSos(alert).onSuccess {
                                Toast.makeText(this@HomeActivity, "Alerta SOS enviada", Toast.LENGTH_LONG).show()
                            }.onFailure {
                                Toast.makeText(this@HomeActivity, "Error al enviar SOS", Toast.LENGTH_LONG).show()
                            }
                        }
                    } else {
                        Toast.makeText(this@HomeActivity, "No se pudo obtener ubicación para SOS", Toast.LENGTH_LONG).show()
                    }
                }
            }
            "ADD_COMMUNICATION_PHRASE" -> {
                val text = response.target
                if (!text.isNullOrEmpty()) {
                    lifecycleScope.launch {
                        val repo = com.example.comunigo.repository.CommunicationRepository(this@HomeActivity)
                        repo.savePhrase(text).onSuccess {
                            Toast.makeText(this@HomeActivity, "Frase guardada: $text", Toast.LENGTH_SHORT).show()
                        }.onFailure {
                            Toast.makeText(this@HomeActivity, "Error al guardar frase", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            "UNKNOWN", "ERROR" -> {
                // El mensaje ya se mostró en el Toast
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_home, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_settings) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SettingsFragment())
                .addToBackStack(null)
                .commit()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
