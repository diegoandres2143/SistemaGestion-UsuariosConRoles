document.getElementById("loginForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;
    if (!email || !password) {
        showAlert("Complete ambos campos", "warning");
        return;
    }
    try {
        const user = await fetchAPI("/auth/login", {
            method: "POST",
            body: JSON.stringify({ email, password })
        });
        if (user && user.cedula) {
            setSessionUser(user);
            window.location.href = user.userType === "ADMIN" ? "admin.html" : "dashboard.html";
        } else {
            showAlert("Credenciales incorrectas", "danger");
        }
    } catch (error) {
        showAlert("Error: " + error.message, "danger");
    }
});