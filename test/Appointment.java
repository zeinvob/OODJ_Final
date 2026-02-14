package AMC_Doctor.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    private String appointmentId;
    private String customerId;
    private String gender;
    private String doctorId;
    private String specialist;
    private LocalDate date;   
    private LocalTime time;   
    private String status;
    private String staffId;

    public Appointment(String appointmentId, String customerId, String gender,
                            String doctorId, String specialist,
                            LocalDate date, LocalTime time,
                            String status, String staffId) {
        this.appointmentId = appointmentId;
        this.customerId = customerId;
        this.gender = gender;
        this.doctorId = doctorId;
        this.specialist = specialist;
        this.date = date;
        this.time = time;
        this.status = status;
        this.staffId = staffId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(String doctorId) {
        this.doctorId = doctorId;
    }

    public String getSpecialist() {
        return specialist;
    }

    public void setSpecialist(String specialist) {
        this.specialist = specialist;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    @Override
    public String toString() {
        return appointmentId + "," + customerId + "," + gender + "," +
               doctorId + "," + specialist + "," +
               date + "," + time + "," + status + "," + staffId;
    }
}
