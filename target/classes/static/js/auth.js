function login(event) {
  event.preventDefault();
  console.log("Login triggered");
  
  const email = document.getElementById("email").value;
  const password = document.getElementById("password").value;

  const user = users.find(
    u => u.email === email && u.password === password
  );

  if (user) {
    localStorage.setItem("loggedUser", JSON.stringify(user));

    // role-based redirect
    if (user.role === "admin") {
      window.location.href = "../pages/admin-dashboard.html";
    } else if (user.role === "solver") {
      window.location.href = "../pages/solver-dashboard.html";
    } else {
      window.location.href = "../pages/dashboard.html";
    }

  } else {
    alert("Invalid Credentials");
  }
}