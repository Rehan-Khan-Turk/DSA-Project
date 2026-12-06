package src.database;
import src.Models.customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
public class customerdb {
    public void addCustomer(customer c) {
        String sql = "INSERT INTO CAR_CUSTOMERS " +
                "(CUSTOMERID, NAME, PHONE, EMAIL, ADDRESS, CNIC) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        Connection con = DBConnection.getConnection();
        if (con == null) {
            System.out.println("Database connection unavailable.");
            return;
        }
        try (Connection connection = con;
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, c.getcustomerid());
            ps.setString(2, c.getname());
            ps.setString(3, c.getphone());
            ps.setString(4, c.getemail());
            ps.setString(5, c.getaddress());
            ps.setString(6, c.getcnic());
            int result = ps.executeUpdate();
            if (result > 0) {
                System.out.println("Customer saved in Oracle successfully!");
            }
        } catch (SQLException e) {
            System.out.println("Error saving customer:");
            e.printStackTrace();
        }
    }
}
