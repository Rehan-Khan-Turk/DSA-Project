package src.database;
import src.Models.user;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDB {

    public void addUser(user u) {

        String sql = "INSERT INTO APP_USERS " +
                "(USERID, USERNAME, NAME, EMAIL, PASSWORD, PHONE, ROLE, ACTIVE) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection unavailable.");
            return;
        }

        try (Connection connection = con;PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, u.getUserID());
            ps.setString(2, u.getUsername());
            ps.setString(3, u.getname());
            ps.setString(4, u.getemail());
            ps.setString(5, u.getpassword());
            ps.setString(6, u.getphone());
            ps.setString(7, u.getrole());
            ps.setString(8, u.isActive() ? "Y" : "N");

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("User saved in Oracle successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Error saving user:");
            e.printStackTrace();
        }
    }
    public void viewAllUsers() {
        String sql = "SELECT * FROM APP_USERS";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection unavailable.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);ResultSet rs = ps.executeQuery()) {
                System.out.println("\n--- ALL USERS ---");
                while (rs.next()) {
                    System.out.println("User ID: " + rs.getInt("USERID"));
                    System.out.println("Username: " + rs.getString("USERNAME"));
                    System.out.println("Name: " + rs.getString("NAME"));
                    System.out.println("Email: " + rs.getString("EMAIL"));
                    System.out.println("Phone: " + rs.getString("PHONE"));
                    System.out.println("Role: " + rs.getString("ROLE"));
                    System.out.println("Active: " + rs.getString("ACTIVE"));
                    System.out.println("-------------------------");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving users:");
            e.printStackTrace();
        }
    }
    public void searchUser(int userID) {
        String sql = "SELECT * FROM APP_USERS WHERE USERID = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection unavailable.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, userID);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("\n--- USER FOUND ---");
                        System.out.println("User ID: " + rs.getInt("USERID"));
                        System.out.println("Username: " + rs.getString("USERNAME"));
                        System.out.println("Name: " + rs.getString("NAME"));
                        System.out.println("Email: " + rs.getString("EMAIL"));
                        System.out.println("Phone: " + rs.getString("PHONE"));
                        System.out.println("Role: " + rs.getString("ROLE"));
                        System.out.println("Active: " + rs.getString("ACTIVE"));
                    } else {
                        System.out.println("User not found!");
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error searching user:");
            e.printStackTrace();
        }
    }
    public void updateUser(int userID, String name,String email, String phone, String role) {
        String sql = "UPDATE APP_USERS " +
                "SET NAME = ?, EMAIL = ?, PHONE = ?, ROLE = ? " +
                "WHERE USERID = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection unavailable.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, phone);
                ps.setString(4, role);
                ps.setInt(5, userID);
                int result = ps.executeUpdate();
                if (result > 0) {
                    System.out.println("User updated successfully!");
                } else {
                    System.out.println("User not found!");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error updating user:");
            e.printStackTrace();
        }
    }
    public void deleteUser(int userID) {
        String sql = "DELETE FROM APP_USERS WHERE USERID = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection unavailable.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, userID);
                int result = ps.executeUpdate();
                if (result > 0) {
                    System.out.println("User deleted successfully!");
                } else {
                    System.out.println("User not found!");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error deleting user:");
            e.printStackTrace();
        }
    }
}

