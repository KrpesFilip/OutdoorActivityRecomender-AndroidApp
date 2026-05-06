package com.example.idealibrary

import android.Manifest
import android.app.Activity
import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.media.Rating
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.core.app.ActivityCompat
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.get
import androidx.room.Room
import com.example.idealibrary.databinding.ActivityGoogleMapsBinding
import com.example.idealibrary.databinding.UserRatingWindowBinding
import com.google.android.gms.common.api.GoogleApi
import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.gms.common.api.Result
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.AutocompletePrediction
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.PlacesClient


import com.google.android.libraries.places.api.model.Place

import com.google.android.libraries.places.api.model.TypeFilter
import com.google.android.libraries.places.api.net.FindCurrentPlaceRequest
import com.google.android.libraries.places.api.model.LocationBias
import layout.favoritePlaceRating

import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException

import kotlin.text.StringBuilder

private var userSelectedPref : List<String> = listOfNotNull()
private var lat = 0.0
private var lon = 0.0
private var range = 1000
private var weatherId = 0
private var MAPS_API_KEY= BuildConfig.MAPS_API_KEY
private val zoom = 15f
private var locationPermission = false
private var placeRatings : List<favoritePlaceRating> =  listOfNotNull()
private lateinit var mMap: GoogleMap
class GoogleMapsActivity : AppCompatActivity(),OnMapReadyCallback {
    private lateinit var ratingViewModel : RatingsViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_google_maps)
        val intent = Intent(this, MainActivity::class.java)
        Log.d("OOOOOOOOOO","WeatherID START:" + weatherId)
        val sharedPreferences: SharedPreferences = getSharedPreferences("userPref", Context.MODE_PRIVATE)
        var userPreferences=sharedPreferences.getString("preferences", "").toString()
        val stringBuilder = StringBuilder(userPreferences)
        userSelectedPref=stringBuilder.split(",")
        for(item in userSelectedPref)
        Log.d("OOOOOOOOOO","Shared pref : "+item)

       ratingViewModel = ViewModelProvider(this).get(RatingsViewModel::class.java)
        getRating()

        GetLocationPermission()
        findViewById<ImageButton>(R.id.returnToMainActivity).setOnClickListener()
        {
            startActivity(intent)
        }
    }

    private fun getUserSelection(userSelected:List<String>):List<String>{
        var recomendedActivitys = listOf<String>()

        val sports  = listOf("bowling_alley","stadium","gym","bicycle_store")
        val culture = listOf("museum","tourist_attraction")
        val animals = listOf("zoo","pet_store","aquarium")
        val camping = listOf("rv_park","campground")

        for (item in userSelected)
        {
            if(item=="Sports")
                recomendedActivitys+=sports
            if(item=="Culture")
                recomendedActivitys+=culture
            if(item=="Animals")
                recomendedActivitys+=animals
            if(item=="Camping")
                recomendedActivitys+=camping
        }
        return recomendedActivitys
    }

    private fun getBadWeatherActivities():List<String>{
        val badWeatherActivities = listOf("aquarium","bicycle_store","bowling_alley",
            "gym","museum","book_store","pet_store","shoe_store","travel_agency")
        return badWeatherActivities
    }

    private fun getGenericActivities():List<String>{
        val nothingSelected = listOf("zoo","museum","park","tourist_attraction","aquarium","gym")
        return nothingSelected
    }

    private fun getRecommendation(userSelectedActivities :List<String>, badWeatherActivities : List<String>,
                                  genericActivities : List<String>, weather : Int):List<String>{
        Log.d("OOOOOOOOOO","INPUT Recommendations: " +userSelectedActivities.toString())
        var tempRecommendation : List<String> = listOfNotNull()
        var recommendation : List<String> = listOfNotNull()
        if(userSelectedActivities.isEmpty()) {
            if(weather>=200&&weather<800) {
                tempRecommendation = badWeatherActivities
                Toast.makeText(this,
                    "The weather might be bad but you can still plan ahead for your next adventure",
                         Toast.LENGTH_LONG).show()
            }
                else
                tempRecommendation=genericActivities
                Toast.makeText(this,
                    "Here are some generaly fun activities", Toast.LENGTH_SHORT).show()
        }
            else
            tempRecommendation=userSelectedActivities

        if(weather >=200 && weather < 800)
        {
            for(item in tempRecommendation)
            {
                if(badWeatherActivities.contains(item))
                    recommendation+=item
            }
            if (recommendation.isEmpty())
                recommendation=badWeatherActivities
            Toast.makeText(this,
                "The weather might be bad but you can still plan ahead for your next adventure",
                     Toast.LENGTH_LONG).show()
        }
        else
            recommendation=tempRecommendation
        Log.d("OOOOOOOOOO","OUTPUT Recommendations: " +recommendation.toString())
        Log.d("OOOOOOOOOO","WeatherID: " +weather.toString())
        return recommendation
    }

        private fun getRating(){
        ratingViewModel.readAllData.observe(this, Observer {
            rating ->
            placeRatings = rating
        })
    }
    private fun updateRating(rating : favoritePlaceRating){
        ratingViewModel.updateRating(rating)
        Log.d("OOOOOOOOOO","Rating updated")
    }
    private fun deleteRating(rating : favoritePlaceRating){
        ratingViewModel.deleteRating(rating)
        Log.d("OOOOOOOOOO","Rating deleted")
    }

    private fun setUpRetrofitCall(map: GoogleMap, activity : String){
        val placesRetrofit = PlacesRetrofit()
        val call : Call<PlacesApiData> = placesRetrofit.getApiInterface().getPlaces(
            lat.toString()+","+lon.toString(),range.toString(),activity,MAPS_API_KEY)
        call.enqueue(object : Callback<PlacesApiData> {
            override fun onResponse(call: Call<PlacesApiData>, response: Response<PlacesApiData>) {
                if(response.isSuccessful){
                    val places = response.body()
                    var marker = MarkerOptions()
                    if (places != null) {
                        for(item in places.results) {
                            if(places.results.isNotEmpty()) {
                                var posLat = item.geometry?.location?.lat.toString()
                                var posLng = item.geometry?.location?.lng.toString()
                                var openingHours: String
                                if (item.opening_hours?.open_now == true)
                            {
                                    openingHours="This place is now open"
                                }
                                else{
                                    openingHours="This place is currently closed"
                                }

                                var snippet = "Opening hours: "+openingHours+"\n"+
                                                "Buisness status: "+item.business_status+"\n"+
                                                "User rating: "+item.rating.toString()
                                var pos = LatLng(posLat.toDouble(),posLng.toDouble())
                                Log.d("OOOOOOOOOO","MarkerNAME LAT LONG"+item.name+": "+item.rating)

                                marker.position(pos)
                                marker.title(item.name)
                                marker.snippet(snippet)
                                marker.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED))
                                for(item in placeRatings)
                                {
                                    if(item.name==marker.title&&(item.rating==4||item.rating==5))
                                        marker.icon(BitmapDescriptorFactory.
                                        defaultMarker(BitmapDescriptorFactory.HUE_YELLOW))
                                    else if(item.name==marker.title&&(item.rating==1||item.rating==2))
                                        marker.icon(BitmapDescriptorFactory.
                                        defaultMarker(BitmapDescriptorFactory.HUE_GREEN))

                                    if(item.name==marker.title)
                                    {
                                        var sb = StringBuilder(snippet+"\nYour Comment: "+item.coment+
                                                "\nYoure Rating:"+item.rating.toString())
                                        marker.snippet(sb.toString())
                                    }
                                }
                            map.addMarker(marker)}
                        }
                        Log.d("OOOOOOOOOO","Database Loaded?"+ placeRatings[0].name)
                    }
                }
            }
            override fun onFailure(call: Call<PlacesApiData>, t: Throwable) {
                Log.d("OOOOOOOOOO","onApiCallbackFailure"+t.message)
            }
        })

    }



    override fun onMapReady(googleMap: GoogleMap) {
       Toast.makeText(this,"map ready", Toast.LENGTH_SHORT).show()
        Log.d("OOOOOOOOOO", "ON MAP READY: READY")
        mMap = googleMap
        if(locationPermission.equals(true)) {
            getLocation()
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            mMap.setInfoWindowAdapter(CustomInfoWindowAdapter(this))
            mMap.isMyLocationEnabled=true

            var temp = getRecommendation(getUserSelection(userSelectedPref),getBadWeatherActivities(),getGenericActivities(), weatherId)
            for(item in temp){
            setUpRetrofitCall(mMap,item)
            }
            mMap.setOnInfoWindowClickListener{ clickedMarker ->

                    val popupView = layoutInflater.inflate(R.layout.user_rating_window, null)
                    val popupWindow = PopupWindow(
                        popupView,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        800,
                        true
                    )

                    val popupButton = popupView.findViewById<Button>(R.id.userRatingSave)
                    val popupDeleteButton = popupView.findViewById<Button>(R.id.deleteRating)
                    val pName = popupView.findViewById<TextView>(R.id.placeName)
                    val setComment = popupView.findViewById<EditText>(R.id.userComment)
                    val setRatingMain = popupView.findViewById<RadioGroup>(R.id.radioGroup)
                    val setRating1 = popupView.findViewById<TextView>(R.id.radioButtonOption1)
                    val setRating2 = popupView.findViewById<TextView>(R.id.radioButtonOption2)
                    val setRating3 = popupView.findViewById<TextView>(R.id.radioButtonOption3)
                    val setRating4 = popupView.findViewById<TextView>(R.id.radioButtonOption4)
                    val setRating5 = popupView.findViewById<TextView>(R.id.radioButtonOption5)
                    pName.text=clickedMarker.title

                    for(item in placeRatings){
                        if(item.name==clickedMarker.title)
                        {
                            setComment.setText(item.coment)
                            if(item.rating==1)
                                setRatingMain.check(setRating1.id)
                           else if(item.rating==2)
                                setRatingMain.check(setRating2.id)
                           else if(item.rating==3)
                                setRatingMain.check(setRating3.id)
                           else if(item.rating==4)
                                setRatingMain.check(setRating4.id)
                           else if(item.rating==5)
                                setRatingMain.check(setRating5.id)
                        }
                    }

                    popupButton.setOnClickListener {
                        Log.d("OOOOOOOOOO","MarkerKlik:"+clickedMarker.title)
                        var placeName : String = ""
                        var placeRating : Int = 0
                        var comment : String = ""

                            placeName = popupView.findViewById<TextView>(R.id.placeName).text.toString()
                        var radioButton = popupView.findViewById<RadioGroup>(R.id.radioGroup)
                            placeRating = getRadioButtonState(radioButton)
                            comment = popupView.findViewById<EditText>(R.id.userComment).text.toString()
                        var rating = favoritePlaceRating(placeName,placeRating,comment)
                        if (placeRating!=0) {
                            ratingViewModel.addRating(rating)
                            Log.d("OOOOOOOOOO", "Rating: " + rating.name + rating.rating + rating.coment)
                        }
                        else
                        {
                            Toast.makeText(this, "Pleace make a rating if you want it to be saved", Toast.LENGTH_SHORT).show()
                        }
                        }

                        popupDeleteButton.setOnClickListener(){
                            var temp = favoritePlaceRating(clickedMarker.title.toString(),0,)
                            deleteRating(temp)
                            Toast.makeText(this, "Rating Deleted", Toast.LENGTH_SHORT).show()
                            setComment.setText("")
                            setRatingMain.clearCheck()
                        }

// Show the PopupWindow
                    popupWindow.showAtLocation(findViewById(R.id.map), Gravity.CENTER, 0, 0)

            }

        }

    }
    private fun getLocation(){
        lat = intent.getDoubleExtra("LAT",0.0)
        lon = intent.getDoubleExtra("LON",0.0)
        val userPosition = LatLng(lat,lon)
        range = intent.getIntExtra("radius", 5000)
        weatherId = intent.getIntExtra("weatherID",0)
        moveCamera(userPosition, zoom)
        Log.d("OOOOOOOOOO","rad:"+ weatherId.toString())

    }

    private fun initMap(){
        Log.d("OOOOOOOOOO", "INITIALIZING MAP")
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    private fun GetLocationPermission() {
        Log.d("OOOOOOOOOO", "GETTING LOCATION PERMISSION")
        if (ActivityCompat.checkSelfPermission(this,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED){
            locationPermission=true
            Log.d("OOOOOOOOOO", "GETTING LOCATION PERMISSION permission there")
            initMap()
        }
        else{
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                ),101)
            Log.d("OOOOOOOOOO", "GETTING LOCATION PERMISSION not there")
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        Log.d("OOOOOOOOOO", "ON REQUEST PERMISSION IS CALLED")
        locationPermission=false

        if(requestCode==101){
            if(grantResults.isNotEmpty()){
                for(item in grantResults) {
                    if(item != PackageManager.PERMISSION_GRANTED){
                        locationPermission=false
                        Log.d("OOOOOOOOOO", "ON REQUEST PERMISSION REQUEST FAILED")
                        return
                    }
                }
                Log.d("OOOOOOOOOO", "ON REQUEST PERMISSION REQUEST PASSED")
            locationPermission=true
            initMap()
            }
        }

    }
    private fun moveCamera(latLng: LatLng, zoom: Float){
        Log.d("OOOOOOOOOO", "MOVING CAM TO USER LOCATION"+" LAT:"+latLng.latitude+" LON:"+latLng.longitude)
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng,zoom))
    }

    private fun setMarker(latLng: LatLng, name: String){
        var options = MarkerOptions()
        options.position(latLng)
        options.title(name)
        mMap.addMarker(options)
    }

    private fun showPopupWindow(view : View):PopupWindow {
        val popupView = View.inflate(this, R.layout.user_rating_window, null)
        val popupWindow = PopupWindow(
            popupView,
            ViewGroup.LayoutParams.MATCH_PARENT,
            800,
            true
        )


        popupWindow.showAtLocation(view, Gravity.CENTER, 0, 0)


        val close = findViewById<Button>(R.id.userRatingSave)
        Log.d("OOOOOOOOOO","ID VIEW:"+close.toString())
        return popupWindow
    }

    private fun getRadioButtonState(radioGroup: RadioGroup):Int{
        val selectedButton =radioGroup.checkedRadioButtonId

        when(selectedButton){
            R.id.radioButtonOption1 -> {
                return 1
            }
            R.id.radioButtonOption2 -> {
                return 2
            }
            R.id.radioButtonOption3 -> {
                return 3
            }
            R.id.radioButtonOption4 -> {
                return 4
            }
            R.id.radioButtonOption5 -> {
                return 5
            }

        }
         return 0
    }

}


