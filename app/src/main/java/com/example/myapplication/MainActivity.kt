package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.myapplication.fragment.GeneratorFragment
import com.example.myapplication.fragment.HesaplarFragment
import com.example.myapplication.fragment.KartFragment
import com.example.myapplication.fragment.KimliklerFragment
import com.example.myapplication.fragment.SettingsFragment
import com.example.myapplication.util.LocaleHelper
import com.example.myapplication.util.PreferencesManager
import com.example.myapplication.util.SessionManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var prefsManager: PreferencesManager
    private lateinit var bottomNav: BottomNavigationView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var tvWelcome: TextView
    private lateinit var btnLogout: ImageView

    private var currentFragmentTag: String = TAG_HESAPLAR

    companion object {
        const val TAG_HESAPLAR = "hesaplar"
        const val TAG_KIMLIKLER = "kimlikler"
        const val TAG_KART = "kart"
        const val TAG_GENERATOR = "generator"
        const val TAG_SETTINGS = "settings"
    }

    override fun attachBaseContext(newBase: Context?) {
        if (newBase != null) {
            val lang = LocaleHelper.getPersistedLocale(newBase)
            super.attachBaseContext(LocaleHelper.setLocale(newBase, lang))
        } else {
            super.attachBaseContext(newBase)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        prefsManager = PreferencesManager(this)

        // Tema uygula
        applyTheme()

        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)

        // Oturum kontrolü - giriş yapılmamışsa login'e yönlendir
        if (!sessionManager.isLoggedIn()) {
            navigateToLogin()
            return
        }

        setContentView(R.layout.activity_main)

        // Edge-to-edge padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        setupBottomNav()
        setupListeners()

        // İlk fragment'ı yükle
        if (savedInstanceState == null) {
            loadFragment(HesaplarFragment(), TAG_HESAPLAR)
        }
    }

    private fun applyTheme() {
        when (prefsManager.getTheme()) {
            PreferencesManager.THEME_DARK -> setTheme(R.style.Theme_MyApplication)
            PreferencesManager.THEME_LIGHT -> setTheme(R.style.Theme_MyApplication_Light)
            PreferencesManager.THEME_NEON -> setTheme(R.style.Theme_MyApplication_Neon)
        }
    }

    private fun initViews() {
        bottomNav = findViewById(R.id.bottomNav)
        fabAdd = findViewById(R.id.fabAdd)
        tvWelcome = findViewById(R.id.tvWelcome)
        btnLogout = findViewById(R.id.btnLogout)

        tvWelcome.text = "Hoş geldin, ${sessionManager.getUsername()}"
    }

    private fun setupBottomNav() {
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_hesaplar -> {
                    loadFragment(HesaplarFragment(), TAG_HESAPLAR)
                    fabAdd.visibility = View.VISIBLE
                    true
                }
                R.id.nav_kimlikler -> {
                    loadFragment(KimliklerFragment(), TAG_KIMLIKLER)
                    fabAdd.visibility = View.VISIBLE
                    true
                }
                R.id.nav_kart -> {
                    loadFragment(KartFragment(), TAG_KART)
                    fabAdd.visibility = View.VISIBLE
                    true
                }
                R.id.nav_generator -> {
                    loadFragment(GeneratorFragment(), TAG_GENERATOR)
                    fabAdd.visibility = View.GONE
                    true
                }
                R.id.nav_settings -> {
                    loadFragment(SettingsFragment(), TAG_SETTINGS)
                    fabAdd.visibility = View.GONE
                    true
                }
                else -> false
            }
        }
    }

    private fun setupListeners() {
        fabAdd.setOnClickListener {
            // Aktif fragment'a göre uygun dialog'u aç
            when (currentFragmentTag) {
                TAG_HESAPLAR -> {
                    val fragment = supportFragmentManager.findFragmentByTag(TAG_HESAPLAR)
                    (fragment as? HesaplarFragment)?.showAddDialog()
                }
                TAG_KIMLIKLER -> {
                    val fragment = supportFragmentManager.findFragmentByTag(TAG_KIMLIKLER)
                    (fragment as? KimliklerFragment)?.showAddDialog()
                }
                TAG_KART -> {
                    val fragment = supportFragmentManager.findFragmentByTag(TAG_KART)
                    (fragment as? KartFragment)?.showAddDialog()
                }
            }
        }

        btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(this, R.style.NwexDialogTheme)
                .setTitle(getString(R.string.logout))
                .setMessage(getString(R.string.logout_confirm))
                .setPositiveButton(getString(R.string.yes)) { _, _ ->
                    sessionManager.logout()
                    navigateToLogin()
                }
                .setNegativeButton(getString(R.string.no), null)
                .show()
        }
    }

    private fun loadFragment(fragment: Fragment, tag: String) {
        currentFragmentTag = tag
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment, tag)
            .commit()
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}