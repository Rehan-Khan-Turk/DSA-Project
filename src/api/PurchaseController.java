package src.api;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import src.database.PurchaseDB;
import src.database.DatabaseService;
import src.Models.purchase;
import java.util.List;
@RestController
@RequestMapping("/api/purchases")
@CrossOrigin(origins = "*")
public class PurchaseController {
    private final PurchaseDB purchaseDB;
    public PurchaseController() {
        DatabaseService databaseService = new DatabaseService();
        this.purchaseDB = databaseService.getPurchaseDB();
    }
    @PostMapping
    public ResponseEntity<String> addPurchase(@RequestBody purchase p) {
        boolean result = purchaseDB.addPurchase(p);

        if (result) {
            return ResponseEntity.ok("Purchase added successfully!");
        }

        return ResponseEntity.badRequest().body("Purchase could not be added.");
    }

    @GetMapping
    public ResponseEntity<List<purchase>> viewAllPurchases() {

        return ResponseEntity.ok(purchaseDB.viewAllPurchases());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> searchPurchase(@PathVariable int id) {

        purchase p = purchaseDB.searchPurchase(id);

        if (p == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(p);
    }

@PutMapping("/{id}")
public ResponseEntity<String> updatePurchase(
        @PathVariable int id,
        @RequestBody PurchaseUpdateRequest request) {

    boolean result = purchaseDB.updatePurchase(
            id,
            request.getPurchaseID(),
            request.getCustomerID(),
            request.getVehicleID(),
            request.getPurchaseDate(),
            request.getAmount()
    );

    if (result) {
        return ResponseEntity.ok("Purchase updated successfully!");
    }

    return ResponseEntity.notFound().build();
}

// DELETE PURCHASE
@DeleteMapping("/{id}")
public ResponseEntity<String> deletePurchase(@PathVariable int id) {

    boolean result = purchaseDB.deletePurchase(id);

    if (result) {
        return ResponseEntity.ok(
            "Purchase and associated payments deleted successfully!"
        );
    }

    return ResponseEntity.notFound().build();
}

public static class PurchaseUpdateRequest {

    private int purchaseID;
    private int customerID;
    private int vehicleID;
    private java.time.LocalDate purchaseDate;
    private double amount;

    public int getPurchaseID() {
        return purchaseID;
    }

    public void setPurchaseID(int purchaseID) {
        this.purchaseID = purchaseID;
    }

    public int getCustomerID() {
        return customerID;
    }

    public void setCustomerID(int customerID) {
        this.customerID = customerID;
    }

    public int getVehicleID() {
        return vehicleID;
    }

    public void setVehicleID(int vehicleID) {
        this.vehicleID = vehicleID;
    }

    public java.time.LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(java.time.LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
}
}
