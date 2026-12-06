package com.example.hobidukkani.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.hobidukkani.R
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hobidukkani.adapter.AdminOrderAdapter
import com.example.hobidukkani.databinding.ActivityAdminOrdersBinding
import com.example.hobidukkani.model.Siparis
import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
class AdminOrdersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminOrdersBinding
    private val db = Firebase.firestore
    private val siparisListesi = mutableListOf<Siparis>()
    private lateinit var adapter:  AdminOrderAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        adapter = AdminOrderAdapter(siparisListesi){
            siparis -> siparisiOnayla(siparis)
        }
        binding.rvAdminSiparisler.layoutManager = LinearLayoutManager(this)
        binding.rvAdminSiparisler.adapter = adapter

        siparisleriDinle()
        binding.btnGeri.setOnClickListener {
            finish()
        }
    }
    private fun siparisleriDinle() {
        db.collection("orders").addSnapshotListener { snapshots, error ->
            if (error != null || snapshots == null) return@addSnapshotListener
            siparisListesi.clear()
            for (doc in snapshots.documents) {
                doc.toObject(Siparis::class.java)?.let { siparisListesi.add(it) }
            }
            siparisListesi.sortByDescending { it.createdAt }
            adapter.notifyDataSetChanged()
        }
}

    private fun siparisiOnayla(siparis: Siparis) {
        db.collection("orders").document(siparis.siparisId)
            .update("siparisDurumu", "Onaylandı")
            .addOnSuccessListener {
                // Siparişteki ürünlerin stoklarını azalt
                for (item in siparis.urunler) {
                    db.collection("products").document(item.urunId)
                        .update("stok", FieldValue.increment(-item.miktar.toLong()))
                }
                Toast.makeText(this, "Sipariş onaylandı ve stok güncellendi!", Toast.LENGTH_SHORT).show()
            }
    }
}