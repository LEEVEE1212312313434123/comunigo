package com.example.comunigo.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.activityViewModels
import com.example.comunigo3.R
import kotlinx.coroutines.launch
import com.bumptech.glide.Glide
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import com.example.comunigo.ui.auth.LoginActivity
import com.example.comunigo.ui.scanner.ScannerActivity
import com.example.comunigo.ui.home.SharedActionViewModel
import com.example.comunigo.utils.TokenManager
import com.google.gson.Gson
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import androidx.activity.result.contract.ActivityResultContracts
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import com.example.comunigo.data.api.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProfileFragment : Fragment() {

    private val viewModel: ProfileViewModel by viewModels()
    private val sharedActionViewModel: SharedActionViewModel by activityViewModels()

    private lateinit var ivProfilePicture: ImageView
    private lateinit var btnUploadPhoto: View
    private lateinit var etName: EditText
    private lateinit var tvEmail: TextView
    private lateinit var etPhone: EditText
    private lateinit var spinnerLanguage: Spinner
    private lateinit var etFirebaseToken: EditText
    private lateinit var etAddress: EditText
    private lateinit var etEmergencyContactName: EditText
    private lateinit var etEmergencyContactPhone: EditText
    private lateinit var etBloodType: EditText
    private lateinit var etDisability: EditText
    private lateinit var spinnerDisabilityLevel: Spinner
    private lateinit var btnEditProfile: Button
    private lateinit var btnSaveProfile: Button
    private lateinit var btnDeleteAccount: Button
    private lateinit var btnLogout: Button
    private lateinit var btnScanQr: Button
    private lateinit var ivQrCode: ImageView
    private lateinit var progressBar: ProgressBar

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            viewLifecycleOwner.lifecycleScope.launch {
                progressBar.visibility = View.VISIBLE
                try {
                    val file = File(requireContext().cacheDir, "upload_avatar.jpg")
                    val inputStream = requireContext().contentResolver.openInputStream(uri)
                    val outputStream = FileOutputStream(file)
                    inputStream?.copyTo(outputStream)
                    inputStream?.close()
                    outputStream.close()

                    val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                    val body = MultipartBody.Part.createFormData("image", file.name, requestFile)
                    
                    val apiService = ApiClient.getClient(requireContext()).create(com.example.comunigo.data.api.ApiService::class.java)
                    val response = apiService.uploadAvatar(body)
                    
                    if (response.isSuccessful) {
                        Toast.makeText(requireContext(), "Foto actualizada", Toast.LENGTH_SHORT).show()
                        viewModel.loadProfile()
                    } else {
                        Toast.makeText(requireContext(), "Error al subir", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                } finally {
                    progressBar.visibility = View.GONE
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Inicializar vistas
        ivProfilePicture = view.findViewById(R.id.ivProfilePicture)
        btnUploadPhoto = view.findViewById(R.id.btnUploadPhoto)
        etName = view.findViewById(R.id.etName)
        tvEmail = view.findViewById(R.id.tvEmail)
        etPhone = view.findViewById(R.id.etPhone)
        spinnerLanguage = view.findViewById(R.id.spinnerLanguage)
        etFirebaseToken = view.findViewById(R.id.etFirebaseToken)
        etAddress = view.findViewById(R.id.etAddress)
        etEmergencyContactName = view.findViewById(R.id.etEmergencyContactName)
        etEmergencyContactPhone = view.findViewById(R.id.etEmergencyContactPhone)
        etBloodType = view.findViewById(R.id.etBloodType)
        etDisability = view.findViewById(R.id.etDisability)
        spinnerDisabilityLevel = view.findViewById(R.id.spinnerDisabilityLevel)
        btnEditProfile = view.findViewById(R.id.btnEditProfile)
        btnSaveProfile = view.findViewById(R.id.btnSaveProfile)
        btnDeleteAccount = view.findViewById(R.id.btnDeleteAccount)
        btnLogout = view.findViewById(R.id.btnLogout)
        btnScanQr = view.findViewById(R.id.btnScanQr)
        ivQrCode = view.findViewById(R.id.ivQrCode)
        progressBar = view.findViewById(R.id.progressBar)

        setupSpinner()
        setupListeners()
        observeViewModel()

        // Cargar datos iniciales
        viewModel.loadProfile()
    }

    private fun setupSpinner() {
        val languages = arrayOf("es", "en")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, languages)
        spinnerLanguage.adapter = adapter
        
        val levels = (1..10).map { it.toString() }.toTypedArray()
        val levelsAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, levels)
        spinnerDisabilityLevel.adapter = levelsAdapter
    }

    private fun setProfileEditingEnabled(enabled: Boolean) {
        etName.isEnabled = enabled
        etPhone.isEnabled = enabled
        spinnerLanguage.isEnabled = enabled
        etAddress.isEnabled = enabled
        etEmergencyContactName.isEnabled = enabled
        etEmergencyContactPhone.isEnabled = enabled
        etBloodType.isEnabled = enabled
        etDisability.isEnabled = enabled
        spinnerDisabilityLevel.isEnabled = enabled

        btnUploadPhoto.visibility = if (enabled) View.VISIBLE else View.GONE
        btnSaveProfile.visibility = if (enabled) View.VISIBLE else View.GONE
        btnEditProfile.visibility = if (enabled) View.GONE else View.VISIBLE
    }

    private fun setupListeners() {
        btnEditProfile.setOnClickListener {
            setProfileEditingEnabled(true)
        }

        btnSaveProfile.setOnClickListener {
            val name = etName.text.toString()
            val phone = etPhone.text.toString()
            val language = spinnerLanguage.selectedItem.toString()
            val address = etAddress.text.toString().takeIf { it.isNotBlank() }
            val emergencyContactName = etEmergencyContactName.text.toString().takeIf { it.isNotBlank() }
            val emergencyContactPhone = etEmergencyContactPhone.text.toString().takeIf { it.isNotBlank() }
            val bloodType = etBloodType.text.toString().takeIf { it.isNotBlank() }
            val disability = etDisability.text.toString().takeIf { it.isNotBlank() }
            val disabilityLevel = spinnerDisabilityLevel.selectedItem?.toString()?.takeIf { it.isNotBlank() }
            
            viewModel.updateProfile(
                name = name, 
                phone = phone, 
                language = language,
                address = address,
                emergencyContactName = emergencyContactName,
                emergencyContactPhone = emergencyContactPhone,
                bloodType = bloodType,
                disability = disability,
                disabilityLevel = disabilityLevel
            )
        }

        btnDeleteAccount.setOnClickListener {
            // Se debería mostrar un diálogo de confirmación aquí
            viewModel.deleteProfile()
        }

        btnUploadPhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        btnScanQr.setOnClickListener {
            val intent = Intent(requireContext(), ScannerActivity::class.java)
            startActivity(intent)
        }

        btnLogout.setOnClickListener {
            val tokenManager = TokenManager(requireContext())
            tokenManager.clearSession()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.profileState.collect { state ->
                    when (state) {
                        is ProfileState.Idle -> {
                            progressBar.visibility = View.GONE
                        }
                        is ProfileState.Loading -> {
                            progressBar.visibility = View.VISIBLE
                        }
                        is ProfileState.Success -> {
                            progressBar.visibility = View.GONE
                            val profileData = state.profile
                            etName.setText(profileData.name)
                            tvEmail.text = profileData.email
                            etPhone.setText(profileData.phone)
                            
                            val langPosition = if (profileData.language == "en") 1 else 0
                            spinnerLanguage.setSelection(langPosition)
                            
                            val currentLocales = AppCompatDelegate.getApplicationLocales()
                            val currentLang = if (currentLocales.isEmpty) "es" else currentLocales[0]?.language ?: "es"
                            val backendLang = profileData.language ?: "es"
                            
                            if (backendLang != currentLang) {
                                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(backendLang))
                            }
                            
                            etAddress.setText(profileData.address ?: "")
                            etEmergencyContactName.setText(profileData.emergencyContactName ?: "")
                            etEmergencyContactPhone.setText(profileData.emergencyContactPhone ?: "")
                            etBloodType.setText(profileData.bloodType ?: "")
                            etDisability.setText(profileData.disability ?: "")
                            
                            val level = profileData.disabilityLevel?.toIntOrNull()
                            if (level != null && level in 1..10) {
                                spinnerDisabilityLevel.setSelection(level - 1)
                            } else {
                                spinnerDisabilityLevel.setSelection(0)
                            }
                            
                            val photoUrl = profileData.profileImageUrl
                            if (!photoUrl.isNullOrEmpty()) {
                                val fullUrl = if (photoUrl.startsWith("http")) photoUrl else "https://implement-ninetieth-vascular.ngrok-free.dev/public/images/" + photoUrl
                                Glide.with(this@ProfileFragment)
                                    .load(fullUrl)
                                    .placeholder(R.mipmap.ic_launcher_round)
                                    .circleCrop()
                                    .into(ivProfilePicture)
                            }
                            
                            generateProfileQr(profileData.id, profileData.name ?: "", profileData.phone ?: "", profileData.email ?: "")
                            setProfileEditingEnabled(false)
                        }
                        is ProfileState.UpdateSuccess -> {
                            progressBar.visibility = View.GONE
                            Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                            setProfileEditingEnabled(false)
                        }
                        is ProfileState.Error -> {
                            progressBar.visibility = View.GONE
                            Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
        
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                sharedActionViewModel.aiActionFlow.collect { actionResponse ->
                    if (actionResponse.action == "UPDATE_PROFILE") {
                        val fields = actionResponse.fields
                        if (fields != null) {
                            setProfileEditingEnabled(true)
                            
                            fields["name"]?.let { etName.setText(it) }
                            fields["phone"]?.let { etPhone.setText(it) }
                            fields["address"]?.let { etAddress.setText(it) }
                            fields["language"]?.let { lang ->
                                val position = if (lang.lowercase().startsWith("en")) 1 else 0
                                spinnerLanguage.setSelection(position)
                            }
                            fields["emergency_contact_name"]?.let { etEmergencyContactName.setText(it) }
                            fields["emergency_contact_phone"]?.let { etEmergencyContactPhone.setText(it) }
                            fields["blood_type"]?.let { etBloodType.setText(it) }
                            fields["disability"]?.let { etDisability.setText(it) }
                            fields["disability_level"]?.let { levelStr ->
                                val level = levelStr.toIntOrNull()
                                if (level != null && level in 1..10) {
                                    spinnerDisabilityLevel.setSelection(level - 1)
                                }
                            }
                            
                            // Automáticamente guardar
                            btnSaveProfile.performClick()
                        }
                    }
                }
            }
        }
    }
    
    private fun generateProfileQr(userId: String, name: String, phone: String, email: String) {
        val payload = mapOf(
            "type" to "profile",
            "userId" to userId,
            "name" to name,
            "phone" to phone,
            "email" to email
        )
        val jsonPayload = Gson().toJson(payload)
        
        try {
            val writer = QRCodeWriter()
            val bitMatrix = writer.encode(jsonPayload, BarcodeFormat.QR_CODE, 512, 512)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }
            ivQrCode.setImageBitmap(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
