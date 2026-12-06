package com.example.hobidukkani.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hobidukkani.adapter.AdminProductAdapter
import com.example.hobidukkani.databinding.ActivityAdminProductsBinding
import com.example.hobidukkani.databinding.DialogUrunFormBinding
import com.example.hobidukkani.model.Product
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import java.io.ByteArrayOutputStream
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.hobidukkani.R

class AdminProductsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminProductsBinding
    private lateinit var db: FirebaseFirestore
    private val urunListesi = mutableListOf<Product>()
    //mutable değiştirilebilir liste. list normalde değiştirilmezdir
    private lateinit var adapter: AdminProductAdapter

    private var secilenBase64: String = ""
    private var aktifFormBinding: DialogUrunFormBinding? = null

    private val galeriSecici = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            lifecycleScope.launch(Dispatchers.IO) {
                val base64 = uriToBase64(uri)
                if (base64 != null) {
                    secilenBase64 = base64
                    val bytes = Base64.decode(base64, Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    withContext(Dispatchers.Main) {
                        aktifFormBinding?.ivFormResim?.setImageBitmap(bitmap)
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminProductsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        db = Firebase.firestore
        adapter = AdminProductAdapter(
            urunListesi,
            onDuzenle = { urun -> urunFormDialogAc(urun) },
            onSil = { urun -> urunSilOnay(urun) },
            onSatisToggle = { urun -> satisDurumuDegistir(urun) }
        )
        binding.rvAdminUrunler.layoutManager = LinearLayoutManager(this)
        binding.rvAdminUrunler.adapter = adapter

        binding.btnYeniUrunEkle.setOnClickListener {
            urunFormDialogAc(null)
        }
        urunleriDinle()
        binding.btnGeri.setOnClickListener {
            finish()
        }
    }

    private fun urunleriDinle() {
        db.collection("products").addSnapshotListener { snapshots, error ->
            if (error != null || snapshots == null) return@addSnapshotListener
            urunListesi.clear()
            for (doc in snapshots.documents) {
                doc.toObject(Product::class.java)?.let { urunListesi.add(it) }
            }
            adapter.notifyDataSetChanged()
        }
    }

    private fun urunFormDialogAc(mevcutUrun: Product?) {
        val formBinding = DialogUrunFormBinding.inflate(layoutInflater)
        aktifFormBinding = formBinding
        secilenBase64 = mevcutUrun?.img ?: ""

        if (mevcutUrun != null) {
            formBinding.etUrunAdi.setText(mevcutUrun.urunAdi)
            formBinding.etKategori.setText(mevcutUrun.kategori)
            formBinding.etAciklama.setText(mevcutUrun.aciklama)
            formBinding.etFiyat.setText(mevcutUrun.fiyat.toString())
            formBinding.etStok.setText(mevcutUrun.stok.toString())
            if (secilenBase64.isNotEmpty()) {
                val bytes = Base64.decode(secilenBase64, Base64.DEFAULT)
                formBinding.ivFormResim.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
            }
        }
        formBinding.btnResimSec.setOnClickListener {
            galeriSecici.launch("image/*")
        }

        formBinding.btnResimSil.setOnClickListener {
            secilenBase64 = ""
            formBinding.ivFormResim.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        val baslikView = TextView(this).apply {
            text = if (mevcutUrun == null) "Yeni Ürün Ekle" else "Ürünü Güncelle"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#502D55"))
            setPadding(60, 50, 60, 20)
        }

        val dialog = AlertDialog.Builder(this)
            .setCustomTitle(baslikView)
            .setView(formBinding.root)
            .setPositiveButton("Kaydet") { _, _ ->
                val ad = formBinding.etUrunAdi.text.toString().trim()
                val kategori = formBinding.etKategori.text.toString().trim()
                val aciklama = formBinding.etAciklama.text.toString().trim()
                val fiyat = formBinding.etFiyat.text.toString().toDoubleOrNull() ?: 0.0
                val stok = formBinding.etStok.text.toString().toIntOrNull() ?: 0

                if (ad.isEmpty() || fiyat <= 0) {
                    Toast.makeText(this, "Ürün adı ve geçerli bir fiyat girin!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val docRef = if (mevcutUrun == null) {
                    db.collection("products").document()
                } else {
                    db.collection("products").document(mevcutUrun.id)
                }

                val urun = Product(
                    id = docRef.id,
                    urunAdi = ad,
                    aciklama = aciklama,
                    kategori = kategori.ifEmpty { "Genel Hobi" },
                    fiyat = fiyat,
                    stok = stok,
                    satistaMi = if (mevcutUrun == null) stok > 0 else (mevcutUrun.satistaMi && stok > 0),
                    img = secilenBase64
                )

                docRef.set(urun)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Ürün kaydedildi!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Hata: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("İptal", null)
            .setOnDismissListener { aktifFormBinding = null }
            .create()

        dialog.window?.setBackgroundDrawableResource(R.drawable.bg_dialog)

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).apply {
                setTextColor(Color.parseColor("#502D55"))
                setTypeface(null, Typeface.BOLD)
            }
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).apply {
                setTextColor(Color.parseColor("#935073"))
                setTypeface(null, Typeface.BOLD)
            }
        }

        dialog.show()
    }

    private fun satisDurumuDegistir(urun: Product) {
        if (!urun.satistaMi && urun.stok <= 0) {
            Toast.makeText(this, "Stok 0 iken satışa açılamaz! Önce stok ekleyin.", Toast.LENGTH_SHORT).show()
            return
        }
        db.collection("products").document(urun.id)
            .update("satistaMi", !urun.satistaMi)
    }

    private fun urunSilOnay(urun: Product) {
        AlertDialog.Builder(this)
            .setTitle("Ürünü Sil")
            .setMessage("${urun.urunAdi} silinsin mi?")
            .setPositiveButton("Sil") { _, _ ->
                db.collection("products").document(urun.id).delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Ürün silindi.", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    private fun uriToBase64(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val original = BitmapFactory.decodeStream(inputStream) ?: return null
            // Firestore 1 MB doküman sınırını aşmamak için resmi küçültüyoruz
            val scaled = Bitmap.createScaledBitmap(original, 400, 400, true)
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 70, out)
            Base64.encodeToString(out.toByteArray(), Base64.DEFAULT)
        } catch (e: Exception) {
            null
        }
    }
}