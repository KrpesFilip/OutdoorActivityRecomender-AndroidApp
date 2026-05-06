package com.example.idealibrary

import android.app.Application
import androidx.lifecycle.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import layout.favoritePlaceRating
import androidx.lifecycle.LiveData

    class RatingsViewModel(application: Application) : AndroidViewModel(application){
        val readAllData: LiveData<List<favoritePlaceRating>>
        private val repository : RatingsRepository
        private val _ratingLiveData = MutableLiveData<favoritePlaceRating>()
        init
        {
            val dao = RatingsDatabase.getInstance(application).ratingsDao()
            repository = RatingsRepository(dao)
            readAllData = repository.readAllData
        }
        fun addRating(rating:favoritePlaceRating){
            viewModelScope.launch (Dispatchers.IO){
            repository.addRating(rating)
            }
        }
        fun getRating(name : String){
            viewModelScope.launch(Dispatchers.IO) {
            val rating = repository.getRating(name)
            _ratingLiveData.postValue(rating)
            }
        }
        fun updateRating(rating:favoritePlaceRating){
            viewModelScope.launch(Dispatchers.IO) {
            repository.updateRating(rating)
            }
        }
        fun deleteRating(rating: favoritePlaceRating){
            viewModelScope.launch(Dispatchers.IO) {
           repository.deleteRating(rating)
            }
        }
    }