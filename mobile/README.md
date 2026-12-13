# VentureLens AI: Android app
1. npx create-expo-app@latest venturelens --template blank
2. Copy App.js, engine.js and eas.json from this folder into the new "venturelens" folder (replace App.js).
3. In app.json set "name": "VentureLens AI" and add "android": {"package": "com.yourname.venturelens"}.
4. Test: npx expo start (scan with Expo Go on your phone).
5. Build the APK in Expo's cloud (free account): npm i -g eas-cli; eas login; eas build -p android --profile preview
   EAS gives a download link to the .apk. For Google Play use: eas build -p android --profile production (AAB).
