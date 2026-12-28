import { getApp, getApps, initializeApp } from "https://www.gstatic.com/firebasejs/11.6.1/firebase-app.js";
import {
  getAuth,
  getIdTokenResult,
  onAuthStateChanged,
  sendPasswordResetEmail,
  signInWithEmailAndPassword,
  signOut
} from "https://www.gstatic.com/firebasejs/11.6.1/firebase-auth.js";
import { getFirestore } from "https://www.gstatic.com/firebasejs/11.6.1/firebase-firestore.js";

const APP_NAME = "artalog-monitoring-auth";
const DEFAULT_FIREBASE_CONFIG = {
  apiKey: "AIzaSyDKa-EzLsYNF5mWn7T9tBiLdc_SKF7Eo7Q",
  authDomain: "artalog-33305.firebaseapp.com",
  projectId: "artalog-33305",
  storageBucket: "artalog-33305.firebasestorage.app",
  messagingSenderId: "1001315003835",
  appId: "1:1001315003835:web:b92915e4f883e19f19e89e",
  measurementId: "G-C00G4S2YPY"
};

export function getFirebaseConfig() {
  return { ...DEFAULT_FIREBASE_CONFIG };
}

export function getFirebaseServices() {
  const config = getFirebaseConfig();
  if (!config) throw new Error("Konfigurasi Firebase belum diatur pada browser ini.");
  const app = getApps().some((item) => item.name === APP_NAME)
    ? getApp(APP_NAME)
    : initializeApp(config, APP_NAME);
  return {
    app,
    auth: getAuth(app),
    db: getFirestore(app)
  };
}

function waitForUser(auth) {
  return new Promise((resolve) => {
    let unsubscribe = () => {};
    unsubscribe = onAuthStateChanged(auth, (user) => {
      unsubscribe();
      resolve(user);
    });
  });
}

function getLoginUrl(expectedRole, reason) {
  const params = new URLSearchParams();
  if (expectedRole) params.set("role", expectedRole);
  if (reason) params.set("reason", reason);
  if (window.nativeDriverCall) params.set("native", "1");
  return `./login.html?${params.toString()}`;
}

export async function requireRole(expectedRole) {
  try {
    const services = getFirebaseServices();
    const user = services.auth.currentUser || await waitForUser(services.auth);
    if (!user) {
      window.location.replace(getLoginUrl(expectedRole));
      return null;
    }

    const token = await getIdTokenResult(user, true);
    if (token.claims.role !== expectedRole) {
      window.location.replace(getLoginUrl(expectedRole, "auth-required"));
      return null;
    }
    document.documentElement.classList.add("auth-ready");
    return { ...services, user, claims: token.claims };
  } catch (error) {
    console.error("Validasi sesi dan role gagal:", error);
    window.location.replace(getLoginUrl(expectedRole, "auth-required"));
    return null;
  }
}

export async function signIn(email, password, expectedRole, application = "fleet") {
  const services = getFirebaseServices();
  const credential = await signInWithEmailAndPassword(services.auth, email, password);
  const token = await getIdTokenResult(credential.user, true);
  const role = token.claims.role;
  if (!role) {
    await signOut(services.auth);
    const error = new Error("Akun Firebase belum memiliki custom claim role.");
    error.code = "auth/missing-role";
    throw error;
  }
  const destinationsByApplication = {
    fleet: {
      admin: "./admin.html",
      driver: "./driver.html",
      client: "./client.html"
    },
    wms: {
      admin: "../Manajemen/artalog_wms_sistem_manajemen_gudang_2d_2_5d.html",
      karyawan: "../Manajemen/artalog_wms_sistem_manajemen_gudang_2d_2_5d.html",
      client: "../Manajemen/artalog_wms_sistem_manajemen_gudang_2d_2_5d.html"
    }
  };
  const destinations = destinationsByApplication[application];
  if (!destinations || !destinations[role]) {
    await signOut(services.auth);
    const error = new Error("Role akun ini tidak memiliki akses ke aplikasi yang dipilih.");
    error.code = "auth/role-mismatch";
    throw error;
  }
  if (expectedRole && role !== expectedRole) {
    await signOut(services.auth);
    const error = new Error("The account role does not match the selected access type.");
    error.code = "auth/role-mismatch";
    throw error;
  }
  return destinations[role];
}

export async function signOutToLogin() {
  const { auth } = getFirebaseServices();
  await signOut(auth);
  window.location.replace(window.nativeDriverCall
    ? "./login.html?role=driver&native=1"
    : "./login.html");
}

export async function requestPasswordReset(email) {
  const { auth } = getFirebaseServices();
  await sendPasswordResetEmail(auth, email);
}
