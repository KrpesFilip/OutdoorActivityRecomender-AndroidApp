package com.example.idealibrary

import android.Manifest
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.AsyncTask
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.*
import android.widget.SeekBar.OnSeekBarChangeListener
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.URL
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets.UTF_8
import java.util.*

class MainActivity : AppCompatActivity() {




    private var weatherid =""
    private var userLocation = LatLng(0.0, 0.0)
    lateinit var fusedLocationProviderClient: FusedLocationProviderClient

    val city = "osijek,hrv"


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val geocoder = Geocoder(this, Locale.getDefault())
        val intent = Intent(this, UserProfileActivity::class.java)
        val intentM = Intent(this, GoogleMapsActivity::class.java)
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)
        val sharedPreferences: SharedPreferences = getSharedPreferences("userPref", Context.MODE_PRIVATE)
        var username = sharedPreferences.getString("name", "").toString()
        val defaultLocation = LatLng(0.0, 0.0)
        val seekBar=findViewById<SeekBar>(R.id.seekBar)
        var seekBarProgress=5000

        seekBar.setOnSeekBarChangeListener(object  : OnSeekBarChangeListener{
            override fun onProgressChanged(p0: SeekBar?, progress: Int, hasChanged: Boolean) {
               if(hasChanged){
                   seekBarProgress=progress
               }
                Log.d("OOOOOOOOOO","SeekbarLvL:"+seekBarProgress)
            }

            override fun onStartTrackingTouch(p0: SeekBar?) {

            }

            override fun onStopTrackingTouch(p0: SeekBar?) {

            }

        })


        //start up
        if (username != "") {
            findViewById<TextView>(R.id.welcomeTxT).text =
                "Welcome " + username + ",\nready for some new activities?"

            GlobalScope.launch(Dispatchers.Main) {
                fetchLocation()
                delay(500)
                Log.d("OOOOOOOOOO", "ASYNC:" + userLocation.latitude)
                if (userLocation != defaultLocation) {
                    var adress = geocoder.getFromLocation(userLocation.latitude, userLocation.longitude, 1)
                    var d = adress?.get(0)?.locality!!.lowercase() + "," + adress?.get(0)?.countryCode!!.lowercase()

                    weatherTask(d).execute()
                    delay(500)
                    Log.d("OOOOOOOOOO","weatherid:"+weatherid)
                    setWeatherImage()
                }
            }
        }
        else{
            startActivity(intent)
        }


        findViewById<Button>(R.id.goToMapActivity).setOnClickListener(){
            if (findViewById<TextView>(R.id.welcomeTxT).text.isNotBlank()&&weatherid
                    .isNotBlank()&&userLocation!=defaultLocation)
            {
                intentM.putExtra("radius",seekBarProgress)
                intentM.putExtra("LAT",userLocation.latitude)
            intentM.putExtra("LON",userLocation.longitude)
            intentM.putExtra("weatherID", weatherid.toInt())
            Log.d("OOOOOOOOOO","CHANGE ACTIVITY TO MAPS "+"lat:"+
                    userLocation.latitude+" Lon:"+userLocation.longitude+" Weatherid:"+weatherid)
            startActivity(intentM)}
            else
            {
                Toast.makeText(this, "Location and Weather " +
                        "data has not been loaded corretly", Toast.LENGTH_SHORT).show()
            }
        }
        findViewById<ImageButton>(R.id.imageButton).setOnClickListener(){

            startActivity(intent)
        }
    }

    inner class weatherTask( locationData: String) : AsyncTask<String, Void, String>() {
        val ldata= locationData
        override fun doInBackground(vararg p0: String?): String? {
            var response: String?
            try {
                response = URL("https://api.openweathermap.org/data/2.5/weather?q=" +
                        "$ldata&units=metric&&APPID=$defaultkey").readText(Charsets.UTF_8)

            } catch (e: Exception) {
                response = null
            }
            return response
        }

        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            try {
                val jsonObj = JSONObject(result)
                val main = jsonObj.getJSONObject("main")
                val sys = jsonObj.getJSONObject("sys")
                val wind = jsonObj.getJSONObject("wind")
                val weather = jsonObj.getJSONArray("weather").getJSONObject(0)
                val temp = main.getString("temp") + "°C"
                val address = jsonObj.getString("name") + ", " + sys.getString("country")
                weatherid=weather.getInt("id").toString()
                findViewById<TextView>(R.id.locationShow).text=address
                findViewById<TextView>(R.id.tempShow).text=temp

            } catch (e: Exception) {

            }
        }
    }

    private fun setWeatherImage(){
        if(weatherid.isNotBlank())
        {


            if(weatherid.toInt()>=200&&weatherid.toInt()<240)
                findViewById<ImageView>(R.id.weatherShow).setImageResource(R.drawable.thunderstorm)

            if(weatherid.toInt()>=700&&weatherid.toInt()<800)
                findViewById<ImageView>(R.id.weatherShow).setImageResource(R.drawable.fog)

            if(weatherid.toInt()>=300&&weatherid.toInt()<330)
                findViewById<ImageView>(R.id.weatherShow).setImageResource(R.drawable.drizzle)

            if(weatherid.toInt()>=500&&weatherid.toInt()<540)
                findViewById<ImageView>(R.id.weatherShow).setImageResource(R.drawable.rain1)

            if(weatherid.toInt()>=600&&weatherid.toInt()<630)
                findViewById<ImageView>(R.id.weatherShow).setImageResource(R.drawable.snow)

            if(weatherid.toInt()==800)
                findViewById<ImageView>(R.id.weatherShow).setImageResource(R.drawable.clearsky)

            if(weatherid.toInt()==801)
                findViewById<ImageView>(R.id.weatherShow).setImageResource(R.drawable.partialycloudy)

            if(weatherid.toInt()==802)
                findViewById<ImageView>(R.id.weatherShow).setImageResource(R.drawable.cloudy)
        }

    }

    private fun fetchLocation(){

        var tempLatLng = LatLng(0.0,0.0)
        if (ActivityCompat.checkSelfPermission(this,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                ),101)

        }
        val task : Task<Location> = fusedLocationProviderClient.lastLocation

        task.addOnSuccessListener {
            if(it != null){
                var tempLat = it.latitude
                var tempLng =it.longitude
                tempLatLng = LatLng(tempLat,tempLng)
                userLocation=tempLatLng

                Log.d("OOOOOOOOOO", "LOCATION GOT successfully")
            }
            else{
            Log.d("OOOOOOOOOO", "FAILED TO GET LOCATION")
            }            }

    }
}