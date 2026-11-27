package src.Managers;

import src.Models.user;
import java.util.ArrayList;

public class UserManager {

    private ArrayList<user> users;

    // Constructor
    public UserManager() {
        users = new ArrayList<>();
    }

    public ArrayList<user> getUsers() {
        return users;
    }

    public void setUsers(ArrayList<user> users) {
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

   
}