package com.example.comunigo.nfc

import android.nfc.cardemulation.HostApduService
import android.os.Bundle
import com.example.comunigo.utils.AppLogger
import com.example.comunigo.utils.TokenManager

class NfcPaymentApduService : HostApduService() {

    companion object {
        // AID matching apdu_service.xml
        private const val AID = "F222222222"
        private fun hexStringToByteArray(s: String): ByteArray {
            val len = s.length
            val data = ByteArray(len / 2)
            var i = 0
            while (i < len) {
                data[i / 2] = ((Character.digit(s[i], 16) shl 4)
                        + Character.digit(s[i + 1], 16)).toByte()
                i += 2
            }
            return data
        }

        private val SELECT_APDU = byteArrayOf(
            0x00.toByte(), // CLA
            0xA4.toByte(), // INS
            0x04.toByte(), // P1
            0x00.toByte(), // P2
            (AID.length / 2).toByte() // Lc
        ) + hexStringToByteArray(AID)
    }

    override fun processCommandApdu(commandApdu: ByteArray?, extras: Bundle?): ByteArray {
        if (commandApdu == null) return hexStringToByteArray("6F00")

        AppLogger.log("NFC HCE Command received: ${commandApdu.toHex()}")

        if (commandApdu.contentEquals(SELECT_APDU)) {
            val tokenManager = TokenManager(this)
            val userId = tokenManager.getUserId()
            if (userId != null && userId.isNotEmpty()) {
                try {
                    AppLogger.log("NFC HCE Responding with userId: $userId")
                    val response = userId.toByteArray(Charsets.UTF_8)
                    // Add status word 9000 (Success)
                    return response + byteArrayOf(0x90.toByte(), 0x00.toByte())
                } catch (e: Exception) {
                    AppLogger.log("NFC HCE Error responding: ${e.message}")
                }
            }
        }

        // Return error status word
        return hexStringToByteArray("6F00")
    }

    override fun onDeactivated(reason: Int) {
        AppLogger.log("NFC HCE Deactivated: $reason")
    }

    private fun ByteArray.toHex(): String = joinToString(separator = "") { eachByte -> "%02x".format(eachByte) }
}
