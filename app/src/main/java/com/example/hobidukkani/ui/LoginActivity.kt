package com.example.hobidukkani.ui

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.hobidukkani.MainActivity
import com.example.hobidukkani.R
import com.example.hobidukkani.databinding.ActivityLoginBinding
import com.example.hobidukkani.model.User
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import android.graphics.Typeface
import android.graphics.Color
import android.content.res.ColorStateList
import android.net.Uri


class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = Firebase.auth
        db = Firebase.firestore

        binding.btnLogin.setOnClickListener {
            girisYap()
        }

        binding.tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.tvSifremiUnuttum.setOnClickListener {
            sifreSifirlamaDialogAc()
        }

        binding.tvYoneticiMail.setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:hobi.dukkanim0@google.com")
                putExtra(Intent.EXTRA_SUBJECT, "Hobi Dükkanım - Pasif Hesap Aktivasyonu")
            }
            startActivity(Intent.createChooser(intent, "Mail uygulaması seçin"))
        }
    }

    private fun girisYap() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "E-posta veya şifre boş bırakılamaz!", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnLogin.isEnabled = false

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener

                db.collection("users").document(uid).get()
                    .addOnSuccessListener { doc ->
                        val user = doc.toObject(User::class.java)
                        if (user == null) {
                            binding.btnLogin.isEnabled = true
                            Toast.makeText(this, "Kullanıcı kaydı bulunamadı!", Toast.LENGTH_SHORT).show()
                            return@addOnSuccessListener
                        }
                        if (!user.aktifMi) {
                            auth.signOut()
                            binding.btnLogin.isEnabled = true
                            Toast.makeText(this, "Hesabınız pasif durumdadır. Yönetici ile iletişime geçin.", Toast.LENGTH_LONG).show()
                            return@addOnSuccessListener
                        }
                        Toast.makeText(this, "Hoş geldin ${user.username} (${user.role})", Toast.LENGTH_SHORT).show()
                        val hedef = if (user.role == "admin") AdminMainActivity::class.java else UserMainActivity::class.java
                        startActivity(Intent(this, hedef))
                        finish()
                    }
                    .addOnFailureListener { e ->
                        binding.btnLogin.isEnabled = true
                        Toast.makeText(this, "Hata: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener { e ->
                binding.btnLogin.isEnabled = true
                Toast.makeText(this, "Giriş başarısız: ${e.message}", Toast.LENGTH_SHORT).show()
            }

    }
    private fun sifreSifirlamaDialogAc() {
        val input = EditText(this).apply {
            hint = "Kayıtlı e-posta adresiniz"
            setText(binding.etEmail.text.toString().trim())
            setTextColor(Color.parseColor("#502D55"))
            setHintTextColor(Color.parseColor("#7A5C8E"))
            backgroundTintList = ColorStateList.valueOf(Color.parseColor("#502D55"))
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Şifre Sıfırlama")
            .setMessage("Sıfırlama bağlantısı e-posta adresinize gönderilecektir.")
            .setView(input)
            .setPositiveButton("Gönder") { _, _ ->
                val email = input.text.toString().trim()
                if (email.isNotEmpty()) {
                    auth.sendPasswordResetEmail(email)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Sıfırlama e-postası gönderildi!", Toast.LENGTH_LONG).show()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "Hata: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                }
            }
            .setNegativeButton("İptal", null)
            .create()


        dialog.window?.setBackgroundDrawableResource(R.drawable.bg_dialog)

        dialog.setOnShowListener {
            dialog.findViewById<TextView>(androidx.appcompat.R.id.alertTitle)?.setTextColor(Color.parseColor("#502D55"))
            dialog.findViewById<TextView>(android.R.id.message)?.setTextColor(Color.parseColor("#2C1A2E"))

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

}