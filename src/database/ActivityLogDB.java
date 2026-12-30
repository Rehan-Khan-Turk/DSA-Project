
package src.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ActivityLogDB {

    private Connection connection;

    public ActivityLogDB() {
        connection = DBConnection.getConnection();
    }

    // Insert activity log
    public boolean addActivityLog(int userID, String action,
                                  String entityName, int entityID,
                                  String details) {

        String sql = "INSERT INTO ACTIVITY_LOGS "
                + "(USERID, ACTION, ENTITY_NAME, ENTITY_ID, DETAILS, ACTION_DATE) "
                + "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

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

    // Get activity logs for website
    public List<Map<String, Object>> getActivityLogs() {

        List<Map<String, Object>> logs = new ArrayList<>();

        String sql = "SELECT LOGID, USERID, ACTION, ENTITY_NAME, "
                + "ENTITY_ID, DETAILS, ACTION_DATE "
                + "FROM ACTIVITY_LOGS ORDER BY ACTION_DATE DESC";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> log = new LinkedHashMap<>();

                log.put("logId", rs.getInt("LOGID"));

                log.put("userId", rs.getObject("USERID"));

                log.put("action", rs.getString("ACTION"));

                log.put("entityName", rs.getString("ENTITY_NAME"));

                log.put("entityId", rs.getObject("ENTITY_ID"));

                log.put("details", rs.getString("DETAILS"));

                log.put("actionDate", rs.getTimestamp("ACTION_DATE"));

                logs.add(log);
            }

        } catch (SQLException e) {
            System.out.println("Activity Log Error: " + e.getMessage());
        }

        return logs;
    }

    // Existing console display method
    public void viewActivityLogs() {

        List<Map<String, Object>> logs = getActivityLogs();

        for (Map<String, Object> log : logs) {

            System.out.println("Log ID: " + log.get("logId"));
            System.out.println("User ID: " + log.get("userId"));
            System.out.println("Action: " + log.get("action"));
            System.out.println("Entity: " + log.get("entityName"));
            System.out.println("Entity ID: " + log.get("entityId"));
            System.out.println("Details: " + log.get("details"));
            System.out.println("Date: " + log.get("actionDate"));

            System.out.println("----------------------------");
        }
    }
}
