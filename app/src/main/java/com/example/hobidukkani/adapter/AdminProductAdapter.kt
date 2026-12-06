package com.example.hobidukkani.adapter

import android.graphics.BitmapFactory
import android.graphics.Color
import android.util.Base64
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.hobidukkani.R
import com.example.hobidukkani.databinding.ItemAdminProductBinding
import com.example.hobidukkani.model.Product

class AdminProductAdapter(
    private val urunler: List<Product>,
    private val onDuzenle: (Product) -> Unit,
    private val onSil: (Product) -> Unit,
    private val onSatisToggle: (Product) -> Unit
) : RecyclerView.Adapter<AdminProductAdapter.UrunViewHolder>() {

    inner class UrunViewHolder(val binding: ItemAdminProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UrunViewHolder {
        val binding = ItemAdminProductBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return UrunViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UrunViewHolder, position: Int) {
        val urun = urunler[position]
        with(holder.binding) {
            tvUrunAdi.text = urun.urunAdi
            tvUrunBilgi.text = "${urun.kategori} | ${urun.fiyat} TL | Stok: ${urun.stok}"

            if (urun.satistaMi && urun.stok > 0) {
                tvSatisDurumu.text = "Satışta"
                tvSatisDurumu.setTextColor(Color.parseColor("#2E7D32"))
                btnSatisToggle.text = "Satıştan Kaldır"
            } else if (urun.stok <= 0) {
                tvSatisDurumu.text = "Stok Tükendi (Satış Dışı)"
                tvSatisDurumu.setTextColor(Color.parseColor("#C62828"))
                btnSatisToggle.text = "Satışa Aç"
            } else {
                tvSatisDurumu.text = "Satıştan Kaldırıldı"
                tvSatisDurumu.setTextColor(Color.parseColor("#EF6C00"))
                btnSatisToggle.text = "Satışa Aç"
            }

            if (urun.img.isNotEmpty()) {
                try {
                    val bytes = Base64.decode(urun.img, Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    ivUrunResim.setImageBitmap(bitmap)
                } catch (_: Exception) {
                    ivUrunResim.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            } else {
                ivUrunResim.setImageResource(android.R.drawable.ic_menu_gallery)
            }

            btnDuzenle.setOnClickListener { onDuzenle(urun) }
            btnSil.setOnClickListener { onSil(urun) }
            btnSatisToggle.setOnClickListener { onSatisToggle(urun) }
        }
    }

    override fun getItemCount(): Int = urunler.size
}