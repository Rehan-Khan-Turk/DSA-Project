package src.api;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import src.database.ActivityLogDB;
import src.database.DatabaseService;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/activity-logs")
@CrossOrigin(origins = "*")
public class ActivityLogController {
    private final ActivityLogDB activityLogDB;
    public ActivityLogController() {
        DatabaseService databaseService = new DatabaseService();
        this.activityLogDB = databaseService.getActivityLogDB();
    }
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getActivityLogs() {

        List<Map<String, Object>> logs =
                activityLogDB.getActivityLogs();

        return ResponseEntity.ok(logs);
    }
}
