  package com.example.hobidukkani.ui

    import com.example.hobidukkani.R
    import android.os.Bundle
    import android.widget.Toast
    import androidx.activity.enableEdgeToEdge
    import androidx.appcompat.app.AppCompatActivity
    import androidx.core.view.ViewCompat
    import androidx.core.view.WindowInsetsCompat
    import androidx.recyclerview.widget.LinearLayoutManager
    import com.example.hobidukkani.adapter.SepetAdapter
    import com.example.hobidukkani.databinding.ActivitySepetBinding
    import com.example.hobidukkani.model.SepetUrunu
    import com.example.hobidukkani.model.Siparis
    import com.example.hobidukkani.model.User
    import com.google.firebase.Firebase
    import com.google.firebase.auth.auth
    import com.google.firebase.firestore.firestore

    class SepetActivity : AppCompatActivity() {

        private lateinit var binding: ActivitySepetBinding
        private val db = Firebase.firestore
        private val auth = Firebase.auth
        private val sepetListesi = mutableListOf<SepetUrunu>()
        private lateinit var adapter: SepetAdapter
        private var toplamTutar = 0.0

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            enableEdgeToEdge()
            binding = ActivitySepetBinding.inflate(layoutInflater)
            setContentView(binding.root)

            ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }

            adapter = SepetAdapter(
                sepetListesi,
                onArtir = { item -> miktarGuncelle(item, item.miktar + 1) },
                onAzalt = { item ->
                    if (item.miktar > 1) miktarGuncelle(item, item.miktar - 1)
                    else urunuSepettenSil(item)
                },
                onSil = { item -> urunuSepettenSil(item) }
            )

            binding.rvSepet.layoutManager = LinearLayoutManager(this)
            binding.rvSepet.adapter = adapter

            binding.btnSiparisVer.setOnClickListener {
                siparisVer()
            }

            sepetiDinle()
            binding.btnGeri.setOnClickListener {
                finish()
            }
        }

        private fun sepetiDinle() {
            val uid = auth.currentUser?.uid ?: return
            db.collection("users").document(uid).collection("sepet")
                .addSnapshotListener { snapshots, error ->
                    if (error != null || snapshots == null) return@addSnapshotListener
                    sepetListesi.clear()
                    toplamTutar = 0.0
                    for (doc in snapshots.documents) {
                        val item = doc.toObject(SepetUrunu::class.java)
                        if (item != null) {
                            sepetListesi.add(item)
                            toplamTutar += item.fiyat * item.miktar
                        }
                    }
                    binding.btnSiparisVer.text = "Siparişi Tamamla • %.2f TL".format(toplamTutar)
                    adapter.notifyDataSetChanged()
                }
        }

        private fun miktarGuncelle(item: SepetUrunu, yeniMiktar: Int) {
            val uid = auth.currentUser?.uid ?: return
            db.collection("users").document(uid).collection("sepet")
                .document(item.urunId).update("miktar", yeniMiktar)
        }

        private fun urunuSepettenSil(item: SepetUrunu) {
            val uid = auth.currentUser?.uid ?: return
            db.collection("users").document(uid).collection("sepet")
                .document(item.urunId).delete()
        }

        private fun siparisVer() {
            val uid = auth.currentUser?.uid ?: return
            if (sepetListesi.isEmpty()) {
                Toast.makeText(this, "Sepetiniz boş!", Toast.LENGTH_SHORT).show()
                return
            }

            binding.btnSiparisVer.isEnabled = false

            db.collection("users").document(uid).get().addOnSuccessListener { userDoc ->

                val il = userDoc.getString("il") ?: ""
                val ilce = userDoc.getString("ilce") ?: ""

                // adres nullsa uyarı verir
                if (il.isEmpty() || ilce.isEmpty()) {
                    binding.btnSiparisVer.isEnabled = true
                    Toast.makeText(this, "Lütfen önce Profilim sayfasından teslimat il/ilçesi seçin!", Toast.LENGTH_LONG).show()
                    return@addOnSuccessListener
                }

                val user = userDoc.toObject(User::class.java)
                val siparisRef = db.collection("orders").document()
                val yeniSiparis = Siparis(
                    siparisId = siparisRef.id,
                    userId = uid,
                    username = user?.username ?: "",
                    email = user?.email ?: "",
                    urunler = sepetListesi.toList(),
                    toplamTutar = toplamTutar,
                    siparisDurumu = "Beklemede"
                )

                siparisRef.set(yeniSiparis).addOnSuccessListener {
                    siparisRef.update(mapOf("il" to il, "ilce" to ilce))
                    val sepetRef = db.collection("users").document(uid).collection("sepet")
                    for (item in sepetListesi) {
                        sepetRef.document(item.urunId).delete()
                    }
                    Toast.makeText(this, "Siparişiniz alındı! Teslimat: $il / $ilce", Toast.LENGTH_LONG).show()
                     finish()
                }.addOnFailureListener { e ->
                    binding.btnSiparisVer.isEnabled = true
                    Toast.makeText(this, "Hata: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }