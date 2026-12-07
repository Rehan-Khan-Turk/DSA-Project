package src.database;
import src.Models.customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
public class CustomerDB {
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
public void viewAllCustomers() {
    String sql = "SELECT * FROM CAR_CUSTOMERS";
    try (Connection con = DBConnection.getConnection();PreparedStatement ps = con.prepareStatement(sql);java.sql.ResultSet rs = ps.executeQuery()) {
        System.out.println("\n--- CUSTOMER RECORDS ---");
        while (rs.next()) {
            System.out.println("Customer ID: " + rs.getInt("CUSTOMERID"));
            System.out.println("Name: " + rs.getString("NAME"));
            System.out.println("Phone: " + rs.getString("PHONE"));
            System.out.println("Email: " + rs.getString("EMAIL"));
            System.out.println("Address: " + rs.getString("ADDRESS"));
            System.out.println("CNIC: " + rs.getString("CNIC"));
            System.out.println("-------------------------");
        }
    } catch (SQLException e) {
        System.out.println("Error retrieving customers:");
        e.printStackTrace();
    }
}
public void searchCustomer(int customerID) {
    String sql = "SELECT * FROM CAR_CUSTOMERS WHERE CUSTOMERID = ?";
    try (Connection con = DBConnection.getConnection()) {
        if (con == null) {
            System.out.println("Database connection unavailable.");
            return;
        }
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerID);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("\n--- CUSTOMER FOUND ---");
                    System.out.println("Customer ID: " + rs.getInt("CUSTOMERID"));
                    System.out.println("Name: " + rs.getString("NAME"));
                    System.out.println("Phone: " + rs.getString("PHONE"));
                    System.out.println("Email: " + rs.getString("EMAIL"));
                    System.out.println("Address: " + rs.getString("ADDRESS"));
                    System.out.println("CNIC: " + rs.getString("CNIC"));
                } else {
                    System.out.println("Customer not found!");
                }
            }
        }
    } catch (SQLException e) {
        System.out.println("Error searching customer:");
        e.printStackTrace();
    }
}
public void updateCustomer(int customerID, String phone,String email, String address) {
    String sql = "UPDATE CAR_CUSTOMERS " + "SET PHONE = ?, EMAIL = ?, ADDRESS = ? " +"WHERE CUSTOMERID = ?";
    try (Connection con = DBConnection.getConnection()) {
        if (con == null) {
            System.out.println("Database connection unavailable.");
            return;
        }
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, phone);
            ps.setString(2, email);
            ps.setString(3, address);
            ps.setInt(4, customerID);
            int result = ps.executeUpdate();
            if (result > 0) {
                System.out.println("Customer updated successfully!");
            } else {
                System.out.println("Customer not found!");
            }
        }
    } catch (SQLException e) {
        System.out.println("Error updating customer:");
        e.printStackTrace();
    }
}
public void deleteCustomer(int customerID) {
    String sql = "DELETE FROM CAR_CUSTOMERS WHERE CUSTOMERID = ?";
    try (Connection con = DBConnection.getConnection()) {
        if (con == null) {
            System.out.println("Database connection unavailable.");
            return;
        }
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerID);
            int result = ps.executeUpdate();
            if (result > 0) {
                System.out.println("Customer deleted successfully!");
            } else {
                System.out.println("Customer not found!");
            }
        }
    } catch (SQLException e) {
        System.out.println("Error deleting customer:");
        e.printStackTrace();
    }
}

}
