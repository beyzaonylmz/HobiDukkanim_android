package com.example.hobidukkani.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.hobidukkani.databinding.ActivityProfileBinding
import com.example.hobidukkani.model.Siparis
import com.example.hobidukkani.model.User
import com.example.hobidukkani.model.api.ApiIstemcisi
import com.example.hobidukkani.model.api.IlBilgisi
import com.example.hobidukkani.model.api.IlIlceCevap
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale
import com.example.hobidukkani.R
import android.graphics.Typeface

class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding
    private val db = Firebase.firestore
    private val auth = Firebase.auth
    private var mevcutKullanici: User? = null

    private var ilListesi: List<IlBilgisi> = emptyList()
    private var secilenIlNesnesi: IlBilgisi? = null
    private var kayitliIl: String? = null
    private var kayitliIlce: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bilgileriYukle()

        binding.tvIl.setOnClickListener {
            if (ilListesi.isEmpty()) {
                Toast.makeText(this, "İller yükleniyor, lütfen bekleyin...", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val ilAdlari = ilListesi.map { it.name }
            aramaDiyaloguAc("İl Seçin", ilAdlari) { secilenIlAdi ->
                binding.tvIl.text = secilenIlAdi
                secilenIlNesnesi = ilListesi.find { it.name == secilenIlAdi }
                binding.tvIlce.text = "" // İl değişince ilçe sıfırlansın
            }
        }

        binding.tvIlce.setOnClickListener {
            val ilceler = secilenIlNesnesi?.districts?.map { it.name }?.sorted()
            if (ilceler.isNullOrEmpty()) {
                Toast.makeText(this, "Önce bir il seçmelisiniz", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            aramaDiyaloguAc("İlçe Seçin", ilceler) { secilenIlceAdi ->
                binding.tvIlce.text = secilenIlceAdi
            }
        }

        binding.btnBilgileriGuncelle.setOnClickListener { bilgileriGuncelle() }
        binding.btnHesabiPasiflestir.setOnClickListener { hesabiPasiflestirOnay() }
        binding.btnSifreSifirla.setOnClickListener { sifreSifirla() }

        binding.btnGeri.setOnClickListener {
            finish()
        }
    }

    private fun bilgileriYukle() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).get().addOnSuccessListener { doc ->
            val user = doc.toObject(User::class.java) ?: return@addOnSuccessListener
            mevcutKullanici = user
            binding.tvRolBilgi.text = "Rol : ${user.role}"
            binding.etProfilAd.setText(user.username)
            binding.etProfilEmail.setText(auth.currentUser?.email ?: user.email)

            //admin profil sekmesinde hesabını pasifleştiremesin
            //teslimat ili vs seçmesin diye unvisible yaptım
            if (user.role == "admin") {
                binding.btnHesabiPasiflestir.visibility = View.GONE
                binding.etTeslimatIlIlce.visibility = View.GONE
                binding.tvSiparislerBaslik.visibility = View.GONE
                binding.tvSiparislerim.visibility = View.GONE
                binding.tvIl.visibility = View.GONE
                binding.tvIlce.visibility = View.GONE
            } else { //yani rol user ise
                kayitliIl = doc.getString("il")
                kayitliIlce = doc.getString("ilce")
                if (!kayitliIl.isNullOrEmpty()) binding.tvIl.text = kayitliIl
                if (!kayitliIlce.isNullOrEmpty()) binding.tvIlce.text = kayitliIlce
                illeriYukle()
                siparislerimiGetir(uid)
            }
        }
    }

    private fun illeriYukle() {
        ApiIstemcisi.turkiyeServisi.illeriGetir().enqueue(object : Callback<IlIlceCevap> {
            override fun onResponse(call: Call<IlIlceCevap>, response: Response<IlIlceCevap>) {
                if (response.isSuccessful && response.body() != null) {
                    ilListesi = response.body()!!.data.sortedBy { it.name }
                    if (!kayitliIl.isNullOrEmpty()) {
                        secilenIlNesnesi = ilListesi.find { it.name == kayitliIl }
                    }
                }
            }

            override fun onFailure(call: Call<IlIlceCevap>, t: Throwable) {
                Toast.makeText(this@ProfileActivity, "İl listesi yüklenemedi", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun aramaDiyaloguAc(baslik: String, liste: List<String>, onSecildi: (String) -> Unit) {
        val trLocale = Locale("tr", "TR")
        val filtrelenmisListe = liste.toMutableList()

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 24, 40, 24)
            setBackgroundColor(Color.parseColor("#F8F4E9"))
        }

        val aramaKutusu = EditText(this).apply {
            hint = "Ara..."
            setHintTextColor(Color.parseColor("#7A5C8E"))
            setTextColor(Color.parseColor("#502D55"))
            setSingleLine()
        }

        val listView = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                750
            )
        }

        val adapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_list_item_1,
            filtrelenmisListe
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent) as TextView
                view.setTextColor(Color.parseColor("#502D55"))
                return view
            }
        }
        listView.adapter = adapter

        aramaKutusu.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val aranan = s.toString().trim().lowercase(trLocale)
                filtrelenmisListe.clear()
                if (aranan.isEmpty()) {
                    filtrelenmisListe.addAll(liste)
                } else {
                    filtrelenmisListe.addAll(liste.filter { it.lowercase(trLocale).contains(aranan) })
                }
                adapter.notifyDataSetChanged()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        container.addView(aramaKutusu)
        container.addView(listView)

        val dialog = AlertDialog.Builder(this)
            .setTitle(baslik)
            .setView(container)
            .setNegativeButton("İptal", null)
            .create()

        listView.setOnItemClickListener { _, _, position, _ ->
            onSecildi(filtrelenmisListe[position])
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun bilgileriGuncelle() {
        val currentUser = auth.currentUser ?: return
        val yeniAd = binding.etProfilAd.text.toString().trim()
        val yeniEmail = binding.etProfilEmail.text.toString().trim()
        val secilenIl = binding.tvIl.text.toString().trim()
        val secilenIlce = binding.tvIlce.text.toString().trim()

        if (yeniAd.isEmpty() || yeniEmail.isEmpty()) {
            Toast.makeText(this, "İsim ve e-posta alanı boş bırakılamaz!", Toast.LENGTH_SHORT).show()
            return
        }

        val guncelVeri = if (mevcutKullanici?.role == "admin") {
            mapOf(
                "username" to yeniAd,
                "email" to yeniEmail
            )
        } else {
            mapOf(
                "username" to yeniAd,
                "email" to yeniEmail,
                "il" to secilenIl,
                "ilce" to secilenIlce
            )
        }

        db.collection("users").document(currentUser.uid)
            .update(guncelVeri)
            .addOnSuccessListener {
                if (mevcutKullanici?.role != "admin") {
                    kayitliIl = secilenIl
                    kayitliIlce = secilenIlce
                }
                if (yeniEmail != currentUser.email) {
                    // firebase şifre sıfırlama bağlantosı gönderir.
                    currentUser.verifyBeforeUpdateEmail(yeniEmail)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Ad güncellendi. Yeni e-postanıza doğrulama linki gönderildi!", Toast.LENGTH_LONG).show()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "Ad güncellendi ama e-posta için tekrar giriş yapmalısınız: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                } else {
                    Toast.makeText(this, "Profil ve adres bilgileriniz güncellendi!", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun sifreSifirla() {
        val email = auth.currentUser?.email ?: return
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                Toast.makeText(this, "Şifre sıfırlama bağlantısı $email adresine gönderildi", Toast.LENGTH_SHORT).show()
            }
    }

    private fun hesabiPasiflestirOnay() {
        val uid = auth.currentUser?.uid ?: return

        // Özel başlıklı TextView
        val baslikView = TextView(this).apply {
            text = "Üyeliği Dondur"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#502D55"))
            setPadding(60, 50, 60, 10)
        }

        val mesajView = TextView(this).apply {
            text = "Hesabınız geçici olarak dondurulacak ve çıkış yapılacaktır. Emin misiniz?"
            textSize = 15f
            setTextColor(Color.parseColor("#7A5C8E"))
            setPadding(60, 10, 60, 20)
        }

        val dialog = AlertDialog.Builder(this)
            .setCustomTitle(baslikView)
            .setView(mesajView)
            .setPositiveButton("Evet, Dondur") { _, _ ->
                db.collection("users").document(uid).update("aktifMi", false)
                    .addOnSuccessListener {
                        auth.signOut()
                        Toast.makeText(this, "Hesabınız donduruldu.", Toast.LENGTH_LONG).show()
                        val intent = Intent(this, LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                    }
            }
            .setNegativeButton("Vazgeç", null)
            .create()


        dialog.window?.setBackgroundDrawableResource(R.drawable.bg_dialog)

        //alertin görnüşünü uygulamanın genel görünüşüne uydurmak için
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).apply {
                setTextColor(Color.parseColor("#C62828"))
                setTypeface(null, Typeface.BOLD)
            }
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).apply {
                setTextColor(Color.parseColor("#502D55"))
                setTypeface(null, Typeface.BOLD)
            }
        }

        dialog.show()
    }

    private fun siparislerimiGetir(uid: String) {
        db.collection("orders").whereEqualTo("userId", uid).get()
            .addOnSuccessListener { snapshots ->
                if (snapshots.isEmpty) {
                    binding.tvSiparislerim.text = "Henüz siparişiniz yok."
                    return@addOnSuccessListener
                }
                val sb = StringBuilder()
                for (doc in snapshots.documents) {
                    val s = doc.toObject(Siparis::class.java) ?: continue
                    sb.append("• ${s.urunler.size} çeşit ürün | %.2f TL | Durum: ${s.siparisDurumu}\n".format(s.toplamTutar))
                }
                binding.tvSiparislerim.text = sb.toString().trim()
            }
    }
}