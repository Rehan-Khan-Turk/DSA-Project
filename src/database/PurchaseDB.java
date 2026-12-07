
package src.database;

import src.Models.purchase;
import java.sql.Connection;
import java.sql.PreparedStatement;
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

        try (Connection connection = con;
             PreparedStatement ps = connection.prepareStatement(sql)) {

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
}
