package src.database;
import src.Models.customer;
public class TestCustomerDB {
    public static void main(String[] args) {
        customer c = new customer(
                1001,
                "Ali Khan",
                "03001234567",
                "ali1001@example.com",
                "Karachi, Pakistan",
                "42101-1234567-1"
        );
        customerdb db = new customerdb();
        db.addCustomer(c);
    }
}
