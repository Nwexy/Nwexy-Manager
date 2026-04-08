package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Identity
import com.example.myapplication.util.CryptoManager

class IdentityAdapter(
    private val identities: List<Identity>,
    private val onCopyClick: (Identity) -> Unit,
    private val onDeleteClick: (Identity) -> Unit
) : RecyclerView.Adapter<IdentityAdapter.ViewHolder>() {

    private val revealedPositions = mutableSetOf<Int>()

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvFullName: TextView = view.findViewById(R.id.tvFullName)
        val tvTcNo: TextView = view.findViewById(R.id.tvTcNo)
        val tvBirthDate: TextView = view.findViewById(R.id.tvBirthDate)
        val tvSerialNo: TextView = view.findViewById(R.id.tvSerialNo)
        val btnVisibility: ImageView = view.findViewById(R.id.btnVisibility)
        val btnCopy: ImageView = view.findViewById(R.id.btnCopy)
        val btnDelete: ImageView = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_identity, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val identity = identities[position]
        val isRevealed = revealedPositions.contains(position)

        try {
            val firstName = CryptoManager.decrypt(identity.firstName)
            val lastName = CryptoManager.decrypt(identity.lastName)
            val tcNo = CryptoManager.decrypt(identity.tcNo)
            val birthDate = CryptoManager.decrypt(identity.birthDate)
            val serialNo = CryptoManager.decrypt(identity.serialNo)

            holder.tvFullName.text = "$firstName $lastName"

            if (isRevealed) {
                // Şifresi çözülmüş verileri göster
                holder.tvTcNo.text = "TC: $tcNo"
                holder.tvBirthDate.text = "Doğum: $birthDate"
                holder.tvSerialNo.text = "Seri No: $serialNo"
                holder.btnVisibility.setImageResource(R.drawable.ic_visibility_off)
            } else {
                // Maskeli verileri göster
                val maskedTc = if (tcNo.length == 11) {
                    "${tcNo.substring(0, 3)}******${tcNo.substring(9)}"
                } else {
                    "***********"
                }
                holder.tvTcNo.text = "TC: $maskedTc"
                holder.tvBirthDate.text = "Doğum: ••/••/••••"
                holder.tvSerialNo.text = "Seri No: •••••••••"
                holder.btnVisibility.setImageResource(R.drawable.ic_visibility)
            }
        } catch (e: Exception) {
            holder.tvFullName.text = "Çözümleme Hatası"
            holder.tvTcNo.text = ""
            holder.tvBirthDate.text = ""
            holder.tvSerialNo.text = ""
        }

        holder.btnVisibility.setOnClickListener {
            if (isRevealed) {
                revealedPositions.remove(position)
            } else {
                revealedPositions.add(position)
            }
            notifyItemChanged(position)
        }

        holder.btnCopy.setOnClickListener { onCopyClick(identity) }
        holder.btnDelete.setOnClickListener { onDeleteClick(identity) }
    }

    override fun getItemCount(): Int = identities.size
}
