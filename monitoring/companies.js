import { deleteField, doc, runTransaction, serverTimestamp } from "https://www.gstatic.com/firebasejs/11.6.1/firebase-firestore.js";

const COMPANIES_PATH = "artifacts/artalog-ops-v1/public/data/artalog_client_companies";

function bytesToHex(bytes) {
  return [...bytes].map((byte) => byte.toString(16).padStart(2, "0")).join("");
}

export async function addClientCompany(db, name) {
  const trimmedName = typeof name === "string" ? name.trim() : "";
  if (!trimmedName || trimmedName.length > 120) {
    const error = new Error("Nama perusahaan wajib diisi (maksimal 120 karakter).");
    error.code = "invalid-argument";
    throw error;
  }

  const normalizedName = trimmedName.toLocaleLowerCase("id-ID");
  const digest = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(normalizedName));
  const companyRef = doc(db, COMPANIES_PATH, bytesToHex(new Uint8Array(digest)));
  let restored = false;

  await runTransaction(db, async (transaction) => {
    restored = false;
    const snapshot = await transaction.get(companyRef);
    if (snapshot.exists()) {
      if (snapshot.data().deletedAt) {
        transaction.update(companyRef, {
          deletedAt: deleteField(),
          deletedBy: deleteField()
        });
        restored = true;
        return;
      }

      const error = new Error("Perusahaan tersebut sudah terdaftar.");
      error.code = "already-exists";
      throw error;
    }

    transaction.set(companyRef, {
      name: trimmedName,
      createdAt: serverTimestamp()
    });
  });

  return { id: companyRef.id, name: trimmedName, collectionPath: COMPANIES_PATH, restored };
}
