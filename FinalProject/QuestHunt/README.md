
# Quest Hunt

## Project Information

- Course: COMP3074 - Mobile Application Development I
- College: George Brown College
- Developer: Nathan Sehatzadeh
- Student ID: 101609906
- Group: P 74
- Project Option: Field Game
- Version: 1.0 - Final Release

## Overview

Quest Hunt is a native Android scavenger hunt application that allows
players to explore real-world locations, complete challenges, rate
points of interest, manage team members, and track their progress.

The application features a consistent retro RPG-inspired interface
with custom typography, monochrome styling, and rectangular controls.

## Features

### Hunt Locations
- Create, view, edit, and delete points of interest.
- Automatically populate three starter locations.
- Search locations by name or tags.
- Support comma-separated tag searches.
- Display locations alphabetically.
- Persist location information using Room.

### Point Details
- Display location names, addresses, tags, and challenge instructions.
- Mark challenges as completed.
- Rate locations using a numerical 1-5 rating system.
- Edit existing ratings.
- Share location information through email.

### Maps and Navigation
- Interactive Google Maps integration.
- Full-screen location map.
- Destination markers.
- Address geocoding.
- GPS location permissions and current location display.
- Walking directions through Google Maps.

### Team Management
- Add, view, edit, and remove team members.
- Store member names, email addresses, and phone numbers.
- Contact members through email, SMS, or the phone dialer.
- Persist team contact information between application sessions.

### Progress Tracking
- Track completed challenges.
- Display completion counts and percentages.
- Visual progress bar.
- Scrollable challenge status list.

### User Interface
- Branded QH splash screen.
- Home navigation screen.
- Consistent black-and-white retro styling.
- Custom fonts and reusable drawable resources.
- Scrollable content where required.
- Confirmation dialogs and input validation.
- About screen containing developer information.

## Technologies Used

- Kotlin
- Android Studio
- Android XML layouts
- AndroidX
- ConstraintLayout
- Room Database
- SharedPreferences
- Kotlin Coroutines
- Google Maps SDK for Android
- Android Geocoder
- Android Location Services
- Android Intents
- Gradle
- Git and GitHub

## Application Architecture

The application uses an Activity-based architecture with separate
data models, repositories, database access objects, and XML layouts.

Room stores points of interest and their ratings. SharedPreferences
stores challenge completion statuses and team contact information.

## Installation and Setup

1. Clone the repository:

   git clone https://github.com/NathanSehatz/COMP3074.git

2. Open FinalProject/QuestHunt in Android Studio.
3. Synchronize the Gradle project.
4. Configure a Google Maps API key.
5. Select an Android emulator or compatible Android device.
6. Build and run the application.

Minimum Android SDK: 24.

## Google Maps Configuration

The Google Maps API key is excluded from version control for security.

To configure Google Maps:

1. Create or select a Google Cloud project.
2. Enable billing and Maps SDK for Android.
3. Create an API key.
4. Restrict the key to Maps SDK for Android.
5. Configure Android application restrictions using the package name
   and the SHA-1 fingerprint of your signing certificate.
6. Add the following entry to the project's local.properties file:

   MAPS_API_KEY=YOUR_API_KEY

Application package:

ca.gbc.comp3074.sehatzadeh_nathan.questhunt

To obtain your signing certificate fingerprint, run:

    ./gradlew :app:signingReport

An internet connection is required for map tiles and address geocoding.
Location permission is required to display the user's current position.

## Build and Testing

Build the application:

    ./gradlew :app:assembleDebug

Run unit tests:

    ./gradlew :app:testDebugUnitTest

Manual emulator testing covered:

- Application startup and navigation
- Point creation, editing, and deletion
- Search and tag filtering
- Rating persistence
- Google Maps and location permissions
- Directions
- Email sharing
- Challenge completion and progress tracking
- Team contact management
- Email, SMS, and phone actions
- Data persistence
- Splash and About screens
- Input validation and confirmation dialogs

## Development Milestones

1. Application Design Proposal
2. UI Prototype
3. Functional Prototype
4. Final Implementation

## Acknowledgements

- Android Developers Documentation
- Google Maps Platform Documentation
- Android Room Documentation
- COMP3074 course materials
- Ancient Modern Tales font
- Qager font

## Developer

Nathan Sehatzadeh

George Brown College

COMP3074 - Mobile Application Development
