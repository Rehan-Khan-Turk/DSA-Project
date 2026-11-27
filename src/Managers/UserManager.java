package src.Managers;
import src.Models.user;
import java.util.ArrayList;
public class UserManager {
    private ArrayList<user> users;
    public UserManager() {
        users = new ArrayList<>();
    }
    public void addUser(user user) {
        users.add(user);
    }
    public void displayusers() {
        for (user user : users) {
            user.displayUserdetails();
            System.out.println();
        }
    }
    public user searchUser(int userId) {
        for (user user : users) {
            if (user.getUserID() == userId) {
                return user;
            }
        }
        return null;
    }
    public user loginUser(String username, String password) {
        for (user user : users) {
            if (user.login(username, password)) {
                return user;
            }
        }
        return null;
    }
    public void updateUserPhone(int userId, String phone) {
        user user = searchUser(userId);
        if (user != null) {
            user.setphone(phone);
            System.out.println("Phone updated successfully.");
        } else {
            System.out.println("User not found.");
        }
    }
    public void updateUserEmail(int userId, String email) {
        user user = searchUser(userId);
        if (user != null) {
            user.setemail(email);
            System.out.println("Email updated successfully.");
        } else {
            System.out.println("User not found.");
        }
    }
    public void deactivateUser(int userId) {
        user user = searchUser(userId);
        if (user != null) {
            user.deactivateUser();
            System.out.println("User deactivated successfully.");
        } else {
            System.out.println("User not found.");
        }
    }
    public void activateUser(int userId) {
        user user = searchUser(userId);
        if (user != null) {
            user.activateUser();
            System.out.println("User activated successfully.");
        } else {
            System.out.println("User not found.");
        }
    }
    public void deleteUser(int userId) {
        user user = searchUser(userId);
        if (user != null) {
            users.remove(user);
            System.out.println("User deleted successfully.");
        } else {
            System.out.println("User not found.");
        }
    }
}