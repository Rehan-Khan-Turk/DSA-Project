package src.database;

public class DatabaseService {

    private final CustomerDB customerDB;
    private final VehicleDB vehicleDB;
    private final PurchaseDB purchaseDB;
    private final PaymentDB paymentDB;
    private final UserDB userDB;

    public DatabaseService() {
        customerDB = new CustomerDB();
        vehicleDB = new VehicleDB();
        purchaseDB = new PurchaseDB();
        paymentDB = new PaymentDB();
        userDB = new UserDB();
    }

    public CustomerDB getCustomerDB() {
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