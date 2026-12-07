package src.database;
import src.Models.purchase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;

public class PurchaseDB {

    public void addPurchase(purchase p) {

        String sql = "INSERT INTO PURCHASES " +
                "(PURCHASEID, CUSTOMERID, VEHICLEID, PURCHASEDATE, AMOUNT) " +
                "VALUES (?, ?, ?, ?, ?)";

        Connection con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection unavailable.");
            return;
        }

        try (Connection connection = con; PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, p.getPurchaseID());
            ps.setInt(2, p.getCustomerID());
            ps.setInt(3, p.getVehicleID());
            ps.setDate(4, Date.valueOf(p.getPurchaseDate()));
            ps.setDouble(5, p.getAmount());

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("Purchase saved in Oracle successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Error saving purchase:");
            e.printStackTrace();
        }
    }
    public void viewAllPurchases() {
        String sql = "SELECT * FROM PURCHASES";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection unavailable.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);ResultSet rs = ps.executeQuery()) {
                System.out.println("\n--- ALL PURCHASES ---");
                while (rs.next()) {
                    System.out.println("Purchase ID: " + rs.getInt("PURCHASEID"));
                    System.out.println("Customer ID: " + rs.getInt("CUSTOMERID"));
                    System.out.println("Vehicle ID: " + rs.getInt("VEHICLEID"));
                    System.out.println("Purchase Date: " + rs.getDate("PURCHASEDATE"));
                    System.out.println("Amount: " + rs.getDouble("AMOUNT"));
                    System.out.println("-------------------------");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving purchases:");
            e.printStackTrace();
        }
    }
    public void searchPurchase(int purchaseID) {
        String sql = "SELECT * FROM PURCHASES WHERE PURCHASEID = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection unavailable.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, purchaseID);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("\n--- PURCHASE FOUND ---");
                        System.out.println("Purchase ID: " + rs.getInt("PURCHASEID"));
                        System.out.println("Customer ID: " + rs.getInt("CUSTOMERID"));
                        System.out.println("Vehicle ID: " + rs.getInt("VEHICLEID"));
                        System.out.println("Purchase Date: " + rs.getDate("PURCHASEDATE"));
                        System.out.println("Amount: " + rs.getDouble("AMOUNT"));
                    } else {
                        System.out.println("Purchase not found!");
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error searching purchase:");
            e.printStackTrace();
        }
    }
    public void updatePurchase(int purchaseID, int customerID,double amount) {
        String sql = "UPDATE PURCHASES " +
                "SET CUSTOMERID = ?, AMOUNT = ? " +
                "WHERE PURCHASEID = ?";
        if (amount < 0) {
            System.out.println("Amount cannot be negative!");
            return;
        }
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection unavailable.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, customerID);
                ps.setDouble(2, amount);
                ps.setInt(3, purchaseID);
                int result = ps.executeUpdate();
                if (result > 0) {
                    System.out.println("Purchase updated successfully!");
                } else {
                    System.out.println("Purchase not found!");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error updating purchase:");
            e.printStackTrace();
        }
    }
    public void deletePurchase(int purchaseID) {
        String sql = "DELETE FROM PURCHASES WHERE PURCHASEID = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection unavailable.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, purchaseID);
                int result = ps.executeUpdate();
                if (result > 0) {
                    System.out.println("Purchase deleted successfully!");
                } else {
                    System.out.println("Purchase not found!");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error deleting purchase:");
            System.out.println("A purchase linked to a payment cannot be deleted.");
            e.printStackTrace();
        }
    }
}

