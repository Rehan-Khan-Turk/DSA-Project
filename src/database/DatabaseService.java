package src.database;
public class DatabaseService {
    private final customerdb customerDB;
    private final VehicleDB vehicleDB;
    private final PurchaseDB purchaseDB;
    private final PaymentDB paymentDB;
    private final UserDB userDB;
    public DatabaseService() {
        customerDB = new customerdb();
        vehicleDB = new VehicleDB();
        purchaseDB = new PurchaseDB();
        paymentDB = new PaymentDB();
        userDB = new UserDB();
    }
    public customerdb getCustomerDB() {
        return customerDB;
    }
    public VehicleDB getVehicleDB() {
        return vehicleDB;
    }
    public PurchaseDB getPurchaseDB() {
        return purchaseDB;
    }
    public PaymentDB getPaymentDB() {
        return paymentDB;
    }
    public UserDB getUserDB() {
        return userDB;
    }
}
