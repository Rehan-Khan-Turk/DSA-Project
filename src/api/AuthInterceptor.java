package src.api;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import src.database.DatabaseService;
import src.database.SessionDB;
import src.database.UserDB;
import src.Models.user;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final SessionDB sessionDB;
    private final UserDB userDB;

    public AuthInterceptor() {
        DatabaseService databaseService = new DatabaseService();
        this.sessionDB = databaseService.getSessionDB();
        this.userDB = databaseService.getUserDB();
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("X-Session-Token");

        if (token == null || token.trim().isEmpty()) {
            return reject(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Session token required.");
        }

        Integer userID = sessionDB.getUserIdByToken(token);

        if (userID == null) {
            return reject(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid or expired session.");
        }

        user currentUser = userDB.searchUser(userID);

        if (currentUser == null || !currentUser.isActive()) {
            return reject(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "User account is inactive or unavailable.");
        }

        String role = currentUser.getrole();
        String method = request.getMethod();
        String path = request.getRequestURI();

        if (!hasPermission(role, method, path)) {
            return reject(response, HttpServletResponse.SC_FORBIDDEN,
                    "You do not have permission to perform this action.");
        }

        request.setAttribute("authenticatedUserID", userID);
        request.setAttribute("authenticatedUserRole", role);

        return true;
    }

    private boolean hasPermission(String role, String method, String path) {

        if ("Admin".equalsIgnoreCase(role)) {
            return true;
        }

        if (path.startsWith("/api/users")) {
            return false;
        }

        if ("Manager".equalsIgnoreCase(role)) {
            return path.startsWith("/api/vehicles") ||
                path.startsWith("/api/customers") ||
                path.startsWith("/api/purchases") ||
                path.startsWith("/api/payments");
        }

        if ("Sales Staff".equalsIgnoreCase(role)) {

            if (path.startsWith("/api/vehicles")) {
                return method.equals("GET") ||
                    (method.equals("PUT") &&
                    path.matches("/api/vehicles/\\d+/availability"));
            }

            if (path.startsWith("/api/customers")) {
                return method.equals("GET") ||
                    method.equals("POST") ||
                    method.equals("PUT");
            }

            if (path.startsWith("/api/purchases") ||
                path.startsWith("/api/payments")) {
                return method.equals("GET") ||
                    method.equals("POST");
            }

            return false;
        }

        if ("Customer".equalsIgnoreCase(role)) {
            return path.startsWith("/api/vehicles") &&
                method.equals("GET");
        }

        return false;
    }

    private boolean reject(
            HttpServletResponse response,
            int status,
            String message) throws Exception {

        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
                "{\"message\":\"" + message + "\"}"
        );
        return false;
    }
}
