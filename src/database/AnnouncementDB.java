package src.database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AnnouncementDB {

    private final Connection connection;

    public AnnouncementDB() {
        connection = DBConnection.getConnection();
    }

    // Add announcement
    public boolean addAnnouncement(
            String title,
            String message,
            String priority,
            String postedBy) {

        String sql = "INSERT INTO SYSTEM_ANNOUNCEMENTS "
                + "(TITLE, MESSAGE, PRIORITY, POSTED_BY) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, message);
            ps.setString(3, priority);
            ps.setString(4, postedBy);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Announcement Error: " + e.getMessage());
            return false;
        }
    }

    // Get all announcements
    public List<Map<String, Object>> getAnnouncements() {

        List<Map<String, Object>> announcements = new ArrayList<>();

        String sql = "SELECT ANNOUNCEMENT_ID, TITLE, MESSAGE, "
                + "PRIORITY, POSTED_BY, POSTED_DATE "
                + "FROM SYSTEM_ANNOUNCEMENTS "
                + "ORDER BY POSTED_DATE DESC";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> announcement = new LinkedHashMap<>();

                announcement.put("announcementId",
                        rs.getInt("ANNOUNCEMENT_ID"));

                announcement.put("title",
                        rs.getString("TITLE"));

                announcement.put("message",
                        rs.getString("MESSAGE"));

                announcement.put("priority",
                        rs.getString("PRIORITY"));

                announcement.put("postedBy",
                        rs.getString("POSTED_BY"));

                announcement.put("postedDate",
                        rs.getTimestamp("POSTED_DATE"));

                announcements.add(announcement);
            }

        } catch (SQLException e) {
            System.out.println("Announcement Error: " + e.getMessage());
        }

        return announcements;
    }
}
