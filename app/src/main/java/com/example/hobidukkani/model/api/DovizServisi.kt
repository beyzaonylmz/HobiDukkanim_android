package com.example.hobidukkani.model.api
import retrofit2.Call
import retrofit2.http.GET
import  retrofit2.http.Query

interface DovizServisi {
    @GET("latest") //son yani güncel değeri alır
    fun kurlariGetir(
        @Query("from") bazParaBirimi: String = "TRY",
        @Query("to") hedefParaBirimi: String = "USD,EUR"
    ): Call<DovizKuru>

}
//TRY yi EUR, USD birimine çevirir