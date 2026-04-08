package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Account

class AccountAdapter(
    private val accounts: List<Account>,
    private val onCopyClick: (Account) -> Unit,
    private val onDeleteClick: (Account) -> Unit,
    private val onTogglePassword: (Account, (String) -> Unit) -> Unit
) : RecyclerView.Adapter<AccountAdapter.ViewHolder>() {

    // Şifre görünürlük durumunu takip et
    private val visiblePasswords = mutableMapOf<Long, String>()

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvSiteName: TextView = view.findViewById(R.id.tvSiteName)
        val tvUsername: TextView = view.findViewById(R.id.tvUsername)
        val tvPassword: TextView = view.findViewById(R.id.tvPassword)
        val btnCopy: ImageView = view.findViewById(R.id.btnCopy)
        val btnDelete: ImageView = view.findViewById(R.id.btnDelete)
        val btnTogglePassword: ImageView = view.findViewById(R.id.btnTogglePassword)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_account, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val account = accounts[position]

        holder.tvSiteName.text = account.siteName
        holder.tvUsername.text = account.username

        // Şifre görünürlük durumu
        val visiblePw = visiblePasswords[account.id]
        if (visiblePw != null) {
            holder.tvPassword.text = visiblePw
            holder.btnTogglePassword.setImageResource(R.drawable.ic_visibility_off)
        } else {
            holder.tvPassword.text = "••••••••"
            holder.btnTogglePassword.setImageResource(R.drawable.ic_visibility)
        }

        holder.btnTogglePassword.setOnClickListener {
            if (visiblePasswords.containsKey(account.id)) {
                // Gizle
                visiblePasswords.remove(account.id)
                holder.tvPassword.text = "••••••••"
                holder.btnTogglePassword.setImageResource(R.drawable.ic_visibility)
            } else {
                // Göster - decrypt et
                onTogglePassword(account) { decrypted ->
                    visiblePasswords[account.id] = decrypted
                    holder.tvPassword.text = decrypted
                    holder.btnTogglePassword.setImageResource(R.drawable.ic_visibility_off)
                }
            }
        }

        holder.btnCopy.setOnClickListener { onCopyClick(account) }
        holder.btnDelete.setOnClickListener { onDeleteClick(account) }
    }

    override fun getItemCount(): Int = accounts.size
}
