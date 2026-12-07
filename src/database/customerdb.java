package src.database;
import src.Models.customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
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

        List<customer> customers = new ArrayList<>();

        String sql = "SELECT * FROM CAR_CUSTOMERS";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);ResultSet rs = ps.executeQuery()) {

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
    public boolean updateCustomer(
            int customerID,
            String phone,
            String email,
            String address) {

        String sql = "UPDATE CAR_CUSTOMERS " +
                "SET PHONE = ?, EMAIL = ?, ADDRESS = ? " +
                "WHERE CUSTOMERID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, phone);
                ps.setString(2, email);
                ps.setString(3, address);
                ps.setInt(4, customerID);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error updating customer: " + e.getMessage(), e);
        }
    }

    public boolean deleteCustomer(int customerID) {

        String sql = "DELETE FROM CAR_CUSTOMERS WHERE CUSTOMERID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, customerID);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting customer: " + e.getMessage(), e);
        }
    }
}
