package com.example.hobidukkani.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.hobidukkani.databinding.ItemSepetBinding
import com.example.hobidukkani.model.SepetUrunu

class SepetAdapter(
    private val sepetListesi: List<SepetUrunu>,
    private val onArtir: (SepetUrunu) -> Unit,
    private val onAzalt: (SepetUrunu) -> Unit,
    private val onSil: (SepetUrunu) -> Unit
) : RecyclerView.Adapter<SepetAdapter.SepetViewHolder>() {

    inner class SepetViewHolder(val binding: ItemSepetBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SepetViewHolder {
        val binding = ItemSepetBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SepetViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SepetViewHolder, position: Int) {
        val item = sepetListesi[position]
        with(holder.binding) {
            tvSepetUrunAd.text = item.urunAdi
            tvSepetFiyat.text = "${item.fiyat} TL x ${item.miktar} = ${item.fiyat * item.miktar} TL"
            tvMiktar.text = item.miktar.toString()

            btnArtir.setOnClickListener { onArtir(item) }
            btnAzalt.setOnClickListener { onAzalt(item) }
            btnCikar.setOnClickListener { onSil(item) }
        }
    }
    override fun getItemCount(): Int = sepetListesi.size
}