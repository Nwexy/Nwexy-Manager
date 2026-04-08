package com.example.myapplication.fragment

import android.app.Dialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.util.LocaleHelper
import com.example.myapplication.util.PreferencesManager
import com.example.myapplication.util.SessionManager
import com.example.myapplication.db.DatabaseHelper
import com.example.myapplication.LoginActivity
import android.content.Intent
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import android.widget.Toast

class SettingsFragment : Fragment() {

    private lateinit var prefsManager: PreferencesManager
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefsManager = PreferencesManager(requireContext())
        sessionManager = SessionManager(requireContext())

        // Update current language display
        val tvCurrentLanguage = view.findViewById<TextView>(R.id.tvCurrentLanguage)
        val currentLang = prefsManager.getLanguage()
        tvCurrentLanguage.text = if (currentLang == PreferencesManager.LANG_TR) {
            getString(R.string.lang_turkish)
        } else {
            getString(R.string.lang_english)
        }

        view.findViewById<LinearLayout>(R.id.btnAppearance).setOnClickListener {
            showAppearanceDialog()
        }

        view.findViewById<LinearLayout>(R.id.btnLanguage).setOnClickListener {
            showLanguageDialog()
        }

        view.findViewById<LinearLayout>(R.id.btnAbout).setOnClickListener {
            showAboutDialog()
        }

        view.findViewById<LinearLayout>(R.id.btnDeleteAccount).setOnClickListener {
            showDeleteAccountDialog()
        }
    }

    private fun showDeleteAccountDialog() {
        MaterialAlertDialogBuilder(requireContext(), R.style.NwexDialogTheme)
            .setTitle(R.string.delete_account)
            .setMessage(R.string.delete_account_confirm)
            .setNegativeButton(R.string.about_close, null)
            .setPositiveButton(R.string.delete_account) { _, _ ->
                performAccountDeletion()
            }
            .show()
    }

    private fun performAccountDeletion() {
        val dbHelper = DatabaseHelper(requireContext())
        val userId = sessionManager.getUserId()
        
        if (dbHelper.deleteUser(userId)) {
            Toast.makeText(requireContext(), R.string.delete_account_success, Toast.LENGTH_LONG).show()
            
            // Clear all user data
            sessionManager.logout()
            
            // Navigate back to Login
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        } else {
            Toast.makeText(requireContext(), R.string.delete_account_error, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAppearanceDialog() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_appearance)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val rgTheme = dialog.findViewById<RadioGroup>(R.id.rgTheme)
        val rbDark = dialog.findViewById<RadioButton>(R.id.rbDark)
        val rbLight = dialog.findViewById<RadioButton>(R.id.rbLight)
        val rbNeon = dialog.findViewById<RadioButton>(R.id.rbNeon)
        val btnCancel = dialog.findViewById<MaterialButton>(R.id.btnCancelAppearance)
        val btnSave = dialog.findViewById<MaterialButton>(R.id.btnSaveAppearance)

        // Mevcut tema seçimini göster
        when (prefsManager.getTheme()) {
            PreferencesManager.THEME_DARK -> rbDark.isChecked = true
            PreferencesManager.THEME_LIGHT -> rbLight.isChecked = true
            PreferencesManager.THEME_NEON -> rbNeon.isChecked = true
        }

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnSave.setOnClickListener {
            // Tema kaydet
            val theme = when (rgTheme.checkedRadioButtonId) {
                R.id.rbDark -> PreferencesManager.THEME_DARK
                R.id.rbLight -> PreferencesManager.THEME_LIGHT
                R.id.rbNeon -> PreferencesManager.THEME_NEON
                else -> PreferencesManager.THEME_DARK
            }
            prefsManager.setTheme(theme)

            dialog.dismiss()

            // Activity'yi yeniden başlat
            requireActivity().recreate()
        }

        dialog.show()
    }

    private fun showLanguageDialog() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_language)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val rbTurkish = dialog.findViewById<RadioButton>(R.id.rbTurkish)
        val rbEnglish = dialog.findViewById<RadioButton>(R.id.rbEnglish)
        val btnCancel = dialog.findViewById<MaterialButton>(R.id.btnCancelLanguage)
        val btnSave = dialog.findViewById<MaterialButton>(R.id.btnSaveLanguage)

        // Mevcut dili göster
        when (prefsManager.getLanguage()) {
            PreferencesManager.LANG_TR -> rbTurkish.isChecked = true
            PreferencesManager.LANG_EN -> rbEnglish.isChecked = true
        }

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnSave.setOnClickListener {
            val selectedLang = if (rbTurkish.isChecked) {
                PreferencesManager.LANG_TR
            } else {
                PreferencesManager.LANG_EN
            }

            prefsManager.setLanguage(selectedLang)
            LocaleHelper.applyLocale(requireActivity(), selectedLang)

            dialog.dismiss()

            // Activity'yi yeniden başlat
            requireActivity().recreate()
        }

        dialog.show()
    }

    private fun showAboutDialog() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_about)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val btnClose = dialog.findViewById<MaterialButton>(R.id.btnCloseAbout)
        val btnPortfolio = dialog.findViewById<MaterialButton>(R.id.btnPortfolio)

        btnPortfolio.setOnClickListener {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW)
            intent.data = android.net.Uri.parse("https://about.nwexy.com")
            startActivity(intent)
        }

        btnClose.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }
}
