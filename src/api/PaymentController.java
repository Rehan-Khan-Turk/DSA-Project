
package src.api;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import src.database.PaymentDB;
import src.database.DatabaseService;
import src.Models.payment;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentDB paymentDB;

    public PaymentController() {
        DatabaseService databaseService = new DatabaseService();
        this.paymentDB = databaseService.getPaymentDB();
    }

    @PostMapping
    public ResponseEntity<String> addPayment(@RequestBody PaymentRequest request) {

        payment p = new payment(
                request.getPaymentId(),
                request.getPurchaseId(),
                request.getCustomerName(),
                request.getTotalAmount(),
                request.getAmountPaid(),
                request.getPaymentMethod(),
                request.getPaymentDate()
        );

        boolean result = paymentDB.addPayment(p);

        if (result) {
            return ResponseEntity.ok("Payment added successfully!");
        }

        return ResponseEntity.badRequest().body("Payment could not be added.");
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> viewAllPayments() {

        List<payment> payments = paymentDB.viewAllPayments();
        List<PaymentResponse> response = new ArrayList<>();

        for (payment p : payments) {
            response.add(new PaymentResponse(p));
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> searchPayment(@PathVariable int id) {

        payment p = paymentDB.searchPayment(id);

        if (p == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(new PaymentResponse(p));
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updatePayment(
            @PathVariable int id,
            @RequestBody PaymentUpdateRequest request) {

        boolean result = paymentDB.updatePayment(
                id,
                request.getCustomerName(),
                request.getTotalAmount(),
                request.getAmountPaid(),
                request.getPaymentMethod(),
                request.getPaymentDate()
        );

        if (result) {
            return ResponseEntity.ok("Payment updated successfully!");
        }

        return ResponseEntity.badRequest().body(
                "Payment not found or invalid payment details."
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePayment(@PathVariable int id) {

        boolean result = paymentDB.deletePayment(id);

        if (result) {
            return ResponseEntity.ok("Payment deleted successfully!");
        }

        return ResponseEntity.notFound().build();
    }

    public static class PaymentRequest {

        private int paymentId;
        private int purchaseId;
        private String customerName;
        private double totalAmount;
        private double amountPaid;
        private String paymentMethod;
        private LocalDate paymentDate;

        public int getPaymentId() {
            return paymentId;
        }

        public void setPaymentId(int paymentId) {
            this.paymentId = paymentId;
        }

        public int getPurchaseId() {
            return purchaseId;
        }

        public void setPurchaseId(int purchaseId) {
            this.purchaseId = purchaseId;
        }

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }

        public double getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(double totalAmount) {
            this.totalAmount = totalAmount;
        }

        public double getAmountPaid() {
            return amountPaid;
        }

        public void setAmountPaid(double amountPaid) {
            this.amountPaid = amountPaid;
        }

        public String getPaymentMethod() {
            return paymentMethod;
        }

        public void setPaymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
        }

        public LocalDate getPaymentDate() {
            return paymentDate;
        }

        public void setPaymentDate(LocalDate paymentDate) {
            this.paymentDate = paymentDate;
        }
    }

    public static class PaymentUpdateRequest {

        private String customerName;
        private double totalAmount;
        private double amountPaid;
        private String paymentMethod;
        private LocalDate paymentDate;

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }

        public double getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(double totalAmount) {
            this.totalAmount = totalAmount;
        }

        public double getAmountPaid() {
            return amountPaid;
        }

        public void setAmountPaid(double amountPaid) {
            this.amountPaid = amountPaid;
        }

        public String getPaymentMethod() {
            return paymentMethod;
        }

        public void setPaymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
        }

        public LocalDate getPaymentDate() {
            return paymentDate;
        }

        public void setPaymentDate(LocalDate paymentDate) {
            this.paymentDate = paymentDate;
        }
    }

    public static class PaymentResponse {

        private int paymentId;
        private int purchaseId;
        private String customerName;
        private double totalAmount;
        private double amountPaid;
        private double remainingBalance;
        private String paymentMethod;
        private String paymentStatus;
        private LocalDate paymentDate;

        public PaymentResponse(payment p) {
            this.paymentId = p.getPaymentId();
            this.purchaseId = p.getPurchaseId();
            this.customerName = p.getCustomerName();
            this.totalAmount = p.getTotalAmount();
            this.amountPaid = p.getAmountPaid();
            this.remainingBalance = p.getRemainingBalance();
            this.paymentMethod = p.getPaymentMethod();
            this.paymentStatus = p.getPaymentStatus();
            this.paymentDate = p.getPaymentDate();
        }

        public int getPaymentId() {
            return paymentId;
        }

        public int getPurchaseId() {
            return purchaseId;
        }

        public String getCustomerName() {
            return customerName;
        }

        public double getTotalAmount() {
            return totalAmount;
        }

        public double getAmountPaid() {
            return amountPaid;
        }

        public double getRemainingBalance() {
            return remainingBalance;
        }

        public String getPaymentMethod() {
            return paymentMethod;
        }

        public String getPaymentStatus() {
            return paymentStatus;
        }

        public LocalDate getPaymentDate() {
            return paymentDate;
        }
    }
}
