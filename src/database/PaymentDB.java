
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

        validatePayment(
                p.getCustomerName(),
                p.getTotalAmount(),
                p.getAmountPaid(),
                p.getPaymentMethod(),
                p.getPaymentDate()
        );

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

        String sql = "SELECT * FROM PAYMENTS ORDER BY PAYMENTID";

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

    public boolean updatePayment(
            int paymentID,
            String customerName,
            double totalAmount,
            double amountPaid,
            String paymentMethod,
            java.time.LocalDate paymentDate) {

        validatePayment(
                customerName,
                totalAmount,
                amountPaid,
                paymentMethod,
                paymentDate
        );

        String sql = "UPDATE PAYMENTS SET " +
                "CUSTOMERNAME = ?, " +
                "TOTALAMOUNT = ?, " +
                "AMOUNTPAID = ?, " +
                "PAYMENTMETHOD = ?, " +
                "PAYMENTDATE = ? " +
                "WHERE PAYMENTID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, customerName);
                ps.setDouble(2, totalAmount);
                ps.setDouble(3, amountPaid);
                ps.setString(4, paymentMethod);
                ps.setDate(5, Date.valueOf(paymentDate));
                ps.setInt(6, paymentID);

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

    private void validatePayment(
            String customerName,
            double totalAmount,
            double amountPaid,
            String paymentMethod,
            java.time.LocalDate paymentDate) {

        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }

        if (!Double.isFinite(totalAmount) || totalAmount <= 0) {
            throw new IllegalArgumentException("Total amount must be greater than zero.");
        }

        if (!Double.isFinite(amountPaid) ||
                amountPaid < 0 ||
                amountPaid > totalAmount) {
            throw new IllegalArgumentException(
                    "Amount paid must be between zero and total amount."
            );
        }

        if (paymentMethod == null ||
                !(paymentMethod.equalsIgnoreCase("Cash") ||
                paymentMethod.equalsIgnoreCase("Bank Transfer"))) {
            throw new IllegalArgumentException(
                    "Payment method must be Cash or Bank Transfer."
            );
        }

        if (paymentDate == null) {
            throw new IllegalArgumentException("Payment date cannot be empty.");
        }
    }
}
