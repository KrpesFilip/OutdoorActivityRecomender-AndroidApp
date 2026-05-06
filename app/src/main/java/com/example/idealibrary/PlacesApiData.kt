package com.example.idealibrary

//import android.location.Location
import android.provider.ContactsContract
import com.google.android.libraries.places.api.Places

//import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.PlacesStatusCodes
import org.json.JSONObject



import com.google.android.libraries.places.api.model.Place.Field

import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FetchPlaceResponse
import com.google.android.libraries.places.api.net.PlacesClient




data class PlacesApiData(
   var html_attributions: Array<String>,
   var results : Array<Result>,
   var status: String
   ):java.io.Serializable

data class Result(
   var business_status: String? = null,
   var geometry: Geometry? = null,
   var icon: String? = null,
   var icon_background_color: String? = null,
   var icon_mask_base_uri: String? = null,
   var name: String? = null,
   var opening_hours: OpeningHours? = null,
   var photos: List<ContactsContract.CommonDataKinds.Photo>? = null,
   var place_id: String? = null,
   var plus_code: PlusCode? = null,
   var price_level: Int? = null,
   var rating: Double? = null,
   var reference: String? = null,
   var scope: String? = null,
   var types: List<String>? = null,
   var user_ratings_total: Int? = null,
   var vicinity: String? = null
)
data class Geometry(
   var location: Location? = null,
   var viewport: Viewport? = null
)
data class Viewport(
   var northeast: Northeast? = null,
   var southwest: Southwest? = null
)
data class Southwest(
   var lat: Double = 0.0,
   var lng: Double = 0.0
)
data class Northeast(
   var lat: Double = 0.0,
   var lng: Double = 0.0
)
data class PlusCode(
   var compound_code: String? = null,
   var global_code: String? = null
)
data class OpeningHours(
   var open_now: Boolean = false
)
data class Location(
   val lat: Double,
   val lng: Double
)