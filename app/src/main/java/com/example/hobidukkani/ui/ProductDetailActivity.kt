package com.example.hobidukkani.ui

import com.example.hobidukkani.R
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.hobidukkani.databinding.ActivityProductDetailBinding
import com.example.hobidukkani.model.Product
import com.example.hobidukkani.model.SepetUrunu
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.example.hobidukkani.model.api.ApiIstemcisi
import com.example.hobidukkani.model.api.DovizKuru
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding
    private val db = Firebase.firestore
    private val auth = Firebase.auth
    private var mevcutUrun: Product? = null
    private var favorideMi: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val urunId = intent.getStringExtra("urunId")
        if (urunId.isNullOrEmpty()) {
            finish()
            return
        }
        urunuGetir(urunId)
        favoriDurumunuKontrolEt(urunId)

        binding.btnSepeteEkle.setOnClickListener {
            sepeteEkle()
        }

        binding.btnFavori.setOnClickListener {
            favoriDegistir()
        }

        binding.btnGeri.setOnClickListener {
            finish()
        }
    }

    private fun favoriDurumunuKontrolEt(urunId: String) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).collection("favoriler").document(urunId)
            .get()
            .addOnSuccessListener { doc ->
                favorideMi = doc.exists()
                favoriIkonunuGuncelle()
            }
    }

    private fun favoriDegistir() {
        val urun = mevcutUrun ?: return
        val uid = auth.currentUser?.uid ?: return

        val favRef = db.collection("users").document(uid).collection("favoriler").document(urun.id)

        if (favorideMi) {
            favRef.delete().addOnSuccessListener {
                favorideMi = false
                favoriIkonunuGuncelle()
                Toast.makeText(this, "Favorilerden çıkarıldı.", Toast.LENGTH_SHORT).show()
            }
        } else {
            val favVerisi = hashMapOf(
                "urunId" to urun.id,
                "urunAdi" to urun.urunAdi,
                "fiyat" to urun.fiyat,
                "kategori" to urun.kategori,
                "img" to urun.img
            )
            favRef.set(favVerisi).addOnSuccessListener {
                favorideMi = true
                favoriIkonunuGuncelle()
                Toast.makeText(this, "Favorilere eklendi!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun favoriIkonunuGuncelle() {
        if (favorideMi) {
            binding.btnFavori.setImageResource(R.drawable.ic_fav_dolu)
        } else {
            binding.btnFavori.setImageResource(R.drawable.ic_fav_bos)
        }
    }

    private fun urunuGetir(urunId: String) {
        db.collection("products").document(urunId).get()
            .addOnSuccessListener { doc ->
                val urun = doc.toObject(Product::class.java) ?: return@addOnSuccessListener
                mevcutUrun = urun
                binding.tvDetayKategori.text = urun.kategori
                binding.tvDetayAd.text = urun.urunAdi
                binding.tvDetayFiyat.text = "${urun.fiyat} TL"
                dovizeDonustur(urun.fiyat)
                binding.tvDetayStok.text = "Mevcut Stok: ${urun.stok} adet"
                binding.tvDetayAciklama.text = urun.aciklama

                if (urun.img.isNotEmpty()) {
                    try {
                        val bytes = Base64.decode(urun.img, Base64.DEFAULT)
                        binding.ivDetayResim.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
                    } catch (_: Exception) {}
                }
            }
    }

    private fun sepeteEkle() {
        val urun = mevcutUrun ?: return
        val uid = auth.currentUser?.uid ?: return

        val sepetRef = db.collection("users").document(uid).collection("sepet").document(urun.id)
        sepetRef.get().addOnSuccessListener { doc ->
            if (doc.exists()) {
                val mevcut = doc.toObject(SepetUrunu::class.java)
                val yeniMiktar = (mevcut?.miktar ?: 1) + 1
                if (yeniMiktar > urun.stok) {
                    Toast.makeText(this, "Stok miktarını aşamazsınız!", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }
                sepetRef.update("miktar", yeniMiktar).addOnSuccessListener {
                    Toast.makeText(this, "Sepetteki adet güncellendi ($yeniMiktar).", Toast.LENGTH_SHORT).show()
                }
            } else {
                val yeniSepetUrunu = SepetUrunu(
                    urunId = urun.id,
                    urunAdi = urun.urunAdi,
                    fiyat = urun.fiyat,
                    miktar = 1,
                    urunImg = urun.img
                )
                sepetRef.set(yeniSepetUrunu).addOnSuccessListener {
                    Toast.makeText(this, "Ürün sepete eklendi!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun dovizeDonustur(tlFiyat: Double) {
        ApiIstemcisi.dovizServisi.kurlariGetir().enqueue(object : Callback<DovizKuru> {
            override fun onResponse(call: Call<DovizKuru>, response: Response<DovizKuru>) {
                if (response.isSuccessful && response.body() != null) {
                    val oranlar = response.body()!!.rates
                    val dolarOrani = oranlar["USD"] ?: 0.0
                    val euroOrani = oranlar["EUR"] ?: 0.0

                    val dolarTutar = tlFiyat * dolarOrani
                    val euroTutar = tlFiyat * euroOrani

                    binding.tvDetayDoviz.text = "≈ %.2f $  |  %.2f €".format(dolarTutar, euroTutar)
                }
            }
            override fun onFailure(call: Call<DovizKuru>, t: Throwable) {
                binding.tvDetayDoviz.text = "Döviz bilgisi alınamadı"
            }
        })
    }
}