# Idea Library

**Android App for Weather-Aware Activity Recommendations**

An Android app that suggests nearby activities based on the current weather and the user's interests. Recommended places from the Google Places API are shown on a Google Map, and users can rate them and leave comments, which are stored in a local Room database.

> Bachelor's thesis, Josip Juraj Strossmayer University of Osijek, 2023. Author: Filip Krpes.

## Features

- User profile with a name and interest categories (Sports, Culture, Animals, Camping)
- Automatic location detection and current weather display (temperature, city, weather icon)
- Adjustable search radius for nearby activities
- Interests mapped to Google Places types (e.g. Animals → zoo, aquarium, pet store)
- Weather filtering: only indoor activities are suggested in rain, snow, storms or fog
- Generic suggestions when no interests are selected
- Map markers showing name, open/closed status, business status and Google rating
- Personal 1–5 ratings and comments for each place, with editing and deletion
- Marker colours based on your rating: yellow for 4–5, green for 1–2, red for unrated or 3

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| Platform | Android (min SDK 21, target SDK 32) |
| Maps | Google Maps SDK for Android |
| Places | Google Places API (Nearby Search) |
| Location | Play Services Location (FusedLocationProviderClient), Geocoder |
| Weather | OpenWeatherMap Current Weather API |
| Networking | Retrofit 2, Gson |
| Database | Room |
| Architecture | MVVM (ViewModel, LiveData, Repository) |
| Concurrency | Kotlin Coroutines |
| UI | XML layouts, ViewBinding, Material Components |
| Local storage | SharedPreferences (profile and interests) |

## Architecture

```
UserProfileActivity ──── SharedPreferences   (name, interests)

MainActivity
     ├──── FusedLocationProviderClient + Geocoder   (user location, city)
     └──── OpenWeatherMap API                       (current weather)
     │
     │  location, radius, weather ID
     ▼
GoogleMapsActivity
     ├──── Google Places API (Retrofit)   (nearby places by type)
     ├──── Google Maps SDK                (markers, info windows)
     └──── RatingsViewModel
              └── RatingsRepository ── Room database   (ratings, comments)
```
