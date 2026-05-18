# Gym Workout Tracker React Native App

This is a React Native version of the Gym Workout Tracker mobile app. It talks to the same Spring Boot backend on port `9090`.

## Requirements

- Node.js LTS
- Android Studio with an emulator, or a physical Android device
- Backend running at `http://localhost:9090`

## Install and Run

```bash
cd react-native-mobile
npm install
npx expo start --clear
```

This project is pinned to Expo SDK 54, React Native 0.81, and React 19.1 so it opens in the Expo Go version currently distributed through the Play Store during the SDK 55 transition period. Avoid changing the dependencies to `latest`, because that can install a React Native or Expo package version that Expo Go cannot open.

If you already installed dependencies before this fix, remove the old install first:

```bash
cd react-native-mobile
Remove-Item -Recurse -Force node_modules
Remove-Item -Force package-lock.json
npm install
npx expo start --clear
```

For a real Android phone on the same Wi-Fi network, the app uses the computer IP configured in `App.js`:

```js
const COMPUTER_WIFI_API_URL = "http://192.168.1.35:9090/";
```

If your computer IP changes, update that value. You can find it in the Expo terminal line like `Metro waiting on exp://192.168.1.35:8081`.

For the Android emulator, change `COMPUTER_WIFI_API_URL` to:

```text
http://10.0.2.2:9090/
```

For web or iOS simulator, it uses:

```text
http://localhost:9090/
```

## Google Login

Open `App.js` and replace these placeholders with your Google OAuth client IDs:

```js
const GOOGLE_WEB_CLIENT_ID = "replace-with-your-google-web-client-id.apps.googleusercontent.com";
const GOOGLE_ANDROID_CLIENT_ID = "replace-with-your-google-android-client-id.apps.googleusercontent.com";
```

The backend must also have the matching Google client ID configured.

## Implemented Features

- Login and verified email registration
- Google login hook
- JWT token storage with AsyncStorage
- Authenticated REST API calls with `Authorization: Bearer token`
- Exercise CRUD with predefined muscle groups and difficulty dropdowns
- Workout plan creation from existing user exercises
- Add multiple exercises to a plan
- Workout session creation using workout title dropdowns
- Progress tracking by exercise name
- Mistral AI coach plan generation through the backend
- Dark professional gym-themed UI
- Responsive NativeWind layout for small, normal, and tall Android phone screens
