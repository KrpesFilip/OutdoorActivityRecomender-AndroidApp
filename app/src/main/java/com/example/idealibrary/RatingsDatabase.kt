package com.example.idealibrary

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import layout.favoritePlaceRating

@Database(entities = [favoritePlaceRating::class], version = 1, exportSchema = false)
abstract class RatingsDatabase : RoomDatabase(){
    abstract fun ratingsDao() :ratingsDao

    companion object{

        @Volatile
        private var INSTANCE: RatingsDatabase? = null
        fun getInstance(context: Context):RatingsDatabase{
            synchronized(this){
                var instance = INSTANCE
                if(instance == null) {
                    instance = Room.databaseBuilder(
                        context.applicationContext,
                        RatingsDatabase::class.java,
                        "ratings_database1"
                    ).build()
                    INSTANCE = instance
                }
                return instance
                }
            }
        }
    }
