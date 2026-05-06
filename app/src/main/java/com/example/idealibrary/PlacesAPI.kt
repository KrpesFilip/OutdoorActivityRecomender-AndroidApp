package com.example.idealibrary
import com.example.idealibrary.BuildConfig.MAPS_API_KEY
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.gson.annotations.SerializedName
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query


interface PlaceApiService {
    @GET("nearbysearch/json?")
    fun getPlaces(
    @Query("location") latLng: String,
    @Query("radius") radius: String,
    @Query("type") type: String,
    @Query("key") key: String
    ): Call<PlacesApiData>
}

