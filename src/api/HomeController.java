package src.api;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "Car Management System Backend is Running Successfully!";
    }

    @GetMapping("/api/status")
    public String status() {
        return "API is Working!";
    }
}
