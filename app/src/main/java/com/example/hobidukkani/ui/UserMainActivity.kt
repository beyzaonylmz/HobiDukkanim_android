package com.example.hobidukkani.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hobidukkani.adapter.UserProductAdapter
import com.example.hobidukkani.databinding.ActivityUserMainBinding
import com.example.hobidukkani.model.Product
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

class UserMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserMainBinding
    private val db = Firebase.firestore
    private val auth = Firebase.auth

    private val tumUrunlerListesi = mutableListOf<Product>()
    private val gosterilenUrunler = mutableListOf<Product>()
    private val favoriIds = mutableSetOf<String>()

    private var sadeceFavorilerGoster = false
    private var aramaMetni = ""

    private lateinit var adapter: UserProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityUserMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        adapter = UserProductAdapter(
            urunler = gosterilenUrunler,
            favoriIds = favoriIds,
            onUrunTikla = { urun ->
                val intent = Intent(this, ProductDetailActivity::class.java)
                intent.putExtra("urunId", urun.id)
                startActivity(intent)
            },
            onFavoriTikla = { urun ->
                favoriToggle(urun)
            }
        )

        binding.rvUrunler.layoutManager = LinearLayoutManager(this)
        binding.rvUrunler.adapter = adapter

        binding.btnSepet.setOnClickListener {
            startActivity(Intent(this, SepetActivity::class.java))
        }

        binding.btnFavorilerim.setOnClickListener {
            sadeceFavorilerGoster = !sadeceFavorilerGoster
            listeyiFiltrele()
        }

        binding.btnProfil.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        binding.btnCikis.setOnClickListener {
            Firebase.auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        binding.etArama.addTextChangedListener { text ->
            aramaMetni = text?.toString()?.trim()?.lowercase() ?: ""
            listeyiFiltrele()
        }

        favorileriDinle()
        sepetiDinle()
        satistakiUrunlerDinle()
    }

    private fun sepetiDinle() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).collection("sepet")
            .addSnapshotListener { snapshots, error ->
                if (error != null || snapshots == null) return@addSnapshotListener
                var toplamTutar = 0.0
                for (doc in snapshots.documents) {
                    val fiyat = doc.getDouble("fiyat") ?: 0.0
                    val miktar = doc.getLong("miktar")?.toInt() ?: 1
                    toplamTutar += fiyat * miktar
                }
                if (toplamTutar > 0) {
                    val tutarMetni = if (toplamTutar % 1.0 == 0.0) {
                        "%.0f₺".format(toplamTutar)
                    } else {
                        "%.2f₺".format(toplamTutar)
                    }
                    binding.btnSepet.text = "Sepetim • $tutarMetni"
                } else {
                    binding.btnSepet.text = "Sepetim"
                }
            }
    }

    private fun favorileriDinle() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).collection("favoriler")
            .addSnapshotListener { snapshots, error ->
                if (error != null || snapshots == null) return@addSnapshotListener
                favoriIds.clear()
                for (doc in snapshots.documents) {
                    favoriIds.add(doc.id)
                }
                listeyiFiltrele()
            }
    }

    private fun satistakiUrunlerDinle() {
        db.collection("products")
            .whereEqualTo("satistaMi", true)
            .addSnapshotListener { snapshots, error ->
                if (error != null || snapshots == null) return@addSnapshotListener
                tumUrunlerListesi.clear()
                for (doc in snapshots.documents) {
                    val urun = doc.toObject(Product::class.java)
                    if (urun != null && urun.stok > 0) {
                        tumUrunlerListesi.add(urun)
                    }
                }
                listeyiFiltrele()
            }
    }

    private fun listeyiFiltrele() {
        gosterilenUrunler.clear()

        val filtrelenmis = tumUrunlerListesi.filter { urun ->
            val favoriUygun = !sadeceFavorilerGoster || favoriIds.contains(urun.id)
            val aramaUygun = aramaMetni.isEmpty() ||
                    urun.urunAdi.lowercase().contains(aramaMetni) ||
                    urun.kategori.lowercase().contains(aramaMetni)

            favoriUygun && aramaUygun
        }

        gosterilenUrunler.addAll(filtrelenmis)

        if (sadeceFavorilerGoster) {
            binding.btnFavorilerim.text = "Tümü"
            binding.btnFavorilerim.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#502D55"))
        } else {
            binding.btnFavorilerim.text = if (favoriIds.isNotEmpty()) {
                "Favoriler (${favoriIds.size})"
            } else {
                "Favoriler"
            }
            binding.btnFavorilerim.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#7A5C6E"))
        }

        adapter.notifyDataSetChanged()
    }

    private fun favoriToggle(urun: Product) {
        val uid = auth.currentUser?.uid ?: return
        val favRef = db.collection("users").document(uid).collection("favoriler").document(urun.id)

        if (favoriIds.contains(urun.id)) {
            favRef.delete().addOnSuccessListener {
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
                Toast.makeText(this, "Favorilere eklendi!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}