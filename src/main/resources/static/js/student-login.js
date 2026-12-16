const container = document.getElementById('container');
const registerBtn = document.getElementById('register');
const loginBtn = document.getElementById('login');

if (registerBtn) {
    registerBtn.addEventListener('click', () => {
        container.classList.add("active");
    });
}

if (loginBtn) {
    loginBtn.addEventListener('click', () => {
        container.classList.remove("active");
    });
}

async function login(event) {
    event.preventDefault();
    const errorEl = document.getElementById("loginError");
    if (errorEl) errorEl.textContent = "";

    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;

    try {
        const data = await apiFetch("/api/auth/login", {
            method: "POST",
            body: JSON.stringify({ email, password })
        });
        setLoggedUser(data.user);
        window.location.href = data.redirectUrl || "/pages/dashboard.html";
    } catch (err) {
        if (errorEl) {
            errorEl.textContent = err.message;
        } else {
            alert(err.message);
        }
    }
}

async function registerStudent(event) {
    event.preventDefault();
    const errorEl = document.getElementById("registerError");
    if (errorEl) errorEl.textContent = "";

    const payload = {
        fullName: document.getElementById("regFullName").value.trim(),
        email: document.getElementById("regEmail").value.trim(),
        password: document.getElementById("regPassword").value,
        phone: document.getElementById("regPhone").value.trim(),
        rollNumber: document.getElementById("regRollNumber").value.trim(),
        course: document.getElementById("regCourse").value.trim(),
        branch: document.getElementById("regBranch").value.trim(),
        semester: document.getElementById("regSemester").value.trim()
    };

    try {
        const data = await apiFetch("/api/auth/register", {
            method: "POST",
            body: JSON.stringify(payload)
        });
        setLoggedUser(data.user);
        window.location.href = data.redirectUrl || "/pages/dashboard.html";
    } catch (err) {
        if (errorEl) {
            errorEl.textContent = err.message;
        } else {
            alert(err.message);
        }
    }
}
