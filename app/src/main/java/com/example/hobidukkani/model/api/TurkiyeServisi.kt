package com.example.hobidukkani.model.api

import retrofit2.Call
import retrofit2.http.GET

interface TurkiyeServisi {
    @GET("provinces")
    fun illeriGetir(): Call<IlIlceCevap>
}