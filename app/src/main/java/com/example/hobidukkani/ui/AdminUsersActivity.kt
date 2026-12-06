package com.example.hobidukkani.ui

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import com.example.hobidukkani.R
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.setPadding
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hobidukkani.adapter.AdminUserAdapter
import com.example.hobidukkani.databinding.ActivityAdminUsersBinding
import com.example.hobidukkani.model.User
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore

//adminin kullanıcı bilgilerini görüntüleyeceği sayfa
class AdminUsersActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminUsersBinding
    private val db = Firebase.firestore
    private val kullaniciListesi = mutableListOf<User>()
    private lateinit var adapter: AdminUserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminUsersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        adapter = AdminUserAdapter(
            kullaniciListesi,
            onDondurToggle =  { user ->
                db.collection("users").document(user.userId)
                    .update("aktifMi", !user.aktifMi)

            },
            onDuzenle = { user -> kullaniciDuzenleDialog(user) },
            onSil = { user -> kullaniciSilOnay(user) }
        )
        binding.rvAdminKullanicilar.layoutManager = LinearLayoutManager(this)
        binding.rvAdminKullanicilar.adapter = adapter

        kullanicilariDinle()
        binding.btnGeri.setOnClickListener {
            finish()
        }
    }
    private fun kullanicilariDinle (){
        db.collection("users").addSnapshotListener { snapshots, error  ->
            if (error != null || snapshots == null ) return@addSnapshotListener
            kullaniciListesi.clear()
            for (doc in snapshots.documents){
                doc.toObject(User::class.java)?.let { kullaniciListesi.add(it)}
            }
            adapter.notifyDataSetChanged()
        }
    }
    private fun kullaniciDuzenleDialog(user: User)
    {
        val layout = LinearLayout(this).apply{
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 10)
        }
        val etAd = EditText(this).apply{
            hint = "Ad Soyad"
            setText(user.username)
            setTextColor(Color.parseColor("#2C1A2E"))
            setHintTextColor(Color.parseColor("#935073"))
            backgroundTintList = ColorStateList.valueOf(Color.parseColor("#502D55"))
        }
        val etRol = EditText(this).apply{
            hint = "Rol (user veya admin)"
            setText(user.role)
            setTextColor(Color.parseColor("#2C1A2E"))
            setHintTextColor(Color.parseColor("#935073"))
            backgroundTintList = ColorStateList.valueOf(Color.parseColor("#502D55"))
        }
        layout.addView(etAd)
        layout.addView(etRol)

        val baslikView = TextView(this).apply {
            text = "Kullanıcıyı Güncelle"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#502D55"))
            setPadding(60, 50, 60, 20)
        }

        val dialog = AlertDialog.Builder(this)
            .setCustomTitle(baslikView)
            .setView(layout)
            .setPositiveButton("Kaydet") { _, _ ->
                val yeniAd = etAd.text.toString().trim()
                val yeniRol = etRol.text.toString().trim().lowercase()
                if (yeniAd.isNotEmpty() && (yeniRol == "user" || yeniRol == "admin")) {
                    db.collection("users").document(user.userId)
                        .update(mapOf("username" to yeniAd, "role" to yeniRol))
                        .addOnSuccessListener {
                            Toast.makeText(this, "Kullanıcı güncellendi.", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    Toast.makeText(this, "Geçerli ad ve rol (user/admin) girin!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("İptal", null)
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

    private fun kullaniciSilOnay(user: User) {
        AlertDialog.Builder(this)
            .setTitle("Kullanıcıyı Sil")
            .setMessage("${user.username} silinsin mi?")
            .setPositiveButton("Sil") { _, _ ->
                db.collection("users").document(user.userId).delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Kullanıcı veritabanından silindi.", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Vazgeç", null)
            .show()

    }
}