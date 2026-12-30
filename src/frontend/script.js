const API = {
    customers: "http://localhost:8080/api/customers",
    vehicles: "http://localhost:8080/api/vehicles",
    purchases: "http://localhost:8080/api/purchases",
    payments: "http://localhost:8080/api/payments",
    users: "http://localhost:8080/api/users",
    activityLogs: "http://localhost:8080/api/activity-logs",
    announcements: "http://localhost:8080/api/announcements"
};

// =================================
// AUTHENTICATION & SESSION
// =================================

let sessionToken = sessionStorage.getItem("veltrixToken");
let loggedInUser = null;

function showLogin() {
    sessionToken = null;
    loggedInUser = null;

    sessionStorage.removeItem("veltrixToken");

    document.getElementById("loginScreen").style.display = "grid";
    document.getElementById("appContainer").style.display = "none";

    const error = document.getElementById("loginError");
    if (error) error.textContent = "";

    const password = document.getElementById("loginPassword");
    if (password) password.value = "";
}


function showAdminDashboard(user) {
    loggedInUser = user;

const customerToolbar = document.getElementById("customerManagementToolbar");
const customerForm = document.getElementById("customerManagementForm");

if (customerToolbar) {
    customerToolbar.style.display =
        String(user.role || "").toLowerCase() === "customer"
            ? "none"
            : "";
}

if (customerForm) {
    customerForm.style.display =
        String(user.role || "").toLowerCase() === "customer"
            ? "none"
            : "";
}


const vehicleFormPanel = document.querySelector(".vehicle-form-panel");

if (vehicleFormPanel) {
    const role = String(user.role || "").trim().toLowerCase();

    vehicleFormPanel.style.display =
        role === "admin" || role === "manager" ? "" : "none";
}


    document.getElementById("loginScreen").style.display = "none";
    document.getElementById("appContainer").style.display = "block";

    document.getElementById("profileName").textContent =
        user.name || user.username || "User";

    document.getElementById("profileRole").textContent =
        user.role || "Unknown Role";

    // Apply navigation permissions according to the user's role
    document.querySelectorAll(".nav-link").forEach(link => {
        const allowedRoles = (link.dataset.roles || "")
            .split(",")
            .map(role => role.trim().toLowerCase());

        const userRole = String(user.role || "").trim().toLowerCase();

        link.style.display = allowedRoles.includes(userRole)
            ? ""
            : "none";
    });

    // Open the first section available to this role
    const firstAllowedLink = document.querySelector(
        `.nav-link[data-roles]`
    );

    if (firstAllowedLink) {
        const allowedRoles = firstAllowedLink.dataset.roles
            .split(",")
            .map(role => role.trim().toLowerCase());

        if (!allowedRoles.includes(String(user.role || "").toLowerCase())) {
            const nextLink = [...document.querySelectorAll(".nav-link")]
                .find(link =>
                    link.style.display !== "none"
                );

            if (nextLink) {
                showSection(nextLink.dataset.section);
            }
        }
    }
}


async function authFetch(url, options = {}) {
    if (!sessionToken) {
        showLogin();
        throw new Error("Session token missing. Please login again.");
    }

    const headers = {
        ...(options.headers || {}),
        "X-Session-Token": sessionToken
    };

    const response = await fetch(url, {
        ...options,
        headers
    });

    if (response.status === 401) {
        showLogin();
        throw new Error("Session expired. Please login again.");
    }

    if (response.status === 403) {
        throw new Error("You do not have permission to perform this action.");
    }

    return response;
}

// =================================
// ADMIN LOGIN
// =================================

document.getElementById("loginForm").addEventListener(
    "submit",
    async function(event) {
        event.preventDefault();

        const usernameOrEmail =
            document.getElementById("loginUsername").value.trim();

        const password =
            document.getElementById("loginPassword").value;

        const errorMessage =
            document.getElementById("loginError");

        const loginButton =
            document.getElementById("loginButton");

        errorMessage.textContent = "";
        loginButton.disabled = true;
        loginButton.textContent = "AUTHENTICATING...";

        let newToken = null;

        try {
            const response = await fetch(`${API.users}/login`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    usernameOrEmail,
                    password
                })
            });

            let result;

            try {
                result = await response.json();
            } catch {
                throw new Error("Server returned an invalid login response.");
            }

            if (!response.ok) {
                throw new Error(
                    result.message || "Invalid username or password."
                );
            }

            if (!result.token || !result.user) {
                throw new Error(
                    "Login response is missing the token or user details."
                );
            }

            newToken = result.token;
            sessionToken = result.token;

            sessionStorage.setItem(
                "veltrixToken",
                sessionToken
            );

            showAdminDashboard(result.user);

            await loadDashboard();

        } catch (error) {
            console.error("Login Error:", error);

            if (newToken) {
                try {
                    await fetch(`${API.users}/logout`, {
                        method: "POST",
                        headers: {
                            "X-Session-Token": newToken
                        }
                    });
                } catch (logoutError) {
                    console.error(
                        "Login cleanup error:",
                        logoutError
                    );
                }
            }

            showLogin();

            errorMessage.textContent =
                error.message || "Login failed. Please try again.";

        } finally {
            loginButton.disabled = false;
            loginButton.innerHTML = 'SIGN IN <span>↗</span>';
        }
    }
);

// =================================
// ADMIN LOGOUT
// =================================

document.getElementById("logoutBtn").addEventListener(
    "click",
    async function() {

        const tokenToLogout = sessionToken;

        try {
            if (tokenToLogout) {
                await fetch(`${API.users}/logout`, {
                    method: "POST",
                    headers: {
                        "X-Session-Token": tokenToLogout
                    }
                });
            }

        } catch (error) {
            console.error("Logout Error:", error);

        } finally {
            showLogin();

            showToast(
                "You have been logged out successfully."
            );
        }
    }
);

// =================================
// DATABASE
// =================================

let database = {
    customers: [],
    vehicles: [],
    purchases: [],
    payments: [],
    users: [],
    activityLogs: [],
    announcements: []
};

let editingVehicleID = null;
let pendingDeleteVehicleID = null;
let toastTimer = null;


// =================================
// SAFE DATA AND FORMATTING
// =================================

function safe(value) {
    if (value === null || value === undefined || value === "") {
        return "-";
    }

    return String(value).replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}

function formatCurrency(value) {
    const amount = Number(value);

    if (!Number.isFinite(amount)) return "-";

    return "Rs. " + amount.toLocaleString("en-PK");
}

function messageRow(columns, message) {
    return `<tr><td colspan="${columns}" class="empty-message">${safe(message)}</td></tr>`;
}


// =================================
// VELTRIX NOTIFICATIONS
// =================================

function showToast(message, type = "success") {

    const toast = document.getElementById("toastNotification");
    const icon = document.getElementById("toastIcon");
    const title = document.getElementById("toastTitle");
    const messageText = document.getElementById("toastMessage");

    if (!toast || !icon || !title || !messageText) return;

    clearTimeout(toastTimer);

    toast.classList.remove("error");

    if (type === "error") {
        toast.classList.add("error");
        icon.textContent = "!";
        title.textContent = "Operation Failed";
    } else {
        icon.textContent = "✓";
        title.textContent = "Success";
    }

    messageText.textContent = message;
    toast.classList.add("show");

    toastTimer = setTimeout(() => {
        toast.classList.remove("show");
    }, 3500);
}


// =================================
// FETCH DATA
// =================================

async function fetchData(url) {

    const response = await authFetch(url);

    if (!response.ok) {
        throw new Error(`Request failed: ${response.status}`);
    }

    const data = await response.json();

    if (!Array.isArray(data)) {
        throw new Error("API did not return an array.");
    }

    return data;
}


// =================================
// LOAD DASHBOARD
// =================================


async function loadDashboard() {

    const connectionStatus = document.getElementById("connectionStatus");
    const refreshBtn = document.getElementById("refreshBtn");

    if (!loggedInUser) return;

    const role = String(loggedInUser.role || "").trim().toLowerCase();

    if (connectionStatus) {
        connectionStatus.textContent = "Connecting...";
    }

    if (refreshBtn) {
        refreshBtn.disabled = true;
        refreshBtn.textContent = "Loading...";
    }

    try {

        let customers = [];
        let vehicles = [];
        let purchases = [];
        let payments = [];
        let users = [];
        let activityLogs = [];
        let announcements = [];

        const requests = [];

        if (role === "admin" || role === "manager" || role === "sales staff") {
            requests.push(
                fetchData(API.customers).then(data => customers = data)
            );
        }

        requests.push(
            fetchData(API.vehicles).then(data => vehicles = data)
        );

        if (role === "admin" || role === "manager" || role === "sales staff") {
            requests.push(
                fetchData(API.purchases).then(data => purchases = data),
                fetchData(API.payments).then(data => payments = data)
            );
        }

        if (role === "admin") {
    requests.push(
        fetchData(API.users).then(data => users = data),
        fetchData(API.activityLogs).then(data => activityLogs = data),
        fetchData(API.announcements).then(data => announcements = data)
    );
}

        await Promise.all(requests);

        database = {
            customers,
            vehicles,
            purchases,
            payments,
            users,
            activityLogs
        };

        if (role !== "customer") {
            renderDashboard();
        }

        renderCustomers();
        renderVehicles();
        renderPurchases();
        renderPayments();

        if (role === "admin") {
            renderUsers();
        }

        if (connectionStatus) {
            connectionStatus.textContent = "Oracle Database Connected";
        }

        const statusDot = document.querySelector(".status-dot");

        if (statusDot) {
            statusDot.style.background = "#28c994";
        }

    } catch (error) {

        console.error("API Error:", error);

        if (connectionStatus) {
            connectionStatus.textContent = "Connection Failed";
        }

        const statusDot = document.querySelector(".status-dot");

        if (statusDot) {
            statusDot.style.background = "#f05c5c";
        }

        showErrorMessages();

    } finally {

        if (refreshBtn) {
            refreshBtn.disabled = false;
            refreshBtn.textContent = "↻ Refresh Data";
        }
    }
}



// =================================
// DASHBOARD
// =================================

function renderDashboard() {

    const { customers, vehicles, purchases, payments } = database;

    document.getElementById("totalCustomers").textContent = customers.length;
    document.getElementById("totalVehicles").textContent = vehicles.length;
    document.getElementById("totalPurchases").textContent = purchases.length;
    document.getElementById("totalPayments").textContent = payments.length;

    const recentCustomers = customers.slice(-5).reverse();

    document.getElementById("recentCustomers").innerHTML =
        recentCustomers.length
            ? recentCustomers.map(customer => `
                <tr>
                    <td>${safe(customer.name)}</td>
                    <td>${safe(customer.phone)}</td>
                    <td>${safe(customer.email)}</td>
                </tr>
            `).join("")
            : messageRow(3, "No customers found.");

    const available = vehicles.filter(
        vehicle => vehicle.available === true
    ).length;

    const sold = vehicles.length - available;

    document.getElementById("availableVehicles").textContent = available;
    document.getElementById("availableLabel").textContent = `Available: ${available}`;
    document.getElementById("soldLabel").textContent = `Sold: ${sold}`;

    const percentage = vehicles.length
        ? (available / vehicles.length) * 100
        : 0;

    document.getElementById("availabilityProgress").style.width =
        `${percentage}%`;
}


// =================================
// CUSTOMERS
// =================================

function renderCustomers() {

    const customers = database.customers;

    document.getElementById("customerCount").textContent =
        `${customers.length} Records`;

    document.getElementById("customersTable").innerHTML =
        customers.length
            ? customers.map(customer => `
                <tr>
                    <td>${safe(customer.customerid)}</td>
                    <td>${safe(customer.name)}</td>
                    <td>${safe(customer.phone)}</td>
                    <td>${safe(customer.email)}</td>
                    <td>${safe(customer.address)}</td>
                    <td>${safe(customer.cnic)}</td>
                </tr>
            `).join("")
            : messageRow(6, "No customers found.");
}


// =================================
// VEHICLES / INVENTORY
// =================================

function renderVehicles() {

    const searchInput = document.getElementById("vehicleSearch");
    const filterInput = document.getElementById("vehicleFilter");

    const searchTerm = searchInput
        ? searchInput.value.trim().toLowerCase()
        : "";

    const filterValue = filterInput
        ? filterInput.value
        : "all";
        const role = String(loggedInUser?.role || "").toLowerCase();

const canManageVehicles = role === "admin" || role === "manager";
const canUpdateAvailability =
    canManageVehicles || role === "sales staff";

const filteredVehicles = database.vehicles.filter(vehicle => {

    const matchesSearch = [
        vehicle.vehicleID,
        vehicle.make,
        vehicle.model,
        vehicle.licensePlate
    ].some(value =>
        String(value ?? "").toLowerCase().includes(searchTerm)
    );

    const matchesFilter =
        filterValue === "all" ||
        (
            filterValue === "available" &&
            vehicle.available === true
        ) ||
        (
            filterValue === "sold" &&
            vehicle.available === false
        );

    const matchesRole =
        role !== "customer" || vehicle.available === true;

    return matchesSearch && matchesFilter && matchesRole;
});

    document.getElementById("vehicleCount").textContent =
        `${filteredVehicles.length} Records`;

    document.getElementById("vehiclesTable").innerHTML =
        filteredVehicles.length

            ? filteredVehicles.map(vehicle => {

                const vehicleID = Number(vehicle.vehicleID);

                const isEditing =
                    String(editingVehicleID) === String(vehicleID);

                return `
                    <tr>

                        <td>${safe(vehicle.vehicleID)}</td>
                        <td>${safe(vehicle.make)}</td>
                        <td>${safe(vehicle.model)}</td>
                        <td>${safe(vehicle.year)}</td>
                        <td>${safe(vehicle.color)}</td>
                        <td>${safe(vehicle.licensePlate)}</td>

                        <td>
                            ${
                                isEditing
                                    ? `
                                        <input
                                            type="number"
                                            class="price-edit-input"
                                            id="priceInput"
                                            value="${Number(vehicle.price)}"
                                            min="0"
                                            step="0.01"
                                            aria-label="New vehicle price"
                                        >
                                    `
                                    : formatCurrency(vehicle.price)
                            }
                        </td>

                        <td>
                            <span class="status-badge ${
                                vehicle.available
                                    ? "status-available"
                                    : "status-sold"
                            }">
                                ${vehicle.available ? "Available" : "Sold"}
                            </span>
                        </td>

                        <td>
                            ${
                                isEditing
                                    ? `
                                        <div class="edit-actions">

                                            <button
                                                type="button"
                                                class="btn-save"
                                                onclick="saveVehiclePrice(${vehicleID})"
                                            >
                                                Save
                                            </button>

                                            <button
                                                type="button"
                                                class="btn-cancel"
                                                onclick="cancelVehicleEdit()"
                                            >
                                                Cancel
                                            </button>

                                        </div>
                                    `
                                    : `
                                        
<div class="vehicle-actions">

    ${
        canManageVehicles
            ? `
                <button
                    type="button"
                    class="action-btn btn-edit"
                    onclick="startVehicleEdit(${vehicleID})"
                >
                    Edit Price
                </button>
            `
            : ""
    }

    ${
        canUpdateAvailability
            ? `
                <button
                    type="button"
                    class="action-btn ${
                        vehicle.available ? "btn-sold" : "btn-available"
                    }"
                    onclick="updateVehicleAvailability(
                        ${vehicleID},
                        ${!vehicle.available}
                    )"
                >
                    ${vehicle.available ? "Mark as Sold" : "Mark Available"}
                </button>
            `
            : ""
    }

    ${
        canManageVehicles
            ? `
                <button
                    type="button"
                    class="action-btn btn-delete"
                    onclick="deleteVehicle(${vehicleID})"
                >
                    Delete
                </button>
            `
            : ""
    }

    ${
        !canManageVehicles && !canUpdateAvailability
            ? `<span>View Only</span>`
            : ""
    }

</div>

                                    `
                            }
                        </td>

                    </tr>
                `;

            }).join("")

            : messageRow(9, "No vehicles found.");
}


// =================================
// START INLINE PRICE EDIT
// =================================

function startVehicleEdit(vehicleID) {

    editingVehicleID = vehicleID;

    renderVehicles();

    const priceInput = document.getElementById("priceInput");

    if (priceInput) {
        priceInput.focus();
        priceInput.select();
    }
}


// =================================
// CANCEL PRICE EDIT
// =================================

function cancelVehicleEdit() {

    editingVehicleID = null;

    renderVehicles();
}


// =================================
// SAVE UPDATED VEHICLE PRICE
// =================================

async function saveVehiclePrice(vehicleID) {

    const priceInput = document.getElementById("priceInput");

    if (!priceInput) return;

    const newPrice = priceInput.value.trim();
    const price = Number(newPrice);

    if (
        newPrice === "" ||
        !Number.isFinite(price) ||
        price < 0
    ) {
        showToast("Please enter a valid vehicle price.", "error");
        priceInput.focus();
        return;
    }

    try {

        const response = await authFetch(
            `${API.vehicles}/${vehicleID}/price`,
            {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    price: price
                })
            }
        );

        if (!response.ok) {
            throw new Error("Price could not be updated.");
        }

        editingVehicleID = null;

        await loadDashboard();

        showToast("Vehicle price updated successfully!");

    } catch (error) {

        console.error("Update Price Error:", error);

        showToast(
            "Could not update vehicle price. Check the backend.",
            "error"
        );
    }
}


// =================================
// UPDATE VEHICLE AVAILABILITY
// =================================

async function updateVehicleAvailability(vehicleID, available) {

    const action = available ? "Available" : "Sold";

    try {

        const response = await authFetch(
            `${API.vehicles}/${vehicleID}/availability`,
            {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    available: available
                })
            }
        );

        if (!response.ok) {
            throw new Error("Vehicle status could not be updated.");
        }

        await loadDashboard();

        showToast(`Vehicle ID ${vehicleID} is now ${action}.`);

    } catch (error) {

        console.error("Vehicle Status Error:", error);

        showToast(
            "Could not update vehicle status. Check the backend.",
            "error"
        );
    }
}


// =================================
// DELETE VEHICLE MODAL
// =================================

function deleteVehicle(vehicleID) {

    pendingDeleteVehicleID = vehicleID;

    document.getElementById("deleteMessage").textContent =
        `You are about to delete Vehicle ID ${vehicleID}. This action cannot be undone.`;

    const modal = document.getElementById("deleteModal");

    modal.classList.add("active");
    modal.setAttribute("aria-hidden", "false");
}


// =================================
// CLOSE DELETE MODAL
// =================================

function closeDeleteModal() {

    const modal = document.getElementById("deleteModal");

    modal.classList.remove("active");
    modal.setAttribute("aria-hidden", "true");

    pendingDeleteVehicleID = null;
}


// =================================
// CONFIRM VEHICLE DELETE
// =================================

async function confirmVehicleDelete() {

    if (pendingDeleteVehicleID === null) return;

    const vehicleID = pendingDeleteVehicleID;

    const confirmButton = document.getElementById("confirmDeleteBtn");

    confirmButton.disabled = true;
    confirmButton.textContent = "Deleting...";

    try {

        const response = await authFetch(
            `${API.vehicles}/${vehicleID}`,
            {
                method: "DELETE"
            }
        );

        if (!response.ok) {
            throw new Error("Vehicle could not be deleted.");
        }

        closeDeleteModal();

        editingVehicleID = null;

        await loadDashboard();

        showToast("Vehicle deleted successfully!");

    } catch (error) {

        console.error("Delete Vehicle Error:", error);

        showToast(
            "Could not delete vehicle. Check the backend.",
            "error"
        );

    } finally {

        confirmButton.disabled = false;
        confirmButton.textContent = "Delete Vehicle";
    }
}


// =================================
// PURCHASE MANAGEMENT
// =================================

let editingPurchaseID = null;
let purchaseSearchMode = false;


function renderPurchases() {

    const purchases = database.purchases;
    const role = String(loggedInUser?.role || "").trim().toLowerCase();
const canManagePurchases = role === "admin" || role === "manager";

    document.getElementById("purchaseCount").textContent =
        `${purchases.length} Records`;

    document.getElementById("purchasesTable").innerHTML =

        purchases.length

            ? purchases.map(purchase => {

                const purchaseID = Number(purchase.purchaseID);

                const isEditing =
                    String(editingPurchaseID) === String(purchaseID);

                return `
                    <tr>

                        <td>
                            ${
                                isEditing
                                    ? `<input type="number"
                                        class="purchase-edit-input"
                                        id="editPurchaseID"
                                        value="${Number(purchase.purchaseID)}"
                                        min="1">`
                                    : safe(purchase.purchaseID)
                            }
                        </td>

                        <td>
                            ${
                                isEditing
                                    ? `<input type="number"
                                        class="purchase-edit-input"
                                        id="editCustomerID"
                                        value="${Number(purchase.customerID)}"
                                        min="1">`
                                    : safe(purchase.customerID)
                            }
                        </td>

                        <td>
                            ${
                                isEditing
                                    ? `<input type="number"
                                        class="purchase-edit-input"
                                        id="editVehicleID"
                                        value="${Number(purchase.vehicleID)}"
                                        min="1">`
                                    : safe(purchase.vehicleID)
                            }
                        </td>

                        <td>
                            ${
                                isEditing
                                    ? `<input type="date"
                                        class="purchase-edit-input"
                                        id="editPurchaseDate"
                                        value="${safe(purchase.purchaseDate)}">`
                                    : safe(purchase.purchaseDate)
                            }
                        </td>

                        <td>
                            ${
                                isEditing
                                    ? `<input type="number"
                                        class="purchase-edit-input"
                                        id="editPurchaseAmount"
                                        value="${Number(purchase.amount)}"
                                        min="0"
                                        step="0.01">`
                                    : formatCurrency(purchase.amount)
                            }
                        </td>

                        <td>
                            ${
                                isEditing
                                    ? `
                                        <div class="purchase-actions">

                                            <button
                                                class="purchase-save-btn"
                                                onclick="savePurchaseEdit(${purchaseID})">
                                                Save
                                            </button>

                                            <button
                                                class="purchase-cancel-btn"
                                                onclick="cancelPurchaseEdit()">
                                                Cancel
                                            </button>

                                        </div>
                                    `
                                    : `
                                        <div class="purchase-actions">

                                        ${
    canManagePurchases
        ? `
            <button
                class="purchase-edit-btn"
                onclick="startPurchaseEdit(${purchaseID})">
                Edit
            </button>

            <button
                class="purchase-delete-btn"
                onclick="deletePurchaseRecord(${purchaseID})">
                Delete
            </button>
        `
        : `<span>View Only</span>`
}
                                        </div>
                                    `
                            }
                        </td>

                    </tr>
                `;

            }).join("")

            : messageRow(6, "No purchases found.");
}


// =================================
// ADD PURCHASE
// =================================

document.getElementById("addPurchaseForm").addEventListener(
    "submit",
    async function(event) {

        event.preventDefault();

        const purchase = {

            purchaseID: Number(
                document.getElementById("newPurchaseID").value
            ),

            customerID: Number(
                document.getElementById("newCustomerID").value
            ),

            vehicleID: Number(
                document.getElementById("newVehicleID").value
            ),

            purchaseDate:
                document.getElementById("newPurchaseDate").value,

            amount: Number(
                document.getElementById("newPurchaseAmount").value
            )
        };

        if (
            purchase.purchaseID <= 0 ||
            purchase.customerID <= 0 ||
            purchase.vehicleID <= 0 ||
            !purchase.purchaseDate ||
            !Number.isFinite(purchase.amount) ||
            purchase.amount < 0
        ) {
            showToast("Please enter valid purchase details.", "error");
            return;
        }

        try {

            const response = await authFetch(API.purchases, {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(purchase)

            });

            

            if (!response.ok) {
                throw new Error("Purchase could not be added.");
            }

            this.reset();

            await loadDashboard();

            showToast("Purchase added successfully!");

        } catch(error) {

            console.error("Add Purchase Error:", error);

            showToast(
                "Could not add purchase. Check the backend.",
                "error"
            );
        }
    }
);


// =================================
// SEARCH PURCHASE
// =================================

async function searchPurchaseRecord() {

    const id = document.getElementById("purchaseSearch").value.trim();

    if (!id || Number(id) <= 0) {
        showToast("Enter a valid Purchase ID.", "error");
        return;
    }

    try {

        const response = await authFetch(
            `${API.purchases}/${Number(id)}`
        );

        

        if (response.status === 404) {
            document.getElementById("purchaseCount").textContent =
                "0 Records";

            document.getElementById("purchasesTable").innerHTML =
                messageRow(6, "Purchase not found.");

            purchaseSearchMode = true;
            return;
        }

        if (!response.ok) {
            throw new Error("Purchase search failed.");
        }

        const purchase = await response.json();

        purchaseSearchMode = true;

        document.getElementById("purchaseCount").textContent =
            "1 Record";

        document.getElementById("purchasesTable").innerHTML = `
            <tr>
                <td>${safe(purchase.purchaseID)}</td>
                <td>${safe(purchase.customerID)}</td>
                <td>${safe(purchase.vehicleID)}</td>
                <td>${safe(purchase.purchaseDate)}</td>
                <td>${formatCurrency(purchase.amount)}</td>
                <td>
                    <div class="purchase-actions">

                        <button
                            class="purchase-edit-btn"
                            onclick="startPurchaseEdit(${Number(purchase.purchaseID)})">
                            Edit
                        </button>

                        <button
                            class="purchase-delete-btn"
                            onclick="deletePurchaseRecord(${Number(purchase.purchaseID)})">
                            Delete
                        </button>

                    </div>
                </td>
            </tr>
        `;

    } catch(error) {

        console.error("Search Purchase Error:", error);

        showToast("Could not search purchase.", "error");
    }
}


// =================================
// RESET PURCHASE SEARCH
// =================================

function resetPurchaseSearch() {

    document.getElementById("purchaseSearch").value = "";

    purchaseSearchMode = false;
    editingPurchaseID = null;

    renderPurchases();
}


// =================================
// START PURCHASE EDIT
// =================================

function startPurchaseEdit(purchaseID) {
    if (!["admin", "manager"].includes(
    String(loggedInUser?.role || "").trim().toLowerCase()
)) {
    showToast("You are not allowed to edit purchases.", "error");
    return;
}

    editingPurchaseID = purchaseID;

    renderPurchases();

    const input = document.getElementById("editPurchaseID");

    if (input) {
        input.focus();
        input.select();
    }
}1


// =================================
// CANCEL PURCHASE EDIT
// =================================

function cancelPurchaseEdit() {

    editingPurchaseID = null;

    renderPurchases();
}


// =================================
// SAVE PURCHASE EDIT
// =================================


async function savePurchaseEdit(oldPurchaseID) {
    if (!["admin", "manager"].includes(
    String(loggedInUser?.role || "").trim().toLowerCase()
)) {
    showToast("You are not allowed to update purchases.", "error");
    return;
}

    const purchaseID = Number(
        document.getElementById("editPurchaseID").value
    );

    const customerID = Number(
        document.getElementById("editCustomerID").value
    );

    const vehicleID = Number(
        document.getElementById("editVehicleID").value
    );

    const purchaseDate =
        document.getElementById("editPurchaseDate").value;

    const amount = Number(
        document.getElementById("editPurchaseAmount").value
    );

    if (
        !Number.isInteger(purchaseID) || purchaseID <= 0 ||
        !Number.isInteger(customerID) || customerID <= 0 ||
        !Number.isInteger(vehicleID) || vehicleID <= 0 ||
        !purchaseDate ||
        !Number.isFinite(amount) || amount < 0
    ) {
        showToast("Please enter valid purchase details.", "error");
        return;
    }

    const updatedPurchase = {
        purchaseID,
        customerID,
        vehicleID,
        purchaseDate,
        amount
    };

    try {

        const response = await authFetch(
            `${API.purchases}/${oldPurchaseID}`,
            {
                method: "PUT",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(updatedPurchase)
            }
        );

        if (!response.ok) {
            const error = await response.text();
            throw new Error(error || "Purchase could not be updated.");
        }

        editingPurchaseID = null;

        await loadDashboard();

        if (purchaseSearchMode) {
            document.getElementById("purchaseSearch").value = purchaseID;
            await searchPurchaseRecord();
        }

        showToast("Purchase updated successfully!");

    } catch(error) {

        console.error("Update Purchase Error:", error);

        showToast(error.message || "Could not update purchase.", "error");
    }
}


// =================================
// DELETE PURCHASE MODAL
// =================================

let pendingDeletePurchaseID = null;

function deletePurchaseRecord(purchaseID) {
    if (!["admin", "manager"].includes(
    String(loggedInUser?.role || "").trim().toLowerCase()
)) {
    showToast("You are not allowed to delete purchases.", "error");
    return;
}

    pendingDeletePurchaseID = purchaseID;

    const modal = document.getElementById("purchaseDeleteModal");

    document.getElementById("purchaseDeleteMessage").textContent =
        `You are about to delete Purchase ID ${purchaseID}. This action cannot be undone.`;

    modal.classList.add("active");
    modal.setAttribute("aria-hidden", "false");
}


// =================================
// CLOSE PURCHASE DELETE MODAL
// =================================

function closePurchaseDeleteModal() {

    const modal = document.getElementById("purchaseDeleteModal");

    modal.classList.remove("active");
    modal.setAttribute("aria-hidden", "true");

    pendingDeletePurchaseID = null;
}


// =================================
// CONFIRM PURCHASE DELETE
// =================================

async function confirmPurchaseDelete() {
    if (!["admin", "manager"].includes(
    String(loggedInUser?.role || "").trim().toLowerCase()
)) {
    showToast("You are not allowed to delete purchases.", "error");
    return;
}

    if (pendingDeletePurchaseID === null) return;

    const purchaseID = pendingDeletePurchaseID;

    const button = document.getElementById("confirmPurchaseDeleteBtn");

    button.disabled = true;
    button.textContent = "Deleting...";

    try {

        const response = await authFetch(
            `${API.purchases}/${purchaseID}`,
            {
                method: "DELETE"
            }
        );

        

        if (!response.ok) {
            throw new Error("Purchase could not be deleted.");
        }

        closePurchaseDeleteModal();

        editingPurchaseID = null;

        await loadDashboard();

        if (purchaseSearchMode) {
            document.getElementById("purchaseSearch").value = "";
            purchaseSearchMode = false;
        }

        showToast("Purchase deleted successfully!");

    } catch(error) {

        console.error("Delete Purchase Error:", error);

        showToast("Could not delete purchase.", "error");

    } finally {

        button.disabled = false;
        button.textContent = "Delete Purchase";
    }
}

// =================================
// PAYMENTS
// =================================


let editingPaymentID = null;
let paymentSearchMode = false;
let searchedPayment = null;

function renderPayments() {

    const payments = paymentSearchMode
    
        ? (searchedPayment ? [searchedPayment] : [])
        : database.payments;

            const role = String(loggedInUser?.role || "").trim().toLowerCase();

    const canManagePayments =
        role === "admin" || role === "manager";

    document.getElementById("paymentCount").textContent =
        `${payments.length} Records`;

    document.getElementById("paymentsTable").innerHTML =
        payments.length
            ? payments.map(payment => {

                const paymentID = Number(payment.paymentId);

                const isEditing =
                    String(editingPaymentID) === String(paymentID);

                const status = String(
                    payment.paymentStatus || "Pending"
                ).toLowerCase();

                let statusClass = "status-pending";

                if (status === "paid") statusClass = "status-paid";
                if (status === "partial") statusClass = "status-partial";

                return `
                    <tr>

                        <td>${safe(payment.paymentId)}</td>
                        <td>${safe(payment.purchaseId)}</td>

                        <td>
                            ${
                                isEditing
                                    ? `<input type="text"
                                        class="payment-edit-input"
                                        id="editCustomerName"
                                        value="${safe(payment.customerName)}">`
                                    : safe(payment.customerName)
                            }
                        </td>

                        <td>
                            ${
                                isEditing
                                    ? `<input type="number"
                                        class="payment-edit-input"
                                        id="editTotalAmount"
                                        value="${Number(payment.totalAmount)}"
                                        min="0.01"
                                        step="0.01">`
                                    : formatCurrency(payment.totalAmount)
                            }
                        </td>

                        <td>
                            ${
                                isEditing
                                    ? `<input type="number"
                                        class="payment-edit-input"
                                        id="editAmountPaid"
                                        value="${Number(payment.amountPaid)}"
                                        min="0"
                                        step="0.01">`
                                    : formatCurrency(payment.amountPaid)
                            }
                        </td>

                        <td>${formatCurrency(payment.remainingBalance)}</td>

                        <td>
                            ${
                                isEditing
                                    ? `<select class="payment-edit-input"
                                        id="editPaymentMethod">
                                        <option value="Cash"
                                            ${payment.paymentMethod === "Cash" ? "selected" : ""}>
                                            Cash
                                        </option>
                                        <option value="Bank Transfer"
                                            ${payment.paymentMethod === "Bank Transfer" ? "selected" : ""}>
                                            Bank Transfer
                                        </option>
                                    </select>`
                                    : safe(payment.paymentMethod)
                            }
                        </td>

                        <td>
                            ${
                                isEditing
                                    ? `<input type="date"
                                        class="payment-edit-input"
                                        id="editPaymentDate"
                                        value="${safe(payment.paymentDate)}">`
                                    : safe(payment.paymentDate)
                            }
                        </td>

                        <td>
                            <span class="status-badge ${statusClass}">
                                ${safe(payment.paymentStatus || "Pending")}
                            </span>
                        </td>

                        <td>
                            ${
                                isEditing
                                    ? `
                                        <div class="payment-actions">
                                            <button class="payment-save-btn"
                                                onclick="savePaymentEdit(${paymentID})">
                                                Save
                                            </button>

                                            <button class="payment-cancel-btn"
                                                onclick="cancelPaymentEdit()">
                                                Cancel
                                            </button>
                                        </div>
                                    `
                                    : `
                                        <div class="payment-actions">
    ${
        canManagePayments
            ? `
                <button class="payment-edit-btn"
                    onclick="startPaymentEdit(${paymentID})">
                    Edit
                </button>

                <button class="payment-delete-btn"
                    onclick="deletePaymentRecord(${paymentID})">
                    Delete
                </button>
            `
            : `<span>View Only</span>`
    }
</div>
                                    `
                            }
                        </td>

                    </tr>
                `;

            }).join("")
            : messageRow(10, "No payments found.");
}

document.getElementById("addPaymentForm").addEventListener(
    "submit",
    async function(event) {

        event.preventDefault();

        const payment = {

            paymentId: Number(
                document.getElementById("newPaymentID").value
            ),

            purchaseId: Number(document.getElementById("newPaymentPurchaseID").value
),

            customerName:
    document.getElementById("newPaymentCustomerName").value.trim(),

            totalAmount: Number(
                document.getElementById("newTotalAmount").value
            ),

            amountPaid: Number(
                document.getElementById("newAmountPaid").value
            ),

            paymentMethod:
                document.getElementById("newPaymentMethod").value,

            paymentDate:
                document.getElementById("newPaymentDate").value

                
        };
        console.log("PAYMENT DEBUG:", payment);

console.table({
    paymentIdValid: Number.isInteger(payment.paymentId) && payment.paymentId > 0,
    purchaseIdValid: Number.isInteger(payment.purchaseId) && payment.purchaseId > 0,
    customerNameValid: Boolean(payment.customerName),
    totalAmountValid: Number.isFinite(payment.totalAmount) && payment.totalAmount > 0,
    amountPaidValid: Number.isFinite(payment.amountPaid) &&
        payment.amountPaid >= 0 &&
        payment.amountPaid <= payment.totalAmount,
    paymentMethodValid: ["Cash", "Bank Transfer"].includes(payment.paymentMethod),
    paymentDateValid: Boolean(payment.paymentDate)
});
        if (
            !Number.isInteger(payment.paymentId) ||
            payment.paymentId <= 0 ||
            !Number.isInteger(payment.purchaseId) ||
            payment.purchaseId <= 0 ||
            !payment.customerName ||
            !Number.isFinite(payment.totalAmount) ||
            payment.totalAmount <= 0 ||
            !Number.isFinite(payment.amountPaid) ||
            payment.amountPaid < 0 ||
            payment.amountPaid > payment.totalAmount ||
            !payment.paymentDate ||
            !["Cash", "Bank Transfer"].includes(payment.paymentMethod)
        ) {
            showToast("Please enter valid payment details.", "error");
            return;
        }

        try {

            const response = await authFetch(API.payments, {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(payment)
            });

            if (!response.ok) {
                throw new Error("Payment could not be added.");
            }

            this.reset();

            paymentSearchMode = false;
            searchedPayment = null;

            await loadDashboard();

            showToast("Payment added successfully!");

        } catch(error) {

            console.error("Add Payment Error:", error);

            showToast(error.message, "error");
        }
    }
);

async function searchPaymentRecord() {

    const paymentID = Number(
        document.getElementById("paymentSearch").value
    );

    if (!Number.isInteger(paymentID) || paymentID <= 0) {
        showToast("Enter a valid Payment ID.", "error");
        return;
    }

    try {

        const response = await authFetch(
            `${API.payments}/${paymentID}`
        );

        if (response.status === 404) {
            throw new Error("Payment not found.");
        }

        if (!response.ok) {
            throw new Error("Could not search payment.");
        }

        searchedPayment = await response.json();
        paymentSearchMode = true;
        editingPaymentID = null;

        renderPayments();

    } catch(error) {

        console.error("Search Payment Error:", error);

        searchedPayment = null;
        paymentSearchMode = true;

        renderPayments();

        showToast(error.message, "error");
    }
}

function resetPaymentSearch() {

    document.getElementById("paymentSearch").value = "";

    paymentSearchMode = false;
    searchedPayment = null;
    editingPaymentID = null;

    renderPayments();
}

function startPaymentEdit(paymentID) {
    if (!["admin", "manager"].includes(
    String(loggedInUser?.role || "").trim().toLowerCase()
)) {
    showToast("You are not allowed to edit payments.", "error");
    return;
}
    editingPaymentID = paymentID;

    renderPayments();

    const input = document.getElementById("editCustomerName");

    if (input) input.focus();
}

function cancelPaymentEdit() {

    editingPaymentID = null;

    renderPayments();
}

async function savePaymentEdit(paymentID) {
    if (!["admin", "manager"].includes(
    String(loggedInUser?.role || "").trim().toLowerCase()
)) {
    showToast("You are not allowed to update payments.", "error");
    return;
}

    const customerName =
        document.getElementById("editCustomerName").value.trim();

    const totalAmount =
        Number(document.getElementById("editTotalAmount").value);

    const amountPaid =
        Number(document.getElementById("editAmountPaid").value);

    const paymentMethod =
        document.getElementById("editPaymentMethod").value;

    const paymentDate =
        document.getElementById("editPaymentDate").value;

    if (
        !customerName ||
        !Number.isFinite(totalAmount) ||
        totalAmount <= 0 ||
        !Number.isFinite(amountPaid) ||
        amountPaid < 0 ||
        amountPaid > totalAmount ||
        !paymentDate ||
        !["Cash", "Bank Transfer"].includes(paymentMethod)
    ) {
        showToast("Enter valid payment details.", "error");
        return;
    }

    try {

        const response = await authFetch(
            `${API.payments}/${paymentID}`,
            {
                method: "PUT",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    customerName,
                    totalAmount,
                    amountPaid,
                    paymentMethod,
                    paymentDate
                })
            }
        );

        if (!response.ok) {
            throw new Error("Payment could not be updated.");
        }

        editingPaymentID = null;

        await loadDashboard();

        if (paymentSearchMode) {
            document.getElementById("paymentSearch").value = paymentID;
            await searchPaymentRecord();
        }

        showToast("Payment updated successfully!");

    } catch(error) {

        console.error("Update Payment Error:", error);

        showToast(error.message, "error");
    }
}


function deletePaymentRecord(paymentID) {
    if (!["admin", "manager"].includes(
    String(loggedInUser?.role || "").trim().toLowerCase()
)) {
    showToast("You are not allowed to delete payments.", "error");
    return;
}

    const modal = document.getElementById("paymentDeleteModal");

    modal.dataset.paymentId = paymentID;

    document.getElementById("paymentDeleteMessage").textContent =
        `You are about to delete Payment ID ${paymentID}. This action cannot be undone.`;

    modal.classList.add("active");
    modal.setAttribute("aria-hidden", "false");
}

function closePaymentDeleteModal() {

    const modal = document.getElementById("paymentDeleteModal");

    modal.classList.remove("active");
    modal.setAttribute("aria-hidden", "true");

    modal.dataset.paymentId = "";
}


// =================================
// USERS
// =================================

let userSearchMode = false;
let editingUserID = null;

function renderUsers() {

    const users = database.users || [];

    document.getElementById("userCount").textContent =
        `${users.length} Records`;

    const table = document.getElementById("usersTable");

    table.innerHTML = users.length
        ? users.map(user => {

            const isEditing = editingUserID === user.userID;

            return `
                <tr>
                    <td>${safe(user.userID)}</td>
                    <td>${safe(user.username)}</td>

                    <td>
                        ${isEditing
                            ? `<input class="user-edit-input" id="editUserName"
                                value="${safe(user.name)}">`
                            : safe(user.name)}
                    </td>

                    <td>
                        ${isEditing
                            ? `<input class="user-edit-input" id="editUserEmail"
                                value="${safe(user.email)}">`
                            : safe(user.email)}
                    </td>

                    <td>
                        ${isEditing
                            ? `<input class="user-edit-input" id="editUserPhone"
                                value="${safe(user.phone)}">`
                            : safe(user.phone)}
                    </td>

                    <td>
                        ${isEditing
                            ? `
                                <select class="user-edit-input" id="editUserRole">
                                    <option ${user.role === "Admin" ? "selected" : ""}>Admin</option>
                                    <option ${user.role === "Manager" ? "selected" : ""}>Manager</option>
                                    <option ${user.role === "Sales Staff" ? "selected" : ""}>Sales Staff</option>
                                    <option ${user.role === "Customer" ? "selected" : ""}>Customer</option>
                                </select>
                            `
                            : safe(user.role)}
                    </td>

                    <td>
                        <span class="status-badge ${
                            user.active ? "status-active" : "status-inactive"
                        }">
                            ${user.active ? "Active" : "Inactive"}
                        </span>
                    </td>

                    <td class="user-actions">
                        ${isEditing
                            ? `
                                <button class="user-save-btn"
                                    onclick="saveUserChanges(${user.userID})">
                                    Save
                                </button>

                                <button class="user-cancel-btn"
                                    onclick="cancelUserEdit()">
                                    Cancel
                                </button>
                            `
                            : `
                                <button class="user-edit-btn"
                                    onclick="editUserRecord(${user.userID})">
                                    Edit
                                </button>

                                <button class="user-delete-btn"
                                    onclick="deleteUserRecord(${user.userID})">
                                    Delete
                                </button>
                            `
                        }
                    </td>
                </tr>
            `;

        }).join("")
        : messageRow(8, "No users found.");
}

// =================================
// ADD USER
// =================================

document.getElementById("addUserForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const user = {
        userID: Number(document.getElementById("newUserID").value),
        username: document.getElementById("newUsername").value.trim(),
        name: document.getElementById("newUserName").value.trim(),
        email: document.getElementById("newUserEmail").value.trim(),
        password: document.getElementById("newUserPassword").value,
        phone: document.getElementById("newUserPhone").value.trim(),
        role: document.getElementById("newUserRole").value,
        active: true
    };

    if (!user.userID || !user.username || !user.name ||
        !user.email || !user.password || !user.phone || !user.role) {

        showToast("Please fill in all user fields.", "error");
        return;
    }

    if (user.password.length < 8) {
        showToast("Password must be at least 8 characters.", "error");
        return;
    }

    try {

        const response = await authFetch(API.users, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(user)
        });

        if (!response.ok) {
            const message = await response.text();
            throw new Error(message || "Could not add user.");
        }

        this.reset();

        await loadDashboard();

        showToast("User added successfully!");

    } catch(error) {

        console.error("Add User Error:", error);

        showToast(error.message || "Could not add user.", "error");
    }
});

// =================================
// SEARCH USER
// =================================

async function searchUserRecord() {

    const userID = document.getElementById("userSearch").value.trim();

    if (!userID) {
        showToast("Please enter a User ID.", "error");
        return;
    }

    try {

        const response = await authFetch(`${API.users}/${userID}`);

        if (!response.ok) {
            throw new Error("User not found.");
        }

        const user = await response.json();

        database.users = [user];

        userSearchMode = true;

        editingUserID = null;

        renderUsers();

        showToast("User found successfully!");

    } catch(error) {

        console.error("Search User Error:", error);

        database.users = [];

        renderUsers();

        showToast(error.message || "Could not find user.", "error");
    }
}


// =================================
// RESET USER SEARCH
// =================================

async function resetUserSearch() {

    document.getElementById("userSearch").value = "";

    userSearchMode = false;

    editingUserID = null;

    await loadDashboard();
}
// =================================
// EDIT USER
// =================================

function editUserRecord(userID) {

    editingUserID = userID;

    renderUsers();
}


// =================================
// CANCEL USER EDIT
// =================================

function cancelUserEdit() {

    editingUserID = null;

    renderUsers();
}


// =================================
// SAVE USER CHANGES
// =================================

async function saveUserChanges(userID) {

    const updatedUser = {
        name: document.getElementById("editUserName").value.trim(),
        email: document.getElementById("editUserEmail").value.trim(),
        phone: document.getElementById("editUserPhone").value.trim(),
        role: document.getElementById("editUserRole").value
    };

    if (!updatedUser.name || !updatedUser.email || !updatedUser.phone) {
        showToast("Please fill in all fields.", "error");
        return;
    }

    try {

        const response = await authFetch(`${API.users}/${userID}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(updatedUser)
        });

        if (!response.ok) {
            const message = await response.text();
            throw new Error(message || "Could not update user.");
        }

        editingUserID = null;

        await loadDashboard();

        showToast("User updated successfully!");

    } catch(error) {

        console.error("Update User Error:", error);

        showToast(error.message || "Could not update user.", "error");
    }
}
// =================================
// USER DELETE MODAL
// =================================

let pendingDeleteUserID = null;

function deleteUserRecord(userID) {

    if (loggedInUser && Number(loggedInUser.userID) === Number(userID)) {
        showToast("You cannot delete your own logged-in account.", "error");
        return;
    }

    pendingDeleteUserID = userID;

    let modal = document.getElementById("userDeleteModal");

    if (!modal) {

        modal = document.createElement("div");

        modal.id = "userDeleteModal";
        modal.className = "payment-delete-modal";

        modal.innerHTML = `
            <div class="payment-delete-content">

                <div class="payment-delete-icon">!</div>

                <h2>Delete User?</h2>

                <p id="userDeleteMessage"></p>

                <div class="payment-delete-actions">

                    <button onclick="closeUserDeleteModal()">
                        Cancel
                    </button>

                    <button id="confirmUserDeleteBtn"
                        onclick="confirmUserDelete()">
                        Delete User
                    </button>

                </div>

            </div>
        `;

        document.body.appendChild(modal);
    }

    document.getElementById("userDeleteMessage").textContent =
        `You are about to delete User ID ${userID}. This action cannot be undone.`;

    modal.classList.add("active");
}


// =================================
// CLOSE USER DELETE MODAL
// =================================

function closeUserDeleteModal() {

    const modal = document.getElementById("userDeleteModal");

    if (modal) {
        modal.classList.remove("active");
    }

    pendingDeleteUserID = null;
}


// =================================
// CONFIRM USER DELETE
// =================================

async function confirmUserDelete() {

    if (pendingDeleteUserID === null) return;

    const userID = pendingDeleteUserID;

    const button = document.getElementById("confirmUserDeleteBtn");

    button.disabled = true;
    button.textContent = "Deleting...";

    try {

        const response = await authFetch(`${API.users}/${userID}`, {
            method: "DELETE"
        });

        if (!response.ok) {
            const message = await response.text();
            throw new Error(message || "Could not delete user.");
        }

        closeUserDeleteModal();

        editingUserID = null;

        await loadDashboard();

        showToast("User deleted successfully!");

    } catch(error) {

        console.error("Delete User Error:", error);

        showToast(error.message || "Could not delete user.", "error");

    } finally {

        button.disabled = false;
        button.textContent = "Delete User";
    }
}
// =================================
// ERROR MESSAGES
// =================================

function showErrorMessages() {

    document.getElementById("recentCustomers").innerHTML =
        messageRow(3, "Unable to load customers.");

    document.getElementById("customersTable").innerHTML =
        messageRow(6, "Unable to load customers.");

    document.getElementById("vehiclesTable").innerHTML =
        messageRow(9, "Unable to load vehicles.");

    document.getElementById("purchasesTable").innerHTML =
        messageRow(5, "Unable to load purchases.");

    document.getElementById("paymentsTable").innerHTML =
        messageRow(10, "Unable to load payments.");

    document.getElementById("usersTable").innerHTML =
        messageRow(7, "Unable to load users.");
}


// =================================
// NAVIGATION
// =================================

document.querySelectorAll(".nav-link").forEach(link => {

    link.addEventListener("click", event => {

        event.preventDefault();

        showSection(link.dataset.section);
    });
});


document.querySelectorAll("[data-go]").forEach(button => {

    button.addEventListener("click", () => {

        showSection(button.dataset.go);
    });
});


function showSection(sectionName) {

    document.querySelectorAll(".content-section").forEach(section => {
        section.classList.remove("active");
    });

    document.querySelectorAll(".nav-link").forEach(link => {
        link.classList.remove("active");
    });

    const selectedSection = document.getElementById(sectionName);

    const selectedLink = document.querySelector(
        `.nav-link[data-section="${sectionName}"]`
    );

    if (!selectedSection || !selectedLink) return;

    selectedSection.classList.add("active");
    selectedLink.classList.add("active");

    // Render Activity Logs when Admin opens the section
    if (sectionName === "activityLogs") {
        renderActivityLogs();
    }
    if (sectionName === "announcements") {
    renderAnnouncements();
}
}


// =================================
// REFRESH BUTTON
// =================================

document.getElementById("refreshBtn").addEventListener(
    "click",
    loadDashboard
);


// =================================
// SEARCH AND FILTER
// =================================

document.getElementById("vehicleSearch").addEventListener(
    "input",
    renderVehicles
);

document.getElementById("vehicleFilter").addEventListener(
    "change",
    renderVehicles
);


// =================================
// CLOSE MODAL
// =================================

document.getElementById("deleteModal").addEventListener(
    "click",
    event => {

        if (event.target.id === "deleteModal") {
            closeDeleteModal();
        }
    }
);

document.addEventListener("keydown", event => {

    if (event.key === "Escape") {
        closeDeleteModal();
    }
});


// =================================
// ADD VEHICLE
// =================================

document.getElementById("addVehicleForm").addEventListener(
    "submit",
    async function(event) {

        event.preventDefault();

        const vehicle = {

            vehicleID: Number(
                document.getElementById("vehicleID").value
            ),

            make: document.getElementById("vehicleMake").value.trim(),

            model: document.getElementById("vehicleModel").value.trim(),

            year: Number(
                document.getElementById("vehicleYear").value
            ),

            color: document.getElementById("vehicleColor").value.trim(),

            licensePlate: document.getElementById("vehiclePlate").value.trim(),

            price: Number(
                document.getElementById("vehiclePrice").value
            ),

            available:
                document.getElementById("vehicleAvailable").value === "true"
        };

        try {

            const response = await authFetch(API.vehicles, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(vehicle)
            });

            if (!response.ok) {
                throw new Error("Vehicle could not be added.");
            }

            this.reset();

            await loadDashboard();

            showToast("Vehicle added successfully!");

        } catch (error) {

            console.error("Add Vehicle Error:", error);

            showToast(
                "Could not add vehicle. Check the backend.",
                "error"
            );
        }
    }
);



async function initializeApplication() {

    const savedToken = sessionStorage.getItem("veltrixToken");

    if (savedToken) {

        sessionToken = savedToken;

        try {

            const response = await authFetch(
                `${API.users}/validate-session`
            );

            if (!response.ok) {
                throw new Error("Session validation failed.");
            }

            const user = await response.json();

            showAdminDashboard(user);

        } catch (error) {

            console.error("Session Restore Error:", error);

            showLogin();
        }

    } else {

        showLogin();
    }
}

initializeApplication();


(function addCustomerManagement() {
    const customerTable = document.getElementById("customersTable");

    if (!customerTable) return;

    const tableWrapper =
        customerTable.closest(".table-wrapper") ||
        customerTable.parentElement;

    const toolbar = document.createElement("div");
    toolbar.id = "customerManagementToolbar";
    toolbar.className = "customer-management-toolbar";

    toolbar.innerHTML = `
        <input
            id="customerManagementSearch"
            type="search"
            placeholder="Search customers..."
            aria-label="Search customers"
        >

        <button type="button" id="showCustomerFormBtn">
            + Add Customer
        </button>
    `;

    const form = document.createElement("form");
    form.id = "customerManagementForm";
    form.hidden = true;

    form.innerHTML = `
        <h3>Add New Customer</h3>

        <div class="customer-form-grid">
            <label>Customer ID
                <input type="number" id="newCustomerId" min="1" required>
            </label>

            <label>Full Name
                <input type="text" id="newCustomerName" required>
            </label>

            <label>Phone
                <input type="text" id="newCustomerPhone"
                    maxlength="11" pattern="[0-9]{11}" required>
            </label>

            <label>Email
                <input type="email" id="newCustomerEmail" required>
            </label>

            <label>Address
                <input type="text" id="newCustomerAddress" required>
            </label>

            <label>CNIC
                <input type="text" id="newCustomerCnic"
                    maxlength="15" placeholder="12345-1234567-1"
                    pattern="[0-9]{5}-[0-9]{7}-[0-9]" required>
            </label>
        </div>

        <div class="customer-form-actions">
            <button type="submit">Save Customer</button>
            <button type="button" id="cancelCustomerFormBtn">Cancel</button>
        </div>
    `;

    tableWrapper.parentNode.insertBefore(toolbar, tableWrapper);
    tableWrapper.parentNode.insertBefore(form, tableWrapper);

    document.getElementById("showCustomerFormBtn")
        .addEventListener("click", () => {
            form.hidden = false;
            document.getElementById("newCustomerId").focus();
        });

    document.getElementById("cancelCustomerFormBtn")
        .addEventListener("click", () => {
            form.reset();
            form.hidden = true;
        });

    document.getElementById("customerManagementSearch")
        .addEventListener("input", renderCustomers);

    const headerRow = customerTable
        .closest("table")
        ?.querySelector("thead tr");

    if (headerRow &&
        !headerRow.querySelector(".customer-actions-heading")) {
        const heading = document.createElement("th");
        heading.className = "customer-actions-heading";
        heading.textContent = "ACTIONS";
        headerRow.appendChild(heading);
    }

    form.addEventListener("submit", async function(event) {
        event.preventDefault();

        const customer = {
            customerid: Number(document.getElementById("newCustomerId").value),
            name: document.getElementById("newCustomerName").value.trim(),
            phone: document.getElementById("newCustomerPhone").value.trim(),
            email: document.getElementById("newCustomerEmail").value.trim(),
            address: document.getElementById("newCustomerAddress").value.trim(),
            cnic: document.getElementById("newCustomerCnic").value.trim()
        };

        if (!Number.isInteger(customer.customerid) ||
            customer.customerid <= 0) {
            showToast("Enter a valid Customer ID.", "error");
            return;
        }

        try {
            const response = await authFetch(API.customers, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(customer)
            });

            if (!response.ok) {
                const error = await response.text();
                throw new Error(error || "Customer could not be added.");
            }

            form.reset();
            form.hidden = true;

            await loadDashboard();
            showToast("Customer added successfully!");

        } catch (error) {
            console.error("Add Customer Error:", error);
            showToast(error.message, "error");
        }
    });

})();


let editingCustomerID = null;


function renderCustomers() {
    const table = document.getElementById("customersTable");
    const role = String(loggedInUser?.role || "").trim().toLowerCase();
const canDeleteCustomers = role === "admin" || role === "manager";
    if (!table) return;

    const searchBox =
        document.getElementById("customerManagementSearch");

    const searchTerm = searchBox
        ? searchBox.value.trim().toLowerCase()
        : "";

    const filteredCustomers = database.customers.filter(customer => {
        return [
            customer.customerid,
            customer.name,
            customer.phone,
            customer.email,
            customer.address,
            customer.cnic
        ].some(value =>
            String(value ?? "").toLowerCase().includes(searchTerm)
        );
    });

    const count = document.getElementById("customerCount");

    if (count) {
        count.textContent = `${filteredCustomers.length} Records`;
    }

    table.innerHTML = filteredCustomers.length
        ? filteredCustomers.map(customer => {
            const id = Number(customer.customerid);
            const editing =
                String(editingCustomerID) === String(id);

            return `
                <tr>
                    <td>${safe(customer.customerid)}</td>

                    <td>
                        ${editing
                            ? `<input id="customerName_${id}"
                                class="customer-edit-input"
                                value="${safe(customer.name)}">`
                            : safe(customer.name)}
                    </td>

                    <td>
                        ${editing
                            ? `<input id="customerPhone_${id}"
                                class="customer-edit-input"
                                value="${safe(customer.phone)}">`
                            : safe(customer.phone)}
                    </td>

                    <td>
                        ${editing
                            ? `<input type="email"
                                id="customerEmail_${id}"
                                class="customer-edit-input"
                                value="${safe(customer.email)}">`
                            : safe(customer.email)}
                    </td>

                    <td>
                        ${editing
                            ? `<input id="customerAddress_${id}"
                                class="customer-edit-input"
                                value="${safe(customer.address)}">`
                            : safe(customer.address)}
                    </td>

                    <td>
                        ${editing
                            ? `<input id="customerCnic_${id}"
                                class="customer-edit-input"
                                value="${safe(customer.cnic)}">`
                            : safe(customer.cnic)}
                    </td>

                    <td>
                        ${editing
                            ? `
                                <button onclick="saveCustomerEdit(${id})"
                                    type="button">Save</button>

                                <button onclick="cancelCustomerEdit()"
                                    type="button">Cancel</button>
                            `
                            : `
                                <button onclick="startCustomerEdit(${id})"
                                    type="button">Edit</button>

                                ${
    canDeleteCustomers
        ? `<button onclick="deleteCustomerRecord(${id})"
            type="button">Delete</button>`
        : ""
}
                            `}
                    </td>
                </tr>
            `;
        }).join("")
        : messageRow(7, "No customers found.");
}


function startCustomerEdit(customerID) {
    editingCustomerID = customerID;
    renderCustomers();

    const input = document.getElementById(
        `customerName_${customerID}`
    );

    if (input) input.focus();
}


function cancelCustomerEdit() {
    editingCustomerID = null;
    renderCustomers();
}


async function saveCustomerEdit(customerID) {
    const customer = {
        name: document.getElementById(`customerName_${customerID}`).value.trim(),
        phone: document.getElementById(`customerPhone_${customerID}`).value.trim(),
        email: document.getElementById(`customerEmail_${customerID}`).value.trim(),
        address: document.getElementById(`customerAddress_${customerID}`).value.trim(),
        cnic: document.getElementById(`customerCnic_${customerID}`).value.trim()
    };

    if (Object.values(customer).some(value => !value)) {
        showToast("All customer fields are required.", "error");
        return;
    }

    try {
        const response = await authFetch(
            `${API.customers}/${customerID}`,
            {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(customer)
            }
        );

        if (!response.ok) {
            const error = await response.text();
            throw new Error(error || "Customer could not be updated.");
        }

        editingCustomerID = null;
        await loadDashboard();

        showToast("Customer updated successfully!");

    } catch (error) {
        console.error("Update Customer Error:", error);
        showToast(error.message, "error");
    }
}


async function deleteCustomerRecord(customerID) {

    const modal = document.getElementById("customerDeleteModal");

    document.getElementById("customerDeleteMessage").textContent =
        `You are about to delete Customer ID ${customerID}. This action cannot be undone.`;

    modal.dataset.customerId = customerID;

    modal.classList.add("active");
    modal.setAttribute("aria-hidden", "false");
}

// CUSTOMER MANAGEMENT STYLING

(function addCustomerManagementStyles() {
    if (document.getElementById("customerManagementStyles")) return;

    const style = document.createElement("style");
    style.id = "customerManagementStyles";

    style.textContent = `
        .customer-management-toolbar {
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 12px;
            margin: 18px 0;
            flex-wrap: wrap;
        }

        .customer-management-toolbar input {
            flex: 1;
            min-width: 220px;
        }

        .customer-management-toolbar input,
        #customerManagementForm input,
        .customer-edit-input {
            box-sizing: border-box;
            padding: 10px 12px;
            border: 1px solid var(--line, #30394b);
            border-radius: 7px;
            background: var(--panel2, #151b29);
            color: var(--text, #eef2ff);
        }

        #customerManagementForm {
            padding: 18px;
            margin-bottom: 18px;
            border: 1px solid var(--line, #30394b);
            border-radius: 10px;
            background: var(--panel, #111521);
        }

        #customerManagementForm[hidden] {
            display: none;
        }

        .customer-form-grid {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 14px;
        }

        .customer-form-grid label {
            display: flex;
            flex-direction: column;
            gap: 7px;
            color: var(--muted, #8490a8);
            font-size: 13px;
        }

        .customer-form-actions {
            display: flex;
            gap: 10px;
            margin-top: 16px;
        }

        .customer-management-toolbar button,
        .customer-form-actions button,
        #customersTable button {
            padding: 9px 14px;
            border-radius: 7px;
            cursor: pointer;
            border: 1px solid #873b49;
            background: rgba(220, 65, 80, 0.10);
            color: #ed6878;
            font-weight: 600;
        }

        #customersTable button:hover,
        .customer-management-toolbar button:hover {
            background: rgba(220, 65, 80, 0.22);
        }

        .customer-edit-input {
            width: 100%;
            min-width: 100px;
        }

        @media (max-width: 800px) {
            .customer-form-grid {
                grid-template-columns: repeat(2, minmax(0, 1fr));
            }
        }

        @media (max-width: 520px) {
            .customer-form-grid {
                grid-template-columns: 1fr;
            }
        }
    `;

    document.head.appendChild(style);
})();
(function fixCustomerColors() {

    const style = document.createElement("style");

    style.textContent = `

        /* Customer Add Button */
        #showCustomerFormBtn,
        #customerManagementForm button[type="submit"] {
            background: rgba(220, 65, 80, 0.09) !important;
            color: #ed6878 !important;
            border: 1px solid #873b49 !important;
            border-radius: 7px !important;
        }

        /* Edit Button - Cyan */
        #customersTable button[onclick^="startCustomerEdit"] {
            background: rgba(45, 190, 220, 0.08) !important;
            color: #55c9e8 !important;
            border: 1px solid #278ba5 !important;
        }

        /* Save Button - Green */
        #customersTable button[onclick^="saveCustomerEdit"] {
            background: rgba(40, 190, 145, 0.10) !important;
            color: #55d6ad !important;
            border: 1px solid #267d65 !important;
        }

        /* Delete Button - Red */
        #customersTable button[onclick^="deleteCustomerRecord"] {
            background: rgba(220, 65, 80, 0.09) !important;
            color: #ed6878 !important;
            border: 1px solid #873b49 !important;
        }

        /* Cancel Button */
        #customersTable button[onclick="cancelCustomerEdit()"],
        #customerManagementForm button[type="button"] {
            background: rgba(220, 65, 80, 0.09) !important;
            color: #ed6878 !important;
            border: 1px solid #873b49 !important;
        }

        /* Hover Effects */
        #customersTable button:hover,
        #customerManagementForm button:hover,
        #showCustomerFormBtn:hover {
            filter: brightness(1.25);
        }

        /* Search Input */
        #customerManagementSearch {
            background: #151b29 !important;
            color: #eef2ff !important;
            border: 1px solid #30394b !important;
        }

        /* Customer Form */
        #customerManagementForm {
            background: #111521 !important;
            border: 1px solid #242c3d !important;
            color: #eef2ff !important;
        }

        #customerManagementForm input,
        .customer-edit-input {
            background: #151b29 !important;
            color: #eef2ff !important;
            border: 1px solid #30394b !important;
        }

    `;

    document.head.appendChild(style);

})();
// CUSTOMER DELETE CONFIRMATION MODAL

(function createCustomerDeleteModal() {

    if (document.getElementById("customerDeleteModal")) return;

    const modal = document.createElement("div");

    modal.id = "customerDeleteModal";
    modal.className = "delete-modal";
    modal.setAttribute("aria-hidden", "true");

    modal.innerHTML = `
        <div class="delete-modal-content">

            <button type="button"
                class="delete-modal-close"
                id="closeCustomerDeleteModal">×</button>

            <div class="delete-modal-icon">!</div>

            <span class="delete-modal-label">DELETE CUSTOMER</span>

            <h2>Are you sure?</h2>

            <p id="customerDeleteMessage">
                This action cannot be undone.
            </p>

            <div class="delete-modal-actions">

                <button type="button"
                    id="cancelCustomerDelete">
                    Cancel
                </button>

                <button type="button"
                    id="confirmCustomerDelete">
                    Delete Customer
                </button>

            </div>

        </div>
    `;

    document.body.appendChild(modal);

    function closeModal() {
        modal.classList.remove("active");
        modal.setAttribute("aria-hidden", "true");
    }

    document.getElementById("closeCustomerDeleteModal")
        .addEventListener("click", closeModal);

    document.getElementById("cancelCustomerDelete")
        .addEventListener("click", closeModal);

    modal.addEventListener("click", event => {
        if (event.target === modal) closeModal();
    });

    document.getElementById("confirmCustomerDelete")
        .addEventListener("click", async function() {

            const customerID = modal.dataset.customerId;

            this.disabled = true;
            this.textContent = "Deleting...";

            try {
                const response = await authFetch(
                    `${API.customers}/${customerID}`,
                    { method: "DELETE" }
                );

                if (!response.ok) {
                    const error = await response.text();
                    throw new Error(error || "Customer could not be deleted.");
                }

                closeModal();

                await loadDashboard();

                showToast("Customer deleted successfully!");

            } catch (error) {
                console.error("Delete Customer Error:", error);
                showToast(error.message, "error");

            } finally {
                this.disabled = false;
                this.textContent = "Delete Customer";
            }
        });

    document.addEventListener("keydown", event => {
        if (event.key === "Escape") closeModal();
    });

})();


// CUSTOMER DELETE MODAL DESIGN

(function customerDeleteModalStyles() {

    const style = document.createElement("style");

    style.textContent = `

        #customerDeleteModal {
            position: fixed;
            inset: 0;
            z-index: 99999;
            display: none;
            align-items: center;
            justify-content: center;
            background: rgba(0,0,0,0.78);
            backdrop-filter: blur(7px);
        }

        #customerDeleteModal.active {
            display: flex;
        }

        #customerDeleteModal .delete-modal-content {
            position: relative;
            width: min(410px, 90%);
            padding: 35px;
            text-align: center;
            background: #111111;
            border: 1px solid #343434;
            border-radius: 13px;
            color: #ffffff;
            box-shadow: 0 20px 60px rgba(0,0,0,0.6);
        }

        #customerDeleteModal .delete-modal-close {
            position: absolute;
            top: 15px;
            right: 17px;
            border: none;
            background: transparent;
            color: #888;
            font-size: 23px;
            cursor: pointer;
        }

        #customerDeleteModal .delete-modal-icon {
            width: 55px;
            height: 55px;
            display: flex;
            align-items: center;
            justify-content: center;
            margin: 0 auto 22px;
            border-radius: 50%;
            background: rgba(220,65,80,0.13);
            border: 1px solid #873b49;
            color: #ed6878;
            font-size: 30px;
            font-weight: bold;
        }

        #customerDeleteModal .delete-modal-label {
            color: #ed6878;
            font-size: 10px;
            font-weight: 700;
            letter-spacing: 3px;
        }

        #customerDeleteModal h2 {
            margin: 13px 0;
            color: #ffffff;
            font-size: 24px;
        }

        #customerDeleteModal p {
            color: #999;
            font-size: 13px;
            line-height: 1.7;
            margin-bottom: 25px;
        }

        #customerDeleteModal .delete-modal-actions {
            display: flex;
            gap: 12px;
        }

        #customerDeleteModal .delete-modal-actions button {
            flex: 1;
            padding: 13px 10px;
            border-radius: 7px;
            cursor: pointer;
            font-weight: 600;
        }

        #cancelCustomerDelete {
            background: #222;
            border: 1px solid #444;
            color: #ddd;
        }

        #confirmCustomerDelete {
            background: #d9273b;
            border: 1px solid #d9273b;
            color: white;
        }

        #confirmCustomerDelete:hover {
            background: #ed354b;
        }

    `;

    document.head.appendChild(style);

})();

(function createPaymentDeleteModal() {

    if (document.getElementById("paymentDeleteModal")) return;

    const modal = document.createElement("div");

    modal.id = "paymentDeleteModal";
    modal.setAttribute("aria-hidden", "true");

    modal.innerHTML = `
        <div class="delete-modal-content">

            <button type="button"
                class="delete-modal-close"
                id="closePaymentDeleteModal">×</button>

            <div class="delete-modal-icon">!</div>

            <span class="delete-modal-label">DELETE PAYMENT</span>

            <h2>Are you sure?</h2>

            <p id="paymentDeleteMessage">
                This action cannot be undone.
            </p>

            <div class="delete-modal-actions">

                <button type="button"
                    id="cancelPaymentDelete">
                    Cancel
                </button>

                <button type="button"
                    id="confirmPaymentDelete">
                    Delete Payment
                </button>

            </div>

        </div>
    `;

    document.body.appendChild(modal);

    function closeModal() {
        closePaymentDeleteModal();
    }

    document.getElementById("closePaymentDeleteModal")
        .addEventListener("click", closeModal);

    document.getElementById("cancelPaymentDelete")
        .addEventListener("click", closeModal);

    modal.addEventListener("click", event => {
        if (event.target === modal) closeModal();
    });

    document.getElementById("confirmPaymentDelete")
        .addEventListener("click", async function() {

            const paymentID = modal.dataset.paymentId;

            if (!paymentID) return;

            this.disabled = true;
            this.textContent = "Deleting...";

            try {

                const response = await authFetch(
                    `${API.payments}/${paymentID}`,
                    {
                        method: "DELETE"
                    }
                );

                if (!response.ok) {
                    const error = await response.text();
                    throw new Error(
                        error || "Payment could not be deleted."
                    );
                }

                closeModal();

                editingPaymentID = null;

                if (paymentSearchMode) {
                    paymentSearchMode = false;
                    searchedPayment = null;

                    document.getElementById("paymentSearch").value = "";
                }

                await loadDashboard();

                showToast("Payment deleted successfully!");

            } catch(error) {

                console.error("Delete Payment Error:", error);

                showToast(error.message, "error");

            } finally {

                this.disabled = false;
                this.textContent = "Delete Payment";
            }
        });

    document.addEventListener("keydown", event => {
        if (event.key === "Escape") closeModal();
    });

})();

// ==========================================
// VELTRIX MOTORS - AUTH MODE SWITCHING
// ==========================================

const authForms = {
    staff: document.getElementById("loginForm"),
    signup: document.getElementById("customerSignupForm")
};

const signupButton = document.getElementById("signupModeBtn");

function showAuthMode(mode) {

    authForms.staff.hidden = mode !== "staff";
    authForms.signup.hidden = mode !== "signup";

    const heading = document.getElementById("loginHeading");
    const eyebrow = document.getElementById("loginEyebrow");
    const description = document.getElementById("loginDescription");

    if (mode === "staff") {

        eyebrow.textContent = "SECURE ADMIN ACCESS";
        heading.textContent = "Welcome Back.";

        description.textContent =
            "Sign in to access the Veltrix Motors management system.";

    }

    else if (mode === "signup") {

        eyebrow.textContent = "CUSTOMER REGISTRATION";
        heading.textContent = "Join Veltrix.";

        description.textContent =
            "Create your customer account to get started.";

    }
}

signupButton.addEventListener("click", () => {
    showAuthMode("signup");
});
document.getElementById("backToSignInBtn").addEventListener("click", () => {
    showAuthMode("staff");
});
showAuthMode("staff");
// ==========================================
// CUSTOMER SIGNUP
// ==========================================

authForms.signup.addEventListener("submit", async function (e) {

    e.preventDefault();

    const message = document.getElementById("customerSignupMessage");
    const button = document.getElementById("customerSignupButton");

    message.textContent = "";

    const customerData = {
        name: document.getElementById("signupName").value.trim(),
        email: document.getElementById("signupEmail").value.trim(),
        password: document.getElementById("signupPassword").value,
        phone: document.getElementById("signupPhone").value.trim(),
        address: document.getElementById("signupAddress").value.trim(),
        cnic: document.getElementById("signupCnic").value.trim()
    };

    try {

        button.disabled = true;

        const originalText = button.innerHTML;
        button.textContent = "CREATING ACCOUNT...";

        const response = await fetch(`${API.customers}/register`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(customerData)
        });

        const result = await response.text();

        if (!response.ok) {
            throw new Error(result || "Registration failed.");
        }

        message.style.color = "green";
        message.textContent = "Account created successfully! Please login.";

        document.getElementById("customerLoginName").value =
            customerData.name;

        document.getElementById("customerLoginEmail").value =
            customerData.email;

        authForms.signup.reset();

        setTimeout(() => {
            showAuthMode("customer");
        }, 1200);

        button.innerHTML = originalText;

    } catch (error) {

        message.style.color = "red";
        message.textContent = error.message;

    } finally {

        button.disabled = false;
        button.innerHTML = "CREATE CUSTOMER ACCOUNT <span>↗</span>";

    }

});


// ==========================================
// CUSTOMER LOGIN
// ==========================================

authForms.customer.addEventListener("submit", async function (e) {

    e.preventDefault();

    const errorMessage = document.getElementById("customerLoginError");
    const button = document.getElementById("customerLoginButton");

    errorMessage.textContent = "";

    const loginData = {
        name: document.getElementById("customerLoginName").value.trim(),
        email: document.getElementById("customerLoginEmail").value.trim(),
        password: document.getElementById("customerLoginPassword").value
    };

    try {

        button.disabled = true;
        button.textContent = "SIGNING IN...";

        const response = await fetch(`${API.users}/customer-login`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(loginData)
        });

        const responseText = await response.text();

let result = {};

try {
    result = responseText ? JSON.parse(responseText) : {};
} catch {
    result = { message: responseText };
}

if (!response.ok) {
    throw new Error(
        result.message || "Invalid login credentials."
    );
}

if (!result.token || !result.user) {
    throw new Error("Invalid login response from server.");
}

        sessionToken = result.token;

        sessionStorage.setItem("veltrixToken", result.token);

        authForms.customer.reset();

        showAdminDashboard(result.user);

        await loadDashboard();

    } catch (error) {

        errorMessage.textContent =
            error.message || "Customer login failed.";

    } finally {

        button.disabled = false;
        button.innerHTML = "CUSTOMER SIGN IN <span>↗</span>";

    }

});

function renderActivityLogs() {

    const logs = database.activityLogs || [];

    const table = document.getElementById("activityLogsTable");
    const count = document.getElementById("activityLogCount");

    if (!table || !count) return;

    count.textContent = `${logs.length} Records`;

    if (logs.length === 0) {
        table.innerHTML = messageRow(7, "No activity logs found.");
        return;
    }

    table.innerHTML = logs.map(log => `
        <tr>
            <td>${safe(log.logId)}</td>
            <td>${safe(log.userId)}</td>
            <td>${safe(log.action)}</td>
            <td>${safe(log.entityName)}</td>
            <td>${safe(log.entityId)}</td>
            <td>${safe(log.details)}</td>
            <td>${safe(log.actionDate)}</td>
        </tr>
    `).join("");
}

async function loadActivityLogs() {

    const table = document.getElementById("activityLogsTable");

    if (!table) return;

    table.innerHTML = messageRow(7, "Loading activity logs...");

    try {

        const logs = await fetchData(API.activityLogs);

        database.activityLogs = logs;

        renderActivityLogs();

    } catch (error) {

        console.error("Activity Logs Error:", error);

        table.innerHTML = messageRow(
            7,
            "Unable to load activity logs."
        );

        showToast("Could not load activity logs.", "error");
    }
}

function renderAnnouncements() {

    const announcements = database.announcements || [];

    const table = document.getElementById("announcementsTable");
    const count = document.getElementById("announcementCount");

    if (!table || !count) return;

    count.textContent = `${announcements.length} Records`;

    if (announcements.length === 0) {
        table.innerHTML = messageRow(6, "No announcements published.");
        return;
    }

    table.innerHTML = announcements.map(item => `
        <tr>
            <td>${safe(item.announcementId)}</td>
            <td>${safe(item.title)}</td>
            <td>${safe(item.message)}</td>
            <td>${safe(item.priority)}</td>
            <td>${safe(item.postedBy)}</td>
            <td>${safe(item.postedDate)}</td>
        </tr>
    `).join("");
}


async function loadAnnouncements() {

    const table = document.getElementById("announcementsTable");

    if (!table) return;

    table.innerHTML = messageRow(6, "Loading announcements...");

    try {

        database.announcements = await fetchData(API.announcements);

        renderAnnouncements();

    } catch (error) {

        console.error("Announcement Error:", error);

        table.innerHTML = messageRow(6, "Unable to load announcements.");

        showToast("Could not load announcements.", "error");
    }
}


document.getElementById("announcementForm").addEventListener(
    "submit",
    async function(event) {

        event.preventDefault();

        const title = document.getElementById("announcementTitle").value.trim();
        const message = document.getElementById("announcementMessage").value.trim();
        const priority = document.getElementById("announcementPriority").value;

        if (!title || !message) {
            showToast("Please complete all announcement fields.", "error");
            return;
        }

        try {

            const response = await authFetch(API.announcements, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    title,
                    message,
                    priority,
                    postedBy: loggedInUser.name || loggedInUser.username
                })
            });

            if (!response.ok) {
                throw new Error(await response.text());
            }

            this.reset();

            await loadAnnouncements();

            showToast("Announcement published successfully!");

        } catch (error) {

            console.error("Publish Announcement Error:", error);

            showToast(error.message || "Could not publish announcement.", "error");
        }
    }
);

