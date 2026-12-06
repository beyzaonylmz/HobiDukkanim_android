package com.example.hobidukkani.model

data class  User(
    val userId: String = "",
    var username: String = "",
    var email: String ="",
    var role: String = "user", //default olarak user rolü atadım admin rolü de olacak
    var aktifMi: Boolean = true,
    //hesap dondurma- aktif etme kontrolü. var tanımladım çünkü aktiflik dğeişebilir
    var createdAt: Long = System.currentTimeMillis() //hesap oluşturma zamanı

)

