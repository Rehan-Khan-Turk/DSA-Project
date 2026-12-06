package src.database;
import src.Models.Vehicle;
import java.sql.Connection;
import java.sql.PreparedStatement;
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

        try (Connection connection = con;
             PreparedStatement ps = connection.prepareStatement(sql)) {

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
}

