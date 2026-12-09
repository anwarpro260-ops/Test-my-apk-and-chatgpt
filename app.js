import { initializeApp } from "https://www.gstatic.com/firebasejs/13.4.0/firebase-app.js";
import {
  getAuth,
  createUserWithEmailAndPassword,
  signInWithEmailAndPassword,
  updateProfile,
  signOut,
  onAuthStateChanged
} from "https://www.gstatic.com/firebasejs/13.4.0/firebase-auth.js";
import { firebaseConfig } from "./firebase-config.js";

const app = initializeApp(firebaseConfig);
const auth = getAuth(app);

const screens = ["welcome-screen", "signup-screen", "login-screen", "home-screen"];
const showScreen = (screenId) => {
  screens.forEach(id => document.getElementById(id).classList.toggle("hidden", id !== screenId));
};
const message = (id, text, success = false) => {
  const el = document.getElementById(id);
  el.textContent = text;
  el.classList.toggle("success", success);
};
const cleanUsername = (value) => value.trim().toLowerCase();
const usernameToEmail = (username) => `${cleanUsername(username)}@aether.one`;
const validUsername = (username) => /^[a-zA-Z0-9_.-]{3,20}$/.test(username);

document.getElementById("show-signup").addEventListener("click", () => showScreen("signup-screen"));
document.getElementById("show-login").addEventListener("click", () => showScreen("login-screen"));
document.getElementById("signup-to-login").addEventListener("click", () => showScreen("login-screen"));
document.getElementById("login-to-signup").addEventListener("click", () => showScreen("signup-screen"));
document.querySelectorAll("[data-back]").forEach(button => button.addEventListener("click", () => showScreen("welcome-screen")));

document.getElementById("signup-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  const username = form.username.value.trim();
  const password = form.password.value;
  const confirmPassword = form.confirmPassword.value;
  const submit = form.querySelector('button[type="submit"]');
  message("signup-message", "");

  if (!validUsername(username)) {
    message("signup-message", "Use 3–20 characters: letters, numbers, dots, underscores or hyphens.");
    return;
  }
  if (password.length < 6) {
    message("signup-message", "Password must contain at least 6 characters.");
    return;
  }
  if (password !== confirmPassword) {
    message("signup-message", "The two passwords do not match.");
    return;
  }

  submit.disabled = true;
  submit.textContent = "Creating account...";
  try {
    const credential = await createUserWithEmailAndPassword(auth, usernameToEmail(username), password);
    await updateProfile(credential.user, { displayName: username });
    await signOut(auth);
    form.reset();
    document.getElementById("login-username").value = username;
    message("login-message", "Account created. Log in with your username and password.", true);
    showScreen("login-screen");
  } catch (error) {
    const text = error.code === "auth/email-already-in-use"
      ? "This username is already taken. Choose another one."
      : error.code === "auth/weak-password"
        ? "Choose a stronger password."
        : error.code === "auth/operation-not-allowed"
          ? "Email/Password sign-in is not enabled in Firebase Authentication."
          : error.code === "auth/invalid-api-key"
            ? "Firebase API key is missing or incorrect. Check firebase-config.js."
            : error.message;
    message("signup-message", text);
  } finally {
    submit.disabled = false;
    submit.textContent = "Create Account";
  }
});

document.getElementById("login-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  const username = form.username.value.trim();
  const password = form.password.value;
  const submit = form.querySelector('button[type="submit"]');
  message("login-message", "");

  if (!validUsername(username)) {
    message("login-message", "Enter a valid username.");
    return;
  }
  submit.disabled = true;
  submit.textContent = "Logging in...";
  try {
    await signInWithEmailAndPassword(auth, usernameToEmail(username), password);
  } catch (error) {
    const text = error.code === "auth/invalid-credential" || error.code === "auth/wrong-password" || error.code === "auth/user-not-found"
      ? "Username or password is incorrect."
      : error.code === "auth/operation-not-allowed"
        ? "Email/Password sign-in is not enabled in Firebase Authentication."
        : error.message;
    message("login-message", text);
  } finally {
    submit.disabled = false;
    submit.textContent = "Log In";
  }
});

document.getElementById("logout-button").addEventListener("click", async () => {
  await signOut(auth);
  showScreen("welcome-screen");
});

onAuthStateChanged(auth, (user) => {
  if (user) {
    document.getElementById("home-username").textContent = user.displayName || "Member";
    showScreen("home-screen");
  } else if (document.getElementById("home-screen").classList.contains("hidden") === false) {
    showScreen("welcome-screen");
  }
});

if (firebaseConfig.apiKey === "YOUR_FIREBASE_WEB_API_KEY") {
  message("signup-message", "Setup needed: add your Firebase Web API key in firebase-config.js.");
}