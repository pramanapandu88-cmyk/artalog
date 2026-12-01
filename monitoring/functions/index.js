const { initializeApp } = require("firebase-admin/app");
const { getAuth } = require("firebase-admin/auth");
const { HttpsError, onCall } = require("firebase-functions/v2/https");

initializeApp();

exports.createManagedAccount = onCall({ region: "asia-southeast2" }, async (request) => {
  if (!request.auth || request.auth.token.role !== "admin") {
    throw new HttpsError("permission-denied", "Hanya admin yang dapat membuat akun.");
  }

  const { email, password, role, scopeName } = request.data || {};
  const normalizedEmail = typeof email === "string" ? email.trim().toLowerCase() : "";
  const normalizedScope = typeof scopeName === "string" ? scopeName.trim() : "";

  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(normalizedEmail)) {
    throw new HttpsError("invalid-argument", "Masukkan alamat email yang valid.");
  }
  if (typeof password !== "string" || password.length < 12) {
    throw new HttpsError("invalid-argument", "Password awal harus minimal 12 karakter.");
  }
  if (role !== "admin" && role !== "driver" && role !== "client") {
    throw new HttpsError("invalid-argument", "Role akun tidak valid.");
  }
  if (role !== "admin" && (!normalizedScope || normalizedScope.length > 120)) {
    throw new HttpsError("invalid-argument", "Nama supir/perusahaan wajib diisi (maksimal 120 karakter).");
  }

  let userRecord;
  try {
    userRecord = await getAuth().createUser({
      email: normalizedEmail,
      password,
      emailVerified: false,
      disabled: false
    });

    const claims = { role };
    if (role === "driver") claims.driverName = normalizedScope;
    if (role === "client") claims.clientName = normalizedScope;
    await getAuth().setCustomUserClaims(userRecord.uid, claims);
  } catch (error) {
    if (userRecord) {
      await getAuth().deleteUser(userRecord.uid);
    }
    if (error.code === "auth/email-already-exists") {
      throw new HttpsError("already-exists", "Email tersebut sudah digunakan.");
    }
    console.error("Failed to provision managed account:", error);
    throw new HttpsError("internal", "Akun gagal dibuat. Periksa konfigurasi Firebase Functions.");
  }

  return {
    uid: userRecord.uid,
    email: userRecord.email,
    role,
    scopeName: role === "admin" ? "" : normalizedScope
  };
});
