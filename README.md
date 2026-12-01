# Rent2Ride 🚗

Rent2Ride is an Android ride-booking application built for **CSE 226**.

## ✅ App Status
The **Rent2Ride Android app is working** — a full Kotlin + Jetpack Compose client for the Rent2Ride platform.

## Tech Stack
- **Language:** Kotlin
- **UI:** Jetpack Compose, Material 3
- **Architecture:** MVVM + Clean Architecture (data / domain / ui layers)
- **DI:** Hilt (Android + Navigation Compose integration)
- **Networking:** Retrofit, OkHttp, Kotlin Serialization, Gson, Coroutines & Flow
- **Storage:** DataStore Preferences (tokens, wishlist, user state)
- **Images:** Coil
- **Auth:** Google Sign-In (Play Services)
- **Min SDK:** 26 · **Target / Compile SDK:** 35 · **JDK:** 17

## Features
- User authentication (email + Google Sign-In) with token storage
- Vehicle browsing (bikes & cars with categories)
- Booking flow (quotes, delivery modes, rental types, hourly/daily packages)
- Offers & AI feedback offers
- Owner dashboard & fleet management
- Payments & booking history

## Configuration
- Backend base URL: `https://renteridee-backend.onrender.com/`
- Web base URL: `https://rent2ride-eight.vercel.app`

## Project Structure
```
app/
  src/main/
    java/com/rent2ride/app/
      data/      -> local (DataStore) + remote (Retrofit APIs, DTOs, interceptors) + repository impls
      di/        -> Hilt modules (Network, Repository)
      domain/    -> models & repository contracts
      ui/        -> navigation, screens, components, theme
    res/        -> drawable, mipmap, values
build.gradle.kts, settings.gradle.kts, gradle/libs.versions.toml
```

## Build
1. Clone the repository.
2. Open in Android Studio (API 35, JDK 17).
3. Set `sdk.dir` in `local.properties`.
4. Run `./gradlew assembleDebug`.

## Author
**Abhay9889** — CSE 226
