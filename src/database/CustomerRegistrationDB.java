
package src.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class CustomerRegistrationDB {

    private static final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public boolean registerCustomer(
            String name,
            String email,
            String password,
            String phone,
            String address,
            String cnic) {

        String customerSQL =
                "INSERT INTO CAR_CUSTOMERS " +
                "(CUSTOMERID, NAME, PHONE, EMAIL, ADDRESS, CNIC) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        String userSQL =
                "INSERT INTO APP_USERS " +
                "(USERID, USERNAME, NAME, EMAIL, PASSWORD, PHONE, ROLE, ACTIVE) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }

            con.setAutoCommit(false);

            try {
                // Check whether email already exists
                String checkSQL =
                        "SELECT COUNT(*) FROM APP_USERS WHERE LOWER(EMAIL) = LOWER(?)";

                try (PreparedStatement checkPS = con.prepareStatement(checkSQL)) {
                    checkPS.setString(1, email);

                    try (ResultSet rs = checkPS.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            throw new RuntimeException("Email is already registered.");
                        }
                    }
                }

                // Generate IDs using Oracle sequences
                int customerID;
                int userID;

                try (PreparedStatement ps =
                             con.prepareStatement(
                                     "SELECT SEQ_CAR_CUSTOMERS.NEXTVAL FROM DUAL");
                     ResultSet rs = ps.executeQuery()) {

                    rs.next();
                    customerID = rs.getInt(1);
                }

                try (PreparedStatement ps =
                             con.prepareStatement(
                                     "SELECT SEQ_APP_USERS.NEXTVAL FROM DUAL");
                     ResultSet rs = ps.executeQuery()) {

                    rs.next();
                    userID = rs.getInt(1);
                }

                // Generate username from email
                String baseUsername =
                        email.substring(0, email.indexOf('@')).toLowerCase();

                String username = baseUsername;
                int suffix = 1;

                String usernameSQL =
                        "SELECT COUNT(*) FROM APP_USERS WHERE LOWER(USERNAME) = LOWER(?)";

                while (true) {
                    try (PreparedStatement ps = con.prepareStatement(usernameSQL)) {
                        ps.setString(1, username);

                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();

                            if (rs.getInt(1) == 0) {
                                break;
                            }
                        }
                    }

                    username = baseUsername + suffix++;
                }

                // Save customer details
                try (PreparedStatement ps = con.prepareStatement(customerSQL)) {
                    ps.setInt(1, customerID);
                    ps.setString(2, name);
                    ps.setString(3, phone);
                    ps.setString(4, email);
                    ps.setString(5, address);
                    ps.setString(6, cnic);

                    ps.executeUpdate();
                }

                // Hash password
                String hashedPassword = passwordEncoder.encode(password);

                // Save customer login account
                try (PreparedStatement ps = con.prepareStatement(userSQL)) {
                    ps.setInt(1, userID);
                    ps.setString(2, username);
                    ps.setString(3, name);
                    ps.setString(4, email);
                    ps.setString(5, hashedPassword);
                    ps.setString(6, phone);
                    ps.setString(7, "Customer");
                    ps.setString(8, "Y");

                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (Exception e) {
                con.rollback();
                throw new RuntimeException(
                        "Customer registration failed: " + e.getMessage(), e);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Registration database error: " + e.getMessage(), e);
        }
    }
}
