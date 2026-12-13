# VentureLens AI
Business feasibility tool for Islamabad and Rawalpindi: neighbourhood ranking, opportunity score, startup cost, profit, break-even and what-if scenarios. Figures are illustrative seed data.

- `web/`: the website (single index.html, no build step)
- `mobile/`: Android app source (Expo / React Native)

## Website on Vercel
Import this repo at vercel.com, set Root Directory to `web`, click Deploy.

## Android APK
See `mobile/README` steps: create an Expo blank project, copy App.js, engine.js and eas.json in, then run `eas build -p android --profile preview`.
Upload the finished .apk to this repo's Releases page so anyone can download it.
