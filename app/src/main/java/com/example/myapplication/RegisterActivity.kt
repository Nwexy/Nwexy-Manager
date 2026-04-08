package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.myapplication.db.DatabaseHelper
import com.example.myapplication.util.CryptoManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class RegisterActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper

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
    private lateinit var tilPasswordConfirm: TextInputLayout
    private lateinit var etUsername: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etPasswordConfirm: TextInputEditText
    private lateinit var tvError: TextView
    private lateinit var btnRegister: MaterialButton
    private lateinit var tvLoginLink: TextView

    // Şifre gücü
    private lateinit var strengthContainer: LinearLayout
    private lateinit var progressStrength: ProgressBar
    private lateinit var tvStrength: TextView

    // Gereksinimler
    private lateinit var tvReqLength: TextView
    private lateinit var tvReqUpper: TextView
    private lateinit var tvReqLower: TextView
    private lateinit var tvReqDigit: TextView
    private lateinit var tvReqSpecial: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        db = DatabaseHelper(this)
        initViews()
        setupListeners()
    }

    private fun initViews() {
        tilUsername = findViewById(R.id.tilUsername)
        tilPassword = findViewById(R.id.tilPassword)
        tilPasswordConfirm = findViewById(R.id.tilPasswordConfirm)
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        etPasswordConfirm = findViewById(R.id.etPasswordConfirm)
        tvError = findViewById(R.id.tvError)
        btnRegister = findViewById(R.id.btnRegister)
        tvLoginLink = findViewById(R.id.tvLoginLink)

        strengthContainer = findViewById(R.id.strengthContainer)
        progressStrength = findViewById(R.id.progressStrength)
        tvStrength = findViewById(R.id.tvStrength)

        tvReqLength = findViewById(R.id.tvReqLength)
        tvReqUpper = findViewById(R.id.tvReqUpper)
        tvReqLower = findViewById(R.id.tvReqLower)
        tvReqDigit = findViewById(R.id.tvReqDigit)
        tvReqSpecial = findViewById(R.id.tvReqSpecial)
    }

    private fun setupListeners() {
        // Şifre değiştiğinde güç göstergesini güncelle
        etPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val password = s.toString()
                if (password.isNotEmpty()) {
                    strengthContainer.visibility = View.VISIBLE
                    updatePasswordStrength(password)
                    updateRequirements(password)
                } else {
                    strengthContainer.visibility = View.GONE
                    resetRequirements()
                }
            }
        })

        btnRegister.setOnClickListener {
            performRegister()
        }

        tvLoginLink.setOnClickListener {
            finish() // LoginActivity'ye geri dön
        }

        // Input değiştiğinde hata temizle
        etUsername.setOnFocusChangeListener { _, _ ->
            tilUsername.error = null
            tvError.visibility = View.GONE
        }
    }

    private fun updatePasswordStrength(password: String) {
        var score = 0

        if (password.length >= 8) score += 25
        if (password.any { it.isUpperCase() }) score += 25
        if (password.any { it.isLowerCase() }) score += 15
        if (password.any { it.isDigit() }) score += 20
        if (password.any { !it.isLetterOrDigit() }) score += 15

        progressStrength.progress = score

        val (text, color) = when {
            score < 30 -> getString(R.string.strength_weak) to R.color.strength_weak
            score < 60 -> getString(R.string.strength_medium) to R.color.strength_medium
            score < 85 -> getString(R.string.strength_strong) to R.color.strength_strong
            else -> getString(R.string.strength_very_strong) to R.color.strength_strong
        }

        tvStrength.text = text
        tvStrength.setTextColor(ContextCompat.getColor(this, color))
        progressStrength.progressTintList = ContextCompat.getColorStateList(this, color)
    }

    private fun updateRequirements(password: String) {
        val green = ContextCompat.getColor(this, R.color.success)
        val gray = ContextCompat.getColor(this, R.color.input_hint)

        tvReqLength.setTextColor(if (password.length >= 8) green else gray)
        tvReqUpper.setTextColor(if (password.any { it.isUpperCase() }) green else gray)
        tvReqLower.setTextColor(if (password.any { it.isLowerCase() }) green else gray)
        tvReqDigit.setTextColor(if (password.any { it.isDigit() }) green else gray)
        tvReqSpecial.setTextColor(if (password.any { !it.isLetterOrDigit() }) green else gray)
    }

    private fun resetRequirements() {
        val gray = ContextCompat.getColor(this, R.color.input_hint)
        tvReqLength.setTextColor(gray)
        tvReqUpper.setTextColor(gray)
        tvReqLower.setTextColor(gray)
        tvReqDigit.setTextColor(gray)
        tvReqSpecial.setTextColor(gray)
    }

    private fun performRegister() {
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString()
        val passwordConfirm = etPasswordConfirm.text.toString()

        // Validasyonlar
        var hasError = false

        if (username.isEmpty()) {
            tilUsername.error = getString(R.string.username_required)
            hasError = true
        } else if (username.length < 3) {
            tilUsername.error = "Kullanıcı adı en az 3 karakter olmalıdır"
            hasError = true
        }

        if (password.isEmpty()) {
            tilPassword.error = getString(R.string.password_required)
            hasError = true
        } else {
            if (password.length < 8) {
                tilPassword.error = getString(R.string.password_min_length)
                hasError = true
            } else if (!password.any { it.isUpperCase() }) {
                tilPassword.error = getString(R.string.password_needs_uppercase)
                hasError = true
            } else if (!password.any { it.isLowerCase() }) {
                tilPassword.error = getString(R.string.password_needs_lowercase)
                hasError = true
            } else if (!password.any { it.isDigit() }) {
                tilPassword.error = getString(R.string.password_needs_digit)
                hasError = true
            } else if (!password.any { !it.isLetterOrDigit() }) {
                tilPassword.error = getString(R.string.password_needs_special)
                hasError = true
            }
        }

        if (password != passwordConfirm) {
            tilPasswordConfirm.error = getString(R.string.password_mismatch)
            hasError = true
        }

        if (hasError) return

        // Kullanıcı adı kontrolü
        if (db.isUsernameExists(username)) {
            showError(getString(R.string.username_exists))
            return
        }

        // Şifreyi hash'le
        val salt = CryptoManager.generateSalt()
        val passwordHash = CryptoManager.hashPassword(password, salt)
        val saltString = CryptoManager.saltToString(salt)

        // Veritabanına kaydet
        val userId = db.registerUser(username, passwordHash, saltString)
        if (userId > 0) {
            Toast.makeText(this, getString(R.string.register_success), Toast.LENGTH_SHORT).show()
            finish() // LoginActivity'ye geri dön
        } else {
            showError("Kayıt sırasında bir hata oluştu")
        }
    }

    private fun showError(message: String) {
        tvError.text = message
        tvError.visibility = View.VISIBLE
    }
}
