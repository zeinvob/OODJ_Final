//package AMC_Manager.model;

public class Feedback {
    private String invoiceId;
    private String appointmentId;
    private double amount;
    private String paymentMethod;
    private String date;
    private String description;

    public Feedback(String invoiceId, String appointmentId, double amount,
                    String paymentMethod, String date, String description) {
        this.invoiceId = invoiceId;
        this.appointmentId = appointmentId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.date = date;
        this.description = description;
    }

    // Getters & Setters
    public String getInvoiceId() { return invoiceId; }
    public String getAppointmentId() { return appointmentId; }
    public double getAmount() { return amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getDate() { return date; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return invoiceId + "," + appointmentId + "," + amount + "," +
                paymentMethod + "," + date + "," + description;
    }
}
