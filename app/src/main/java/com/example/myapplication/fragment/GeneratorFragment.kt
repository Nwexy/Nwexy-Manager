package com.example.myapplication.fragment

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.security.SecureRandom

class GeneratorFragment : Fragment() {

    private lateinit var tvGeneratedPassword: TextView
    private lateinit var btnRefresh: ImageView
    private lateinit var btnCopy: ImageView
    private lateinit var etLength: TextInputEditText
    private lateinit var cbUppercase: CheckBox
    private lateinit var cbLowercase: CheckBox
    private lateinit var cbNumbers: CheckBox
    private lateinit var cbSpecial: CheckBox
    private lateinit var etMinNumbers: TextInputEditText
    private lateinit var etMinSpecial: TextInputEditText
    private lateinit var cbAvoidAmbiguous: CheckBox
    private lateinit var btnGenerate: MaterialButton

    private val secureRandom = SecureRandom()

    companion object {
        private const val UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        private const val LOWERCASE = "abcdefghijklmnopqrstuvwxyz"
        private const val NUMBERS = "0123456789"
        private const val SPECIAL = "!@#\$%^&*"
        private const val AMBIGUOUS = "0OoIl1|"
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_generator, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews(view)
        setupListeners()
        generatePassword()
    }

    private fun initViews(view: View) {
        tvGeneratedPassword = view.findViewById(R.id.tvGeneratedPassword)
        btnRefresh = view.findViewById(R.id.btnRefresh)
        btnCopy = view.findViewById(R.id.btnCopy)
        etLength = view.findViewById(R.id.etLength)
        cbUppercase = view.findViewById(R.id.cbUppercase)
        cbLowercase = view.findViewById(R.id.cbLowercase)
        cbNumbers = view.findViewById(R.id.cbNumbers)
        cbSpecial = view.findViewById(R.id.cbSpecial)
        etMinNumbers = view.findViewById(R.id.etMinNumbers)
        etMinSpecial = view.findViewById(R.id.etMinSpecial)
        cbAvoidAmbiguous = view.findViewById(R.id.cbAvoidAmbiguous)
        btnGenerate = view.findViewById(R.id.btnGenerate)
    }

    private fun setupListeners() {
        btnRefresh.setOnClickListener { generatePassword() }
        btnGenerate.setOnClickListener { generatePassword() }

        btnCopy.setOnClickListener {
            val password = tvGeneratedPassword.text.toString()
            if (password.isNotEmpty()) {
                val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("generated_password", password))
                Toast.makeText(requireContext(), getString(R.string.copied), Toast.LENGTH_SHORT).show()
            }
        }

        // Auto-regenerate on checkbox change
        val checkboxListener = View.OnClickListener { generatePassword() }
        cbUppercase.setOnClickListener(checkboxListener)
        cbLowercase.setOnClickListener(checkboxListener)
        cbNumbers.setOnClickListener(checkboxListener)
        cbSpecial.setOnClickListener(checkboxListener)
        cbAvoidAmbiguous.setOnClickListener(checkboxListener)

        // Auto-regenerate on text change
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) { generatePassword() }
        }
        etLength.addTextChangedListener(textWatcher)
        etMinNumbers.addTextChangedListener(textWatcher)
        etMinSpecial.addTextChangedListener(textWatcher)
    }

    private fun generatePassword() {
        val length = try {
            val len = etLength.text.toString().toIntOrNull() ?: 14
            len.coerceIn(5, 128)
        } catch (e: Exception) { 14 }

        val minNumbers = try {
            etMinNumbers.text.toString().toIntOrNull() ?: 0
        } catch (e: Exception) { 0 }

        val minSpecial = try {
            etMinSpecial.text.toString().toIntOrNull() ?: 0
        } catch (e: Exception) { 0 }

        val useUpper = cbUppercase.isChecked
        val useLower = cbLowercase.isChecked
        val useNumbers = cbNumbers.isChecked
        val useSpecial = cbSpecial.isChecked
        val avoidAmbiguous = cbAvoidAmbiguous.isChecked

        // Kullanılabilir karakter seti oluştur
        var upperChars = if (useUpper) UPPERCASE else ""
        var lowerChars = if (useLower) LOWERCASE else ""
        var numberChars = if (useNumbers) NUMBERS else ""
        var specialChars = if (useSpecial) SPECIAL else ""

        if (avoidAmbiguous) {
            upperChars = upperChars.filter { it !in AMBIGUOUS }
            lowerChars = lowerChars.filter { it !in AMBIGUOUS }
            numberChars = numberChars.filter { it !in AMBIGUOUS }
            specialChars = specialChars.filter { it !in AMBIGUOUS }
        }

        val allChars = upperChars + lowerChars + numberChars + specialChars

        if (allChars.isEmpty()) {
            tvGeneratedPassword.text = getString(R.string.gen_select_type)
            return
        }

        // Minimum gereksinimlerin toplam uzunluğu aşıp aşmadığını kontrol et
        val totalMin = (if (useNumbers) minNumbers else 0) + (if (useSpecial) minSpecial else 0)
        if (totalMin > length) {
            tvGeneratedPassword.text = getString(R.string.gen_min_exceed)
            return
        }

        val password = buildPassword(
            length, upperChars, lowerChars, numberChars, specialChars,
            allChars, minNumbers, minSpecial, useNumbers, useSpecial
        )

        tvGeneratedPassword.text = password
    }

    private fun buildPassword(
        length: Int,
        upperChars: String,
        lowerChars: String,
        numberChars: String,
        specialChars: String,
        allChars: String,
        minNumbers: Int,
        minSpecial: Int,
        useNumbers: Boolean,
        useSpecial: Boolean
    ): String {
        val result = CharArray(length)
        var index = 0

        // Minimum numbers
        if (useNumbers && numberChars.isNotEmpty()) {
            for (i in 0 until minNumbers.coerceAtMost(length)) {
                result[index++] = numberChars[secureRandom.nextInt(numberChars.length)]
            }
        }

        // Minimum special
        if (useSpecial && specialChars.isNotEmpty()) {
            for (i in 0 until minSpecial.coerceAtMost(length - index)) {
                result[index++] = specialChars[secureRandom.nextInt(specialChars.length)]
            }
        }

        // Kalan karakterleri doldur
        while (index < length) {
            result[index++] = allChars[secureRandom.nextInt(allChars.length)]
        }

        // Karıştır (Fisher-Yates shuffle)
        for (i in result.size - 1 downTo 1) {
            val j = secureRandom.nextInt(i + 1)
            val temp = result[i]
            result[i] = result[j]
            result[j] = temp
        }

        return String(result)
    }
}
