
package src.database;

import src.Models.purchase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class PurchaseDB {

    public boolean addPurchase(purchase p) {

        String sql = "INSERT INTO PURCHASES " +
                "(PURCHASEID, CUSTOMERID, VEHICLEID, PURCHASEDATE, AMOUNT) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, p.getPurchaseID());
                ps.setInt(2, p.getCustomerID());
                ps.setInt(3, p.getVehicleID());
                ps.setDate(4, Date.valueOf(p.getPurchaseDate()));
                ps.setDouble(5, p.getAmount());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error adding purchase: " + e.getMessage(), e);
        }
    }

    public List<purchase> viewAllPurchases() {

        List<purchase> purchases = new ArrayList<>();
        String sql = "SELECT * FROM PURCHASES";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);ResultSet rs = ps.executeQuery()) {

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

    public boolean updatePurchase(int purchaseID, int customerID, double amount) {

        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative.");
        }

        String sql = "UPDATE PURCHASES " +
                "SET CUSTOMERID = ?, AMOUNT = ? " +
                "WHERE PURCHASEID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, customerID);
                ps.setDouble(2, amount);
                ps.setInt(3, purchaseID);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error updating purchase: " + e.getMessage(), e);
        }
    }

    public boolean deletePurchase(int purchaseID) {

        String sql = "DELETE FROM PURCHASES WHERE PURCHASEID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, purchaseID);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Purchase could not be deleted: " + e.getMessage(), e);
        }
    }
}
