package src.database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ActivityLogDB {

    private Connection connection;

    public ActivityLogDB() {
        connection = DBConnection.getConnection();
    }

    public boolean addActivityLog(int userID, String action,
                                  String entityName, int entityID,
                                  String details) {

        String sql = "INSERT INTO ACTIVITY_LOGS "
                + "(USERID, ACTION, ENTITY_NAME, ENTITY_ID, DETAILS, ACTION_DATE) "
                + "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";

        try {
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setInt(1, userID);
            ps.setString(2, action);
            ps.setString(3, entityName);
            ps.setInt(4, entityID);
            ps.setString(5, details);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Activity Log Error: " + e.getMessage());
            return false;
        }
    }

    public void viewActivityLogs() {

        String sql = "SELECT * FROM ACTIVITY_LOGS ORDER BY ACTION_DATE DESC";

        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            java.sql.ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                System.out.println("Log ID: " + rs.getInt("LOGID"));
                System.out.println("User ID: " + rs.getInt("USERID"));
                System.out.println("Action: " + rs.getString("ACTION"));
                System.out.println("Entity: " + rs.getString("ENTITY_NAME"));
                System.out.println("Entity ID: " + rs.getInt("ENTITY_ID"));
                System.out.println("Details: " + rs.getString("DETAILS"));
                System.out.println("Date: " + rs.getTimestamp("ACTION_DATE"));
                System.out.println("----------------------------");
            }

        } catch (SQLException e) {
            System.out.println("Activity Log Error: " + e.getMessage());
        }
    }
}

    

