package com.example.hobidukkani.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.hobidukkani.databinding.ItemAdminUserBinding
import com.example.hobidukkani.model.User

class AdminUserAdapter(
    private val kullanicilar: List<User>,
    private val onDondurToggle: (User) -> Unit,
    private val onDuzenle: (User) -> Unit,
    private val onSil: (User) -> Unit
) : RecyclerView.Adapter<AdminUserAdapter.UserViewHolder>() {

    inner class UserViewHolder(val binding: ItemAdminUserBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemAdminUserBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = kullanicilar[position]
        with(holder.binding) {
            tvKullaniciAd.text = user.username
            val durum = if (user.aktifMi) "Aktif" else "Dondurulmuş (Pasif)"
            tvKullaniciBilgi.text = "${user.email} • Rol: ${user.role} • $durum"
            tvKullaniciBilgi.setTextColor(
                if (user.aktifMi) Color.parseColor("#2E7D32") else Color.parseColor("#C62828")
            )
            btnDondurToggle.text = if (user.aktifMi) "Dondur" else "Aktifleştir"

            btnDondurToggle.setOnClickListener { onDondurToggle(user) }
            btnKullaniciDuzenle.setOnClickListener { onDuzenle(user) }
            btnKullaniciSil.setOnClickListener { onSil(user) }
        }
    }

    override fun getItemCount(): Int = kullanicilar.size
}