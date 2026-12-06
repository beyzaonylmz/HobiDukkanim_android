package com.example.hobidukkani.adapter
import android.R
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.hobidukkani.databinding.ItemAdminOrderBinding
import com.example.hobidukkani.model.Siparis

class AdminOrderAdapter(
    private val siparisler: List<Siparis>,
    private val onOnayla: (Siparis) -> Unit
) :RecyclerView.Adapter<AdminOrderAdapter.OrderViewHolder>(){

    inner class OrderViewHolder(val binding: ItemAdminOrderBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemAdminOrderBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val siparis = siparisler[position]
        with(holder.binding){
            tvSiparisMusteri.text = "${siparis.username} (${siparis.email})"
            tvSiparisUrunler.text = siparis.urunler.joinToString("\n"){
                "• ${it.urunAdi} x${it.miktar} (${it.fiyat * it.miktar} TL)"
            }
            tvSiparisTutarDurum.text = "Toplam: %.2f TL | Durum: ${siparis.siparisDurumu}".format(siparis.toplamTutar)

            if (siparis.siparisDurumu == "Onaylandı"){
                tvSiparisTutarDurum.setTextColor(Color.parseColor("#2E7D32"))
                btnSiparisiOnayla.visibility = View.GONE
                //siparis durumu onaylandı ise onayla butonunu görünmez yap
            }else {
                tvSiparisTutarDurum.setTextColor(Color.parseColor("#EF6C00"))
                btnSiparisiOnayla.visibility = View.VISIBLE
                //eğer durum onaylandı değilse onaylama butonunu görünür kılar
                btnSiparisiOnayla.setOnClickListener { onOnayla(siparis) }

            }
        }
    }

    override fun getItemCount(): Int = siparisler.size
}