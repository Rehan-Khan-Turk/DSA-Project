
package src.Managers;

import java.util.LinkedList;
import src.Models.user;

public class UserManager {

    private LinkedList<user> users;

    public UserManager() {
        users = new LinkedList<>();
    }

    public LinkedList<user> getUsers() {
        return users;
    }

    public void setUsers(LinkedList<user> users) {
        this.users = users;
    }

    public boolean addUser(user user) {

        if (user == null) {
            return false;
        }

        if (searchUserByID(user.getUserID()) != null) {
            System.out.println("User with ID " + user.getUserID() + " already exists.");
            return false;
        }

        getUsers().add(user);

        System.out.println("User added successfully!");
        return true;
    }

    public void viewAllUsers() {

        if (getUsers().isEmpty()) {
            System.out.println("No users registered.");
            return;
        }

        for (user user : getUsers()) {
            System.out.println("-------------------------");
            System.out.println(user);
        }
    }

    public user searchUserByID(int id) {
        for (user user : users) {
            if (user.getUserID() == id) {
                return user;
            }
        }

        return null;
    }

    // Delete User
    public boolean deleteUser(int id) {
        user user = searchUserByID(id);

        if (user == null) {
            System.out.println("User not found!");
            return false;
        }

        users.remove(user);
        System.out.println("User deleted successfully!");
        return true;
    }
}
