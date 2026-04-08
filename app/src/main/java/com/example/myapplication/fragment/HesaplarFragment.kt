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
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.adapter.AccountAdapter
import com.example.myapplication.db.DatabaseHelper
import com.example.myapplication.model.Account
import com.example.myapplication.util.CryptoManager
import com.example.myapplication.util.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class HesaplarFragment : Fragment() {

    private lateinit var db: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var rvAccounts: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var adapter: AccountAdapter

    private var accounts = mutableListOf<Account>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_hesaplar, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = DatabaseHelper(requireContext())
        sessionManager = SessionManager(requireContext())

        rvAccounts = view.findViewById(R.id.rvAccounts)
        emptyState = view.findViewById(R.id.emptyState)

        setupRecyclerView()
        loadAccounts()
    }

    private fun setupRecyclerView() {
        adapter = AccountAdapter(
            accounts = accounts,
            onCopyClick = { account ->
                try {
                    val decryptedPassword = CryptoManager.decrypt(account.encryptedPassword)
                    val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("password", decryptedPassword))
                    Toast.makeText(requireContext(), getString(R.string.copied), Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Şifre çözülemedi", Toast.LENGTH_SHORT).show()
                }
            },
            onDeleteClick = { account ->
                MaterialAlertDialogBuilder(requireContext(), R.style.NwexDialogTheme)
                    .setTitle(getString(R.string.delete))
                    .setMessage(getString(R.string.delete_confirm))
                    .setPositiveButton(getString(R.string.yes)) { _, _ ->
                        db.deleteAccount(account.id)
                        loadAccounts()
                        Toast.makeText(requireContext(), getString(R.string.account_deleted), Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton(getString(R.string.no), null)
                    .show()
            },
            onTogglePassword = { account, callback ->
                try {
                    val decrypted = CryptoManager.decrypt(account.encryptedPassword)
                    callback(decrypted)
                } catch (e: Exception) {
                    callback("Hata!")
                }
            }
        )

        rvAccounts.layoutManager = LinearLayoutManager(requireContext())
        rvAccounts.adapter = adapter
    }

    fun loadAccounts() {
        val userId = sessionManager.getUserId()
        accounts.clear()
        accounts.addAll(db.getAccountsByUser(userId))
        adapter.notifyDataSetChanged()

        if (accounts.isEmpty()) {
            emptyState.visibility = View.VISIBLE
            rvAccounts.visibility = View.GONE
        } else {
            emptyState.visibility = View.GONE
            rvAccounts.visibility = View.VISIBLE
        }
    }

    fun showAddDialog() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_add_account)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val tilSiteName = dialog.findViewById<TextInputLayout>(R.id.tilSiteName)
        val tilUsername = dialog.findViewById<TextInputLayout>(R.id.tilUsername)
        val tilPassword = dialog.findViewById<TextInputLayout>(R.id.tilPassword)
        val etSiteName = dialog.findViewById<TextInputEditText>(R.id.etSiteName)
        val etUsername = dialog.findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = dialog.findViewById<TextInputEditText>(R.id.etPassword)
        val btnCancel = dialog.findViewById<MaterialButton>(R.id.btnCancel)
        val btnSave = dialog.findViewById<MaterialButton>(R.id.btnSave)

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnSave.setOnClickListener {
            val siteName = etSiteName.text.toString().trim()
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString()

            var hasError = false

            if (siteName.isEmpty()) {
                tilSiteName.error = getString(R.string.field_required)
                hasError = true
            }
            if (username.isEmpty()) {
                tilUsername.error = getString(R.string.field_required)
                hasError = true
            }
            if (password.isEmpty()) {
                tilPassword.error = getString(R.string.field_required)
                hasError = true
            }

            if (hasError) return@setOnClickListener

            // AES-256 ile şifrele
            val encryptedPassword = CryptoManager.encrypt(password)

            val account = Account(
                userId = sessionManager.getUserId(),
                siteName = siteName,
                username = username,
                encryptedPassword = encryptedPassword
            )

            db.addAccount(account)
            loadAccounts()
            Toast.makeText(requireContext(), getString(R.string.account_added), Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }
}
