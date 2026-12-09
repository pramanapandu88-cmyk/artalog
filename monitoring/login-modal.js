import { requestPasswordReset, signIn } from "./auth.js";

const modal = document.getElementById("fleet-login-modal");
const form = document.getElementById("fleet-login-form");
const emailInput = document.getElementById("fleet-login-email");
const passwordInput = document.getElementById("fleet-login-password");
const passwordToggle = document.getElementById("fleet-login-password-toggle");
const submitButton = document.getElementById("fleet-login-submit");
const resetButton = document.getElementById("fleet-login-reset");
const statusElement = document.getElementById("fleet-login-status");
const languagePicker = document.getElementById("fleet-login-language");
const roleButtons = [...document.querySelectorAll(".fleet-role-option")];
const driverAppDownload = document.getElementById("fleet-driver-app-download");

const messages = {
  en: {
    checking: "Signing in…",
    showPassword: "Show",
    hidePassword: "Hide",
    showPasswordLabel: "Show password",
    hidePasswordLabel: "Hide password",
    emailRequired: "Enter your email address first.",
    resetSent: "If the account exists, a password reset link will be sent to that email.",
    roleMismatch: "This account does not match the selected access type.",
    invalidCredential: "Incorrect email or password.",
    invalidEmail: "Invalid email format.",
    tooManyRequests: "Too many attempts. Try again later.",
    network: "Connection failed. Check your network and try again.",
    signInFailed: "Sign-in failed.",
    resetFailed: "Could not send the password reset link."
  },
  id: {
    checking: "Memeriksa akun…",
    showPassword: "Tampilkan",
    hidePassword: "Sembunyikan",
    showPasswordLabel: "Tampilkan password",
    hidePasswordLabel: "Sembunyikan password",
    emailRequired: "Masukkan email akun terlebih dahulu.",
    resetSent: "Jika akun terdaftar, tautan reset password akan dikirim ke email tersebut.",
    roleMismatch: "Akun ini tidak sesuai dengan jenis akses yang dipilih.",
    invalidCredential: "Email atau password salah.",
    invalidEmail: "Format email tidak valid.",
    tooManyRequests: "Terlalu banyak percobaan. Coba kembali nanti.",
    network: "Koneksi gagal. Periksa jaringan lalu coba lagi.",
    signInFailed: "Login gagal.",
    resetFailed: "Tidak dapat mengirim tautan reset password."
  },
  ja: {
    checking: "ログイン中…",
    showPassword: "表示",
    hidePassword: "非表示",
    showPasswordLabel: "パスワードを表示",
    hidePasswordLabel: "パスワードを非表示",
    emailRequired: "先にメールアドレスを入力してください。",
    resetSent: "アカウントが登録されている場合、パスワード再設定リンクをメールで送信します。",
    roleMismatch: "選択したアクセス種別とアカウントの役割が一致しません。",
    invalidCredential: "メールアドレスまたはパスワードが違います。",
    invalidEmail: "メールアドレスの形式が正しくありません。",
    tooManyRequests: "試行回数が多すぎます。しばらくしてから再試行してください。",
    network: "接続に失敗しました。ネットワークを確認して再試行してください。",
    signInFailed: "ログインに失敗しました。",
    resetFailed: "パスワード再設定リンクを送信できません。"
  },
  zh: {
    checking: "正在登录…",
    showPassword: "显示",
    hidePassword: "隐藏",
    showPasswordLabel: "显示密码",
    hidePasswordLabel: "隐藏密码",
    emailRequired: "请先输入账号邮箱。",
    resetSent: "如果账号已注册，密码重置链接将发送至该邮箱。",
    roleMismatch: "账号角色与所选访问身份不匹配。",
    invalidCredential: "邮箱或密码错误。",
    invalidEmail: "邮箱格式无效。",
    tooManyRequests: "尝试次数过多，请稍后重试。",
    network: "连接失败，请检查网络后重试。",
    signInFailed: "登录失败。",
    resetFailed: "无法发送密码重置链接。"
  }
};

let selectedRole = "admin";
let activeStatusKey = "";
let previousOverflow = "";
let opener = null;

function currentLanguage() {
  try {
    const language = localStorage.getItem("artalog_lang");
    return messages[language] ? language : "en";
  } catch (error) {
    console.warn("Could not read the selected language:", error);
    return "en";
  }
}

function updatePasswordToggle() {
  const isVisible = passwordInput.type === "text";
  const languageMessages = messages[currentLanguage()];
  passwordToggle.textContent = languageMessages[isVisible ? "hidePassword" : "showPassword"];
  passwordToggle.setAttribute("aria-label", languageMessages[isVisible ? "hidePasswordLabel" : "showPasswordLabel"]);
  passwordToggle.setAttribute("aria-pressed", String(isVisible));
}

function setStatus(key, fallback = "") {
  activeStatusKey = key;
  statusElement.textContent = messages[currentLanguage()][key] || fallback;
  statusElement.classList.toggle("is-error", ["emailRequired", "roleMismatch", "invalidCredential", "invalidEmail", "tooManyRequests", "network", "signInFailed", "resetFailed"].includes(key));
}

function clearStatus() {
  activeStatusKey = "";
  statusElement.textContent = "";
  statusElement.classList.remove("is-error");
}

function selectRole(role) {
  selectedRole = role;
  if (driverAppDownload) driverAppDownload.hidden = role !== "driver";
  roleButtons.forEach((button) => {
    const selected = button.dataset.role === role;
    button.classList.toggle("is-selected", selected);
    button.setAttribute("aria-pressed", String(selected));
  });
  clearStatus();
}

function openModal(trigger) {
  const mobileMenu = trigger.closest("#mobile-menu");
  const operationalMenu = trigger.closest("[data-operational-menu-wrapper]");
  const operationalMenuTrigger = operationalMenu && operationalMenu.querySelector("[data-operational-menu-toggle]");
  opener = mobileMenu ? document.getElementById("mobile-menu-btn") : operationalMenuTrigger || trigger;
  if (mobileMenu) mobileMenu.classList.add("hidden");
  previousOverflow = document.body.style.overflow;
  modal.hidden = false;
  modal.setAttribute("aria-hidden", "false");
  document.body.style.overflow = "hidden";
  passwordInput.type = "password";
  updatePasswordToggle();
  clearStatus();
  window.requestAnimationFrame(() => emailInput.focus());
}

function closeModal() {
  modal.hidden = true;
  modal.setAttribute("aria-hidden", "true");
  document.body.style.overflow = previousOverflow;
  clearStatus();
  if (opener instanceof HTMLElement) opener.focus();
}

document.querySelectorAll("[data-fleet-login-open]").forEach((link) => {
  link.addEventListener("click", (event) => {
    if (event.button !== 0 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return;
    event.preventDefault();
    openModal(link);
  });
});

roleButtons.forEach((button) => {
  button.addEventListener("click", () => selectRole(button.dataset.role));
});

document.getElementById("fleet-login-close").addEventListener("click", closeModal);
passwordToggle.addEventListener("click", () => {
  passwordInput.type = passwordInput.type === "password" ? "text" : "password";
  updatePasswordToggle();
});
languagePicker.value = currentLanguage();
updatePasswordToggle();
languagePicker.addEventListener("change", () => {
  if (typeof window.setLanguage === "function") window.setLanguage(languagePicker.value);
});
modal.addEventListener("click", (event) => {
  if (event.target === modal) closeModal();
});

document.addEventListener("keydown", (event) => {
  if (modal.hidden) return;
  if (event.key === "Escape") {
    closeModal();
    return;
  }
  if (event.key !== "Tab") return;
  const focusable = [...modal.querySelectorAll("button:not(:disabled), input:not(:disabled), select:not(:disabled), a[href], [tabindex]:not([tabindex='-1'])")]
    .filter((element) => !element.closest("[hidden]"));
  if (!focusable.length) return;
  const first = focusable[0];
  const last = focusable[focusable.length - 1];
  if (event.shiftKey && document.activeElement === first) {
    event.preventDefault();
    last.focus();
  } else if (!event.shiftKey && document.activeElement === last) {
    event.preventDefault();
    first.focus();
  }
});

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  submitButton.disabled = true;
  setStatus("checking");
  try {
    const destination = await signIn(emailInput.value.trim(), passwordInput.value, selectedRole);
    const loginPage = new URL("./monitoring/login.html", window.location.href);
    window.location.assign(new URL(destination, loginPage).href);
  } catch (error) {
    console.error("Fleet Monitoring sign-in failed:", error);
    const codeMessages = {
      "auth/role-mismatch": "roleMismatch",
      "auth/invalid-credential": "invalidCredential",
      "auth/invalid-email": "invalidEmail",
      "auth/too-many-requests": "tooManyRequests",
      "auth/network-request-failed": "network"
    };
    const key = codeMessages[error.code] || "signInFailed";
    setStatus(key, error.message);
  } finally {
    submitButton.disabled = false;
  }
});

resetButton.addEventListener("click", async () => {
  const email = emailInput.value.trim();
  if (!email) {
    setStatus("emailRequired");
    emailInput.focus();
    return;
  }
  resetButton.disabled = true;
  try {
    await requestPasswordReset(email);
    setStatus("resetSent");
  } catch (error) {
    console.error("Fleet Monitoring password reset failed:", error);
    setStatus("resetFailed", error.message);
  } finally {
    resetButton.disabled = false;
  }
});

window.addEventListener("artalog-language-change", (event) => {
  languagePicker.value = event.detail.language;
  updatePasswordToggle();
  if (activeStatusKey) setStatus(activeStatusKey);
});
