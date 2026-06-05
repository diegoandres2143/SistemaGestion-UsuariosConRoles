// const API_BASE = "http://localhost:9090/api";
const API_BASE = "https://sistemagestion-usuariosconroles-production.up.railway.app/api";

function setSessionUser(user) {
    sessionStorage.setItem("user", JSON.stringify(user));
}

function getSessionUser() {
    const userStr = sessionStorage.getItem("user");
    return userStr ? JSON.parse(userStr) : null;
}

function clearSession() {
    sessionStorage.removeItem("user");
}

function showAlert(message, type = "danger") {
    const existingAlert = document.querySelector(".custom-alert");
    if (existingAlert) existingAlert.remove();

    const alertDiv = document.createElement("div");
    alertDiv.className = `alert alert-${type} alert-dismissible fade show custom-alert position-fixed top-0 start-50 translate-middle-x mt-3`;
    alertDiv.style.zIndex = "9999";
    alertDiv.role = "alert";
    alertDiv.innerHTML = `
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
    `;
    document.body.prepend(alertDiv);
    setTimeout(() => alertDiv.remove(), 4000);
}

async function fetchAPI(endpoint, options = {}) {
    try {
        const response = await fetch(`${API_BASE}${endpoint}`, {
            headers: { "Content-Type": "application/json", ...options.headers },
            ...options
        });

        // Leer el cuerpo una sola vez como texto
        const bodyText = await response.text();

        if (!response.ok) {
            let errorMsg = `Error ${response.status}`;
            // Intentar parsear como JSON para extraer el mensaje de error
            try {
                const errorBody = JSON.parse(bodyText);
                errorMsg = errorBody.error || errorBody.message || JSON.stringify(errorBody);
            } catch (e) {
                // Si no es JSON, usar el texto plano si existe
                if (bodyText && bodyText.trim()) errorMsg = bodyText;
            }
            throw new Error(errorMsg);
        }

        // Para respuestas 204 No Content
        if (response.status === 204) return true;

        // Si hay contenido, intentar parsear JSON, si no, devolver texto plano
        if (bodyText && bodyText.trim()) {
            try {
                return JSON.parse(bodyText);
            } catch (e) {
                return bodyText;
            }
        }

        return null;
    } catch (error) {
        console.error("Fetch error:", error);
        // Lanzamos el error para que cada llamada decida si mostrar alerta o no
        throw error;
    }
}