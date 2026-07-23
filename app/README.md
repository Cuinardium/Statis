# Statis — Mobile Client

React Native mobile app for the [Statis](../) handball team management platform. Built with Expo and TypeScript.

## Tech Stack

- React Native 0.79 + Expo SDK 53
- Expo Router (file-based navigation)
- Firebase Auth (email/password)
- TanStack React Query (server state + offline persistence)
- Axios (HTTP client with auth interceptors)
- Zod + React Hook Form (validation and forms)
- twrnc (Tailwind-style styling)

## Getting Started

1. Install dependencies:

   ```bash
   npm install
   ```

2. Copy the environment template and fill in your Firebase config:

   ```bash
   cp .env.example .env
   ```

   Required variables:

   | Variable | Description |
   |---|---|
   | `EXPO_PUBLIC_API_BASE_URL` | Backend API URL (default: `http://localhost:8080`) |
   | `EXPO_PUBLIC_FIREBASE_API_KEY` | Firebase Web API key |
   | `EXPO_PUBLIC_FIREBASE_AUTH_DOMAIN` | Firebase auth domain |
   | `EXPO_PUBLIC_FIREBASE_PROJECT_ID` | Firebase project ID |
   | `EXPO_PUBLIC_FIREBASE_STORAGE_BUCKET` | Firebase storage bucket |
   | `EXPO_PUBLIC_FIREBASE_MESSAGING_SENDER_ID` | Firebase messaging sender ID |
   | `EXPO_PUBLIC_FIREBASE_APP_ID` | Firebase app ID |
   | `EXPO_PUBLIC_FIREBASE_MEASUREMENT_ID` | Firebase measurement ID |

3. Start the app:

   ```bash
   npx expo start
   ```

   Open in [Expo Go](https://expo.dev/go), an Android emulator, iOS simulator, or a [development build](https://docs.expo.dev/develop/development-builds/introduction/).

## Project Structure

```
app/
├── app/                     # Expo Router file-based routes
│   ├── (auth)/              #   Login, register, password reset, email verification
│   └── (main)/              #   Main app
│       ├── (tabs)/          #     Bottom tabs: Stats, Training, Matches, Institution, Profile
│       ├── (admin)/         #     Admin-only: match creation, event loading, invitations
│       ├── stat/            #     Team, player, and match statistics screens
│       └── match/           #     Match detail screen
├── api/                     # API service layer (Axios services + Zod schemas)
├── components/              # Reusable UI components
├── hooks/                   # React Query hooks per domain
├── providers/               # AuthProvider, QueryProvider
├── services/                # Additional services (user recovery)
├── lib/                     # Axios instance, pagination helpers
├── constants/               # Colors, query/mutation keys
├── utils/                   # Auth errors, date utils, enum translations
└── assets/                  # Fonts, images
```

## Scripts

| Command | Description |
|---|---|
| `npx expo start` | Start the Expo dev server |
| `npm run android` | Run on Android |
| `npm run ios` | Run on iOS |
| `npm run web` | Run on web |
| `npm run lint` | Lint with ESLint |
| `npm run reset-project` | Reset to blank project |

## Learn More

- [Expo documentation](https://docs.expo.dev/)
- [Expo Router](https://docs.expo.dev/router/introduction/)
- [React Native](https://reactnative.dev/)
