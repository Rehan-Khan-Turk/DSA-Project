package src.database;

import src.Models.Vehicle;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;

public class VehicleDB {

    public boolean addVehicle(Vehicle v) {

        String sql = "INSERT INTO VEHICLES " +
                "(VEHICLEID, MAKE, MODEL, VEHICLE_YEAR, COLOR, LICENSEPLATE, AVAILABLE, PRICE) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, v.getVehicleID());
                ps.setString(2, v.getMake());
                ps.setString(3, v.getModel());
                ps.setInt(4, v.getYear());
                ps.setString(5, v.getColor());
                ps.setString(6, v.getLicensePlate());
                ps.setString(7, v.isAvailable() ? "Y" : "N");
                ps.setDouble(8, v.getPrice());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error adding vehicle: " + e.getMessage(), e);
        }
    }

    public List<Vehicle> viewAllVehicles() {

        List<Vehicle> vehicles = new LinkedList<>();

        String sql = "SELECT * FROM VEHICLES";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Vehicle v = new Vehicle(
                            rs.getInt("VEHICLEID"),
                            rs.getString("MAKE"),
                            rs.getString("MODEL"),
                            rs.getInt("VEHICLE_YEAR"),
                            rs.getString("COLOR"),
                            rs.getString("LICENSEPLATE"),
                            rs.getDouble("PRICE")
                    );

                    v.setAvailable("Y".equals(rs.getString("AVAILABLE")));
                    vehicles.add(v);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving vehicles: " + e.getMessage(), e);
        }

        return vehicles;
    }

    public Vehicle searchVehicleByID(int vehicleID) {

        String sql = "SELECT * FROM VEHICLES WHERE VEHICLEID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, vehicleID);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        Vehicle v = new Vehicle(
                                rs.getInt("VEHICLEID"),
                                rs.getString("MAKE"),
                                rs.getString("MODEL"),
                                rs.getInt("VEHICLE_YEAR"),
                                rs.getString("COLOR"),
                                rs.getString("LICENSEPLATE"),
                                rs.getDouble("PRICE")
                        );

                        v.setAvailable("Y".equals(rs.getString("AVAILABLE")));
                        return v;
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error searching vehicle: " + e.getMessage(), e);
        }

        return null;
    }

    public boolean updateVehiclePrice(int vehicleID, double newPrice) {

        if (newPrice < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }

        String sql = "UPDATE VEHICLES SET PRICE = ? WHERE VEHICLEID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setDouble(1, newPrice);
                ps.setInt(2, vehicleID);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error updating vehicle: " + e.getMessage(), e);
        }
    }

    // UPDATE VEHICLE AVAILABILITY
    public boolean updateVehicleAvailability(int vehicleID, boolean available) {

        String sql = "UPDATE VEHICLES SET AVAILABLE = ? WHERE VEHICLEID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, available ? "Y" : "N");
                ps.setInt(2, vehicleID);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error updating vehicle availability: " + e.getMessage(), e);
        }
    }

    public boolean deleteVehicle(int vehicleID) {

        String sql = "DELETE FROM VEHICLES WHERE VEHICLEID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, vehicleID);
                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Vehicle could not be deleted: " + e.getMessage(), e);
        }
    }
}