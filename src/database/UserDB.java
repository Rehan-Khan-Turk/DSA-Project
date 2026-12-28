package src.database;

import src.Models.user;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedList;
import java.util.List;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class UserDB {

    private static final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public boolean addUser(user u) {

        String sql = "INSERT INTO APP_USERS (USERID, USERNAME, NAME, EMAIL, PASSWORD, PHONE, ROLE, ACTIVE) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                String hashedPassword = passwordEncoder.encode(u.getpassword());

                ps.setInt(1, u.getUserID());
                ps.setString(2, u.getUsername());
                ps.setString(3, u.getname());
                ps.setString(4, u.getemail());
                ps.setString(5, hashedPassword);
                ps.setString(6, u.getphone());
                ps.setString(7, u.getrole());
                ps.setString(8, u.isActive() ? "Y" : "N");

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error adding user: " + e.getMessage(), e);
        }
    }

    private boolean isBCryptPassword(String password) {
        return password != null &&
                (password.startsWith("$2a$") ||
                 password.startsWith("$2b$") ||
                 password.startsWith("$2y$"));
    }

    public user authenticateUser(String usernameOrEmail, String enteredPassword) {

        String sql = "SELECT * FROM APP_USERS WHERE LOWER(USERNAME) = LOWER(?) OR LOWER(EMAIL) = LOWER(?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, usernameOrEmail);
                ps.setString(2, usernameOrEmail);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        return null;
                    }

                    String storedPassword = rs.getString("PASSWORD");
                    boolean active = "Y".equalsIgnoreCase(rs.getString("ACTIVE"));

                    if (!active) {
                        return null;
                    }

                    boolean passwordMatches;

                    if (isBCryptPassword(storedPassword)) {
                        passwordMatches = passwordEncoder.matches(
                                enteredPassword, storedPassword);
                    } else {
                        passwordMatches = MessageDigest.isEqual(
                                storedPassword.getBytes(StandardCharsets.UTF_8),
                                enteredPassword.getBytes(StandardCharsets.UTF_8));
                    }

                    if (!passwordMatches) {
                        return null;
                    }

                    int userID = rs.getInt("USERID");

                    if (!isBCryptPassword(storedPassword)) {

                        String newHash = passwordEncoder.encode(enteredPassword);
                        String updateSQL = "UPDATE APP_USERS SET PASSWORD = ? WHERE USERID = ?";

                        try (PreparedStatement updatePS = con.prepareStatement(updateSQL)) {
                            updatePS.setString(1, newHash);
                            updatePS.setInt(2, userID);
                            updatePS.executeUpdate();
                        }
                    }

                    user u = new user(
                            userID,
                            rs.getString("USERNAME"),
                            rs.getString("NAME"),
                            rs.getString("EMAIL"),
                            isBCryptPassword(storedPassword)
                                    ? storedPassword
                                    : passwordEncoder.encode(enteredPassword),
                            rs.getString("PHONE"),
                            rs.getString("ROLE")
                    );

                    u.setActive(true);
                    return u;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error authenticating user: " + e.getMessage(), e);
        }
    }

    public user authenticateCustomer(String name, String email, String enteredPassword) {

        String sql = "SELECT * FROM APP_USERS " +
                "WHERE LOWER(NAME) = LOWER(?) " +
                "AND LOWER(EMAIL) = LOWER(?) " +
                "AND ROLE = 'Customer'";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, email);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        return null;
                    }

                    String storedPassword = rs.getString("PASSWORD");

                    if (!"Y".equalsIgnoreCase(rs.getString("ACTIVE"))) {
                        return null;
                    }

                    boolean passwordMatches;

                    if (isBCryptPassword(storedPassword)) {
                        passwordMatches = passwordEncoder.matches(
                                enteredPassword, storedPassword);
                    } else {
                        passwordMatches = MessageDigest.isEqual(
                                storedPassword.getBytes(StandardCharsets.UTF_8),
                                enteredPassword.getBytes(StandardCharsets.UTF_8));
                    }

                    if (!passwordMatches) {
                        return null;
                    }

                    int userID = rs.getInt("USERID");

                    if (!isBCryptPassword(storedPassword)) {

                        String newHash = passwordEncoder.encode(enteredPassword);

                        String updateSQL =
                                "UPDATE APP_USERS SET PASSWORD = ? WHERE USERID = ?";

                        try (PreparedStatement updatePS =
                                     con.prepareStatement(updateSQL)) {

                            updatePS.setString(1, newHash);
                            updatePS.setInt(2, userID);
                            updatePS.executeUpdate();
                        }
                    }

                    user customer = new user(
                            userID,
                            rs.getString("USERNAME"),
                            rs.getString("NAME"),
                            rs.getString("EMAIL"),
                            isBCryptPassword(storedPassword)
                                    ? storedPassword
                                    : passwordEncoder.encode(enteredPassword),
                            rs.getString("PHONE"),
                            rs.getString("ROLE")
                    );

                    customer.setActive(true);
                    return customer;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error authenticating customer: " + e.getMessage(), e);
        }
    }

    public List<user> viewAllUsers() {

        List<user> users = new LinkedList<>();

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

    public boolean updateUser(int userID, String name, String email, String phone, String role) {

        String sql = "UPDATE APP_USERS SET NAME = ?, EMAIL = ?, PHONE = ?, ROLE = ? WHERE USERID = ?";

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

        String deleteSessions =
                "DELETE FROM USER_SESSIONS WHERE USERID = ?";

        String deleteUser =
                "DELETE FROM APP_USERS WHERE USERID = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            boolean originalAutoCommit = con.getAutoCommit();

            try {
                con.setAutoCommit(false);

                try {

                    // Step 1: Delete associated sessions
                    try (PreparedStatement ps =
                                 con.prepareStatement(deleteSessions)) {

                        ps.setInt(1, userID);
                        ps.executeUpdate();
                    }

                    // Step 2: Delete user
                    int deleted;

                    try (PreparedStatement ps =
                                 con.prepareStatement(deleteUser)) {

                        ps.setInt(1, userID);
                        deleted = ps.executeUpdate();
                    }

                    if (deleted == 0) {
                        con.rollback();
                        return false;
                    }

                    // Step 3: Commit both operations
                    con.commit();

                    return true;

                } catch (Exception e) {

                    con.rollback();

                    throw new RuntimeException(
                            "Error deleting user: " + e.getMessage(), e);
                }

            } finally {
                con.setAutoCommit(originalAutoCommit);
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Database error deleting user: " + e.getMessage(), e);
        }
    }
}