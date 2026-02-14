package AMC_model;

import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentWithName extends Appointment{
    private String appointmentId;
    private String customerId;
    private String customerName;
    private String gender;
    private String doctorId;
    private String doctorName;
    private String specialism;
    private LocalDate date;
    private LocalTime time;
    private String status;
    private String staffId;
    private String staffName;

    public AppointmentWithName(String appointmentId, String customerId, String customerName, String gender,
                       String doctorId, String doctorName, String specialism,
                       LocalDate date, LocalTime time, String status,
                       String staffId, String staffName) {
      
        super(appointmentId, customerId, gender, doctorId, specialism, date, time, status, staffId);
        this.customerName = customerName;
        this.doctorName = doctorName;
        this.staffName = staffName;
    }
    
    public String getCustomerName() {
        return customerName;
    }
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    } 
    
    public String getDoctorName() {
        return doctorName;
    }
    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    } 
    
    public String getStaffName() {
        return staffName;
    }
    public void setStafftaffName(String staffName) {
        this.staffName = staffName;
    } 

    
    @Override
    public String toString() {
        return super.toString() + "," + customerName + "," + doctorName + "," + staffName;          
    }
}
