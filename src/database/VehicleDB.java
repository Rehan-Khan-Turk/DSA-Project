package src.database;
import src.Models.Vehicle;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class VehicleDB {

    public void addVehicle(Vehicle v) {

        String sql = "INSERT INTO VEHICLES " +
                "(VEHICLEID, MAKE, MODEL, VEHICLE_YEAR, COLOR, LICENSEPLATE, AVAILABLE, PRICE) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection unavailable.");
            return;
        }

        try (Connection connection = con;  PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, v.getVehicleID());
            ps.setString(2, v.getMake());
            ps.setString(3, v.getModel());
            ps.setInt(4, v.getYear());
            ps.setString(5, v.getColor());
            ps.setString(6, v.getLicensePlate());
            ps.setString(7, v.isAvailable() ? "Y" : "N");
            ps.setDouble(8, v.getPrice());

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("Vehicle saved in Oracle successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Error saving vehicle:");
            e.printStackTrace();
        }
    }
    public void viewAllVehicles() {
        String sql = "SELECT * FROM VEHICLES";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection unavailable.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);ResultSet rs = ps.executeQuery()) {
                System.out.println("\n--- ALL VEHICLES ---");
                while (rs.next()) {
                    System.out.println("Vehicle ID: " + rs.getInt("VEHICLEID"));
                    System.out.println("Make: " + rs.getString("MAKE"));
                    System.out.println("Model: " + rs.getString("MODEL"));
                    System.out.println("Year: " + rs.getInt("VEHICLE_YEAR"));
                    System.out.println("Color: " + rs.getString("COLOR"));
                    System.out.println("License Plate: " + rs.getString("LICENSEPLATE"));
                    System.out.println("Available: " + rs.getString("AVAILABLE"));
                    System.out.println("Price: " + rs.getDouble("PRICE"));
                    System.out.println("-------------------------");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving vehicles:");
            e.printStackTrace();
        }
    }
    public void searchVehicleByID(int vehicleID) {
        String sql = "SELECT * FROM VEHICLES WHERE VEHICLEID = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection unavailable.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, vehicleID);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("\n--- VEHICLE FOUND ---");
                        System.out.println("Vehicle ID: " + rs.getInt("VEHICLEID"));
                        System.out.println("Make: " + rs.getString("MAKE"));
                        System.out.println("Model: " + rs.getString("MODEL"));
                        System.out.println("Year: " + rs.getInt("VEHICLE_YEAR"));
                        System.out.println("Color: " + rs.getString("COLOR"));
                        System.out.println("License Plate: " + rs.getString("LICENSEPLATE"));
                        System.out.println("Available: " + rs.getString("AVAILABLE"));
                        System.out.println("Price: " + rs.getDouble("PRICE"));
                    } else {
                        System.out.println("Vehicle not found!");
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error searching vehicle:");
            e.printStackTrace();
        }
    }
    public void updateVehiclePrice(int vehicleID, double newPrice) {
        String sql = "UPDATE VEHICLES SET PRICE = ? WHERE VEHICLEID = ?";
        if (newPrice < 0) {
            System.out.println("Price cannot be negative!");
            return;
        }
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection unavailable.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setDouble(1, newPrice);
                ps.setInt(2, vehicleID);
                int result = ps.executeUpdate();
                if (result > 0) {
                    System.out.println("Vehicle price updated successfully!");
                } else {
                    System.out.println("Vehicle not found!");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error updating vehicle:");
            e.printStackTrace();
        }
    }
    public void deleteVehicle(int vehicleID) {
        String sql = "DELETE FROM VEHICLES WHERE VEHICLEID = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection unavailable.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, vehicleID);
                int result = ps.executeUpdate();
                if (result > 0) {
                    System.out.println("Vehicle deleted successfully!");
                } else {
                    System.out.println("Vehicle not found!");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error deleting vehicle:");
            System.out.println("A vehicle linked to a purchase cannot be deleted.");
            e.printStackTrace();
        }
    }
}


