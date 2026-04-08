package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Card
import com.example.myapplication.util.CryptoManager

class CardAdapter(
    private val cards: List<Card>,
    private val onCopyClick: (Card) -> Unit,
    private val onDeleteClick: (Card) -> Unit
) : RecyclerView.Adapter<CardAdapter.ViewHolder>() {

    private val revealedPositions = mutableSetOf<Int>()

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCardName: TextView = view.findViewById(R.id.tvCardName)
        val tvCardNumber: TextView = view.findViewById(R.id.tvCardNumber)
        val tvExpiry: TextView = view.findViewById(R.id.tvExpiry)
        val tvCvv: TextView = view.findViewById(R.id.tvCvv)
        val btnVisibility: ImageView = view.findViewById(R.id.btnVisibility)
        val btnCopy: ImageView = view.findViewById(R.id.btnCopy)
        val btnDelete: ImageView = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val card = cards[position]
        val isRevealed = revealedPositions.contains(position)

        holder.tvCardName.text = card.cardName

        try {
            val cardNumber = CryptoManager.decrypt(card.encryptedCardNumber)
            val expiry = CryptoManager.decrypt(card.encryptedExpiry)
            val cvv = CryptoManager.decrypt(card.encryptedCvv)

            if (isRevealed) {
                // Şifresi çözülmüş verileri göster
                holder.tvCardNumber.text = cardNumber
                holder.tvExpiry.text = "Son Kullanma: $expiry"
                holder.tvCvv.text = "CVV: $cvv"
                holder.btnVisibility.setImageResource(R.drawable.ic_visibility_off)
            } else {
                // Maskeli verileri göster
                val maskedNumber = if (cardNumber.length >= 4) {
                    val lastFour = cardNumber.takeLast(4)
                    "•••• •••• •••• $lastFour"
                } else {
                    "•••• •••• •••• ••••"
                }
                holder.tvCardNumber.text = maskedNumber
                holder.tvExpiry.text = "Son Kullanma: ••/••"
                holder.tvCvv.text = "CVV: •••"
                holder.btnVisibility.setImageResource(R.drawable.ic_visibility)
            }
        } catch (e: Exception) {
            holder.tvCardNumber.text = "•••• •••• •••• ••••"
            holder.tvExpiry.text = "Hata"
            holder.tvCvv.text = ""
        }

        holder.btnVisibility.setOnClickListener {
            if (isRevealed) {
                revealedPositions.remove(position)
            } else {
                revealedPositions.add(position)
            }
            notifyItemChanged(position)
        }

        holder.btnCopy.setOnClickListener { onCopyClick(card) }
        holder.btnDelete.setOnClickListener { onDeleteClick(card) }
    }

    override fun getItemCount(): Int = cards.size
}
