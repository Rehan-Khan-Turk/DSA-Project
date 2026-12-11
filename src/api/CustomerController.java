
package src.api;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import src.database.CustomerDB;
import src.database.DatabaseService;
import src.Models.customer;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
public class CustomerController {

    private final CustomerDB customerDB;

    public CustomerController() {
        DatabaseService databaseService = new DatabaseService();
        this.customerDB = databaseService.getCustomerDB();
    }

    @PostMapping
    public ResponseEntity<String> addCustomer(@RequestBody customer c) {

        boolean result = customerDB.addCustomer(c);

        if (result) {
            return ResponseEntity.ok("Customer added successfully!");
        }

        return ResponseEntity.badRequest().body("Customer could not be added.");
    }

    @GetMapping
    public ResponseEntity<List<customer>> viewAllCustomers() {

        return ResponseEntity.ok(customerDB.viewAllCustomers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> searchCustomer(@PathVariable int id) {

        customer c = customerDB.searchCustomer(id);

        if (c == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(c);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateCustomer(
            @PathVariable int id,
            @RequestBody customer c) {

        boolean result = customerDB.updateCustomer(
                id,
                c.getname(),
                c.getphone(),
                c.getemail(),
                c.getaddress(),
                c.getcnic()
        );

        if (result) {
            return ResponseEntity.ok("Customer updated successfully!");
        }

        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable int id) {

        boolean result = customerDB.deleteCustomer(id);

        if (result) {
            return ResponseEntity.ok("Customer deleted successfully!");
        }

        return ResponseEntity.notFound().build();
    }
}
