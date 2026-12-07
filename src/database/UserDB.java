
package src.database;

import src.Models.user;
import java.sql.Connection;
import java.sql.PreparedStatement;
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

        try (Connection connection = con;
             PreparedStatement ps = connection.prepareStatement(sql)) {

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
}
