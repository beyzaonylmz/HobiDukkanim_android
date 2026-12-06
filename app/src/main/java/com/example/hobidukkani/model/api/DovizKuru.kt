package com.example.hobidukkani.model.api

data class DovizKuru (
    val amount: Double,  //miktarı
    val base: String,   // baz alınan para birimi TRY
    val date: String,   //tarihi
    val rates: Map<String, Double>  //tl-döviz oranı
    )