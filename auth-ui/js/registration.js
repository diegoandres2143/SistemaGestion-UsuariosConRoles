document.getElementById("registerForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    
    const nombre = document.getElementById("name").value.trim();
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;
    const confirmPassword = document.getElementById("confirmPassword").value;
    
    if (!nombre || !email || !password || !confirmPassword) {
        showAlert("Todos los campos son obligatorios", "warning");
        return;
    }
    
    if (password !== confirmPassword) {
        showAlert("Las contraseñas no coinciden", "warning");
        return;
    }
    
    if (password.length < 4) {
        showAlert("La contraseña debe tener al menos 4 caracteres", "warning");
        return;
    }
    
    const cedula = Date.now();
    
    try {
        await fetchAPI("/auth/register", {
            method: "POST",
            body: JSON.stringify({
                cedula,
                username: nombre,
                email,
                password,
                userType: "CLIENT"
            })
        });
        
        showAlert("Registro exitoso. Ya puede iniciar sesión.", "success");
        setTimeout(() => {
            window.location.href = "login.html";
        }, 2000);
        
    } catch (error) {
        // Intentar mostrar el mensaje específico del backend
        if (error.message.includes("Username already exist") ||
            error.message.includes("Email already exist") ||
            error.message.includes("Cedula already exist")) {
            showAlert("El usuario, correo o cédula ya están registrados", "danger");
        } else {
            showAlert("Error al registrar: " + error.message, "danger");
        }
    }
});