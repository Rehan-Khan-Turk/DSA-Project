package src.api;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import src.database.AnnouncementDB;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/announcements")
@CrossOrigin(origins = "*")
public class AnnouncementController {

    private final AnnouncementDB announcementDB;

    public AnnouncementController() {
        this.announcementDB = new AnnouncementDB();
    }

    // Get all announcements
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAnnouncements() {

        List<Map<String, Object>> announcements =
                announcementDB.getAnnouncements();

        return ResponseEntity.ok(announcements);
    }

    // Add announcement
    @PostMapping
    public ResponseEntity<String> addAnnouncement(
            @RequestBody AnnouncementRequest request) {

        if (request.getTitle() == null ||
                request.getTitle().trim().isEmpty() ||
                request.getMessage() == null ||
                request.getMessage().trim().isEmpty() ||
                request.getPostedBy() == null ||
                request.getPostedBy().trim().isEmpty()) {

            return ResponseEntity.badRequest()
                    .body("Title, message and posted by are required.");
        }

        String priority = request.getPriority();

        if (priority == null || priority.trim().isEmpty()) {
            priority = "NORMAL";
        }

        priority = priority.trim().toUpperCase();

        if (!priority.equals("NORMAL") &&
                !priority.equals("IMPORTANT") &&
                !priority.equals("URGENT")) {

            return ResponseEntity.badRequest()
                    .body("Invalid announcement priority.");
        }

        boolean result = announcementDB.addAnnouncement(
                request.getTitle().trim(),
                request.getMessage().trim(),
                priority,
                request.getPostedBy().trim()
        );

        if (result) {
            return ResponseEntity.ok("Announcement added successfully!");
        }

        return ResponseEntity.badRequest()
                .body("Announcement could not be added.");
    }

    public static class AnnouncementRequest {

        private String title;
        private String message;
        private String priority;
        private String postedBy;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getPriority() {
            return priority;
        }

        public void setPriority(String priority) {
            this.priority = priority;
        }

        public String getPostedBy() {
            return postedBy;
        }

        public void setPostedBy(String postedBy) {
            this.postedBy = postedBy;
        }
    }
}
