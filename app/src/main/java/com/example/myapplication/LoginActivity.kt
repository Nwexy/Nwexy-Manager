package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.db.DatabaseHelper
import com.example.myapplication.util.CryptoManager
import com.example.myapplication.util.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class LoginActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    override fun attachBaseContext(newBase: Context?) {
        if (newBase != null) {
            val lang = com.example.myapplication.util.LocaleHelper.getPersistedLocale(newBase)
            super.attachBaseContext(com.example.myapplication.util.LocaleHelper.setLocale(newBase, lang))
        } else {
            super.attachBaseContext(newBase)
        }
    }

    private lateinit var tilUsername: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var etUsername: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var tvError: TextView
    private lateinit var btnLogin: MaterialButton
    private lateinit var tvRegisterLink: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        db = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        // Zaten giriş yapmışsa direkt ana menüye yönlendir
        if (sessionManager.isLoggedIn()) {
            navigateToMain()
            return
        }

        setContentView(R.layout.activity_login)
        initViews()
        setupListeners()
    }

    private fun initViews() {
        tilUsername = findViewById(R.id.tilUsername)
        tilPassword = findViewById(R.id.tilPassword)
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        tvError = findViewById(R.id.tvError)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegisterLink = findViewById(R.id.tvRegisterLink)
    }

    private fun setupListeners() {
        btnLogin.setOnClickListener {
            performLogin()
        }

        tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // Input değiştiğinde hata mesajlarını temizle
        etUsername.setOnFocusChangeListener { _, _ ->
            tilUsername.error = null
            tvError.visibility = View.GONE
        }
        etPassword.setOnFocusChangeListener { _, _ ->
            tilPassword.error = null
            tvError.visibility = View.GONE
        }
    }

    private fun performLogin() {
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString()

        // Validasyon
        var hasError = false

        if (username.isEmpty()) {
            tilUsername.error = getString(R.string.username_required)
            hasError = true
        }

        if (password.isEmpty()) {
            tilPassword.error = getString(R.string.password_required)
            hasError = true
        }

        if (hasError) return

        // Kullanıcıyı bul
        val user = db.getUserByUsername(username)
        if (user == null) {
            showError(getString(R.string.login_error))
            return
        }

        // Şifre doğrulama
        val salt = CryptoManager.stringToSalt(user.salt)
        if (CryptoManager.verifyPassword(password, user.passwordHash, salt)) {
            // Başarılı giriş
            sessionManager.login(user.id, user.username)
            navigateToMain()
        } else {
            showError(getString(R.string.login_error))
        }
    }

    private fun showError(message: String) {
        tvError.text = message
        tvError.visibility = View.VISIBLE
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
