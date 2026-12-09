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


async function loadDashboard() {
    const connectionStatus = document.getElementById("connectionStatus");
    const refreshBtn = document.getElementById("refreshBtn");

    connectionStatus.textContent = "Connecting...";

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

        connectionStatus.textContent = "Oracle Database Connected";
        document.querySelector(".status-dot").style.background = "#28c994";

    } catch (error) {
        console.error("API Error:", error);

        connectionStatus.textContent = "Connection Failed";
        document.querySelector(".status-dot").style.background = "#f05c5c";

        showErrorMessages();

    } finally {
        if (refreshBtn) {
            refreshBtn.disabled = false;
            refreshBtn.textContent = "↻ Refresh Data";
        }
    }
}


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


    const available = vehicles.filter(vehicle => vehicle.available === true).length;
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

function renderVehicles() {
    const vehicles = database.vehicles;

    document.getElementById("vehicleCount").textContent =
        `${vehicles.length} Records`;

    document.getElementById("vehiclesTable").innerHTML =
        vehicles.length
            ? vehicles.map(vehicle => `
                <tr>
                    <td>${safe(vehicle.vehicleID)}</td>
                    <td>${safe(vehicle.make)}</td>
                    <td>${safe(vehicle.model)}</td>
                    <td>${safe(vehicle.year)}</td>
                    <td>${safe(vehicle.color)}</td>
                    <td>${safe(vehicle.licensePlate)}</td>
                    <td>${formatCurrency(vehicle.price)}</td>
                    <td>
                        <span class="status-badge ${
                            vehicle.available ? "status-available" : "status-sold"
                        }">
                            ${vehicle.available ? "Available" : "Sold"}
                        </span>
                    </td>
                    <td>
                        <button class="refresh-btn"
                        onclick="updateVehiclePrice(${vehicle.vehicleID}, ${vehicle.price})">
                        Edit Price
                        </button>
                    </td>
                </tr>
            `).join("")
            : messageRow(9, "No vehicles found.");
            
            const searchInput = document.getElementById("vehicleSearch");
            const filterInput = document.getElementById("vehicleFilter");
            
            if (searchInput && !searchInput.dataset.bound) {
                searchInput.addEventListener("input", renderVehicles);
                searchInput.dataset.bound = "true";
            }
            
            if (filterInput && !filterInput.dataset.bound) {
                filterInput.addEventListener("change", renderVehicles);
                filterInput.dataset.bound = "true";
            }
}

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

function renderPayments() {
    const payments = database.payments;

    document.getElementById("paymentCount").textContent =
        `${payments.length} Records`;

    document.getElementById("paymentsTable").innerHTML =
        payments.length
            ? payments.map(payment => {
                const status = String(payment.paymentStatus || "Pending").toLowerCase();

                let statusClass = "status-pending";

                if (status === "paid") statusClass = "status-paid";
                if (status === "partial") statusClass = "status-partial";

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
                            user.active ? "status-active" : "status-inactive"
                        }">
                            ${user.active ? "Active" : "Inactive"}
                        </span>
                    </td>
                </tr>
            `).join("")
            : messageRow(7, "No users found.");
}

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

document.querySelectorAll(".nav-link").forEach(link => {
    link.addEventListener("click", event => {
        event.preventDefault();

        const sectionName = link.dataset.section;
        showSection(sectionName);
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

    const titles = {
        dashboard: ["Dashboard", "Welcome to your car management system."],
        customers: ["Customers", "View all registered customers."],
        vehicles: ["Vehicles", "Manage your vehicle inventory."],
        purchases: ["Purchases", "View all vehicle purchases."],
        payments: ["Payments", "Manage payment records."],
        users: ["Users", "View registered system users."]
    };

    document.getElementById("pageTitle").textContent =
        titles[sectionName][0];

    document.getElementById("pageSubtitle").textContent =
        titles[sectionName][1];
}

document.getElementById("refreshBtn").addEventListener("click", loadDashboard);

loadDashboard();

// ADD VEHICLE TO DATABASE

document.getElementById("addVehicleForm").addEventListener("submit", async function (event) {
    event.preventDefault();

    const vehicle = {
        vehicleID: Number(document.getElementById("vehicleID").value),
        make: document.getElementById("vehicleMake").value.trim(),
        model: document.getElementById("vehicleModel").value.trim(),
        year: Number(document.getElementById("vehicleYear").value),
        color: document.getElementById("vehicleColor").value.trim(),
        licensePlate: document.getElementById("vehiclePlate").value.trim(),
        price: Number(document.getElementById("vehiclePrice").value),
        available: document.getElementById("vehicleAvailable").value === "true"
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

        alert("Vehicle added successfully!");

        this.reset();

        await loadDashboard();

    } catch (error) {
        console.error("Add Vehicle Error:", error);
        alert("Error adding vehicle. Check backend and console.");
    }
});
// UPDATE VEHICLE PRICE

async function updateVehiclePrice(vehicleID, currentPrice) {

    const newPrice = prompt("Enter new vehicle price:", currentPrice);

    if (newPrice === null) return;

    const price = Number(newPrice);

    if (newPrice.trim() === "" || !Number.isFinite(price) || price < 0) {
        alert("Please enter a valid price.");
        return;
    }

    try {
        const response = await fetch(`${API.vehicles}/${vehicleID}/price`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ price: price })
        });

        if (!response.ok) {
            throw new Error("Price could not be updated.");
        }

        alert("Vehicle price updated successfully!");

        await loadDashboard();

    } catch (error) {
        console.error("Update Price Error:", error);
        alert("Error updating price. Check backend and console.");
    }
}
