package com.example.comunigo.ui.welcome

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.comunigo.ui.auth.LoginActivity
import com.example.comunigo.ui.auth.RegisterActivity
import com.example.comunigo3.databinding.ActivityWelcomeBinding

class WelcomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWelcomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val tokenManager = com.example.comunigo.utils.TokenManager(this)
        if (!tokenManager.getToken().isNullOrEmpty()) {
            val homeIntent = Intent(this, com.example.comunigo.ui.home.HomeActivity::class.java)
            if (intent.extras != null) {
                homeIntent.putExtras(intent.extras!!)
            }
            startActivity(homeIntent)
            finish()
            return
        }
        
        binding = ActivityWelcomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val loginIntent = Intent(this, LoginActivity::class.java)
            if (intent.extras != null) loginIntent.putExtras(intent.extras!!)
            startActivity(loginIntent)
        }

        binding.btnRegister.setOnClickListener {
            val registerIntent = Intent(this, RegisterActivity::class.java)
            if (intent.extras != null) registerIntent.putExtras(intent.extras!!)
            startActivity(registerIntent)
        }
    }
}
