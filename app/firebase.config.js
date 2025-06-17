// Import the functions you need from the SDKs you need
import { initializeApp } from "firebase/app";
import { getAnalytics } from "firebase/analytics";
import { auth } from "firebase/auth";
// TODO: Add SDKs for Firebase products that you want to use
// https://firebase.google.com/docs/web/setup#available-libraries

// Your web app's Firebase configuration
// For Firebase JS SDK v7.20.0 and later, measurementId is optional
const firebaseConfig = {
  apiKey: "YOUR_FIREBASE_WEB_API_KEY",
  authDomain: "statis-3a140.firebaseapp.com",
  projectId: "statis-3a140",
  storageBucket: "statis-3a140.firebasestorage.app",
  messagingSenderId: "1098622675847",
  appId: "1:1098622675847:web:c3b0cf1c80e985d56f8122",
  measurementId: "G-KZ45KSJNSD"
};

// Initialize Firebase
const app = initializeApp(firebaseConfig);
const analytics = getAnalytics(app);
export const auth = getAuth(app);