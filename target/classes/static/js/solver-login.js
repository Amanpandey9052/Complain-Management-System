const container = document.getElementById('container');
const registerBtn = document.getElementById('register');
const loginBtn = document.getElementById('login');

if (registerBtn && container) {
    registerBtn.addEventListener('click', () => {
        container.classList.add("active");
    });
}

if (loginBtn && container) {
    loginBtn.addEventListener('click', () => {
        container.classList.remove("active");
    });
}

function solverRegisterNotice(event) {
    event.preventDefault();
    alert("Solver accounts cannot be self-registered. Please contact the Campus Admin to create your staff account.");
    if (container) container.classList.remove("active");
}

async function solverLogin(event) {
    event.preventDefault();
    const errorEl = document.getElementById("solverLoginError");
    if (errorEl) errorEl.textContent = "";

    const email = document.getElementById("loginEmail").value.trim();
    const password = document.getElementById("loginPassword").value;

    try {
        const data = await apiFetch("/api/auth/login", {
            method: "POST",
            body: JSON.stringify({ email, password })
        });
        setLoggedUser(data.user);
        window.location.href = data.redirectUrl || "/pages/solver-dashboard.html";
    } catch (err) {
        if (errorEl) {
            errorEl.textContent = err.message;
        } else {
            alert(err.message);
        }
    }
}
