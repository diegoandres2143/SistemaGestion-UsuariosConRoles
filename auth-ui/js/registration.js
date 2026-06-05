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
        // El backend puede devolver true, un objeto o simplemente un 201.
        // Como fetchAPI lanza error si no es 2xx, podemos asumir éxito si no hay excepción.
        await fetchAPI("/auth/register", {
            method: "POST",
            body: JSON.stringify({
                cedula: cedula,
                username: nombre,
                email: email,
                password: password
            })
        });
        
        showAlert("Registro exitoso. Ya puede iniciar sesión.", "success");
        setTimeout(() => {
            window.location.href = "login.html";
        }, 2000);
        
    } catch (error) {
        if (error.message.includes("already exist") || error.message.includes("duplicate")) {
            showAlert("El usuario, correo o cédula ya están registrados", "danger");
        } else {
            showAlert("Error al registrar: " + error.message, "danger");
        }
    }
});