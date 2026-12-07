
package src.database;

import src.Models.payment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class PaymentDB {

    public boolean addPayment(payment p) {

        String sql = "INSERT INTO PAYMENTS " +
                "(PAYMENTID, PURCHASEID, CUSTOMERNAME, TOTALAMOUNT, " +
                "AMOUNTPAID, PAYMENTMETHOD, PAYMENTDATE) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, p.getPaymentId());
                ps.setInt(2, p.getPurchaseId());
                ps.setString(3, p.getCustomerName());
                ps.setDouble(4, p.getTotalAmount());
                ps.setDouble(5, p.getAmountPaid());
                ps.setString(6, p.getPaymentMethod());
                ps.setDate(7, Date.valueOf(p.getPaymentDate()));

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error adding payment: " + e.getMessage(), e);
        }
    }

    public List<payment> viewAllPayments() {

        List<payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM PAYMENTS";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    payment p = new payment(
                            rs.getInt("PAYMENTID"),
                            rs.getInt("PURCHASEID"),
                            rs.getString("CUSTOMERNAME"),
                            rs.getDouble("TOTALAMOUNT"),
                            rs.getDouble("AMOUNTPAID"),
                            rs.getString("PAYMENTMETHOD"),
                            rs.getDate("PAYMENTDATE").toLocalDate()
                    );

                    payments.add(p);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving payments: " + e.getMessage(), e);
        }

        return payments;
    }

    public payment searchPayment(int paymentID) {

        String sql = "SELECT * FROM PAYMENTS WHERE PAYMENTID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, paymentID);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        return new payment(
                                rs.getInt("PAYMENTID"),
                                rs.getInt("PURCHASEID"),
                                rs.getString("CUSTOMERNAME"),
                                rs.getDouble("TOTALAMOUNT"),
                                rs.getDouble("AMOUNTPAID"),
                                rs.getString("PAYMENTMETHOD"),
                                rs.getDate("PAYMENTDATE").toLocalDate()
                        );
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error searching payment: " + e.getMessage(), e);
        }

        return null;
    }

    public boolean updatePayment(int paymentID, double amountPaid, String paymentMethod) {

        if (!Double.isFinite(amountPaid) || amountPaid < 0) {
            throw new IllegalArgumentException("Invalid amount paid.");
        }

        if (paymentMethod == null ||
                !(paymentMethod.equalsIgnoreCase("Cash") ||
                  paymentMethod.equalsIgnoreCase("Bank Transfer"))) {
            throw new IllegalArgumentException("Payment method must be Cash or Bank Transfer.");
        }

        String sql = "UPDATE PAYMENTS " +
                "SET AMOUNTPAID = ?, PAYMENTMETHOD = ? " +
                "WHERE PAYMENTID = ? AND ? <= TOTALAMOUNT";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setDouble(1, amountPaid);
                ps.setString(2, paymentMethod);
                ps.setInt(3, paymentID);
                ps.setDouble(4, amountPaid);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error updating payment: " + e.getMessage(), e);
        }
    }

    public boolean deletePayment(int paymentID) {

        String sql = "DELETE FROM PAYMENTS WHERE PAYMENTID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, paymentID);
                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting payment: " + e.getMessage(), e);
        }
    }
}
