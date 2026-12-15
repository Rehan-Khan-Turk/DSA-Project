package src.api;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import src.database.VehicleDB;
import src.database.DatabaseService;
import src.Models.Vehicle;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@CrossOrigin(origins = "*")
public class VehicleController {

    private final VehicleDB vehicleDB;

    public VehicleController() {
        DatabaseService databaseService = new DatabaseService();
        this.vehicleDB = databaseService.getVehicleDB();
    }

    @PostMapping
    public ResponseEntity<String> addVehicle(@RequestBody Vehicle v) {

        boolean result = vehicleDB.addVehicle(v);

        if (result) {
            return ResponseEntity.ok("Vehicle added successfully!");
        }

        return ResponseEntity.badRequest().body("Vehicle could not be added.");
    }

    @GetMapping
    public ResponseEntity<List<Vehicle>> viewAllVehicles() {
        return ResponseEntity.ok(vehicleDB.viewAllVehicles());
    }

@GetMapping("/{id}")
public ResponseEntity<?> searchVehicle(
        @PathVariable int id,
        jakarta.servlet.http.HttpServletRequest request) {

    Vehicle v = vehicleDB.searchVehicleByID(id);

    if (v == null) {
        return ResponseEntity.notFound().build();
    }

    String role = (String) request.getAttribute("authenticatedUserRole");

    if ("Customer".equalsIgnoreCase(role) && !v.isAvailable()) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok(v);
}

    @PutMapping("/{id}/price")
    public ResponseEntity<String> updateVehiclePrice(
            @PathVariable int id,
            @RequestBody PriceRequest request) {

        boolean result = vehicleDB.updateVehiclePrice(id, request.getPrice());

        if (result) {
            return ResponseEntity.ok("Vehicle price updated successfully!");
        }

        return ResponseEntity.notFound().build();
    }

    // UPDATE VEHICLE AVAILABLE / SOLD STATUS
    @PutMapping("/{id}/availability")
    public ResponseEntity<String> updateVehicleAvailability(
            @PathVariable int id,
            @RequestBody AvailabilityRequest request) {

        boolean result = vehicleDB.updateVehicleAvailability(
                id,
                request.isAvailable()
        );

        if (result) {
            return ResponseEntity.ok("Vehicle availability updated successfully!");
        }

        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteVehicle(@PathVariable int id) {

        boolean result = vehicleDB.deleteVehicle(id);

        if (result) {
            return ResponseEntity.ok("Vehicle deleted successfully!");
        }

        return ResponseEntity.notFound().build();
    }

    public static class PriceRequest {

        private double price;

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }
    }

    public static class AvailabilityRequest {

        private boolean available;

        public boolean isAvailable() {
            return available;
        }

        public void setAvailable(boolean available) {
            this.available = available;
        }
    }
}