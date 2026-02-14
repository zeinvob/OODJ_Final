package AMC_Staff;

import AMC_model.Customer;
import AMC_model.Doctor;
import AMC_Staff.dataIO.CustomerInfo;
import AMC_Staff.dataIO.ApointmentDetails;
import AMC_Staff.dataIO.DoctorInfo;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;
import AMC_model.Appointment;
import AMC_model.AdminUser;

public class ManageAppointment extends JPanel {
    private JTextField nameField, icField;
    private JTextField txtCustomerName, txtCustomerIC;
    private JComboBox<String> specialistCombo, doctorCombo, dateCombo, timeCombo;
    private JButton searchBtn, registerBtn, assignBtn, cancelBtn;
    private Customer selectedCustomer;
    private JFrame parentFrame;
    private Appointment editingAppointment;

    public ManageAppointment(JFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout());

        Font titleFont = new Font("SansSerif", Font.BOLD, 32);
        Font labelFont = new Font("SansSerif", Font.PLAIN, 20);
        Font fieldFont = new Font("SansSerif", Font.PLAIN, 20);

        JPanel searchPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        TitledBorder searchBorder = BorderFactory.createTitledBorder("Search Customer");
        searchBorder.setTitleFont(titleFont);
        searchPanel.setBorder(searchBorder);

        JLabel nameLbl = new JLabel("Customer Name:");
        nameLbl.setFont(labelFont);
        searchPanel.add(nameLbl);

        nameField = new JTextField();
        nameField.setFont(fieldFont);
        searchPanel.add(nameField);

        JLabel icLbl = new JLabel("Customer IC:");
        icLbl.setFont(labelFont);
        searchPanel.add(icLbl);

        icField = new JTextField();
        icField.setFont(fieldFont);
        searchPanel.add(icField);

        searchBtn = new JButton("Search");
        searchBtn.setFont(fieldFont);
        searchPanel.add(searchBtn);

        registerBtn = new JButton("Register");
        registerBtn.setFont(fieldFont);
        registerBtn.setVisible(false);
        searchPanel.add(registerBtn);

        add(searchPanel, BorderLayout.NORTH);

        JPanel assignPanel = new JPanel(new GridLayout(8, 2, 5, 5));
        TitledBorder assignBorder = BorderFactory.createTitledBorder("Assign Appointment");
        assignBorder.setTitleFont(titleFont);
        assignPanel.setBorder(assignBorder);

        JLabel lblName = new JLabel("Customer Name:");
        lblName.setFont(labelFont);
        assignPanel.add(lblName);

        txtCustomerName = new JTextField();
        txtCustomerName.setFont(fieldFont);
        txtCustomerName.setEditable(false);
        assignPanel.add(txtCustomerName);

        JLabel lblIC = new JLabel("Customer IC:");
        lblIC.setFont(labelFont);
        assignPanel.add(lblIC);

        txtCustomerIC = new JTextField();
        txtCustomerIC.setFont(fieldFont);
        txtCustomerIC.setEditable(false);
        assignPanel.add(txtCustomerIC);

        JLabel lblSpecialist = new JLabel("Specialist:");
        lblSpecialist.setFont(labelFont);
        assignPanel.add(lblSpecialist);

        specialistCombo = new JComboBox<>();
        specialistCombo.setFont(fieldFont);
        assignPanel.add(specialistCombo);

        JLabel lblDoctor = new JLabel("Doctor:");
        lblDoctor.setFont(labelFont);
        assignPanel.add(lblDoctor);

        doctorCombo = new JComboBox<>();
        doctorCombo.setFont(fieldFont);
        assignPanel.add(doctorCombo);

        JLabel lblDate = new JLabel("Date:");
        lblDate.setFont(labelFont);
        assignPanel.add(lblDate);

        dateCombo = new JComboBox<>();
        dateCombo.setFont(fieldFont);
        assignPanel.add(dateCombo);

        JLabel lblTime = new JLabel("Time:");
        lblTime.setFont(labelFont);
        assignPanel.add(lblTime);

        timeCombo = new JComboBox<>();
        timeCombo.setFont(fieldFont);
        assignPanel.add(timeCombo);

        assignBtn = new JButton("Assign Appointment");
        assignBtn.setFont(fieldFont);
        assignPanel.add(assignBtn);

        cancelBtn = new JButton("Cancel Appointment");
        cancelBtn.setFont(fieldFont);
        cancelBtn.setVisible(false);
        assignPanel.add(cancelBtn);

        add(assignPanel, BorderLayout.CENTER);

        searchBtn.addActionListener(e -> searchCustomer());
        registerBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String ic = icField.getText().trim();

            if (name.isEmpty() || ic.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Please enter Customer Name and IC before registering.",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            Customer existing = CustomerInfo.findCustomer(name, ic);
            if (existing != null) {
                JOptionPane.showMessageDialog(this,
                    "This customer is already registered.\n" +
                    "Please press the Search button to continue.",
                    "Already Registered",
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            openCustomerRegistration();
        });

        assignBtn.addActionListener(e -> assignAppointment());
        cancelBtn.addActionListener(e -> cancelAppointment());

        loadSpecialistsAndDoctors();
        loadDates();
        loadTimes();

        dateCombo.addActionListener(e -> loadTimes());
        doctorCombo.addActionListener(e -> loadTimes());
        specialistCombo.addActionListener(e -> loadTimes());
    }

    private void searchCustomer() {
        String name = nameField.getText().trim();
        String ic = icField.getText().trim();

        if (name.isEmpty() || ic.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Customer Name and IC cannot be empty. Please fill up all the fields!",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!ic.matches("\\d{12}")) {
            JOptionPane.showMessageDialog(this, "IC number must be exactly 12 digits.");
            return;
        }

        selectedCustomer = CustomerInfo.findCustomer(name, ic);
        System.out.println("Searching customer: Name=" + name + ", IC=" + ic + ", Found=" + (selectedCustomer != null));

        if (selectedCustomer == null) {
            JOptionPane.showMessageDialog(this,
                    "This customer is not found or not registered yet!",
                    "Not Found",
                    JOptionPane.WARNING_MESSAGE);
            txtCustomerName.setText("");
            txtCustomerIC.setText("");
            registerBtn.setVisible(true);
            editingAppointment = null;
            cancelBtn.setVisible(false);
            assignBtn.setText("Assign Appointment");
            clearAppointmentFields();
            return;
        }

        txtCustomerName.setText(selectedCustomer.getName());
        txtCustomerIC.setText(selectedCustomer.getIc());
        registerBtn.setVisible(false);

        Appointment existingAppointment = findCustomerAppointment(selectedCustomer.getId());
        if (existingAppointment != null && "Assigned".equals(existingAppointment.getStatus())) {
            LocalDate today = LocalDate.now();
            LocalDate appointmentDate = existingAppointment.getDate();
            if (!appointmentDate.isBefore(today.plusDays(3))) {
                String message = "This customer already has an appointment. Would you like to edit it or book a new appointment?";
                JButton editButton = new JButton("Edit");
                JButton bookNewButton = new JButton("Book New Appointment");
                Object[] options = {editButton, bookNewButton};

                JOptionPane optionPane = new JOptionPane(
                        message,
                        JOptionPane.QUESTION_MESSAGE,
                        JOptionPane.YES_NO_OPTION,
                        null,
                        options,
                        options[0]);

                JDialog dialog = optionPane.createDialog(this, "Existing Appointment");
                editButton.addActionListener(e -> {
                    loadExistingAppointment(existingAppointment);
                    dialog.dispose();
                });
                bookNewButton.addActionListener(e -> {
                    clearAppointmentFields();
                    dialog.dispose();
                });
                dialog.setVisible(true);
            } else {
                String message = String.format(
                        "Appointment for %s on %s at %s cannot be edited. Edit appointment must be before 3 days.",
                        selectedCustomer.getName(),
                        appointmentDate.toString(),
                        existingAppointment.getTime().toString());
                JButton closeButton = new JButton("Close");
                JButton CancelButton = new JButton("Cancel Previous Booking & Book New Appointment");
                JButton bookNewButton = new JButton("Book New Appointment");
                Object[] options = {closeButton, CancelButton, bookNewButton};

                JOptionPane optionPane = new JOptionPane(
                        message,
                        JOptionPane.WARNING_MESSAGE,
                        JOptionPane.YES_NO_OPTION,
                        null,
                        options,
                        options[0]);

                JDialog dialog = optionPane.createDialog(this, "Edit Not Allowed");
                closeButton.addActionListener(e -> {
                    dialog.dispose(); 
                });
                CancelButton.addActionListener(e -> {
                    try {
                        ApointmentDetails.updateAppointmentStatus(existingAppointment.getAppointmentId(), "Cancelled");
                        System.out.println("Cancelled appointment: " + existingAppointment.getAppointmentId());
                        clearAppointmentFields();
                        dialog.dispose();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Error cancelling appointment: " + ex.getMessage());
                        ex.printStackTrace();
                    }
                });
                bookNewButton.addActionListener(e -> {
                    clearAppointmentFields();
                    dialog.dispose();
                });
                dialog.setVisible(true);
            }
        } else {
            editingAppointment = null;
            cancelBtn.setVisible(false);
            assignBtn.setText("Assign Appointment");
            clearAppointmentFields();
        }
    }

    private Appointment findCustomerAppointment(String customerId) {
        File file = new File("appointment.txt");
        if (!file.exists()) return null;

        try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length >= 8 && parts[1].trim().equals(customerId) && parts[7].trim().equals("Assigned")) {
                    return new Appointment(
                            parts[0].trim(),
                            parts[1].trim(),
                            parts[2].trim(),
                            parts[3].trim(),
                            parts[4].trim(),
                            LocalDate.parse(parts[5].trim()),
                            LocalTime.parse(parts[6].trim()),
                            parts[7].trim(),
                            parts.length > 8 ? parts[8].trim() : "S100"
                    );
                } else if (parts.length >= 8 && parts[1].trim().equals(customerId) && parts[7].trim().equals("Completed")) {
                    System.out.println("Found Completed appointment for customer " + customerId + ": " + line + "; skipping for edit/book prompt");
                }
            }
        } catch (Exception e) {
            System.out.println("Error reading appointment.txt: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    private void loadExistingAppointment(Appointment appointment) {
        editingAppointment = appointment;
        specialistCombo.setSelectedItem(appointment.getSpecialist());
        doctorCombo.setSelectedItem(DoctorInfo.loadDoctors().stream()
                .filter(d -> d.getId().equals(appointment.getDoctorId()))
                .map(Doctor::getName)
                .findFirst()
                .orElse(""));
        dateCombo.setSelectedItem(appointment.getDate().toString());
        assignBtn.setText("Update Appointment");
        cancelBtn.setVisible(true);
        loadTimes();
        timeCombo.setSelectedItem(appointment.getTime().toString());
    }

    private void clearAppointmentFields() {
        editingAppointment = null;
        specialistCombo.setSelectedIndex(0);
        doctorCombo.setSelectedIndex(0);
        dateCombo.setSelectedIndex(0);
        timeCombo.setSelectedIndex(0);
        assignBtn.setText("Assign Appointment");
        cancelBtn.setVisible(false);
        loadTimes();
    }

    private void openCustomerRegistration() {
        JFrame registrationFrame = new JFrame("Customer Registration");
        registrationFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        registrationFrame.setSize(400, 600);

        CustomerRegistration registrationPanel = new CustomerRegistration(
                nameField.getText().trim(),
                icField.getText().trim(),
                customer -> {
                    selectedCustomer = customer;
                    txtCustomerName.setText(customer.getName());
                    txtCustomerIC.setText(customer.getIc());
                    nameField.setText(customer.getName());
                    icField.setText(customer.getIc());
                    registerBtn.setVisible(false);
                    registrationFrame.dispose();
                    parentFrame.setVisible(true);
                }
        );

        registrationFrame.add(registrationPanel);
        registrationFrame.setLocationRelativeTo(parentFrame);
        parentFrame.setVisible(false);
        registrationFrame.setVisible(true);
    }

    private void loadSpecialistsAndDoctors() {
        List<Doctor> doctors = DoctorInfo.loadDoctors();

        specialistCombo.removeAllItems();
        specialistCombo.addItem("");
        for (String spec : doctors.stream().map(Doctor::getSpec).collect(Collectors.toSet())) {
            specialistCombo.addItem(spec);
        }
        specialistCombo.setSelectedIndex(0);

        doctorCombo.removeAllItems();
        doctorCombo.addItem("");
        for (Doctor d : doctors) {
            doctorCombo.addItem(d.getName());
        }
        doctorCombo.setSelectedIndex(0);

        specialistCombo.addActionListener(e -> {
            String selectedSpec = (String) specialistCombo.getSelectedItem();
            doctorCombo.removeAllItems();
            doctorCombo.addItem("");

            if (selectedSpec == null || selectedSpec.isEmpty()) {
                for (Doctor d : doctors) {
                    doctorCombo.addItem(d.getName());
                }
            } else {
                for (Doctor d : doctors) {
                    if (d.getSpec().equals(selectedSpec)) {
                        doctorCombo.addItem(d.getName());
                    }
                }
            }
            doctorCombo.setSelectedIndex(0);
        });

        doctorCombo.addActionListener(e -> {
            if (specialistCombo.getSelectedItem() == null || specialistCombo.getSelectedItem().toString().isEmpty()) {
                String selectedDoctorName = (String) doctorCombo.getSelectedItem();
                doctors.stream()
                       .filter(d -> d.getName().equals(selectedDoctorName))
                       .findFirst()
                       .ifPresent(d -> specialistCombo.setSelectedItem(d.getSpec()));
            }
        });
    }

    private void loadDates() {
        LocalDate today = LocalDate.now();
        dateCombo.removeAllItems();
        dateCombo.addItem("");

        for (int i = 0; i < 7; i++) {
            LocalDate d = today.plusDays(i);
            if (i == 0 && LocalTime.now().isAfter(LocalTime.of(16, 30))) {
                continue;
            }
            dateCombo.addItem(d.toString());
        }
        dateCombo.setSelectedIndex(0);
    }

    private void loadTimes() {
        timeCombo.removeAllItems();
        timeCombo.addItem("");

        String selectedDate = (String) dateCombo.getSelectedItem();
        String selectedSpecialist = (String) specialistCombo.getSelectedItem();
        String selectedDoctorName = (String) doctorCombo.getSelectedItem();

        if (selectedDate == null || selectedDate.isEmpty() ||
            selectedSpecialist == null || selectedSpecialist.isEmpty() ||
            selectedDoctorName == null || selectedDoctorName.isEmpty()) {
            LocalTime start = LocalTime.of(9, 0);
            LocalTime end = LocalTime.of(16, 30);
            while (start.isBefore(end) || start.equals(end)) {
                timeCombo.addItem(start.toString());
                start = start.plusMinutes(5);
            }
            return;
        }

        String selectedDoctorId = DoctorInfo.loadDoctors().stream()
                .filter(d -> d.getName().equals(selectedDoctorName) && d.getSpec().equals(selectedSpecialist))
                .map(Doctor::getId)
                .findFirst()
                .orElse(null);

        if (selectedDoctorId == null) {
            LocalTime start = LocalTime.of(9, 0);
            LocalTime end = LocalTime.of(16, 30);
            while (start.isBefore(end) || start.equals(end)) {
                timeCombo.addItem(start.toString());
                start = start.plusMinutes(5);
            }
            return;
        }

        Set<LocalTime> bookedTimes = new HashSet<>();
        File file = new File("appointment.txt");
        if (file.exists()) {
            try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split(",");
                    if (parts.length >= 8 &&
                        parts[0].trim().length() > 0 &&
                        parts[3].trim().equals(selectedDoctorId) &&
                        parts[4].trim().equals(selectedSpecialist) &&
                        parts[5].trim().equals(selectedDate) &&
                        parts[7].trim().equals("Assigned")) {
                        try {
                            LocalTime bookedTime = LocalTime.parse(parts[6].trim());
                            if (editingAppointment == null ||
                                !parts[0].trim().equals(editingAppointment.getAppointmentId()) ||
                                !selectedDate.equals(editingAppointment.getDate().toString())) {
                                bookedTimes.add(bookedTime);

                                for (int i = 5; i <= 30; i += 5) {
                                    LocalTime prevTime = bookedTime.minusMinutes(i);
                                    if (!prevTime.isBefore(LocalTime.of(9, 0))) {
                                        bookedTimes.add(prevTime);
                                    }
                                }

                                for (int i = 5; i <= 30; i += 5) {
                                    LocalTime nextTime = bookedTime.plusMinutes(i);
                                    if (!nextTime.isAfter(LocalTime.of(16, 30))) {
                                        bookedTimes.add(nextTime);
                                    }
                                                                }
                            }
                        } catch (Exception e) {
                            System.out.println("Error parsing time: " + (parts.length > 6 ? parts[6] : "N/A"));
                        }
                    } else {
                        System.out.println("Skipping invalid line in appointment.txt: " + line);
                    }
                }
            } catch (Exception e) {
                System.out.println("Error reading appointment.txt: " + e.getMessage());
                e.printStackTrace();
            }
        }

        LocalTime start = LocalTime.of(9, 0);
        LocalTime end = LocalTime.of(16, 30);
        while (start.isBefore(end) || start.equals(end)) {
            if (!bookedTimes.contains(start)) {
                timeCombo.addItem(start.toString());
            }
            start = start.plusMinutes(5);
        }

        if (timeCombo.getItemCount() == 1) {
            System.out.println("No available times for doctorId=" + selectedDoctorId + ", specialist=" + selectedSpecialist + ", date=" + selectedDate);
        }
    }

    private void assignAppointment() {
        if (AdminUser.getID() == null) {
            JOptionPane.showMessageDialog(this, 
                    "Staff login not allowed to assign appointment", 
                    "Access Denied", 
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (selectedCustomer == null) {
            JOptionPane.showMessageDialog(this, "Please search and select a customer first.");
            return;
        }

        String specialist = (String) specialistCombo.getSelectedItem();
        String doctorName = (String) doctorCombo.getSelectedItem();
        String dateStr = (String) dateCombo.getSelectedItem();
        String timeStr = (String) timeCombo.getSelectedItem();

        if (specialist == null || specialist.isEmpty() ||
            doctorName == null || doctorName.isEmpty() ||
            dateStr == null || dateStr.isEmpty() ||
            timeStr == null || timeStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all appointment fields!");
            return;
        }

        Doctor selectedDoctor = DoctorInfo.loadDoctors().stream()
                .filter(d -> d.getName().equals(doctorName) && d.getSpec().equals(specialist))
                .findFirst()
                .orElse(null);

        if (selectedDoctor == null) {
            JOptionPane.showMessageDialog(this, "Error: Doctor not found!");
            return;
        }

        if (editingAppointment != null) {
            if (editingAppointment.getSpecialist().equals(specialist) &&
                editingAppointment.getDoctorId().equals(selectedDoctor.getId()) &&
                editingAppointment.getDate().toString().equals(dateStr) &&
                editingAppointment.getTime().toString().equals(timeStr)) {
                JOptionPane.showMessageDialog(this, "No changes made to the appointment!");
                return;
            }
        } else if (ApointmentDetails.hasAppointmentOnDate(selectedCustomer.getId(), dateStr)) {
            JOptionPane.showMessageDialog(this, "Customer already has an appointment on " + dateStr + "!");
            return;
        }

        String appointmentId = editingAppointment != null ? editingAppointment.getAppointmentId() : 
                             ApointmentDetails.generateAppointmentId();
        String staffId = editingAppointment != null ? editingAppointment.getStaffId() : AdminUser.getID();
        System.out.println("Assigning appointment with staffId: " + staffId);
        Appointment appointment = new Appointment(
                appointmentId,
                selectedCustomer.getId(),
                selectedCustomer.getGender(),
                selectedDoctor.getId(),
                specialist,
                LocalDate.parse(dateStr),
                LocalTime.parse(timeStr),
                "Assigned",
                staffId
        );

        try {
            System.out.println("Saving appointment: " + appointment.toString());
            ApointmentDetails.saveAppointment(appointment);
            JOptionPane.showMessageDialog(this, 
                    (editingAppointment != null ? "Appointment updated: " : "Appointment assigned: ")
                    + selectedCustomer.getName() + " with " + doctorName
                    + " on " + dateStr + " at " + timeStr);

            selectedCustomer = null;
            editingAppointment = null;
            txtCustomerName.setText("");
            txtCustomerIC.setText("");
            nameField.setText("");
            icField.setText("");
            specialistCombo.setSelectedIndex(0);
            doctorCombo.setSelectedIndex(0);
            dateCombo.setSelectedIndex(0);
            timeCombo.setSelectedIndex(0);
            assignBtn.setText("Assign Appointment");
            cancelBtn.setVisible(false);

            loadTimes();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving appointment: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void cancelAppointment() {
        if (editingAppointment == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel this appointment?",
                "Cancel Appointment",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                ApointmentDetails.updateAppointmentStatus(editingAppointment.getAppointmentId(), "Cancelled");
                JOptionPane.showMessageDialog(this, "Appointment cancelled successfully!");
                
                selectedCustomer = null;
                editingAppointment = null;
                txtCustomerName.setText("");
                txtCustomerIC.setText("");
                nameField.setText("");
                icField.setText("");
                specialistCombo.setSelectedIndex(0);
                doctorCombo.setSelectedIndex(0);
                dateCombo.setSelectedIndex(0);
                timeCombo.setSelectedIndex(0);
                assignBtn.setText("Assign Appointment");
                cancelBtn.setVisible(false);
                loadTimes();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error cancelling appointment: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }
}