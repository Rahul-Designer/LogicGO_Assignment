# Device Usage Tracker & Screen Time App

A simple **Android application** to monitor device usage, enforce screen-time limits, and monetize using **AdMob & Firebase Remote Config**. Built with **Jetpack Compose, MVVM, Hilt, Room, and Kotlin Coroutines**.

---

## Table of Contents
- [Features](#features)
- [Screens](#screens)
- [Architecture](#architecture)
- [Dependencies](#dependencies)
- [Setup](#setup)
- [Remote Config Keys](#remote-config-keys)
- [Ads Integration](#ads-integration)

---

## Features

- Track daily app usage per app and category (Social Media, Entertainment, Education)
- Persist usage stats using **Room Database**
- Configure **daily screen-time limits** per category
- Full-screen **limit reached overlay** and notifications
- **AdMob Ads Integration**:
  - Splash: Interstitial / App Open (RC controlled)
  - Home Top: Native Ad (above category cards)
  - Home Bottom: Banner Ad (below category cards)
  - Optional: Rewarded Ads
- Remote Config controlled ad logic:
  - Enable/disable ads, ad type, frequency
  - Counter-based Interstitial display
  - Fallback logic (AdMob → Facebook optional)

---

## Screens

1. **Splash Screen**
   - Shows Interstitial or App Open Ad based on Remote Config
   - Automatically navigates to Permission or Home

2. **Permission Screen**
   - Request Usage Access permission
   - Redirects to Home once granted

3. **Home (Parent Dashboard)**
   - **Top**: Native Ad  
   - **Category Cards**:
     - Category icon & name
     - Used time vs remaining
     - Progress bar and status badge
   - Buttons:
     - View Details → App list per category
     - Manage Limits → Adjust daily limit
   - **Bottom**: Banner Ad  

4. **Category Detail Screen**
   - App-wise usage list
   - Sorted by highest usage

5. **Screen Time Limit Settings**
   - Adjust category-wise limits
   - Save / Reset buttons
   - Validation: 5 min – 24 hours

6. **Limit Reached Screen**
   - Full-screen overlay when limit reached
   - Countdown and warning
   - Notifications for soft enforcement

7. **Empty / Error Screens**
   - When usage data is not available
   - Message: `"No usage data available yet. Please use apps for some time."`

---

## Architecture

- **MVVM (Model-View-ViewModel)**
- **Hilt** for Dependency Injection
- **Room Database** for persistence
- **StateFlow + Coroutines** for reactive UI updates
- **Jetpack Compose** for UI

---

## Dependencies

```kotlin
// Compose
implementation "androidx.compose.ui:ui:1.5.0"
implementation "androidx.compose.material3:material3:1.2.0"

// ViewModel & Lifecycle
implementation "androidx.lifecycle:lifecycle-viewmodel-compose:2.6.1"

// Hilt
implementation "com.google.dagger:hilt-android:2.48"
kapt "com.google.dagger:hilt-compiler:2.48"

// Room
implementation "androidx.room:room-runtime:2.6.1"
kapt "androidx.room:room-compiler:2.6.1"
implementation "androidx.room:room-ktx:2.6.1"

// Firebase Remote Config & Analytics
implementation "com.google.firebase:firebase-config-ktx"
implementation "com.google.firebase:firebase-analytics-ktx"

// AdMob
implementation "com.google.android.gms:play-services-ads:22.6.0"
