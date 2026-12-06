package com.example.hobidukkani

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.hobidukkani.model.User
import com.example.hobidukkani.ui.AdminMainActivity
import com.example.hobidukkani.ui.LoginActivity
import com.example.hobidukkani.ui.UserMainActivity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val currentUser = Firebase.auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        Firebase.firestore.collection("users").document(currentUser.uid).get()
            .addOnSuccessListener { doc ->
                val user = doc.toObject(User::class.java)
                if (user == null || !user.aktifMi) {
                    //kullanıcı nullsa veya hesap pasifse çıkış yapar ve log in sayfasına yönlendirir
                    Firebase.auth.signOut()
                    startActivity(Intent(this, LoginActivity::class.java))
                } else if (user.role == "admin") {  //eğer ol admin ise admin anasayfasına yönlendirir
                    startActivity(Intent(this, AdminMainActivity::class.java))
                } else {
                    startActivity(Intent(this, UserMainActivity::class.java))
                }
                finish()
            }
            .addOnFailureListener {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()    //bi hata çıkarsa da log in sayfasına gönder
            }
    }
}