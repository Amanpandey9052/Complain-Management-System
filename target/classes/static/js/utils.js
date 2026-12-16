// Shared session, API, and UI helper utilities

function getLoggedUser() {
  try {
    return JSON.parse(localStorage.getItem("loggedUser"));
  } catch (e) {
    return null;
  }
}

function setLoggedUser(user) {
  if (user) {
    localStorage.setItem("loggedUser", JSON.stringify(user));
  } else {
    localStorage.removeItem("loggedUser");
  }
}

async function apiFetch(url, options = {}) {
  const config = {
    credentials: "include",
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {})
    },
    ...options
  };

  const response = await fetch(url, config);
  const contentType = response.headers.get("content-type") || "";
  const data = contentType.includes("application/json")
    ? await response.json()
    : await response.text();

  if (!response.ok) {
    const message = (data && data.message) ? data.message : `Request failed (${response.status})`;
    const error = new Error(message);
    error.status = response.status;
    error.data = data;
    throw error;
  }

  return data;
}

async function ensureAuthenticated(expectedRole, loginPage) {
  try {
    const res = await apiFetch("/api/auth/me", { method: "GET" });
    if (!res || !res.authenticated || !res.user) {
      setLoggedUser(null);
      window.location.href = loginPage;
      return null;
    }

    setLoggedUser(res.user);

    if (expectedRole && res.user.role !== expectedRole) {
      window.location.href = res.redirectUrl || loginPage;
      return null;
    }

    return res.user;
  } catch (err) {
    setLoggedUser(null);
    window.location.href = loginPage;
    return null;
  }
}

async function logout(redirectTarget = "/pages/index.html") {
  try {
    await apiFetch("/api/auth/logout", { method: "POST" });
  } catch (e) {
    // Ignore errors during logout cleanup
  }
  localStorage.removeItem("loggedUser");
  window.location.href = redirectTarget;
}

function escapeHtml(value) {
  if (value === null || value === undefined) return "";
  return String(value)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function formatDateTime(isoString) {
  if (!isoString) return "N/A";
  const d = new Date(isoString);
  return isNaN(d.getTime()) ? isoString : d.toLocaleString();
}
