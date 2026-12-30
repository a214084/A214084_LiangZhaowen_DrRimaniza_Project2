# A214084_LiangZhaowen_DrRimaniza_Project2
TTTM2213 MOBILE APPLICATION PROGRAMMING project2—A214084 LIANG ZHAOWEN
# AquaTrack  – Project 2

## SDG Theme
SDG 3: Good Health and Well Being

## Project Description
AquaTrack  is a multi-screen Jetpack Compose application that tracks personal water intake and water-saving actions, fetches live weather data, uses device sensors, stores data locally with Room, and syncs community donations with Firebase Firestore.

## Features
- 9-screen navigation with Navigation Compose
- Room Database for local persistent storage (insert, query Flow, delete by id, clear all)
- Retrofit + Open-Meteo REST API for live temperature and humidity
- GPS location via LocationManager
- Accelerometer shake detection to log 250 ml
- Firebase Firestore community water-saving wall
- ViewModel + StateFlow for shared UI state
- Material 3 custom theme

## Setup Instructions
1. Open the project in Android Studio.
2. Add your own `google-services.json` in the `app/` folder for Firebase.
3. Enable Firestore in test mode.
4. Sync Gradle and run on an emulator or device.
5. Grant location permission when prompted on the Sensors screen.

## Tech Stack
Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel, StateFlow, Room, Retrofit, Gson, Firebase Firestore, LocationManager, Accelerometer Sensor.
