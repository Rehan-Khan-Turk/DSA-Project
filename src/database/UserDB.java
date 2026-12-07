
package src.database;

import src.Models.user;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDB {

    public boolean addUser(user u) {

        String sql = "INSERT INTO APP_USERS " +
                "(USERID, USERNAME, NAME, EMAIL, PASSWORD, PHONE, ROLE, ACTIVE) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, u.getUserID());
                ps.setString(2, u.getUsername());
                ps.setString(3, u.getname());
                ps.setString(4, u.getemail());
                ps.setString(5, u.getpassword());
                ps.setString(6, u.getphone());
                ps.setString(7, u.getrole());
                ps.setString(8, u.isActive() ? "Y" : "N");

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error adding user: " + e.getMessage(), e);
        }
    }

    public List<user> viewAllUsers() {

        List<user> users = new ArrayList<>();
        String sql = "SELECT * FROM APP_USERS";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    user u = new user(
                            rs.getInt("USERID"),
                            rs.getString("USERNAME"),
                            rs.getString("NAME"),
                            rs.getString("EMAIL"),
                            rs.getString("PASSWORD"),
                            rs.getString("PHONE"),
                            rs.getString("ROLE")
                    );

                    u.setActive("Y".equalsIgnoreCase(rs.getString("ACTIVE")));
                    users.add(u);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving users: " + e.getMessage(), e);
        }

        return users;
    }

    public user searchUser(int userID) {

        String sql = "SELECT * FROM APP_USERS WHERE USERID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, userID);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        user u = new user(
                                rs.getInt("USERID"),
                                rs.getString("USERNAME"),
                                rs.getString("NAME"),
                                rs.getString("EMAIL"),
                                rs.getString("PASSWORD"),
                                rs.getString("PHONE"),
                                rs.getString("ROLE")
                        );

                        u.setActive("Y".equalsIgnoreCase(rs.getString("ACTIVE")));
                        return u;
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error searching user: " + e.getMessage(), e);
        }

        return null;
    }

    public boolean updateUser(
            int userID,
            String name,
            String email,
            String phone,
            String role) {

        String sql = "UPDATE APP_USERS " +
                "SET NAME = ?, EMAIL = ?, PHONE = ?, ROLE = ? " +
                "WHERE USERID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, phone);
                ps.setString(4, role);
                ps.setInt(5, userID);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error updating user: " + e.getMessage(), e);
        }
    }

    public boolean deleteUser(int userID) {

        String sql = "DELETE FROM APP_USERS WHERE USERID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, userID);
                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting user: " + e.getMessage(), e);
        }
    }
}
