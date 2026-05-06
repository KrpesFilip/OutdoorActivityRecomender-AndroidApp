package com.example.idealibrary

import androidx.lifecycle.LiveData
import layout.favoritePlaceRating

class RatingsRepository (private val dao : ratingsDao){
    val readAllData: LiveData<List<favoritePlaceRating>> = dao.getAll()
  suspend  fun addRating(rating: favoritePlaceRating){
        dao.insert(rating)
    }

    suspend fun updateRating(rating: favoritePlaceRating){
        dao.update(rating)
    }
    suspend fun deleteRating(rating : favoritePlaceRating){
        dao.delete(rating)
    }
    suspend fun getRating(name : String):favoritePlaceRating{
         var rating = dao.get(name)
         return rating
     }
}