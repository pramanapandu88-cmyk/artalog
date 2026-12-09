(function () {
  "use strict";

  const nativeSwitchScreen = window.switchScreen;
  const nativeSetGlobalCondition = window.setGlobalCondition;
  const nativeSetEpodMode = window.setEpodMode;
  const byId = (id) => document.getElementById(id);
  const fallback = (value) => value === undefined || value === null || String(value).trim() === ""
    ? "—"
    : String(value);
  let currentState = null;
  let signatureCanvas = null;
  let originalTextNodes = [];
  let nativeMapFrame = 0;

  function hasBlockingMapOverlay() {
    const loading = byId("global-loading-overlay");
    const modal = document.querySelector("main [id^='modal-']:not(.hidden)");
    return Boolean(
      (loading && !loading.classList.contains("hidden"))
      || modal
    );
  }

  function scheduleNativeMapBounds() {
    if (nativeMapFrame) cancelAnimationFrame(nativeMapFrame);
    nativeMapFrame = requestAnimationFrame(() => {
      nativeMapFrame = 0;
      if (!window.Artalog || !currentState || currentState.screen !== "home"
        || hasBlockingMapOverlay()) {
        if (window.Artalog) window.Artalog.updateHomeMapBounds(0, 0, 0, 0, window.devicePixelRatio || 1);
        return;
      }
      const map = byId("native-home-map");
      const container = byId("screen-container");
      if (!map || !container || !map.getClientRects().length) {
        window.Artalog.updateHomeMapBounds(0, 0, 0, 0, window.devicePixelRatio || 1);
        return;
      }
      const rect = map.getBoundingClientRect();
      const clip = container.getBoundingClientRect();
      const left = Math.max(0, rect.left, clip.left);
      const top = Math.max(0, rect.top, clip.top);
      const right = Math.min(window.innerWidth, rect.right, clip.right);
      const bottom = Math.min(window.innerHeight, rect.bottom, clip.bottom);
      if (right <= left || bottom <= top) {
        window.Artalog.updateHomeMapBounds(0, 0, 0, 0, window.devicePixelRatio || 1);
        return;
      }
      window.Artalog.updateHomeMapBounds(
        left, top, right - left, bottom - top, window.devicePixelRatio || 1
      );
    });
  }

  function renderGpsStatus(state) {
    const indicatorState = state.gpsIndicatorState
      || (state.gpsConnected ? "active" : "lost");
    const connected = indicatorState === "active";
    const searching = indicatorState === "searching";
    const card = byId("gps-card");
    const dot = byId("gps-pulse-dot");
    const label = byId("gps-status-label");
    const syncStatus = byId("gps-sync-status");
    const headerIcon = byId("sb-gps-icon");
    if (card) {
      card.classList.toggle("border-emerald-500/40", connected);
      card.classList.toggle("border-amber-500/50", searching);
      card.classList.toggle("border-red-500/40", !connected && !searching);
    }
    if (dot) {
      dot.className = connected
        ? "relative w-3.5 h-3.5 rounded-full bg-[#10B981] gps-pulse"
        : searching
          ? "relative w-3.5 h-3.5 rounded-full bg-amber-500"
          : "relative w-3.5 h-3.5 rounded-full bg-red-600";
    }
    if (label) {
      label.textContent = fallback(state.gpsStatus);
      label.className = connected
        ? "text-xs font-bold text-[#10B981]"
        : searching
          ? "text-xs font-bold text-amber-700"
          : "text-xs font-bold text-red-600";
    }
    if (syncStatus) {
      syncStatus.textContent = fallback(state.gpsSyncStatus);
      syncStatus.className = connected
        ? "text-[10px] text-emerald-700 mt-0.5"
        : searching
          ? "text-[10px] text-amber-700 mt-0.5"
          : "text-[10px] text-red-700 mt-0.5";
    }
    if (headerIcon) {
      headerIcon.className = connected
        ? "fa-solid fa-location-dot text-emerald-400"
        : searching
          ? "fa-solid fa-location-dot text-amber-400"
          : "fa-solid fa-location-dot text-red-400";
      headerIcon.title = connected
        ? "GPS tersambung dan tersinkron"
        : searching
          ? "GPS perangkat aktif, menunggu koordinat atau sinkronisasi"
          : "GPS hilang atau belum tersinkron";
    }
  }

  function setText(id, value) {
    const node = byId(id);
    if (node) node.textContent = fallback(value);
  }

  function replaceSampleText(root, replacements) {
    const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT);
    const nodes = [];
    while (walker.nextNode()) {
      const parent = walker.currentNode.parentElement;
      if (parent && !["SCRIPT", "STYLE"].includes(parent.tagName)) nodes.push(walker.currentNode);
    }
    nodes.forEach((node) => {
      let value = node.nodeValue;
      Object.keys(replacements).forEach((sample) => {
        value = value.split(sample).join(fallback(replacements[sample]));
      });
      node.nodeValue = value;
    });
  }

  function renderTimeline(shipment, checkpoint) {
    const list = byId("checkpoint-timeline");
    if (!list) return;
    while (list.firstChild) list.removeChild(list.firstChild);
    const current = document.createElement("div");
    current.className = "relative";
    const dot = document.createElement("span");
    dot.className = "absolute -left-6 top-0.5 w-5 h-5 rounded-full bg-amber-100 border-2 border-[#F59E0B] flex items-center justify-center";
    dot.innerHTML = '<span class="w-2 h-2 rounded-full bg-[#F59E0B]"></span>';
    current.appendChild(dot);
    const card = document.createElement("div");
    card.className = "bg-amber-50 border border-amber-200 rounded-xl p-2.5";
    const label = document.createElement("span");
    label.className = "text-[10px] font-bold uppercase tracking-wider text-amber-800";
    label.textContent = "Checkpoint berikutnya";
    const title = document.createElement("p");
    title.className = "font-bold text-xs text-slate-900 mt-0.5";
    title.textContent = fallback(checkpoint);
    card.append(label, title);
    current.append(dot, card);
    list.appendChild(current);

    const timeline = Array.isArray(shipment.timeline) ? shipment.timeline : [];
    timeline.slice().reverse().forEach((item) => {
      if (!item || typeof item !== "object") return;
      const row = document.createElement("div");
      row.className = "relative";
      const marker = document.createElement("span");
      marker.className = "absolute -left-6 top-0.5 w-5 h-5 rounded-full bg-emerald-100 border-2 border-[#10B981] flex items-center justify-center text-[#10B981] text-[10px]";
      marker.innerHTML = '<i class="fa-solid fa-check"></i>';
      const body = document.createElement("div");
      const heading = document.createElement("p");
      heading.className = "font-bold text-xs text-slate-800";
      heading.textContent = fallback(item.title);
      const detail = document.createElement("p");
      detail.className = "text-[11px] text-slate-500";
      detail.textContent = fallback(item.desc);
      const time = document.createElement("span");
      time.className = "font-mono text-[11px] text-slate-400";
      time.textContent = fallback(item.time);
      body.append(heading, time, detail);
      row.append(marker, body);
      list.appendChild(row);
    });
  }

  function renderAlerts(alerts) {
    const list = byId("report-history-list");
    if (!list) return;
    while (list.firstChild) list.removeChild(list.firstChild);
    const items = Array.isArray(alerts) ? alerts : [];
    setText("report-count-badge", items.length + " Laporan");
    items.forEach((item) => {
      if (!item || typeof item !== "object") return;
      const row = document.createElement("div");
      row.className = "p-3 rounded-xl bg-slate-50 border border-slate-200 space-y-1.5";
      const heading = document.createElement("p");
      heading.className = "font-bold text-xs text-slate-900";
      heading.textContent = fallback(item.title);
      const detail = document.createElement("p");
      detail.className = "text-[11px] text-slate-600";
      detail.textContent = fallback(item.detail);
      const time = document.createElement("span");
      time.className = "font-mono text-[11px] text-slate-400";
      time.textContent = fallback(item.time);
      const severity = document.createElement("span");
      severity.className = "px-2 py-0.5 rounded text-[10px] font-extrabold uppercase bg-amber-100 text-amber-800 border border-amber-300";
      severity.textContent = item.severity === "critical" ? "DARURAT" : "LAPORAN";
      row.append(severity, time, heading, detail);
      list.appendChild(row);
    });
    if (!items.length) {
      const empty = document.createElement("p");
      empty.className = "text-xs text-slate-500";
      empty.textContent = "Belum ada laporan untuk Trip ini.";
      list.appendChild(empty);
    }
  }

  function fillNativeData(state) {
    originalTextNodes.forEach((entry) => {
      if (entry.node.isConnected) entry.node.nodeValue = entry.value;
    });
    const shipment = state.shipment && typeof state.shipment === "object" ? state.shipment : {};
    const user = state.user && typeof state.user === "object" ? state.user : {};
    const driver = fallback(shipment.driverName || state.driverDisplayName || user.email || "Driver");
    const trip = fallback(shipment.tripCode || state.savedTripCode);
    const plate = fallback(shipment.nopol);
    const doNumber = fallback(shipment.doNumber);
    const origin = fallback(shipment.origin);
    const destination = fallback(shipment.destination);
    const client = fallback(shipment.clientName || shipment.destination);
    const clientPic = fallback(shipment.clientPic);
    const phone = fallback(shipment.clientPhone);
    const address = fallback(shipment.destinationAddress || shipment.destination);
    const vehicle = fallback(shipment.vehicleType);
    const weight = shipment.weightKg == null ? "—" : Number(shipment.weightKg).toLocaleString("id-ID") + " Kg";
    const cargo = fallback(shipment.cargoDesc);
    const packageCount = fallback(shipment.packageCount || shipment.packaging);
    const weightAndPackaging = weight
      + (packageCount === "—" ? "" : " (" + packageCount + ")");
    const instructions = fallback(shipment.driverInstructions);
    const status = fallback(shipment.status);
    const replacements = {
      "TRP-2026-0891": trip,
      "Budi Santoso": driver,
      "B 9482 ART": plate,
      "DO/ARTALOG/XII/2026/0412": doNumber,
      "Bogor Hub": origin,
      "Cikarang Industrial": destination,
      "PT Nusantara Manufaktur Contoh": client,
      "Bpk. Hendra Wijaya": clientPic,
      "Hendra Wijaya": clientPic,
      "0812-0000-1234": phone,
      "Kawasan Industri MM2100 Blok M-14, Cikarang Barat": address,
      "CDD Long Box": vehicle,
      "4.200 Kg (18 Palet)": weightAndPackaging,
      "4.200 Kg": weight,
      "18 Palet Kayu": packageCount,
      "Komponen Otomotif & Kemasan Kering (Non-B3)": cargo,
      "Komponen Otomotif": cargo,
      "Jumlah sesuai DO (18 palet)": "Jumlah sesuai DO",
      "Wajib lapor pos security gerbang 2 dan tukar SIM dengan ID Visitor.": instructions,
      "DRV-042": "—",
      "Hub Bogor": "ARTALOG Driver",
      "Gunakan sepatu safety & rompi reflektif saat proses bongkar.": ""
    };
    replaceSampleText(document.body, replacements);
    const instructionList = document.querySelector("#screen-suratjalan .bg-amber-50 ul");
    if (instructionList) {
      while (instructionList.firstChild) instructionList.removeChild(instructionList.firstChild);
      const instruction = document.createElement("li");
      instruction.textContent = instructions === "—"
        ? "Tidak ada instruksi khusus pada data DO."
        : instructions;
      instructionList.appendChild(instruction);
    }
    const sampleTrip = document.querySelector("#screen-tripcode button[onclick*='selectSampleTrip']");
    if (sampleTrip) {
      const sampleCard = sampleTrip.closest(".bg-white");
      if (sampleCard) sampleCard.remove();
    }

    setText("header-trip-code", trip);
    setText("home-trip-code-pill", trip);
    setText("header-plate", plate);
    const headerName = document.querySelector("#global-header p");
    if (headerName) headerName.textContent = driver + " • ARTALOG Driver";
    const homeStatus = document.querySelector("#screen-home > div:first-child > div:first-child > span");
    if (homeStatus) homeStatus.textContent = status;
    const homeDo = document.querySelector("#screen-home h2");
    if (homeDo) homeDo.textContent = doNumber;
    const routeNames = document.querySelectorAll("#screen-home > div:first-child > div:nth-child(3) > div:first-child > div span");
    if (routeNames.length >= 2) {
      routeNames[0].textContent = origin;
      routeNames[1].textContent = destination;
    }
    const routeButton = document.querySelector("#screen-home button[onclick*='openRouteNavigation']");
    if (routeButton) routeButton.querySelector("span").textContent = "Buka Navigasi di Google Maps";
    renderGpsStatus(state);
    setText("gps-coords", state.coordinates);
    setText("gps-speed", (state.speed || 0) + " km/j");
    const gpsButton = byId("btn-toggle-gps");
    if (gpsButton) {
      const active = Boolean(state.trackingEnabled);
      gpsButton.innerHTML = active
        ? '<i class="fa-solid fa-power-off"></i><span>Hentikan GPS</span>'
        : '<i class="fa-solid fa-satellite"></i><span>Aktifkan GPS</span>';
    }
    const checkpointButton = byId("btn-primary-checkpoint");
    const checkpointLabel = byId("btn-checkpoint-label");
    const checkpointIcon = byId("btn-checkpoint-icon");
    const checkpointText = fallback(state.checkpointLabel || state.checkpoint);
    if (checkpointLabel) checkpointLabel.textContent = checkpointText;
    const checkpointTitle = checkpointText.toLowerCase();
    if (checkpointIcon) {
      const icon = checkpointTitle.includes("muat") ? "fa-boxes-packing"
        : checkpointTitle.includes("bongkar") ? "fa-dolly"
          : checkpointTitle.includes("e-pod") || checkpointTitle.includes("selesai") ? "fa-file-signature"
            : checkpointTitle.includes("tiba") || checkpointTitle.includes("titik") ? "fa-location-dot"
              : "fa-truck-fast";
      checkpointIcon.className = "fa-solid " + icon + " text-base";
    }
    if (checkpointButton) {
      const color = checkpointTitle.includes("mulai muat") ? "from-blue-600 to-blue-700 shadow-blue-600/25"
        : checkpointTitle.includes("berangkat") || checkpointTitle.includes("selesai")
          ? "from-emerald-600 to-emerald-700 shadow-emerald-600/25"
          : "from-orange-500 to-orange-600 shadow-orange-500/25";
      checkpointButton.className = "w-full min-h-[52px] px-4 py-3 rounded-2xl bg-gradient-to-r "
        + color + " active:scale-[0.98] text-white font-extrabold text-sm shadow-lg flex items-center justify-between";
      checkpointButton.disabled = Boolean(state.loading);
    }

    const tripInput = byId("input-trip-code");
    if (tripInput && !tripInput.dataset.initialized) {
      tripInput.value = "";
      tripInput.dataset.initialized = "true";
    }
    if (tripInput) tripInput.placeholder = "TRIP-[16 karakter]";
    const loginEmail = byId("login-email");
    if (loginEmail && !loginEmail.dataset.initialized) {
      loginEmail.value = "";
      loginEmail.dataset.initialized = "true";
    }
    const loginPassword = byId("login-password");
    if (loginPassword && !loginPassword.dataset.initialized) {
      loginPassword.value = "";
      loginPassword.dataset.initialized = "true";
    }
    const restoreCard = byId("login-restore-card");
    if (restoreCard) restoreCard.classList.toggle("hidden", !state.sessionRecovery);

    const epod = shipment.epod && typeof shipment.epod === "object" ? shipment.epod : {};
    const receiver = byId("epod-receiver-name");
    if (receiver && !receiver.dataset.userEdited) receiver.value = epod.receiverName || shipment.clientPic || "";
    const role = byId("epod-receiver-role");
    if (role && !role.dataset.userEdited) role.value = epod.receiverRole || "";
    const notes = byId("epod-notes");
    if (notes && !notes.dataset.initialized) {
      notes.value = epod.notes || "";
      notes.dataset.initialized = "true";
    }
    setText("epod-summary-receiver", epod.receiverName || shipment.clientPic);
    setText("epod-summary-role", epod.receiverRole);
    setText("epod-summary-condition", epod.condition);
    setText("epod-submitted-time", epod.signedAt);
    const hasEpod = Boolean(epod.verified);
    setEpodMode(hasEpod ? "after" : "before");
    const photo = epod.photoDataUrl || window.nativePhotoData || "";
    setNativePhoto(photo);

    renderTimeline(shipment, state.checkpoint);
    renderAlerts(state.alerts);
    scheduleNativeMapBounds();
  }

  window.switchScreen = function (screen) {
    if (["home", "suratjalan", "epod", "help"].includes(screen) && window.Artalog) {
      window.Artalog.navigate(screen);
    }
    if (currentState) currentState.screen = screen;
    nativeSwitchScreen(screen);
    scheduleNativeMapBounds();
  };

  window.setGlobalCondition = function (condition) {
    if (condition === "loading") {
      const overlay = byId("global-loading-overlay");
      if (overlay) overlay.classList.remove("hidden");
      return;
    }
    nativeSetGlobalCondition(condition === "normal" ? "normal" : "gps-failed");
  };

  window.setEpodMode = function (mode) {
    const shipment = currentState && currentState.shipment;
    const verified = shipment && shipment.epod && shipment.epod.verified;
    if (mode === "after" && !verified) {
      window.showToast("Belum ada e-POD terverifikasi untuk Trip ini.", "info");
      return;
    }
    nativeSetEpodMode(mode);
  };

  window.handleAndroidBack = function () {
    const modalIds = ["modal-sos", "modal-logout", "modal-change-trip", "modal-forgot-password"];
    for (let i = 0; i < modalIds.length; i++) {
      const modal = byId(modalIds[i]);
      if (modal && !modal.classList.contains("hidden")) {
        window.closeModal(modalIds[i]);
        return true;
      }
    }
    if (currentState && currentState.screen && currentState.screen !== "home"
      && ["suratjalan", "epod", "help"].includes(currentState.screen)) {
      window.switchScreen("home");
      return true;
    }
    return false;
  };

  window.applyNativeState = function (state) {
    currentState = state || {};
    const simulator = document.querySelector("body > aside");
    if (simulator) simulator.remove();
    const main = document.querySelector("body > main");
    if (main) {
      main.className = "driver-app-shell";
      main.style.cssText = "width:100%;height:100%;max-height:none;max-width:none;border:0;border-radius:0;box-shadow:none";
    }
    document.body.className = "driver-app-body";
    const style = byId("driver-app-style") || document.createElement("style");
    style.id = "driver-app-style";
    style.textContent = "html,body{margin:0;width:100%;height:100%;overflow:hidden}body.driver-app-body{display:block;padding:0;min-height:100%;background:#f1f5f9}.driver-app-shell{display:flex;flex-direction:column;position:relative;overflow:hidden;background:#f8fafc}.driver-app-shell #phone-statusbar{display:none}.driver-app-shell #screen-container{min-height:0}.driver-app-shell #global-loading-overlay{position:absolute;inset:0;z-index:90}.driver-app-shell button{touch-action:manipulation}input,textarea,select{font-size:16px!important}";
    if (!style.parentElement) document.head.appendChild(style);

    fillNativeData(currentState);
    const page = currentState.screen || "login";
    if (page === "login" || page === "tripcode" || page === "home"
      || page === "suratjalan" || page === "epod" || page === "help") {
      nativeSwitchScreen(page);
    }
    const screenContainer = byId("screen-container");
    if (screenContainer) screenContainer.dataset.appReady = "true";
    const overlay = byId("global-loading-overlay");
    if (overlay) {
      overlay.classList.toggle("hidden", !currentState.loading);
      const title = overlay.querySelector("h3");
      if (title && currentState.loadingMessage) title.textContent = currentState.loadingMessage;
    }
    if (currentState.error) window.showNativeError(currentState.error, page);
    if (currentState.tripError) window.showNativeError(currentState.tripError, "tripcode");
    scheduleNativeMapBounds();
  };

  window.addEventListener("resize", scheduleNativeMapBounds, { passive: true });
  const mapScrollContainer = byId("screen-container");
  if (mapScrollContainer) mapScrollContainer.addEventListener("scroll", scheduleNativeMapBounds, { passive: true });
  const mapOverlayObserver = new MutationObserver(scheduleNativeMapBounds);
  ["global-loading-overlay", "modal-sos", "modal-logout", "modal-change-trip", "modal-forgot-password"]
    .forEach((id) => {
      const overlay = byId(id);
      if (overlay) mapOverlayObserver.observe(overlay, { attributes: true, attributeFilter: ["class"] });
    });
  if (window.visualViewport) {
    window.visualViewport.addEventListener("resize", scheduleNativeMapBounds, { passive: true });
    window.visualViewport.addEventListener("scroll", scheduleNativeMapBounds, { passive: true });
  }

  window.showNativeError = function (message, screen) {
    const target = screen || (currentState && currentState.screen) || "home";
    if (target === "login") {
      setText("btn-login-text", "Masuk ke Aplikasi");
      setText("login-error-text", message);
      const box = byId("login-error-box");
      if (box) box.classList.remove("hidden");
    } else if (target === "tripcode") {
      setText("tripcode-error-text", message);
      const box = byId("tripcode-error-box");
      if (box) box.classList.remove("hidden");
    } else {
      window.showToast(message, "error");
    }
  };

  window.handleLogin = function () {
    const email = (byId("login-email") || {}).value || "";
    const password = (byId("login-password") || {}).value || "";
    if (!email.trim() || !password) {
      window.showNativeError("Email dan kata sandi wajib diisi.", "login");
      return;
    }
    setText("btn-login-text", "Memverifikasi akun...");
    if (window.Artalog) window.Artalog.signIn(email.trim(), password);
  };

  window.restoreSession = function () {
    if (window.Artalog) window.Artalog.restoreSession();
  };

  window.handleOpenTrip = function () {
    const code = ((byId("input-trip-code") || {}).value || "").trim().toUpperCase();
    if (!code) {
      window.showNativeError("Masukkan kode Trip yang diberikan Admin.", "tripcode");
      return;
    }
    if (window.Artalog) window.Artalog.claimTrip(code);
  };

  window.confirmLogout = function () {
    window.closeModal("modal-logout");
    if (window.Artalog) window.Artalog.logout();
  };

  window.toggleGpsTracking = function () {
    if (window.Artalog) window.Artalog.toggleGps();
  };

  window.grantGpsPermission = function () {
    if (window.Artalog) window.Artalog.requestGpsPermission();
  };

  window.retryConnection = function () {
    if (window.Artalog) {
      if (currentState && currentState.shipment) window.Artalog.refresh();
      else window.Artalog.restoreSession();
    }
  };

  window.refreshGpsStatus = function () {
    if (!window.Artalog) return;
    window.Artalog.refresh();
    window.showToast(
      currentState && currentState.trackingEnabled
        ? "Meminta posisi GPS terbaru dan memperbarui data Trip."
        : "Memperbarui data Trip. Aktifkan GPS untuk mengirim posisi.",
      "info"
    );
  };

  window.openRouteNavigation = function () {
    if (window.Artalog) window.Artalog.openNavigationRoute();
  };

  window.advanceCheckpoint = function () {
    if (window.Artalog) window.Artalog.checkpoint();
  };

  window.simulatePhotoUpload = function () {
    if (window.Artalog) window.Artalog.choosePhoto();
  };

  window.submitEpod = function () {
    const canvas = byId("signature-canvas");
    const payload = {
      receiverName: (byId("epod-receiver-name") || {}).value || "",
      receiverRole: (byId("epod-receiver-role") || {}).value || "",
      condition: (document.querySelector('input[name="cargo_condition"]:checked') || {}).value || "Lengkap & Baik",
      notes: (byId("epod-notes") || {}).value || "",
      photoDataUrl: window.nativePhotoData || "",
      signatureDataUrl: window.signaturePresent && canvas ? canvas.toDataURL("image/png") : ""
    };
    if (window.Artalog) window.Artalog.submitEpod(JSON.stringify(payload));
  };

  window.submitIncidentReport = function () {
    const category = (byId("report-type") || {}).value || "";
    const note = (byId("report-desc") || {}).value || "";
    if (window.Artalog) window.Artalog.report(category, note);
  };

  window.triggerEmergencySos = function () {
    window.closeModal("modal-sos");
    if (window.Artalog) window.Artalog.sendSos();
  };

  window.contactWhatsAppDispatch = function () {
    if (window.Artalog) window.Artalog.openWhatsApp();
  };

  window.openModal = function (id) {
    if (id === "modal-forgot-password") {
      if (window.Artalog) window.Artalog.resetPassword();
      return;
    }
    const modal = byId(id);
    if (modal) modal.classList.remove("hidden");
    scheduleNativeMapBounds();
  };

  window.copyText = function (value, message) {
    const normalizedMessage = message || "Data";
    let text = value;
    if (normalizedMessage.toLowerCase().includes("do")) {
      text = currentState && currentState.shipment && currentState.shipment.doNumber
        ? currentState.shipment.doNumber
        : value;
    } else if (normalizedMessage.toLowerCase().includes("telepon")) {
      text = currentState && currentState.shipment && currentState.shipment.clientPhone
        ? currentState.shipment.clientPhone
        : value;
    }
    const label = normalizedMessage.replace(/\s+disalin$/i, "");
    if (window.Artalog) window.Artalog.copy(label, text);
  };

  window.setNativePhoto = function (dataUrl) {
    window.nativePhotoData = dataUrl || "";
    const preview = byId("epod-photo-preview");
    if (!preview) return;
    while (preview.firstChild) preview.removeChild(preview.firstChild);
    if (!dataUrl) {
      preview.classList.add("hidden");
      return;
    }
    preview.classList.remove("hidden");
    const image = document.createElement("img");
    image.src = dataUrl;
    image.alt = "Foto bukti bongkar";
    image.className = "w-full h-36 object-cover";
    preview.appendChild(image);
    const label = document.createElement("div");
    label.className = "bg-slate-900/90 text-white px-3 py-1.5 text-[11px]";
    label.textContent = "Foto bukti bongkar tersimpan di perangkat";
    preview.appendChild(label);
  };

  const originalResizeSignatureCanvas = window.resizeSignatureCanvas;
  window.resizeSignatureCanvas = function () {
    const canvas = byId("signature-canvas");
    if (!canvas) return;
    const rect = canvas.getBoundingClientRect();
    if (rect.width <= 0) return;
    const previous = document.createElement("canvas");
    previous.width = canvas.width;
    previous.height = canvas.height;
    if (canvas.width && canvas.height) previous.getContext("2d").drawImage(canvas, 0, 0);
    canvas.width = rect.width;
    canvas.height = rect.height;
    const context = canvas.getContext("2d");
    if (previous.width && previous.height) context.drawImage(previous, 0, 0, canvas.width, canvas.height);
    signatureCanvas = canvas;
  };

  window.initSignaturePad = function () {
    const canvas = byId("signature-canvas");
    if (!canvas || canvas.dataset.nativeReady) return;
    canvas.dataset.nativeReady = "true";
    signatureCanvas = canvas;
    window.resizeSignatureCanvas();
    const position = (event) => {
      const rect = canvas.getBoundingClientRect();
      const touch = event.touches && event.touches.length ? event.touches[0] : event;
      return { x: touch.clientX - rect.left, y: touch.clientY - rect.top };
    };
    const start = (event) => {
      window.signatureDrawing = true;
      window.signaturePresent = true;
      const placeholder = byId("signature-placeholder");
      if (placeholder) placeholder.classList.add("hidden");
      const point = position(event);
      const context = canvas.getContext("2d");
      context.beginPath();
      context.moveTo(point.x, point.y);
    };
    const draw = (event) => {
      if (!window.signatureDrawing) return;
      event.preventDefault();
      const point = position(event);
      const context = canvas.getContext("2d");
      context.strokeStyle = "#0F2A4A";
      context.lineWidth = 2.6;
      context.lineCap = "round";
      context.lineJoin = "round";
      context.lineTo(point.x, point.y);
      context.stroke();
    };
    const end = () => { window.signatureDrawing = false; };
    canvas.addEventListener("mousedown", start);
    canvas.addEventListener("mousemove", draw);
    window.addEventListener("mouseup", end);
    canvas.addEventListener("touchstart", start, { passive: false });
    canvas.addEventListener("touchmove", draw, { passive: false });
    canvas.addEventListener("touchend", end);
    canvas.addEventListener("touchcancel", end);
  };

  window.clearSignaturePad = function () {
    const canvas = byId("signature-canvas");
    if (!canvas) return;
    const context = canvas.getContext("2d");
    context.clearRect(0, 0, canvas.width, canvas.height);
    window.signaturePresent = false;
    const placeholder = byId("signature-placeholder");
    if (placeholder) placeholder.classList.remove("hidden");
  };

  document.addEventListener("DOMContentLoaded", function () {
    const walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT);
    while (walker.nextNode()) {
      const parent = walker.currentNode.parentElement;
      if (parent && !["SCRIPT", "STYLE"].includes(parent.tagName)) {
        originalTextNodes.push({ node: walker.currentNode, value: walker.currentNode.nodeValue });
      }
    }
    const changeTripButton = document.querySelector("#modal-change-trip button:last-child");
    if (changeTripButton) {
      changeTripButton.onclick = function () {
        window.closeModal("modal-change-trip");
        if (window.Artalog) window.Artalog.changeTrip();
      };
    }
    const sosButton = document.querySelector("#modal-sos button:last-child");
    if (sosButton) sosButton.onclick = window.triggerEmergencySos;
    document.querySelectorAll("#screen-suratjalan button").forEach((button) => {
      if ((button.textContent || "").includes("Hubungi")) {
        button.onclick = function () {
          const number = currentState && currentState.shipment
            ? currentState.shipment.clientPhone || ""
            : "";
          if (window.Artalog) window.Artalog.dial(number);
        };
      }
    });
    ["epod-receiver-name", "epod-receiver-role", "epod-notes"].forEach((id) => {
      const field = byId(id);
      if (field) field.addEventListener("input", () => { field.dataset.userEdited = "true"; });
    });
    window.initSignaturePad();
  });

  window.onresize = function () {
    if (window.signaturePresent) window.resizeSignatureCanvas();
    else if (typeof originalResizeSignatureCanvas === "function") window.resizeSignatureCanvas();
  };

  window.onload = function () {
    window.initSignaturePad();
    if (window.Artalog) window.Artalog.pageReady();
  };
})();
