# Idea Library

An Android app that suggests things to do nearby. It looks at the current weather where you are and the interests you picked, then shows matching places on a map. You can rate the places you visit and add comments.

## Features

### User profile
- Set up a profile with your name on first launch.
- Choose interest categories: **Sports**, **Culture**, **Animals** and **Camping**.
- Your preferences are saved on the device, so you only set them once.

### Location and weather
- Detects your current location automatically.
- Shows the current weather for your city: temperature, location name and a weather icon (clear, partly cloudy, cloudy, drizzle, rain, thunderstorm, snow, fog).
- A slider sets the search radius for nearby activities.

### Weather-aware recommendations
- Each interest category maps to real place types, for example:
  - Sports: gyms, bowling alleys, stadiums, bicycle stores
  - Culture: museums, tourist attractions
  - Animals: zoos, aquariums, pet stores
  - Camping: campgrounds, RV parks
- In bad weather (rain, snow, storms, fog) only indoor activities are shown.
- If you haven't picked any interests, the app suggests a set of generally fun places.

### Interactive map
- Nearby recommendations appear as markers on a Google Map, centred on your location.
- Each marker shows the place name, whether it is open now, its business status and its Google rating.

### Personal ratings
- Tap a marker's info window to rate the place from 1 to 5 and leave a comment.
- Edit or delete your ratings at any time.
- Ratings are stored locally on the device.
- Marker colours reflect your ratings:
  - 🟡 **Yellow**: places you rated 4–5
  - 🟢 **Green**: places you rated 1–2
  - 🔴 **Red**: places you haven't rated, or rated 3
- Your comment and rating appear in the marker's info window.

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| Platform | Android (min SDK 21, target SDK 32, compile SDK 33) |
| Build | Gradle, Android Gradle Plugin 7.2.2 |
| Maps | Google Maps SDK for Android (`play-services-maps`) |
| Places | Google Places API (Nearby Search) via Retrofit, Places SDK |
| Location | Google Play Services Location (`FusedLocationProviderClient`), Android `Geocoder` |
| Weather | [OpenWeatherMap](https://openweathermap.org/api) Current Weather API |
| Networking | Retrofit 2 + Gson converter |
| Local database | Room (with Room KTX) |
| Architecture | MVVM: ViewModel, LiveData, Repository |
| Concurrency | Kotlin Coroutines |
| UI | XML layouts, ViewBinding / DataBinding, Material Components, ConstraintLayout |
| Local storage | SharedPreferences (user profile and preferences) |
| Secrets | Secrets Gradle Plugin (API key stored in `local.properties`) |

## Getting started

1. Clone the repository and open it in Android Studio.
2. Get a **Google Maps Platform** API key with the Maps SDK for Android and the Places API enabled.
3. Add the key to `local.properties` in the project root:
   ```properties
   MAPS_API_KEY=your_google_maps_api_key
   ```
4. Get an **OpenWeatherMap** API key and provide it as `defaultkey`, the value `MainActivity` uses for weather requests.
5. Build and run the app on a device or emulator with Google Play Services, then grant location permission when asked.
