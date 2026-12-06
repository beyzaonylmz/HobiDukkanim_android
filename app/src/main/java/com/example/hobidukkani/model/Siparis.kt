package com.example.hobidukkani.model

data class Siparis(
    val siparisId: String = "",
    var userId: String = "",
    var username: String = "",
    var email: String = "",
    var urunler: List<SepetUrunu> = emptyList(),
    var toplamTutar: Double = 0.00,
    var siparisDurumu: String= "Beklemede", //onaylandı, iptal vs.
    val createdAt: Long = System.currentTimeMillis(),
    val il: String = "",
    val ilce: String = ""
)
