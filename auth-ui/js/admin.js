const user = getSessionUser();
if (!user || user.userType !== "ADMIN") {
    window.location.href = "dashboard.html";
}

let currentUsers = [];
let currentEditUserId = null;
let currentDeleteUserId = null;

const tbody = document.getElementById("adminUsersTableBody");
const searchInput = document.getElementById("searchInput");
const roleFilter = document.getElementById("roleFilter");
const refreshBtn = document.getElementById("refreshBtn");

async function loadUsers() {
    try {
        const users = await fetchAPI("/admin/users");
        currentUsers = users;
        updateStats(users);
        renderTable(users);
    } catch (error) {
        showAlert("Error al cargar usuarios: " + error.message, "danger");
    }
}

function updateStats(users) {
    document.getElementById("totalUsersCount").innerText = users.length;
    const active = users.filter(u => u.enabled === true).length;
    document.getElementById("activeUsersCount").innerText = active;
    const admins = users.filter(u => u.userType === "ADMIN").length;
    document.getElementById("adminUsersCount").innerText = admins;
}

function renderTable(users) {
    if (!tbody) return;
    tbody.innerHTML = "";
    
    users.forEach(u => {
        const row = document.createElement("tr");
        
        const nameCell = document.createElement("td");
        nameCell.innerHTML = `<div class="admin-user-name">${escapeHtml(u.username)}</div><div class="admin-user-meta">ID ${u.cedula}</div>`;
        
        const emailCell = document.createElement("td");
        emailCell.innerText = u.email;
        
        const roleCell = document.createElement("td");
        roleCell.innerHTML = u.userType === "ADMIN" 
            ? '<span class="admin-role-badge admin-role-admin">Admin</span>' 
            : '<span class="admin-role-badge admin-role-user">Usuario</span>';
        
        const statusCell = document.createElement("td");
        statusCell.innerHTML = u.enabled 
            ? '<span class="admin-status-pill admin-status-active">Activo</span>' 
            : '<span class="admin-status-pill admin-status-suspended">Suspendido</span>';
        
        const actionsCell = document.createElement("td");
        actionsCell.className = "text-end";
        
        const editBtn = document.createElement("button");
        editBtn.type = "button";
        editBtn.className = "btn btn-outline-dark admin-table-button me-2";
        editBtn.innerText = "Editar";
        editBtn.addEventListener("click", () => openEditModal(u));
        
        const deleteBtn = document.createElement("button");
        deleteBtn.type = "button";
        deleteBtn.className = "btn btn-outline-danger admin-table-button";
        deleteBtn.innerText = "Eliminar";
        if (u.cedula === user.cedula) {
            deleteBtn.disabled = true;
            deleteBtn.title = "No puede eliminarse a sí mismo";
        } else {
            deleteBtn.addEventListener("click", () => openDeleteModal(u));
        }
        
        actionsCell.appendChild(editBtn);
        actionsCell.appendChild(deleteBtn);
        
        row.appendChild(nameCell);
        row.appendChild(emailCell);
        row.appendChild(roleCell);
        row.appendChild(statusCell);
        row.appendChild(actionsCell);
        tbody.appendChild(row);
    });
}

function escapeHtml(str) {
    return str.replace(/[&<>]/g, function(m) {
        if (m === '&') return '&amp;';
        if (m === '<') return '&lt;';
        if (m === '>') return '&gt;';
        return m;
    });
}

function filterAndRender() {
    const query = searchInput.value.toLowerCase();
    const role = roleFilter.value;
    let filtered = currentUsers;
    if (query) {
        filtered = filtered.filter(u => 
            u.username.toLowerCase().includes(query) || 
            u.email.toLowerCase().includes(query)
        );
    }
    if (role !== "all") {
        filtered = filtered.filter(u => u.userType === role);
    }
    renderTable(filtered);
}

searchInput.addEventListener("input", filterAndRender);
roleFilter.addEventListener("change", filterAndRender);
refreshBtn.addEventListener("click", () => loadUsers());

// ---------- CREAR USUARIO ----------
const createModal = document.getElementById("createUserModal");
const createName = document.getElementById("createName");
const createEmail = document.getElementById("createEmail");
const createPassword = document.getElementById("createPassword");
const createRole = document.getElementById("createRole");
const createSaveBtn = createModal ? createModal.querySelector(".admin-save-button") : null;

if (createSaveBtn) {
    createSaveBtn.addEventListener("click", async () => {
        const cedula = Date.now();
        const username = createName.value.trim();
        const email = createEmail.value.trim();
        const password = createPassword.value;
        const userType = createRole.value;   // ← CORREGIDO
        
        if (!username || !email || !password) {
            showAlert("Complete todos los campos", "warning");
            return;
        }
        
        try {
            await fetchAPI("/admin/users", {
                method: "POST",
                body: JSON.stringify({ cedula, username, email, password, userType })
            });
            showAlert("Usuario creado exitosamente", "success");
            const modal = bootstrap.Modal.getInstance(createModal);
            modal.hide();
            createName.value = "";
            createEmail.value = "";
            createPassword.value = "";
            createRole.value = "CLIENT";     // ← CORREGIDO
            await loadUsers();
        } catch (error) {
            showAlert("Error al crear usuario: " + error.message, "danger");
        }
    });
}

// ---------- EDITAR USUARIO (incluye estado) ----------
const editModal = document.getElementById("editUserModal");
const editName = document.getElementById("editName");
const editEmail = document.getElementById("editEmail");
const editRole = document.getElementById("editRole");
const editStatus = document.getElementById("editStatus");
const editSaveBtn = editModal ? editModal.querySelector(".admin-save-button") : null;

function openEditModal(userData) {
    currentEditUserId = userData.cedula;
    editName.value = userData.username;
    editEmail.value = userData.email;
    editRole.value = userData.userType;          // ← CORREGIDO
    editStatus.value = userData.enabled ? "Activo" : "suspended";
    const modal = new bootstrap.Modal(editModal);
    modal.show();
}

if (editSaveBtn) {
    editSaveBtn.addEventListener("click", async () => {
        const username = editName.value.trim();
        const email = editEmail.value.trim();
        const userType = editRole.value;         // ← CORREGIDO
        const enabled = editStatus.value === "Activo";
        
        if (!username || !email) {
            showAlert("Nombre y correo son obligatorios", "warning");
            return;
        }
        
        const newPassword = prompt("Ingrese la nueva contraseña para el usuario (si no desea cambiarla, escriba la actual):");
        if (!newPassword) {
            showAlert("Debe proporcionar una contraseña", "warning");
            return;
        }
        
        try {
            const updateData = {
                username, email,
                password: newPassword,
                userType, enabled
            };
            await fetchAPI(`/admin/users/${currentEditUserId}`, {
                method: "PUT",
                body: JSON.stringify(updateData)
            });
            showAlert("Usuario actualizado correctamente", "success");
            const modal = bootstrap.Modal.getInstance(editModal);
            modal.hide();
            await loadUsers();
        } catch (error) {
            showAlert("Error al actualizar: " + error.message, "danger");
        }
    });
}

// ---------- ELIMINAR USUARIO ----------
const deleteModal = document.getElementById("deleteUserModal");
const confirmDeleteBtn = deleteModal ? deleteModal.querySelector(".admin-delete-button") : null;

function openDeleteModal(userData) {
    currentDeleteUserId = userData.cedula;
    const modal = new bootstrap.Modal(deleteModal);
    modal.show();
}

if (confirmDeleteBtn) {
    confirmDeleteBtn.addEventListener("click", async () => {
        if (currentDeleteUserId === user.cedula) {
            showAlert("No puede eliminar su propia cuenta", "warning");
            return;
        }
        try {
            await fetchAPI(`/admin/users/${currentDeleteUserId}?adminCedula=${user.cedula}`, {
                method: "DELETE"
            });
            showAlert("Usuario eliminado", "success");
            const modal = bootstrap.Modal.getInstance(deleteModal);
            modal.hide();
            await loadUsers();
        } catch (error) {
            showAlert("Error al eliminar: " + error.message, "danger");
        }
    });
}

// Cerrar sesión
const logoutAdminBtn = document.querySelector(".admin-logout-button");
if (logoutAdminBtn) {
    logoutAdminBtn.addEventListener("click", (e) => {
        e.preventDefault();
        clearSession();
        window.location.href = "login.html";
    });
}

loadUsers();