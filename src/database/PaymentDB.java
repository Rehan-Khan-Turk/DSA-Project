package src.database;
import src.Models.payment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;

public class PaymentDB {

    public void addPayment(payment p) {

        String sql = "INSERT INTO PAYMENTS " +
                "(PAYMENTID, PURCHASEID, CUSTOMERNAME, TOTALAMOUNT, " +
                "AMOUNTPAID, PAYMENTMETHOD, PAYMENTDATE) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection unavailable.");
            return;
        }

        try (Connection connection = con;PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, p.getPaymentId());
            ps.setInt(2, p.getPurchaseId());
            ps.setString(3, p.getCustomerName());
            ps.setDouble(4, p.getTotalAmount());
            ps.setDouble(5, p.getAmountPaid());
            ps.setString(6, p.getPaymentMethod());
            ps.setDate(7, Date.valueOf(p.getPaymentDate()));

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("Payment saved in Oracle successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Error saving payment:");
            e.printStackTrace();
        }
    }
    public void viewAllPayments() {
        String sql = "SELECT * FROM PAYMENTS";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection unavailable.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);ResultSet rs = ps.executeQuery()) {
                System.out.println("\n--- ALL PAYMENTS ---");
                while (rs.next()) {
                    System.out.println("Payment ID: " + rs.getInt("PAYMENTID"));
                    System.out.println("Purchase ID: " + rs.getInt("PURCHASEID"));
                    System.out.println("Customer Name: " + rs.getString("CUSTOMERNAME"));
                    System.out.println("Total Amount: " + rs.getDouble("TOTALAMOUNT"));
                    System.out.println("Amount Paid: " + rs.getDouble("AMOUNTPAID"));
                    System.out.println("Payment Method: " + rs.getString("PAYMENTMETHOD"));
                    System.out.println("Payment Date: " + rs.getDate("PAYMENTDATE"));
                    System.out.println("-------------------------");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving payments:");
            e.printStackTrace();
        }
    }
    public void searchPayment(int paymentID) {
        String sql = "SELECT * FROM PAYMENTS WHERE PAYMENTID = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection unavailable.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, paymentID);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("\n--- PAYMENT FOUND ---");
                        System.out.println("Payment ID: " + rs.getInt("PAYMENTID"));
                        System.out.println("Purchase ID: " + rs.getInt("PURCHASEID"));
                        System.out.println("Customer Name: " + rs.getString("CUSTOMERNAME"));
                        System.out.println("Total Amount: " + rs.getDouble("TOTALAMOUNT"));
                        System.out.println("Amount Paid: " + rs.getDouble("AMOUNTPAID"));
                        System.out.println("Payment Method: " + rs.getString("PAYMENTMETHOD"));
                        System.out.println("Payment Date: " + rs.getDate("PAYMENTDATE"));
                    } else {
                        System.out.println("Payment not found!");
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error searching payment:");
            e.printStackTrace();
        }
    }
    public void updatePayment(int paymentID, double amountPaid,String paymentMethod) {
        String sql = "UPDATE PAYMENTS " +
                "SET AMOUNTPAID = ?, PAYMENTMETHOD = ? " +
                "WHERE PAYMENTID = ?";
        if (amountPaid < 0) {
            System.out.println("Amount paid cannot be negative!");
            return;
        }
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection unavailable.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setDouble(1, amountPaid);
                ps.setString(2, paymentMethod);
                ps.setInt(3, paymentID);
                int result = ps.executeUpdate();
                if (result > 0) {
                    System.out.println("Payment updated successfully!");
                } else {
                    System.out.println("Payment not found!");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error updating payment:");
            e.printStackTrace();
        }
    }
    public void deletePayment(int paymentID) {
        String sql = "DELETE FROM PAYMENTS WHERE PAYMENTID = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection unavailable.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, paymentID);
                int result = ps.executeUpdate();
                if (result > 0) {
                    System.out.println("Payment deleted successfully!");
                } else {
                    System.out.println("Payment not found!");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error deleting payment:");
            e.printStackTrace();
        }
    }
}

