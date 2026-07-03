package com.example.comunigo.utils

import android.annotation.SuppressLint
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

/**
 * Analizador de imágenes de CameraX para procesar códigos QR utilizando ML Kit.
 */
class QrCodeAnalyzer(
    private val onQrCodeScanned: (String) -> Unit
) : ImageAnalysis.Analyzer {

    private val scanner = BarcodeScanning.getClient()

    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            
            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    for (barcode in barcodes) {
                        // Capturar el valor crudo del QR detectado
                        barcode.rawValue?.let { rawValue ->
                            onQrCodeScanned(rawValue)
                        }
                    }
                }
                .addOnFailureListener {
                    // Manejar errores de lectura aquí si es necesario
                }
                .addOnCompleteListener {
                    // Siempre cerrar la imagen para procesar el siguiente frame
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }
}
