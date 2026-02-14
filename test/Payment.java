package AMC_Staff.model;

import java.time.LocalDate;

public class Payment {
    private String invoiceId;
    private String appointmentId;
    private double charge;
    private String paymentMethod;   
    private LocalDate date;        
    private String feedback;

    public Payment(String invoiceId, String appointmentId, double charge,
                        String paymentMethod, LocalDate date, String feedback) {
        this.invoiceId = invoiceId;
        this.appointmentId = appointmentId;
        this.charge = charge;
        this.paymentMethod = paymentMethod;
        this.date = date;
        this.feedback = feedback;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(String invoiceId) {
        this.invoiceId = invoiceId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
    }

    public double getCharge() {
        return charge;
    }

    public void setCharge(double charge) {
        this.charge = charge;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    @Override
    public String toString() {
        return invoiceId + "," + appointmentId + "," + charge + "," +
               paymentMethod + "," + date + "," + feedback;
    }
}