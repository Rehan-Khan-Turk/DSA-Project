
package src.database;

import src.Models.payment;
import java.sql.Connection;
import java.sql.PreparedStatement;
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

        try (Connection connection = con;
             PreparedStatement ps = connection.prepareStatement(sql)) {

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
}
