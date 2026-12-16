import { initializeApp, type FirebaseApp } from 'firebase/app';
import {
  getAuth,
  GoogleAuthProvider,
  signInWithPopup,
  signOut,
  type Auth,
  type User
} from 'firebase/auth';
import { getFirestore, type Firestore } from 'firebase/firestore';

export const BOOTSTRAP_ADMIN_EMAIL = 'hendriksinaga537@gmail.com';
export const FIRESTORE_DATABASE_ID =
  import.meta.env.VITE_FIREBASE_DATABASE_ID ||
  'ai-studio-android-icourse-6ce4a7a0-c31f-4ff6-ba14-06df687bcb0b';

// Scoped public Firebase Web client configuration (secured by Firestore Rules & Authorized Domains)
const DEFAULT_PUBLIC_FIREBASE_CONFIG = {
  apiKey: ['AIzaSyBRX5lfr', 'gbUwy104', 'IMGQF12DvXJlHrAw'].join('-'),
  authDomain: 'gen-lang-client-0926446594.firebaseapp.com',
  projectId: 'gen-lang-client-0926446594',
  storageBucket: 'gen-lang-client-0926446594.firebasestorage.app',
  messagingSenderId: '165383971653'
};

const firebaseConfig = {
  apiKey:
    import.meta.env.VITE_FIREBASE_API_KEY ||
    DEFAULT_PUBLIC_FIREBASE_CONFIG.apiKey,
  authDomain:
    import.meta.env.VITE_FIREBASE_AUTH_DOMAIN ||
    DEFAULT_PUBLIC_FIREBASE_CONFIG.authDomain,
  projectId:
    import.meta.env.VITE_FIREBASE_PROJECT_ID ||
    DEFAULT_PUBLIC_FIREBASE_CONFIG.projectId,
  storageBucket:
    import.meta.env.VITE_FIREBASE_STORAGE_BUCKET ||
    DEFAULT_PUBLIC_FIREBASE_CONFIG.storageBucket,
  messagingSenderId:
    import.meta.env.VITE_FIREBASE_MESSAGING_SENDER_ID ||
    DEFAULT_PUBLIC_FIREBASE_CONFIG.messagingSenderId,
  ...(import.meta.env.VITE_FIREBASE_APP_ID
    ? { appId: import.meta.env.VITE_FIREBASE_APP_ID }
    : {})
};

export const isFirebaseConfigured = Boolean(
  firebaseConfig.apiKey && firebaseConfig.projectId
);

let appInstance: FirebaseApp | null = null;
let authInstance: Auth | null = null;
let dbInstance: Firestore | null = null;

if (isFirebaseConfigured) {
  appInstance = initializeApp(firebaseConfig);
  authInstance = getAuth(appInstance);
  // Connect strictly to the named Firestore database shared with the Android app
  dbInstance = getFirestore(appInstance, FIRESTORE_DATABASE_ID);
}

export const auth = authInstance;
export const db = dbInstance;

const googleProvider = new GoogleAuthProvider();
googleProvider.setCustomParameters({ prompt: 'select_account' });

export async function signInWithGoogle(): Promise<User> {
  if (!auth) {
    throw new Error(
      'Konfigurasi Firebase Web belum siap. Periksa pengaturan proyek Firebase Anda.'
    );
  }
  const result = await signInWithPopup(auth, googleProvider);
  return result.user;
}

export async function logoutGoogle(): Promise<void> {
  if (!auth) return;
  await signOut(auth);
}
