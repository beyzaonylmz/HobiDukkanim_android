package com.example.hobidukkani.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.hobidukkani.databinding.ActivityAdminMainBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class AdminMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.btnUrunYonetimi.setOnClickListener {
            startActivity(Intent(this, AdminProductsActivity::class.java))
        }
        binding.btnSiparisTakip.setOnClickListener {
            startActivity(Intent(this, AdminOrdersActivity::class.java))
        }
        binding.btnKullaniciYonetimi.setOnClickListener {
            startActivity(Intent(this, AdminUsersActivity::class.java))
        }
        binding.btnAdminProfil.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        binding.btnAdminCikis.setOnClickListener {
            Firebase.auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }


    }
}