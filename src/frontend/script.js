const API = {
    customers: "http://localhost:8080/api/customers",
    vehicles: "http://localhost:8080/api/vehicles",
    purchases: "http://localhost:8080/api/purchases",
    payments: "http://localhost:8080/api/payments",
    users: "http://localhost:8080/api/users"
};

let database = {
    customers: [],
    vehicles: [],
    purchases: [],
    payments: [],
    users: []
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

    const response = await fetch(url);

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

    if (connectionStatus) {
        connectionStatus.textContent = "Connecting...";
    }

    if (refreshBtn) {
        refreshBtn.disabled = true;
        refreshBtn.textContent = "Loading...";
    }

    try {

        const [
            customers,
            vehicles,
            purchases,
            payments,
            users
        ] = await Promise.all([
            fetchData(API.customers),
            fetchData(API.vehicles),
            fetchData(API.purchases),
            fetchData(API.payments),
            fetchData(API.users)
        ]);

        database = {
            customers,
            vehicles,
            purchases,
            payments,
            users
        };

        renderDashboard();
        renderCustomers();
        renderVehicles();
        renderPurchases();
        renderPayments();
        renderUsers();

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

        return matchesSearch && matchesFilter;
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

                                            <button
                                                type="button"
                                                class="action-btn btn-edit"
                                                onclick="startVehicleEdit(${vehicleID})"
                                            >
                                                Edit Price
                                            </button>

                                            <button
                                                type="button"
                                                class="action-btn ${
                                                    vehicle.available
                                                        ? "btn-sold"
                                                        : "btn-available"
                                                }"
                                                onclick="updateVehicleAvailability(
                                                    ${vehicleID},
                                                    ${!vehicle.available}
                                                )"
                                            >
                                                ${
                                                    vehicle.available
                                                        ? "Mark as Sold"
                                                        : "Mark Available"
                                                }
                                            </button>

                                            <button
                                                type="button"
                                                class="action-btn btn-delete"
                                                onclick="deleteVehicle(${vehicleID})"
                                            >
                                                Delete
                                            </button>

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

        const response = await fetch(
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

        const response = await fetch(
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

        const response = await fetch(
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
// PURCHASES
// =================================

function renderPurchases() {

    const purchases = database.purchases;

    document.getElementById("purchaseCount").textContent =
        `${purchases.length} Records`;

    document.getElementById("purchasesTable").innerHTML =
        purchases.length
            ? purchases.map(purchase => `
                <tr>
                    <td>${safe(purchase.purchaseID)}</td>
                    <td>${safe(purchase.customerID)}</td>
                    <td>${safe(purchase.vehicleID)}</td>
                    <td>${safe(purchase.purchaseDate)}</td>
                    <td>${formatCurrency(purchase.amount)}</td>
                </tr>
            `).join("")
            : messageRow(5, "No purchases found.");
}


// =================================
// PAYMENTS
// =================================

function renderPayments() {

    const payments = database.payments;

    document.getElementById("paymentCount").textContent =
        `${payments.length} Records`;

    document.getElementById("paymentsTable").innerHTML =
        payments.length
            ? payments.map(payment => {

                const status = String(
                    payment.paymentStatus || "Pending"
                ).toLowerCase();

                let statusClass = "status-pending";

                if (status === "paid") {
                    statusClass = "status-paid";
                }

                if (status === "partial") {
                    statusClass = "status-partial";
                }

                return `
                    <tr>
                        <td>${safe(payment.paymentId)}</td>
                        <td>${safe(payment.purchaseId)}</td>
                        <td>${safe(payment.customerName)}</td>
                        <td>${formatCurrency(payment.totalAmount)}</td>
                        <td>${formatCurrency(payment.amountPaid)}</td>
                        <td>${formatCurrency(payment.remainingBalance)}</td>
                        <td>${safe(payment.paymentMethod)}</td>
                        <td>
                            <span class="status-badge ${statusClass}">
                                ${safe(payment.paymentStatus)}
                            </span>
                        </td>
                    </tr>
                `;

            }).join("")
            : messageRow(8, "No payments found.");
}


// =================================
// USERS
// =================================

function renderUsers() {

    const users = database.users;

    document.getElementById("userCount").textContent =
        `${users.length} Records`;

    document.getElementById("usersTable").innerHTML =
        users.length
            ? users.map(user => `
                <tr>
                    <td>${safe(user.userID)}</td>
                    <td>${safe(user.username)}</td>
                    <td>${safe(user.name)}</td>
                    <td>${safe(user.email)}</td>
                    <td>${safe(user.phone)}</td>
                    <td>${safe(user.role)}</td>
                    <td>
                        <span class="status-badge ${
                            user.active
                                ? "status-active"
                                : "status-inactive"
                        }">
                            ${user.active ? "Active" : "Inactive"}
                        </span>
                    </td>
                </tr>
            `).join("")
            : messageRow(7, "No users found.");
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
        messageRow(8, "Unable to load payments.");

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
    async function (event) {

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

            const response = await fetch(API.vehicles, {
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


// =================================
// INITIAL LOAD
// =================================

loadDashboard();