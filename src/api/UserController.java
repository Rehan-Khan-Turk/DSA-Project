package src.api;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import src.database.UserDB;
import src.database.DatabaseService;
import src.Models.user;
import java.util.List;
import java.util.ArrayList;
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserDB userDB;

    public UserController() {
        DatabaseService databaseService = new DatabaseService();
        this.userDB = databaseService.getUserDB();
    }

    @PostMapping
    public ResponseEntity<String> addUser(@RequestBody user u) {

        boolean result = userDB.addUser(u);

        if (result) {
            return ResponseEntity.ok("User added successfully!");
        }

        return ResponseEntity.badRequest().body("User could not be added.");
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> viewAllUsers() {

        List<user> users = userDB.viewAllUsers();
        List<UserResponse> response = new ArrayList<>();

        for (user u : users) {
            response.add(new UserResponse(u));
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> searchUser(@PathVariable int id) {

        user u = userDB.searchUser(id);

        if (u == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(new UserResponse(u));
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateUser(
            @PathVariable int id,
            @RequestBody UserUpdateRequest request) {

        boolean result = userDB.updateUser(
                id,
                request.getName(),
                request.getEmail(),
                request.getPhone(),
                request.getRole()
        );

        if (result) {
            return ResponseEntity.ok("User updated successfully!");
        }

        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable int id) {

        boolean result = userDB.deleteUser(id);

        if (result) {
            return ResponseEntity.ok("User deleted successfully!");
        }

        return ResponseEntity.notFound().build();
    }

    public static class UserUpdateRequest {

        private String name;
        private String email;
        private String phone;
        private String role;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }
    }

    public static class UserResponse {

        private int userID;
        private String username;
        private String name;
        private String email;
        private String phone;
        private String role;
        private boolean active;

        public UserResponse(user u) {
            this.userID = u.getUserID();
            this.username = u.getUsername();
            this.name = u.getname();
            this.email = u.getemail();
            this.phone = u.getphone();
            this.role = u.getrole();
            this.active = u.isActive();
        }

        public int getUserID() {
            return userID;
        }

        public String getUsername() {
            return username;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String getPhone() {
            return phone;
        }

        public String getRole() {
            return role;
        }

        public boolean isActive() {
            return active;
        }
    }
}
