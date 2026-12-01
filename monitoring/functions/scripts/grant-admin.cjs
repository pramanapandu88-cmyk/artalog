const { initializeApp, applicationDefault } = require("firebase-admin/app");
const { getAuth } = require("firebase-admin/auth");

const uid = process.argv[2];
const projectId = process.env.FIREBASE_PROJECT_ID;

if (!uid || !projectId || !process.env.GOOGLE_APPLICATION_CREDENTIALS) {
  console.error("Set FIREBASE_PROJECT_ID and GOOGLE_APPLICATION_CREDENTIALS, then pass the Firebase Auth UID.");
  process.exitCode = 1;
} else {
  initializeApp({
    credential: applicationDefault(),
    projectId
  });

  getAuth().setCustomUserClaims(uid, { role: "admin" })
    .then(() => console.log(`Admin role granted to Firebase Auth UID ${uid}.`))
    .catch((error) => {
      console.error("Failed to grant admin role:", error.message);
      process.exitCode = 1;
    });
}
