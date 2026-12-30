
package src.api;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import src.database.VehicleDB;
import src.database.DatabaseService;
import src.database.ActivityLogDB;
import src.Models.Vehicle;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@CrossOrigin(origins = "*")
public class VehicleController {

    private final VehicleDB vehicleDB;
    private final ActivityLogDB activityLogDB;

    public VehicleController() {
        DatabaseService databaseService = new DatabaseService();
        this.vehicleDB = databaseService.getVehicleDB();
        this.activityLogDB = databaseService.getActivityLogDB();
    }

    // ADD VEHICLE
    @PostMapping
    public ResponseEntity<String> addVehicle(
            @RequestBody Vehicle v,
            HttpServletRequest request) {

        boolean result = vehicleDB.addVehicle(v);

        if (result) {
            Integer userID = (Integer) request.getAttribute("authenticatedUserID");

            if (userID != null) {
                activityLogDB.addActivityLog(
                    userID,
                    "VEHICLE_ADDED",
                    "VEHICLE",
                    v.getVehicleID(),
                    v.getMake() + " " + v.getModel() + " added."
                );
            }

            return ResponseEntity.ok("Vehicle added successfully!");
        }

        return ResponseEntity.badRequest().body("Vehicle could not be added.");
    }

    // VIEW ALL VEHICLES
    @GetMapping
    public ResponseEntity<List<Vehicle>> viewAllVehicles() {
        return ResponseEntity.ok(vehicleDB.viewAllVehicles());
    }

    // SEARCH VEHICLE
    @GetMapping("/{id}")
    public ResponseEntity<?> searchVehicle(
            @PathVariable int id,
            HttpServletRequest request) {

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

    // UPDATE VEHICLE PRICE
    @PutMapping("/{id}/price")
    public ResponseEntity<String> updateVehiclePrice(
            @PathVariable int id,
            @RequestBody PriceRequest request,
            HttpServletRequest httpRequest) {

        boolean result = vehicleDB.updateVehiclePrice(id, request.getPrice());

        if (result) {
            Integer userID = (Integer) httpRequest.getAttribute("authenticatedUserID");

            if (userID != null) {
                activityLogDB.addActivityLog(
                    userID,
                    "VEHICLE_PRICE_UPDATED",
                    "VEHICLE",
                    id,
                    "Vehicle price updated to Rs. " + request.getPrice()
                );
            }

            return ResponseEntity.ok("Vehicle price updated successfully!");
        }

        return ResponseEntity.notFound().build();
    }

    // UPDATE VEHICLE AVAILABLE / SOLD STATUS
    @PutMapping("/{id}/availability")
    public ResponseEntity<String> updateVehicleAvailability(
            @PathVariable int id,
            @RequestBody AvailabilityRequest request,
            HttpServletRequest httpRequest) {

        boolean result = vehicleDB.updateVehicleAvailability(
                id,
                request.isAvailable()
        );

        if (result) {
            Integer userID = (Integer) httpRequest.getAttribute("authenticatedUserID");

            if (userID != null) {
                String action = request.isAvailable()
                        ? "VEHICLE_AVAILABLE"
                        : "VEHICLE_SOLD";

                String details = request.isAvailable()
                        ? "Vehicle marked as available."
                        : "Vehicle marked as sold.";

                activityLogDB.addActivityLog(
                    userID,
                    action,
                    "VEHICLE",
                    id,
                    details
                );
            }

            return ResponseEntity.ok("Vehicle availability updated successfully!");
        }

        return ResponseEntity.notFound().build();
    }

    // DELETE VEHICLE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteVehicle(
            @PathVariable int id,
            HttpServletRequest request) {

        boolean result = vehicleDB.deleteVehicle(id);

        if (result) {
            Integer userID = (Integer) request.getAttribute("authenticatedUserID");

            if (userID != null) {
                activityLogDB.addActivityLog(
                    userID,
                    "VEHICLE_DELETED",
                    "VEHICLE",
                    id,
                    "Vehicle ID " + id + " deleted."
                );
            }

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
