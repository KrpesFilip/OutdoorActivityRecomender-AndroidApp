package com.example.idealibrary

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PlacesRetrofit {
    private val baseUrl ="https://maps.googleapis.com/maps/api/place/"
fun getApiInterface(): PlaceApiService {
    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create()).build()
    val service: PlaceApiService = retrofit.create<PlaceApiService>(PlaceApiService::class.java)
return service
}
}