package com.example.passwordmanagerui

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AuthActivity : AppCompatActivity() {

    private lateinit var etPin: EditText
    private lateinit var etConfirmPin: EditText
    private lateinit var tvTitle: TextView
    private lateinit var tvError: TextView
    private lateinit var btnAuth: Button
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        prefs = getSharedPreferences("auth", MODE_PRIVATE)

        etPin = findViewById(R.id.etPin)
        etConfirmPin = findViewById(R.id.etConfirmPin)
        tvTitle = findViewById(R.id.tvAuthTitle)
        tvError = findViewById(R.id.tvAuthError)
        btnAuth = findViewById(R.id.btnAuth)

        val savedPin = prefs.getString("pin", null)

        if (savedPin == null) {
            tvTitle.text = "Set your PIN"
            etConfirmPin.visibility = View.VISIBLE
            btnAuth.text = "Save PIN"
            btnAuth.setOnClickListener { handleCreatePin() }
        } else {
            tvTitle.text = "Unlock Password Manager"
            etConfirmPin.visibility = View.GONE
            btnAuth.text = "Unlock"
            btnAuth.setOnClickListener { handleUnlock(savedPin) }
        }
    }

    private fun handleCreatePin() {
        val pin = etPin.text.toString()
        val confirm = etConfirmPin.text.toString()

        if (pin.length < 4) {
            showError("PIN must be at least 4 digits")
            return
        }
        if (pin != confirm) {
            showError("PIN and confirmation do not match")
            return
        }

        prefs.edit().putString("pin", pin).apply()
        goToMain()
    }

    private fun handleUnlock(savedPin: String) {
        val entered = etPin.text.toString()
        if (entered == savedPin) {
            goToMain()
        } else {
            showError("Incorrect PIN")
        }
    }

    private fun showError(msg: String) {
        tvError.text = msg
        tvError.visibility = View.VISIBLE
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}