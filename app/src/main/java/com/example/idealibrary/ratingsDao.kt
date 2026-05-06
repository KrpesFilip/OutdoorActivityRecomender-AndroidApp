package com.example.idealibrary

import androidx.lifecycle.LiveData
import androidx.room.*
import layout.favoritePlaceRating

@Dao
interface ratingsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rating:favoritePlaceRating)
    @Update
    suspend fun update(rating:favoritePlaceRating)
    @Delete
    suspend fun delete(rating:favoritePlaceRating)
    @Query("SELECT * FROM ratings_table WHERE name = :placeName")
    suspend fun get(placeName:String): favoritePlaceRating
    @Query("SELECT * FROM ratings_table ORDER BY name DESC")
    fun getAll(): LiveData<List<favoritePlaceRating>>
}