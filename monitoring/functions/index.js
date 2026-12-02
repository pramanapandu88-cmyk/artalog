const { createHash } = require("node:crypto");
const { initializeApp } = require("firebase-admin/app");
const { getAuth } = require("firebase-admin/auth");
const { FieldValue, getFirestore } = require("firebase-admin/firestore");
const { HttpsError, onCall } = require("firebase-functions/v2/https");

initializeApp();

exports.createClientCompany = onCall({ region: "asia-southeast2" }, async (request) => {
  if (!request.auth || request.auth.token.role !== "admin") {
    throw new HttpsError("permission-denied", "Hanya admin yang dapat menambahkan perusahaan.");
  }

  const name = typeof request.data?.name === "string" ? request.data.name.trim() : "";
  if (!name || name.length > 120) {
    throw new HttpsError("invalid-argument", "Nama perusahaan wajib diisi (maksimal 120 karakter).");
  }

  const db = getFirestore();
  const companies = db.collection("artifacts/artalog-ops-v1/public/data/artalog_client_companies");
  const existingCompanies = await companies.get();
  const normalizedName = name.toLocaleLowerCase("id-ID");
  if (existingCompanies.docs.some((company) => {
    const existingName = company.data().name;
    return typeof existingName === "string" && existingName.trim().toLocaleLowerCase("id-ID") === normalizedName;
  })) {
    throw new HttpsError("already-exists", "Perusahaan tersebut sudah terdaftar.");
  }

  const companyId = createHash("sha256").update(normalizedName).digest("hex");
  const companyRef = companies.doc(companyId);
  await db.runTransaction(async (transaction) => {
    const companySnapshot = await transaction.get(companyRef);
    if (companySnapshot.exists) {
      throw new HttpsError("already-exists", "Perusahaan tersebut sudah terdaftar.");
    }
    transaction.create(companyRef, { name, createdAt: FieldValue.serverTimestamp() });
  });

  return { id: companyId, name };
});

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
