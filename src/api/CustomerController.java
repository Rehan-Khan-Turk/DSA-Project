
package src.api;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import src.database.CustomerDB;
import src.database.DatabaseService;
import src.database.CustomerRegistrationDB;
import src.database.ActivityLogDB;
import src.Models.customer;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
public class CustomerController {

    private final CustomerDB customerDB;
    private final CustomerRegistrationDB customerRegistrationDB;
    private final ActivityLogDB activityLogDB;

    public CustomerController() {
        DatabaseService databaseService = new DatabaseService();
        this.customerDB = databaseService.getCustomerDB();
        this.customerRegistrationDB = databaseService.getCustomerRegistrationDB();
        this.activityLogDB = databaseService.getActivityLogDB();
    }

    // CUSTOMER REGISTRATION
    @PostMapping("/register")
    public ResponseEntity<String> registerCustomer(
            @RequestBody CustomerRegistrationRequest request) {

        if (request.getName() == null ||
                request.getEmail() == null ||
                request.getPassword() == null ||
                request.getPhone() == null ||
                request.getAddress() == null ||
                request.getCnic() == null) {

            return ResponseEntity.badRequest()
                    .body("All registration fields are required.");
        }

        try {
            boolean result = customerRegistrationDB.registerCustomer(
                    request.getName().trim(),
                    request.getEmail().trim(),
                    request.getPassword(),
                    request.getPhone().trim(),
                    request.getAddress().trim(),
                    request.getCnic().trim()
            );

            if (result) {
                return ResponseEntity.ok(
                        "Customer registered successfully!"
                );
            }

            return ResponseEntity.badRequest()
                    .body("Registration failed.");

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ADD CUSTOMER
    @PostMapping
    public ResponseEntity<String> addCustomer(
            @RequestBody customer c,
            HttpServletRequest request) {

        boolean result = customerDB.addCustomer(c);

        if (result) {
            Integer userID = (Integer)
                    request.getAttribute("authenticatedUserID");

            if (userID != null) {
                activityLogDB.addActivityLog(
                    userID,
                    "CUSTOMER_ADDED",
                    "CUSTOMER",
                    c.getcustomerid(),
                    "Customer " + c.getname() + " added."
                );
            }

            return ResponseEntity.ok("Customer added successfully!");
        }

        return ResponseEntity.badRequest()
                .body("Customer could not be added.");
    }

    // VIEW ALL CUSTOMERS
    @GetMapping
    public ResponseEntity<List<customer>> viewAllCustomers() {
        return ResponseEntity.ok(customerDB.viewAllCustomers());
    }

    // SEARCH CUSTOMER
    @GetMapping("/{id}")
    public ResponseEntity<?> searchCustomer(@PathVariable int id) {

        customer c = customerDB.searchCustomer(id);

        if (c == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(c);
    }

    // UPDATE CUSTOMER
    @PutMapping("/{id}")
    public ResponseEntity<String> updateCustomer(
            @PathVariable int id,
            @RequestBody customer c,
            HttpServletRequest request) {

        boolean result = customerDB.updateCustomer(
                id,
                c.getname(),
                c.getphone(),
                c.getemail(),
                c.getaddress(),
                c.getcnic()
        );

        if (result) {
            Integer userID = (Integer)
                    request.getAttribute("authenticatedUserID");

            if (userID != null) {
                activityLogDB.addActivityLog(
                    userID,
                    "CUSTOMER_UPDATED",
                    "CUSTOMER",
                    id,
                    "Customer " + c.getname() + " details updated."
                );
            }

            return ResponseEntity.ok("Customer updated successfully!");
        }

        return ResponseEntity.notFound().build();
    }

    // DELETE CUSTOMER
    @DeleteMapping("/{id}")

public ResponseEntity<String> deleteCustomer(
        @PathVariable int id,
        HttpServletRequest request) {

    try {

        boolean result = customerDB.deleteCustomer(id);

        if (!result) {
            return ResponseEntity.notFound().build();
        }

        Integer userID = (Integer)
                request.getAttribute("authenticatedUserID");

        if (userID != null) {
            activityLogDB.addActivityLog(
                userID,
                "CUSTOMER_DELETED",
                "CUSTOMER",
                id,
                "Customer ID " + id + " deleted."
            );
        }

        return ResponseEntity.ok("Customer deleted successfully!");

    } catch (IllegalStateException e) {

        return ResponseEntity.status(409).body(e.getMessage());

    }
}


    public static class CustomerRegistrationRequest {

        private String name;
        private String email;
        private String password;
        private String phone;
        private String address;
        private String cnic;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }

        public String getCnic() { return cnic; }
        public void setCnic(String cnic) { this.cnic = cnic; }
    }
}
