
package src.database;

import src.Models.customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;

public class CustomerDB {

    public boolean addCustomer(customer c) {

        String sql = "INSERT INTO CAR_CUSTOMERS " +
                "(CUSTOMERID, NAME, PHONE, EMAIL, ADDRESS, CNIC) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, c.getcustomerid());
                ps.setString(2, c.getname());
                ps.setString(3, c.getphone());
                ps.setString(4, c.getemail());
                ps.setString(5, c.getaddress());
                ps.setString(6, c.getcnic());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error adding customer: " + e.getMessage(), e);
        }
    }

    public List<customer> viewAllCustomers() {

        List<customer> customers = new LinkedList<>();

        String sql = "SELECT * FROM CAR_CUSTOMERS";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    customer c = new customer(
                            rs.getInt("CUSTOMERID"),
                            rs.getString("NAME"),
                            rs.getString("PHONE"),
                            rs.getString("EMAIL"),
                            rs.getString("ADDRESS"),
                            rs.getString("CNIC")
                    );

                    customers.add(c);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving customers: " + e.getMessage(), e);
        }

        return customers;
    }

    public customer searchCustomer(int customerID) {

        String sql = "SELECT * FROM CAR_CUSTOMERS WHERE CUSTOMERID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, customerID);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        return new customer(
                                rs.getInt("CUSTOMERID"),
                                rs.getString("NAME"),
                                rs.getString("PHONE"),
                                rs.getString("EMAIL"),
                                rs.getString("ADDRESS"),
                                rs.getString("CNIC")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error searching customer: " + e.getMessage(), e);
        }

        return null;
    }

    // UPDATED CUSTOMER METHOD
    public boolean updateCustomer(
            int customerID,
            String name,
            String phone,
            String email,
            String address,
            String cnic) {

        String sql = "UPDATE CAR_CUSTOMERS " +
                "SET NAME = ?, PHONE = ?, EMAIL = ?, ADDRESS = ?, CNIC = ? " +
                "WHERE CUSTOMERID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, phone);
                ps.setString(3, email);
                ps.setString(4, address);
                ps.setString(5, cnic);
                ps.setInt(6, customerID);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error updating customer: " + e.getMessage(), e);
        }
    }

   
public boolean deleteCustomer(int customerID) {

    String checkPurchase =
            "SELECT COUNT(*) FROM PURCHASES WHERE CUSTOMERID = ?";

    String deleteCustomer =
            "DELETE FROM CAR_CUSTOMERS WHERE CUSTOMERID = ?";

    try (Connection con = DBConnection.getConnection()) {

        if (con == null) {
            throw new RuntimeException("Database connection unavailable.");
        }

        // Check purchase history first
        try (PreparedStatement ps = con.prepareStatement(checkPurchase)) {

            ps.setInt(1, customerID);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next() && rs.getInt(1) > 0) {
                    throw new IllegalStateException(
                        "Customer cannot be deleted because purchase history exists."
                    );
                }
            }
        }

        // Delete customer only if no purchase exists
        try (PreparedStatement ps = con.prepareStatement(deleteCustomer)) {

            ps.setInt(1, customerID);
            return ps.executeUpdate() > 0;
        }

    } catch (SQLException e) {
        throw new RuntimeException(
            "Error deleting customer: " + e.getMessage(), e
        );
    }
}

}
