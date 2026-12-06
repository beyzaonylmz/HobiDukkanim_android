package com.example.hobidukkani.adapter
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.example.hobidukkani.databinding.ItemUserProductBinding
import com.example.hobidukkani.model.Product
import com.example.hobidukkani.R

class UserProductAdapter(
    private val urunler: List<Product>,
    private val favoriIds: Set<String>,
    private val onFavoriTikla: (Product) -> Unit,
    private val onUrunTikla: (Product) -> Unit) : RecyclerView.Adapter<UserProductAdapter.UrunViewHolder>() {
    inner class UrunViewHolder(val binding: ItemUserProductBinding) :
            RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UrunViewHolder {

        val binding = ItemUserProductBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return UrunViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UrunViewHolder, position: Int) {
        val urun = urunler[position]
        with(holder.binding){
            tvUrunAdi.text = urun.urunAdi
            tvKategori.text = "${urun.kategori}  * Stok: ${urun.stok}"
            tvFiyat.text = "${urun.fiyat} TL"

            if (urun.img.isNotEmpty()){
                try {
                    val bytes = Base64.decode(urun.img, Base64.DEFAULT)
                    ivUrunResim.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0,bytes.size ))
                } catch (_: Exception){
                    ivUrunResim.setImageResource(android.R.drawable.ic_menu_view)
                }

            }else {
                ivUrunResim.setImageResource(android.R.drawable.ic_menu_view)
            }
            if (favoriIds.contains(urun.id)) {
                btnKartFavori.setImageResource(R.drawable.ic_fav_dolu)
            } else {
                btnKartFavori.setImageResource(R.drawable.ic_fav_bos)
            }

            btnKartFavori.setOnClickListener { onFavoriTikla(urun) }
            root.setOnClickListener { onUrunTikla(urun) }
            root.setOnClickListener { onUrunTikla(urun) }

        }

    }

    override fun getItemCount(): Int = urunler.size
}


