
package src.database;

public class DatabaseService {

    private final CustomerDB customerDB;
    private final VehicleDB vehicleDB;
    private final PurchaseDB purchaseDB;
    private final PaymentDB paymentDB;
    private final UserDB userDB;
    private final SessionDB sessionDB;
    private final ActivityLogDB activityLogDB;

    public DatabaseService() {
        customerDB = new CustomerDB();
        vehicleDB = new VehicleDB();
        purchaseDB = new PurchaseDB();
        paymentDB = new PaymentDB();
        userDB = new UserDB();
        sessionDB = new SessionDB();
        activityLogDB = new ActivityLogDB();
        customerRegistrationDB = new CustomerRegistrationDB();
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

    public SessionDB getSessionDB() {
        return sessionDB;
    }

    public ActivityLogDB getActivityLogDB() {
        return activityLogDB;
    }

    private final CustomerRegistrationDB customerRegistrationDB;

    public CustomerRegistrationDB getCustomerRegistrationDB() {
        return customerRegistrationDB;
    }
} 
