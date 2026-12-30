package src.database;

import src.Models.purchase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.LinkedList;
import java.util.List;

public class PurchaseDB {

    public boolean addPurchase(purchase p) {

        String insertPurchase = "INSERT INTO PURCHASES " +
                "(PURCHASEID, CUSTOMERID, VEHICLEID, PURCHASEDATE, AMOUNT) " +
                "VALUES (?, ?, ?, ?, ?)";

        String updateVehicle = "UPDATE VEHICLES " +
                "SET AVAILABLE = 'N' " +
                "WHERE VEHICLEID = ? AND AVAILABLE = 'Y'";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try {
                // Start transaction
                con.setAutoCommit(false);

                // Step 1: Insert purchase
                try (PreparedStatement ps = con.prepareStatement(insertPurchase)) {

                    ps.setInt(1, p.getPurchaseID());
                    ps.setInt(2, p.getCustomerID());
                    ps.setInt(3, p.getVehicleID());
                    ps.setDate(4, Date.valueOf(p.getPurchaseDate()));
                    ps.setDouble(5, p.getAmount());

                    ps.executeUpdate();
                }

                // Step 2: Update vehicle availability
                try (PreparedStatement ps = con.prepareStatement(updateVehicle)) {

                    ps.setInt(1, p.getVehicleID());

                    int updated = ps.executeUpdate();

                    if (updated == 0) {
                        throw new RuntimeException(
                                "Vehicle not found or already sold."
                        );
                    }
                }

                // Step 3: Save both operations
                con.commit();

                return true;

            } catch (Exception e) {

                // Undo both operations if anything fails
                con.rollback();

                throw new RuntimeException(
                        "Purchase failed: " + e.getMessage(), e
                );

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Database error: " + e.getMessage(), e
            );
        }
    }

    public List<purchase> viewAllPurchases() {

        List<purchase> purchases = new LinkedList<>();

        String sql = "SELECT * FROM PURCHASES";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    purchase p = new purchase(
                            rs.getInt("PURCHASEID"),
                            rs.getInt("CUSTOMERID"),
                            rs.getInt("VEHICLEID"),
                            rs.getDate("PURCHASEDATE").toLocalDate(),
                            rs.getDouble("AMOUNT")
                    );

                    purchases.add(p);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving purchases: " + e.getMessage(), e);
        }

        return purchases;
    }

    public purchase searchPurchase(int purchaseID) {

        String sql = "SELECT * FROM PURCHASES WHERE PURCHASEID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, purchaseID);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        return new purchase(
                                rs.getInt("PURCHASEID"),
                                rs.getInt("CUSTOMERID"),
                                rs.getInt("VEHICLEID"),
                                rs.getDate("PURCHASEDATE").toLocalDate(),
                                rs.getDouble("AMOUNT")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error searching purchase: " + e.getMessage(), e);
        }

        return null;
    }

    public boolean updatePurchase(
            int oldPurchaseID,
            int newPurchaseID,
            int customerID,
            int vehicleID,
            java.time.LocalDate purchaseDate,
            double amount) {

        if (newPurchaseID <= 0 || customerID <= 0 || vehicleID <= 0) {
            throw new IllegalArgumentException("IDs must be positive.");
        }

        if (purchaseDate == null || amount < 0) {
            throw new IllegalArgumentException("Invalid purchase details.");
        }

        String sql = "UPDATE PURCHASES SET " +
                "PURCHASEID = ?, CUSTOMERID = ?, VEHICLEID = ?, " +
                "PURCHASEDATE = ?, AMOUNT = ? " +
                "WHERE PURCHASEID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, newPurchaseID);
                ps.setInt(2, customerID);
                ps.setInt(3, vehicleID);
                ps.setDate(4, Date.valueOf(purchaseDate));
                ps.setDouble(5, amount);
                ps.setInt(6, oldPurchaseID);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error updating purchase: " + e.getMessage(), e);
        }
    }

    
public boolean deletePurchase(int purchaseID) {

    String findVehicle =
            "SELECT VEHICLEID FROM PURCHASES WHERE PURCHASEID = ?";

    String deletePayments =
            "DELETE FROM PAYMENTS WHERE PURCHASEID = ?";

    String deletePurchase =
            "DELETE FROM PURCHASES WHERE PURCHASEID = ?";

    String restoreVehicle =
            "UPDATE VEHICLES SET AVAILABLE = 'Y' WHERE VEHICLEID = ?";

    try (Connection con = DBConnection.getConnection()) {

        if (con == null) {
            throw new RuntimeException("Database connection unavailable.");
        }

        con.setAutoCommit(false);

        try {

            int vehicleID;

            // Step 1: Find the vehicle
            try (PreparedStatement ps = con.prepareStatement(findVehicle)) {

                ps.setInt(1, purchaseID);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        con.rollback();
                        return false;
                    }

                    vehicleID = rs.getInt("VEHICLEID");
                }
            }

            // Step 2: Delete associated payments
            try (PreparedStatement ps = con.prepareStatement(deletePayments)) {

                ps.setInt(1, purchaseID);
                ps.executeUpdate();
            }

            // Step 3: Delete purchase
            try (PreparedStatement ps = con.prepareStatement(deletePurchase)) {

                ps.setInt(1, purchaseID);
                ps.executeUpdate();
            }

            // Step 4: Restore vehicle availability
            try (PreparedStatement ps = con.prepareStatement(restoreVehicle)) {

                ps.setInt(1, vehicleID);
                ps.executeUpdate();
            }

            // Step 5: Commit transaction
            con.commit();

            return true;

        } catch (Exception e) {

            con.rollback();

            throw new RuntimeException(
                    "Purchase deletion failed: " + e.getMessage(), e
            );

        } finally {

            con.setAutoCommit(true);
        }

    } catch (SQLException e) {

        throw new RuntimeException(
                "Database error: " + e.getMessage(), e
        );
    }
}

}