package com.example.hobidukkani.model
//ürünler class'ı
data class Product(
    val id: String = "",
    var urunAdi: String = "",
    var aciklama: String = "",
    var kategori: String = "",
    var fiyat: Double = 0.0,
    var stok: Int = 0,
    var satistaMi: Boolean = true,
    var img: String = ""
)
