package com.example.comunigo.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.comunigo.ui.home.HomeActivity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.example.comunigo.utils.AppLogger
import com.example.comunigo3.R
import com.example.comunigo.data.api.ApiClient
import com.example.comunigo.data.api.ApiService
import com.example.comunigo.data.api.ProfileUpdateRequest
import com.example.comunigo.utils.TokenManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        AppLogger.log("FCM Message received")
        
        val data = remoteMessage.data
        var senderName = "Desconocido"
        var senderPhone = ""
        var senderEmail = ""
        var lat = 0.0
        var lng = 0.0
        var timestamp = ""
        var isSosAlert = false

        if (data.containsKey("sender_name")) {
            isSosAlert = true
            senderName = data["sender_name"] ?: "Desconocido"
            senderPhone = data["sender_phone"] ?: ""
            senderEmail = data["sender_email"] ?: ""
            lat = data["lat"]?.toDoubleOrNull() ?: 0.0
            lng = data["lng"]?.toDoubleOrNull() ?: 0.0
            timestamp = data["timestamp"] ?: ""

            val alert = com.example.comunigo.data.model.SosAlert(
                senderName = senderName,
                senderPhone = senderPhone,
                senderEmail = senderEmail,
                latitude = lat,
                longitude = lng,
                timestamp = timestamp
            )
            com.example.comunigo.utils.SosLocalDataManager(this).saveSosAlert(alert)
        }
        
        if (remoteMessage.notification != null) {
            val titulo = remoteMessage.notification!!.title ?: "Alerta Comunigo"
            val cuerpo = remoteMessage.notification!!.body ?: "Tienes una nueva notificación."
            
            mostrarNotificacionNativa(titulo, cuerpo, isSosAlert, timestamp)
        }
    }

    override fun onNewToken(token: String) {
        AppLogger.log("FCM New token: $token")
        
        // Si hay una sesión activa, enviamos el token al servidor
        val tokenManager = TokenManager(this)
        if (!tokenManager.getToken().isNullOrEmpty()) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val api = ApiClient.getClient(this@MyFirebaseMessagingService).create(ApiService::class.java)
                    val updateRequest = ProfileUpdateRequest(firebaseToken = token)
                    api.updateProfile(updateRequest)
                    AppLogger.log("FCM Token enviado exitosamente desde onNewToken")
                } catch (e: Exception) {
                    AppLogger.log("Error al enviar FCM Token desde onNewToken: ${e.message}")
                }
            }
        }
    }

    private fun mostrarNotificacionNativa(title: String, messageBody: String, isSosAlert: Boolean, timestamp: String) {
        val intent = Intent(this, HomeActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            if (isSosAlert) {
                putExtra("open_sos_fragment", true)
                putExtra("sos_timestamp", timestamp)
            }
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this, System.currentTimeMillis().toInt(), intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val channelId = "canal_sos_id"
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        
        // 1. Crear el canal de notificaciones (Obligatorio desde Android 8.0+)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Alertas SOS",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Canal para notificaciones de emergencia y SOS"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // 2. Construir la notificación visual
        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher_round) // Ajustado al ícono disponible
            .setContentTitle(title)
            .setContentText(messageBody)
            .setAutoCancel(true) // Se borra al hacerle clic
            .setSound(defaultSoundUri)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)

        // 3. Lanzarla
        notificationManager.notify(System.currentTimeMillis().toInt(), notificationBuilder.build())
    }
}
