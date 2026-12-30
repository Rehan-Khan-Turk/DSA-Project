package src.api;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import src.database.UserDB;
import src.database.SessionDB;
import src.database.DatabaseService;
import src.Models.user;
import java.util.List;
import java.util.ArrayList;
import java.security.SecureRandom;
import java.util.Base64;
import src.database.ActivityLogDB;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    private final ActivityLogDB activityLogDB;
    private final UserDB userDB;
    private final SessionDB sessionDB;
    private static final SecureRandom secureRandom = new SecureRandom();

public UserController() {
    DatabaseService databaseService = new DatabaseService();
    this.userDB = databaseService.getUserDB();
    this.sessionDB = databaseService.getSessionDB();
    this.activityLogDB = databaseService.getActivityLogDB();
}

    @PostMapping
    public ResponseEntity<String> addUser(@RequestBody user u) {
        boolean result = userDB.addUser(u);
        if (result) {
            return ResponseEntity.ok("User added successfully!");
        }
        return ResponseEntity.badRequest().body("User could not be added.");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (request.getUsernameOrEmail() == null ||
                request.getUsernameOrEmail().trim().isEmpty() ||
                request.getPassword() == null ||
                request.getPassword().isEmpty()) {
            return ResponseEntity.badRequest().body("Username and password are required.");
        }

        user u = userDB.authenticateUser(
                request.getUsernameOrEmail().trim(),
                request.getPassword()
        );

        if (u == null) {
            return ResponseEntity.status(401).body("Invalid credentials or inactive account.");
        }

        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);

        boolean sessionCreated = sessionDB.createSession(u.getUserID(), token);

        if (!sessionCreated) {
            return ResponseEntity.internalServerError().body("Could not create login session.");
        }
        activityLogDB.addActivityLog(
    u.getUserID(),
    "LOGIN",
    "USER",
    u.getUserID(),
    u.getname() + " (" + u.getrole() + ") logged in successfully."
);
        return ResponseEntity.ok(new LoginResponse(token, u));
    }

    @PostMapping("/customer-login")
public ResponseEntity<?> customerLogin(@RequestBody CustomerLoginRequest request) {

    if (request.getName() == null ||
            request.getName().trim().isEmpty() ||
            request.getEmail() == null ||
            request.getEmail().trim().isEmpty() ||
            request.getPassword() == null ||
            request.getPassword().isEmpty()) {

        return ResponseEntity.badRequest()
                .body("Name, email and password are required.");
    }

    user customer = userDB.authenticateCustomer(
            request.getName().trim(),
            request.getEmail().trim(),
            request.getPassword()
    );

    if (customer == null) {
        return ResponseEntity.status(401)
                .body("Invalid customer credentials or inactive account.");
    }

    byte[] tokenBytes = new byte[32];
    secureRandom.nextBytes(tokenBytes);

    String token = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(tokenBytes);

    boolean sessionCreated =
            sessionDB.createSession(customer.getUserID(), token);

    if (!sessionCreated) {
        return ResponseEntity.internalServerError()
                .body("Could not create login session.");
    }
    activityLogDB.addActivityLog(
    customer.getUserID(),
    "CUSTOMER_LOGIN",
    "USER",
    customer.getUserID(),
    customer.getname() + " logged in successfully."
);

    return ResponseEntity.ok(new LoginResponse(token, customer));
}

@PostMapping("/logout")
public ResponseEntity<String> logout(
        @RequestHeader("X-Session-Token") String token) {

    if (token == null || token.trim().isEmpty()) {
        return ResponseEntity.badRequest()
                .body("Session token is required.");
    }

    // Get user ID before ending the session
    Integer userID = sessionDB.getUserIdByToken(token);

    boolean result = sessionDB.logout(token);

    if (result) {

        if (userID != null) {
            activityLogDB.addActivityLog(
                userID,
                "LOGOUT",
                "USER",
                userID,
                "User logged out successfully."
            );
        }

        return ResponseEntity.ok("Logged out successfully.");
    }

    return ResponseEntity.status(401)
            .body("Invalid or inactive session.");
}


@GetMapping("/validate-session")
public ResponseEntity<?> validateSession(
        @RequestHeader("X-Session-Token") String token) {

    if (token == null || token.trim().isEmpty()) {
        return ResponseEntity.badRequest()
                .body("Session token is required.");
    }

    Integer userID = sessionDB.getUserIdByToken(token);

    if (userID == null) {
        return ResponseEntity.status(401)
                .body("Session is invalid or expired.");
    }

    user currentUser = userDB.searchUser(userID);

    if (currentUser == null || !currentUser.isActive()) {
        return ResponseEntity.status(401)
                .body("User account is inactive or unavailable.");
    }

    return ResponseEntity.ok(new UserResponse(currentUser));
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

    public static class LoginRequest {
        private String usernameOrEmail;
        private String password;

        public String getUsernameOrEmail() {
            return usernameOrEmail;
        }

        public void setUsernameOrEmail(String usernameOrEmail) {
            this.usernameOrEmail = usernameOrEmail;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    public static class CustomerLoginRequest {

    private String name;
    private String email;
    private String password;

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

    public static class LoginResponse {
        private String token;
        private UserResponse user;

        public LoginResponse(String token, user u) {
            this.token = token;
            this.user = new UserResponse(u);
        }

        public String getToken() {
            return token;
        }

        public UserResponse getUser() {
            return user;
        }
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
