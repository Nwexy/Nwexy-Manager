package com.example.myapplication.fragment

import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.text.Editable
import android.text.TextWatcher
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.adapter.IdentityAdapter
import com.example.myapplication.db.DatabaseHelper
import com.example.myapplication.model.Identity
import com.example.myapplication.util.CryptoManager
import com.example.myapplication.util.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class KimliklerFragment : Fragment() {

    private lateinit var db: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var rvIdentities: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var adapter: IdentityAdapter

    private var identities = mutableListOf<Identity>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_kimlikler, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = DatabaseHelper(requireContext())
        sessionManager = SessionManager(requireContext())

        rvIdentities = view.findViewById(R.id.rvIdentities)
        emptyState = view.findViewById(R.id.emptyState)

        setupRecyclerView()
        loadIdentities()
    }

    private fun setupRecyclerView() {
        adapter = IdentityAdapter(
            identities = identities,
            onCopyClick = { identity ->
                try {
                    val decryptedTc = CryptoManager.decrypt(identity.tcNo)
                    val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("tc_no", decryptedTc))
                    Toast.makeText(requireContext(), getString(R.string.copied), Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Veri çözülemedi", Toast.LENGTH_SHORT).show()
                }
            },
            onDeleteClick = { identity ->
                MaterialAlertDialogBuilder(requireContext(), R.style.NwexDialogTheme)
                    .setTitle(getString(R.string.delete))
                    .setMessage(getString(R.string.delete_confirm))
                    .setPositiveButton(getString(R.string.yes)) { _, _ ->
                        db.deleteIdentity(identity.id)
                        loadIdentities()
                        Toast.makeText(requireContext(), getString(R.string.identity_deleted), Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton(getString(R.string.no), null)
                    .show()
            }
        )

        rvIdentities.layoutManager = LinearLayoutManager(requireContext())
        rvIdentities.adapter = adapter
    }

    fun loadIdentities() {
        val userId = sessionManager.getUserId()
        identities.clear()
        identities.addAll(db.getIdentitiesByUser(userId))
        adapter.notifyDataSetChanged()

        if (identities.isEmpty()) {
            emptyState.visibility = View.VISIBLE
            rvIdentities.visibility = View.GONE
        } else {
            emptyState.visibility = View.GONE
            rvIdentities.visibility = View.VISIBLE
        }
    }

    fun showAddDialog() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_add_identity)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val tilFirstName = dialog.findViewById<TextInputLayout>(R.id.tilFirstName)
        val tilLastName = dialog.findViewById<TextInputLayout>(R.id.tilLastName)
        val tilTcNo = dialog.findViewById<TextInputLayout>(R.id.tilTcNo)
        val tilBirthDate = dialog.findViewById<TextInputLayout>(R.id.tilBirthDate)
        val tilSerialNo = dialog.findViewById<TextInputLayout>(R.id.tilSerialNo)
        val etFirstName = dialog.findViewById<TextInputEditText>(R.id.etFirstName)
        val etLastName = dialog.findViewById<TextInputEditText>(R.id.etLastName)
        val etTcNo = dialog.findViewById<TextInputEditText>(R.id.etTcNo)
        val etBirthDate = dialog.findViewById<TextInputEditText>(R.id.etBirthDate)
        val etSerialNo = dialog.findViewById<TextInputEditText>(R.id.etSerialNo)
        val btnCancel = dialog.findViewById<MaterialButton>(R.id.btnCancel)
        val btnSave = dialog.findViewById<MaterialButton>(R.id.btnSave)

        // Date Mask logic
        etBirthDate.addTextChangedListener(object : TextWatcher {
            private var current = ""
            private val ddmmyyyy = "DDMMYYYY"

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s.toString() != current) {
                    var clean = s.toString().replace("[^\\d]".toRegex(), "")
                    val cleanC = current.replace("[^\\d]".toRegex(), "")

                    val cl = clean.length
                    var sel = cl
                    var i = 2
                    while (i <= cl && i < 6) {
                        sel++
                        i += 2
                    }
                    if (clean == cleanC) sel--

                    if (clean.length < 8) {
                        clean += ddmmyyyy.substring(clean.length)
                    } else {
                        var day = clean.substring(0, 2).toInt()
                        var mon = clean.substring(2, 4).toInt()
                        var year = clean.substring(4, 8).toInt()

                        mon = if (mon < 1) 1 else if (mon > 12) 12 else mon
                        val cal = java.util.Calendar.getInstance()
                        cal.set(java.util.Calendar.MONTH, mon - 1)
                        year = if (year < 1900) 1900 else if (year > 2100) 2100 else year
                        cal.set(java.util.Calendar.YEAR, year)
                        day = if (day > cal.getActualMaximum(java.util.Calendar.DATE)) cal.getActualMaximum(java.util.Calendar.DATE) else day
                        clean = String.format("%02d%02d%02d", day, mon, year)
                    }

                    clean = String.format(
                        "%s/%s/%s", clean.substring(0, 2),
                        clean.substring(2, 4),
                        clean.substring(4, 8)
                    )

                    sel = if (sel < 0) 0 else sel
                    current = clean
                    etBirthDate.setText(current)
                    etBirthDate.setSelection(if (sel < current.length) sel else current.length)
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnSave.setOnClickListener {
            val firstName = etFirstName.text.toString().trim()
            val lastName = etLastName.text.toString().trim()
            val tcNo = etTcNo.text.toString().trim()
            val birthDate = etBirthDate.text.toString().trim()
            val serialNo = etSerialNo.text.toString().trim()

            var hasError = false

            if (firstName.isEmpty()) {
                tilFirstName.error = getString(R.string.field_required)
                hasError = true
            }
            if (lastName.isEmpty()) {
                tilLastName.error = getString(R.string.field_required)
                hasError = true
            }
            if (tcNo.isEmpty()) {
                tilTcNo.error = getString(R.string.field_required)
                hasError = true
            } else if (tcNo.length != 11) {
                tilTcNo.error = getString(R.string.invalid_tc)
                hasError = true
            }
            if (birthDate.isEmpty() || birthDate.contains("D") || birthDate.contains("M") || birthDate.contains("Y")) {
                tilBirthDate.error = getString(R.string.field_required)
                hasError = true
            }
            if (serialNo.isEmpty()) {
                tilSerialNo.error = getString(R.string.field_required)
                hasError = true
            }

            if (hasError) return@setOnClickListener

            // AES-256 ile tüm hassas verileri şifrele
            val identity = Identity(
                userId = sessionManager.getUserId(),
                firstName = CryptoManager.encrypt(firstName),
                lastName = CryptoManager.encrypt(lastName),
                tcNo = CryptoManager.encrypt(tcNo),
                birthDate = CryptoManager.encrypt(birthDate),
                serialNo = CryptoManager.encrypt(serialNo)
            )

            db.addIdentity(identity)
            loadIdentities()
            Toast.makeText(requireContext(), getString(R.string.identity_added), Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }
}
