(() => {
  const nativeObject = window.NativeDriver;
  if (!nativeObject || typeof nativeObject.postMessage !== "function") return;

  const pendingRequests = new Map();
  let nextRequestId = 0;

  nativeObject.addEventListener("message", (event) => {
    let response;
    try {
      response = JSON.parse(event.data);
    } catch (error) {
      console.error("Respons aplikasi Android tidak valid.", error);
      return;
    }

    const pending = pendingRequests.get(response.id);
    if (!pending) return;
    pendingRequests.delete(response.id);
    if (response.ok) {
      pending.resolve(response.result);
      return;
    }

    const error = new Error(response.error || "Permintaan aplikasi gagal.");
    if (response.code) error.code = response.code;
    pending.reject(error);
  });

  window.nativeDriverCall = (action, payload = {}) => new Promise((resolve, reject) => {
    const id = `${Date.now()}-${++nextRequestId}`;
    pendingRequests.set(id, { resolve, reject });
    try {
      nativeObject.postMessage(JSON.stringify({ id, action, payload }));
    } catch (error) {
      pendingRequests.delete(id);
      reject(error);
    }
  });
})();
