const user = getSessionUser();
if (!user) window.location.href = "login.html";

// Mostrar datos
document.getElementById("dashboardUserName").innerHTML = `Bienvenido, ${user.username}`;
document.getElementById("profileNameDisplay").innerText = user.username;
document.getElementById("profileEmailDisplay").innerText = user.email;
document.getElementById("profileRoleDisplay").innerText = user.userType === "ADMIN" ? "Administrador" : "Usuario";
document.getElementById("accountStatusText").innerText = user.enabled ? "Activa" : "Suspendida";

const statusBadge = document.getElementById("accountStatusBadge");
if (statusBadge) {
    statusBadge.innerText = user.enabled ? "Activa" : "Suspendida";
    statusBadge.className = user.enabled ? "badge bg-success" : "badge bg-danger";
}

document.getElementById("registerDate").innerText = "No disponible";
document.getElementById("lastAccess").innerText = new Date().toLocaleString();

// Modal
const profileNameInput = document.getElementById("profileName");
const profileEmailInput = document.getElementById("profileEmail");
if (profileNameInput && profileEmailInput) {
    profileNameInput.value = user.username;
    profileEmailInput.value = user.email;
}

// Actualizar perfil
const saveProfileBtn = document.querySelector("#profileModal .dashboard-save-button");
if (saveProfileBtn) {
    saveProfileBtn.addEventListener("click", async () => {
        const newName = profileNameInput.value.trim();
        const newEmail = profileEmailInput.value.trim();
        const newPassword = document.getElementById("profilePassword").value;
        
        if (!newName || !newEmail) {
            showAlert("Nombre y correo son obligatorios", "warning");
            return;
        }
        
        if (!newPassword) {
            showAlert("Debe ingresar su contraseña actual en el campo 'Nueva contraseña' para confirmar los cambios", "warning");
            return;
        }
        
        try {
            await fetchAPI(`/auth/${user.cedula}`, {
                method: "PUT",
                body: JSON.stringify({
                    username: newName,
                    email: newEmail,
                    password: newPassword
                    // No se envía userType porque el usuario normal no puede cambiar su rol
                })
            });
            
            user.username = newName;
            user.email = newEmail;
            setSessionUser(user);
            showAlert("Perfil actualizado correctamente", "success");
            setTimeout(() => location.reload(), 1500);
        } catch (error) {
            showAlert("Error al actualizar: " + error.message, "danger");
        }
    });
}

// Deshabilitar cuenta
const deleteAccountBtn = document.querySelector(".dashboard-action-button.btn-outline-danger");
if (deleteAccountBtn) {
    deleteAccountBtn.addEventListener("click", async () => {
        if (confirm("¿Estás seguro de que deseas deshabilitar tu cuenta? Podrás volver a activarla solo con ayuda de un administrador.")) {
            try {
                await fetchAPI(`/auth/${user.cedula}/disable`, { method: "POST" });
                clearSession();
                showAlert("Cuenta deshabilitada. Serás redirigido al login.", "info");
                setTimeout(() => window.location.href = "login.html", 2000);
            } catch (error) {
                showAlert("Error al deshabilitar: " + error.message, "danger");
            }
        }
    });
}

// Cerrar sesión
const logoutBtn = document.querySelector(".dashboard-logout-button");
if (logoutBtn) {
    logoutBtn.addEventListener("click", (e) => {
        e.preventDefault();
        clearSession();
        window.location.href = "login.html";
    });
}