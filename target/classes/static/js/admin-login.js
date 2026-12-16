function adminRegisterNotice(event) {
    event.preventDefault();
    const containerEl = document.getElementById("container");
    if (containerEl) containerEl.classList.remove("active");
}

async function adminLogin(event) {
    event.preventDefault();
    const errorEl = document.getElementById("adminLoginError");
    if (errorEl) errorEl.textContent = "";

    const email = document.getElementById("adminEmail").value.trim();
    const password = document.getElementById("adminPassword").value;

    try {
        const data = await apiFetch("/api/auth/login", {
            method: "POST",
            body: JSON.stringify({ email, password })
        });
        setLoggedUser(data.user);
        window.location.href = data.redirectUrl || "/pages/admin-dashboard.html";
    } catch (err) {
        if (errorEl) {
            errorEl.textContent = err.message;
        } else {
            alert(err.message);
        }
    }
}
