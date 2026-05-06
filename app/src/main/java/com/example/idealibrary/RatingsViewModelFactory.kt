package com.example.idealibrary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class RatingsViewModelFactory(private val dao : ratingsDao ) : ViewModelProvider.Factory{
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return modelClass.getConstructor(ratingsDao::class.java).newInstance(dao)
    }
}