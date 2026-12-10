const { initializeApp, applicationDefault } = require("firebase-admin/app");
const { getAuth } = require("firebase-admin/auth");

const [uid, role, ...scopeParts] = process.argv.slice(2);
const scopeName = scopeParts.join(" ").trim();
const projectId = process.env.FIREBASE_PROJECT_ID;
const allowedRoles = new Set(["admin", "driver", "client", "karyawan"]);

if (!uid || !allowedRoles.has(role) || !projectId || !process.env.GOOGLE_APPLICATION_CREDENTIALS) {
  console.error("Usage: set FIREBASE_PROJECT_ID and GOOGLE_APPLICATION_CREDENTIALS, then pass UID, role, and optional scope name.");
  console.error("Roles: admin; driver <driver name>; client <company name>; karyawan.");
  process.exitCode = 1;
} else if (["driver", "client"].includes(role) && (!scopeName || scopeName.length > 120)) {
  console.error("Driver name or client company is required and must be at most 120 characters.");
  process.exitCode = 1;
} else {
  initializeApp({
    credential: applicationDefault(),
    projectId
  });

  async function setRole() {
    const auth = getAuth();
    const user = await auth.getUser(uid);
    const claims = { ...(user.customClaims || {}) };

    delete claims.role;
    delete claims.driverName;
    delete claims.clientName;
    claims.role = role;
    if (role === "driver") claims.driverName = scopeName;
    if (role === "client") claims.clientName = scopeName;

    await auth.setCustomUserClaims(uid, claims);
    console.log(`Role "${role}" assigned to Firebase Auth UID ${uid}.`);
  }

  setRole().catch((error) => {
    console.error("Failed to assign user role:", error.message);
    process.exitCode = 1;
  });
}
