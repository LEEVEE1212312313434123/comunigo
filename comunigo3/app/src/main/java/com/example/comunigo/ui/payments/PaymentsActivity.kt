package com.example.comunigo.ui.payments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.comunigo.data.model.PaymentDto
import com.example.comunigo3.databinding.ActivityPaymentsBinding
import com.example.comunigo3.databinding.ItemPaymentHistoryBinding
import com.example.comunigo.ui.scanner.ScannerActivity
import com.example.comunigo.utils.TokenManager
import com.example.comunigo.utils.AppLogger
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.IsoDep
import android.graphics.Bitmap
import android.graphics.Color
import android.widget.ImageView
import com.google.gson.Gson
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class  PaymentsActivity : AppCompatActivity(), NfcAdapter.ReaderCallback {

    companion object {
        const val EXTRA_UNIT_ID = "extra_unit_id"
        const val EXTRA_AMOUNT = "extra_amount"
    }

    private lateinit var binding: ActivityPaymentsBinding
    private val viewModel: PaymentsViewModel by viewModels()
    private lateinit var adapter: PaymentAdapter
    private var nfcAdapter: NfcAdapter? = null
    private var myUserId: String = ""
    private var nfcMode: String = "" // "pay" or "charge"
    private var nfcAmount: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val tokenManager = TokenManager(this)
        myUserId = tokenManager.getUserId() ?: ""

        nfcAdapter = NfcAdapter.getDefaultAdapter(this)

        setupRecyclerView()
        setupListeners()
        observeViewModel()

        // Si llegamos desde el Scanner, procesar el pago directamente
        val receiverId = intent.getStringExtra(EXTRA_UNIT_ID)
        val amount = intent.getDoubleExtra(EXTRA_AMOUNT, 0.0)
        if (!receiverId.isNullOrEmpty() && amount > 0) {
            viewModel.processPayment(receiverId, amount, "qr")
        } else {
            viewModel.loadHistory()
        }
    }

    override fun onResume() {
        super.onResume()
        nfcAdapter?.enableReaderMode(
            this,
            this,
            NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK,
            null
        )
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableReaderMode(this)
    }

    override fun onTagDiscovered(tag: Tag?) {
        AppLogger.log("NFC Tag discovered in Reader Mode")
        val isoDep = IsoDep.get(tag)
        if (isoDep != null) {
            try {
                isoDep.connect()
                // SELECT APDU matching our service: F222222222
                val selectApdu = byteArrayOf(0x00.toByte(), 0xA4.toByte(), 0x04.toByte(), 0x00.toByte(), 0x05.toByte(), 
                    0xF2.toByte(), 0x22.toByte(), 0x22.toByte(), 0x22.toByte(), 0x22.toByte())
                
                val result = isoDep.transceive(selectApdu)
                if (result.size >= 2) {
                    val statusWord = byteArrayOf(result[result.size - 2], result[result.size - 1])
                    if (statusWord[0] == 0x90.toByte() && statusWord[1] == 0x00.toByte()) {
                        val senderUserId = String(result.copyOfRange(0, result.size - 2), Charsets.UTF_8)
                        AppLogger.log("NFC HCE Read successful: Sender ID = $senderUserId")
                        
                        if (nfcMode.isNotEmpty() && nfcAmount > 0) {
                            runOnUiThread {
                                if (nfcMode == "charge") {
                                    showNfcConfirmDialog("Cobro", "Cobrar a $senderUserId", senderUserId, nfcAmount, "charge")
                                } else {
                                    showNfcConfirmDialog("Pago", "Pagar a $senderUserId", senderUserId, nfcAmount, "pay")
                                }
                                nfcMode = ""
                                nfcAmount = 0.0
                            }
                        } else {
                            runOnUiThread {
                                Toast.makeText(this@PaymentsActivity, "Primero selecciona Pagar o Cobrar e ingresa un monto.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                isoDep.close()
            } catch (e: Exception) {
                AppLogger.log("NFC Reader Error: ${e.message}")
            }
        }
    }

    private fun showNfcConfirmDialog(title: String, message: String, targetId: String, amount: Double, direction: String) {
        if (targetId == myUserId) {
            Toast.makeText(this, "Acción no se puede realizar: debe ser de usuario a distinto usuario", Toast.LENGTH_LONG).show()
            return
        }

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage("$message la cantidad de \$${"%.2f".format(amount)}?")
            .setPositiveButton("Confirmar") { _, _ ->
                viewModel.processPayment(targetId, amount, "nfc", direction)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun setupRecyclerView() {
        adapter = PaymentAdapter()
        binding.rvPayments.apply {
            layoutManager = LinearLayoutManager(this@PaymentsActivity)
            addItemDecoration(DividerItemDecoration(this@PaymentsActivity, DividerItemDecoration.VERTICAL))
            adapter = this@PaymentsActivity.adapter
        }
    }

    private fun setupListeners() {
        binding.fabScan.setOnClickListener {
            startActivity(Intent(this, ScannerActivity::class.java))
        }
        binding.fabReceiveQr.setOnClickListener {
            val input = android.widget.EditText(this)
            input.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Monto a cobrar")
                .setView(input)
                .setPositiveButton("Generar QR") { _, _ ->
                    val amountText = input.text.toString()
                    val amount = amountText.toDoubleOrNull()
                    if (amount != null && amount > 0) {
                        generateAndShowQr(amount)
                    } else {
                        Toast.makeText(this, "Monto inválido", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        binding.fabNfc.setOnClickListener {
            val options = arrayOf("Pagar", "Cobrar")
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("NFC: Selecciona una acción")
                .setItems(options) { _, which ->
                    val action = if (which == 0) "pay" else "charge"
                    val input = android.widget.EditText(this)
                    input.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
                    
                    androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Monto a " + (if (action == "pay") "pagar" else "cobrar"))
                        .setView(input)
                        .setPositiveButton("Continuar") { _, _ ->
                            val amountText = input.text.toString()
                            val amount = amountText.toDoubleOrNull()
                            if (amount != null && amount > 0) {
                                nfcMode = action
                                nfcAmount = amount
                                val msg = if (action == "pay") "Acerca tu celular al celular del cobrador." else "Acerca el celular del cliente al tuyo."
                                androidx.appcompat.app.AlertDialog.Builder(this)
                                    .setTitle("Listo para NFC")
                                    .setMessage(msg)
                                    .setPositiveButton("OK", null)
                                    .show()
                            } else {
                                Toast.makeText(this, "Monto inválido", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .setNegativeButton("Cancelar", null)
                        .show()
                }
                .show()
        }
    }

    private fun generateAndShowQr(amount: Double) {
        val payload = mapOf(
            "type" to "payment",
            "unitId" to myUserId,
            "amount" to amount
        )
        val jsonPayload = Gson().toJson(payload)

        val imageView = ImageView(this).apply {
            setPadding(32, 32, 32, 32)
        }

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
            imageView.setImageBitmap(bitmap)
        } catch (e: Exception) {
            AppLogger.log("Error generando QR: ${e.message}")
        }

        val msg = "Código QR generado para Cobrar \$${"%.2f".format(amount)}"
        binding.root.announceForAccessibility(msg)
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Código QR para Cobrar")
            .setMessage("Muestra este código al pagador para recibir \$${"%.2f".format(amount)}")
            .setView(imageView)
            .setPositiveButton("Cerrar", null)
            .show()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.paymentsState.collect { state ->
                    when (state) {
                        is PaymentsState.Idle -> {
                            binding.progressBar.visibility = View.GONE
                        }
                        is PaymentsState.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                        }
                        is PaymentsState.HistoryLoaded -> {
                            binding.progressBar.visibility = View.GONE
                            adapter.submitList(state.payments)
                            
                            var balance = 0.0
                            state.payments.forEach { p ->
                                if (p.receiverUserId == myUserId) {
                                    balance += p.amount
                                } else if (p.senderUserId == myUserId) {
                                    balance -= p.amount
                                }
                            }
                            val prefix = if (balance < 0) "-" else ""
                            binding.tvTotalBalance.text = "$prefix$${"%.2f".format(Math.abs(balance))}"
                            
                            if (state.payments.isNotEmpty()) {
                                val latest = state.payments.first()
                                binding.tvLastUnit.text = "Último: " + (if (latest.senderUserId == myUserId) "Enviado a: ${latest.receiverUserId}" else "Recibido de: ${latest.senderUserId}")
                            } else {
                                binding.tvLastUnit.text = "Sin movimientos recientes"
                            }
                        }
                        is PaymentsState.PaymentSuccess -> {
                            binding.progressBar.visibility = View.GONE
                            val msg = "✅ Pago procesado exitosamente"
                            Toast.makeText(this@PaymentsActivity, msg, Toast.LENGTH_SHORT).show()
                            binding.root.announceForAccessibility(msg)
                        }
                        is PaymentsState.Error -> {
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(this@PaymentsActivity, state.message, Toast.LENGTH_SHORT).show()
                            binding.root.announceForAccessibility(state.message)
                        }
                    }
                }
            }
        }
    }

    // ──────────────────────────────────────────────────────────────
    // Adapter interno para el RecyclerView del historial de pagos
    // ──────────────────────────────────────────────────────────────
    inner class PaymentAdapter : RecyclerView.Adapter<PaymentAdapter.PaymentViewHolder>() {

        private val items = mutableListOf<PaymentDto>()
        private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

        fun submitList(list: List<PaymentDto>) {
            items.clear()
            items.addAll(list)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaymentViewHolder {
            val binding = ItemPaymentHistoryBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return PaymentViewHolder(binding)
        }

        override fun onBindViewHolder(holder: PaymentViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount() = items.size

        inner class PaymentViewHolder(private val itemBinding: ItemPaymentHistoryBinding) :
            RecyclerView.ViewHolder(itemBinding.root) {

            fun bind(payment: PaymentDto) {
                val isSender = payment.senderUserId == myUserId
                val prefix = if (isSender) "-" else "+"
                itemBinding.tvUser.text = if (isSender) "Para: ${payment.receiverUserId}" else "De: ${payment.senderUserId}"
                itemBinding.tvAmount.text = "$prefix$${"%.2f".format(payment.amount)}"
                itemBinding.tvAmount.setTextColor(if (isSender) android.graphics.Color.BLACK else android.graphics.Color.parseColor("#388E3C"))
                
                try {
                    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    val date = payment.createdAt?.let { sdf.parse(it) } ?: Date()
                    val displayFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                    itemBinding.tvDate.text = displayFormat.format(date)
                } catch (e: Exception) {
                    itemBinding.tvDate.text = payment.createdAt ?: ""
                }
            }
        }
    }
}
