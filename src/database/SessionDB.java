package src.database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class SessionDB {

    public boolean createSession(int userID, String token) {
        String sql = "INSERT INTO USER_SESSIONS (USERID, SESSION_TOKEN, LOGIN_TIME, EXPIRY_TIME, IS_ACTIVE) VALUES (?, ?, SYSTIMESTAMP, ?, 'Y')";
        Timestamp expiryTime = Timestamp.from(Instant.now().plus(8, ChronoUnit.HOURS));

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, userID);
                ps.setString(2, token);
                ps.setTimestamp(3, expiryTime);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error creating session: " + e.getMessage(), e);
        }
    }

    public boolean validateSession(String token) {
        String sql = "SELECT SESSIONID FROM USER_SESSIONS WHERE SESSION_TOKEN = ? AND IS_ACTIVE = 'Y' AND EXPIRY_TIME > SYSTIMESTAMP";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, token);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error validating session: " + e.getMessage(), e);
        }
    }

    public Integer getUserIdByToken(String token) {
        String sql = "SELECT USERID FROM USER_SESSIONS WHERE SESSION_TOKEN = ? AND IS_ACTIVE = 'Y' AND EXPIRY_TIME > SYSTIMESTAMP";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, token);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("USERID");
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving session user: " + e.getMessage(), e);
        }
        return null;
    }

    public boolean logout(String token) {
        String sql = "UPDATE USER_SESSIONS SET IS_ACTIVE = 'N' WHERE SESSION_TOKEN = ? AND IS_ACTIVE = 'Y'";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                throw new RuntimeException("Database connection unavailable.");
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, token);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error logging out: " + e.getMessage(), e);
        }
    }
}
