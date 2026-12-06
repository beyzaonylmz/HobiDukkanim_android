package com.example.hobidukkani.model.api
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


object ApiIstemcisi {
private  const val TEMEL_URL = "https://api.frankfurter.app/"
    //API nin adresini sabit bir değişkene atadık

    val dovizServisi: DovizServisi by lazy {
        Retrofit.Builder()
            .baseUrl(TEMEL_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DovizServisi::class.java)
    }

    private const val TURKIYE_URL = "https://turkiyeapi.dev/api/v1/"
        //Türkiye il ilçe apisi
    val turkiyeServisi: TurkiyeServisi by lazy {
        Retrofit.Builder()
            .baseUrl(TURKIYE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TurkiyeServisi::class.java)
    }

}