package com.example.hobidukkani.model.api

data class IlIlceCevap(
    val status: String,
    val data: List<IlBilgisi>
)

data class IlBilgisi(
    val id: Int,
    val name: String,
    val districts: List<IlceBilgisi>
)

data class IlceBilgisi(
    val id: Int,
    val name: String
)