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
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.adapter.CardAdapter
import com.example.myapplication.db.DatabaseHelper
import com.example.myapplication.model.Card
import com.example.myapplication.util.CryptoManager
import com.example.myapplication.util.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class KartFragment : Fragment() {

    private lateinit var db: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var rvCards: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var adapter: CardAdapter

    private var cards = mutableListOf<Card>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_kart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = DatabaseHelper(requireContext())
        sessionManager = SessionManager(requireContext())

        rvCards = view.findViewById(R.id.rvCards)
        emptyState = view.findViewById(R.id.emptyState)

        setupRecyclerView()
        loadCards()
    }

    private fun setupRecyclerView() {
        adapter = CardAdapter(
            cards = cards,
            onCopyClick = { card ->
                try {
                    val decryptedNumber = CryptoManager.decrypt(card.encryptedCardNumber)
                    val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("card_number", decryptedNumber))
                    Toast.makeText(requireContext(), getString(R.string.copied), Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Veri çözülemedi", Toast.LENGTH_SHORT).show()
                }
            },
            onDeleteClick = { card ->
                MaterialAlertDialogBuilder(requireContext(), R.style.NwexDialogTheme)
                    .setTitle(getString(R.string.delete))
                    .setMessage(getString(R.string.delete_confirm))
                    .setPositiveButton(getString(R.string.yes)) { _, _ ->
                        db.deleteCard(card.id)
                        loadCards()
                        Toast.makeText(requireContext(), getString(R.string.card_deleted), Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton(getString(R.string.no), null)
                    .show()
            }
        )

        rvCards.layoutManager = LinearLayoutManager(requireContext())
        rvCards.adapter = adapter
    }

    fun loadCards() {
        val userId = sessionManager.getUserId()
        cards.clear()
        cards.addAll(db.getCardsByUser(userId))
        adapter.notifyDataSetChanged()

        if (cards.isEmpty()) {
            emptyState.visibility = View.VISIBLE
            rvCards.visibility = View.GONE
        } else {
            emptyState.visibility = View.GONE
            rvCards.visibility = View.VISIBLE
        }
    }

    fun showAddDialog() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_add_card)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val tilCardName = dialog.findViewById<TextInputLayout>(R.id.tilCardName)
        val tilCardNumber = dialog.findViewById<TextInputLayout>(R.id.tilCardNumber)
        val tilExpiry = dialog.findViewById<TextInputLayout>(R.id.tilExpiry)
        val tilCvv = dialog.findViewById<TextInputLayout>(R.id.tilCvv)
        val etCardName = dialog.findViewById<TextInputEditText>(R.id.etCardName)
        val etCardNumber = dialog.findViewById<TextInputEditText>(R.id.etCardNumber)
        val etExpiry = dialog.findViewById<TextInputEditText>(R.id.etExpiry)
        val etCvv = dialog.findViewById<TextInputEditText>(R.id.etCvv)
        val btnCancel = dialog.findViewById<MaterialButton>(R.id.btnCancel)
        val btnSave = dialog.findViewById<MaterialButton>(R.id.btnSave)

        btnCancel.setOnClickListener { dialog.dismiss() }

        etExpiry.addTextChangedListener(object : TextWatcher {
            private var current = ""
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (s.toString() != current) {
                    val clean = s.toString().replace("[^\\d]".toRegex(), "")
                    val sel = etExpiry.selectionStart
                    var formatted = ""
                    for (i in clean.indices) {
                        formatted += clean[i]
                        if (i == 1 && clean.length > 2) {
                            formatted += "/"
                        }
                    }
                    current = formatted
                    etExpiry.setText(formatted)
                    etExpiry.setSelection(if (sel <= formatted.length) sel else formatted.length)
                    
                    // Clear error when typing
                    if (formatted.isNotEmpty()) tilExpiry.error = null
                }
            }
        })

        btnSave.setOnClickListener {
            val cardName = etCardName.text.toString().trim()
            val cardNumber = etCardNumber.text.toString().trim()
            val expiry = etExpiry.text.toString().trim()
            val cvv = etCvv.text.toString().trim()

            var hasError = false

            if (cardName.isEmpty()) {
                tilCardName.error = getString(R.string.field_required)
                hasError = true
            }
            if (cardNumber.isEmpty()) {
                tilCardNumber.error = getString(R.string.field_required)
                hasError = true
            } else if (cardNumber.length < 13 || cardNumber.length > 16) {
                tilCardNumber.error = getString(R.string.invalid_card_number)
                hasError = true
            }
            if (expiry.isEmpty()) {
                tilExpiry.error = getString(R.string.field_required)
                hasError = true
            } else if (!expiry.matches(Regex("\\d{2}/\\d{2}"))) {
                tilExpiry.error = getString(R.string.invalid_expiry)
                hasError = true
            }
            if (cvv.isEmpty()) {
                tilCvv.error = getString(R.string.field_required)
                hasError = true
            } else if (cvv.length < 3 || cvv.length > 4) {
                tilCvv.error = getString(R.string.invalid_cvv)
                hasError = true
            }

            if (hasError) return@setOnClickListener

            // AES-256 ile tüm kart verilerini şifrele
            val card = Card(
                userId = sessionManager.getUserId(),
                cardName = cardName,
                encryptedCardNumber = CryptoManager.encrypt(cardNumber),
                encryptedExpiry = CryptoManager.encrypt(expiry),
                encryptedCvv = CryptoManager.encrypt(cvv)
            )

            db.addCard(card)
            loadCards()
            Toast.makeText(requireContext(), getString(R.string.card_added), Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }
}
