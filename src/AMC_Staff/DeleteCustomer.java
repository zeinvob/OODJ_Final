package AMC_Staff;

import AMC_model.Customer;
import AMC_Staff.dataIO.CustomerInfo;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import javax.swing.table.DefaultTableModel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;

public class DeleteCustomer extends JPanel {
    private JTable customerTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterCombo;
    private JButton filterButton, deleteButton;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public DeleteCustomer() {
        setLayout(new BorderLayout());

        Font titleFont = new Font("SansSerif", Font.BOLD, 32);
        Font labelFont = new Font("SansSerif", Font.PLAIN, 18);

        JLabel titleLabel = new JLabel("Delete Inactive Customers", SwingConstants.CENTER);
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(Color.BLACK);
        add(titleLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        TitledBorder filterBorder = BorderFactory.createTitledBorder("Filter Inactivity Duration");
        filterBorder.setTitleFont(labelFont);
        filterPanel.setBorder(filterBorder);

        JLabel filterLabel = new JLabel("Show customers inactive for:");
        filterLabel.setFont(labelFont);
        filterPanel.add(filterLabel);

        filterCombo = new JComboBox<>(new String[]{
                "All",
                "30 days",
                "3 months",
                "1 year",
                "2 years",
                "3 years",
                "More than 5 years"
        });
        filterCombo.setFont(labelFont);
        filterPanel.add(filterCombo);

        filterButton = new JButton("Apply");
        filterButton.setFont(labelFont);
        filterPanel.add(filterButton);

        centerPanel.add(filterPanel, BorderLayout.NORTH);

        String[] columns = {"Customer ID", "Registered Date", "Latest Appointment", "Active Days"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        customerTable = new JTable(tableModel);
        customerTable.setFont(labelFont);
        customerTable.getTableHeader().setFont(labelFont);
        customerTable.setRowHeight(28);
        JScrollPane tableScrollPane = new JScrollPane(customerTable);
        centerPanel.add(tableScrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        deleteButton = new JButton("Delete Selected Customer");
        deleteButton.setFont(labelFont);
        deleteButton.setPreferredSize(new Dimension(280, 50));
        deleteButton.setFont(new Font("Arial", Font.BOLD, 18)); 
        buttonPanel.add(deleteButton);
        add(buttonPanel, BorderLayout.SOUTH);

        filterButton.addActionListener(e -> applyFilter());
        deleteButton.addActionListener(e -> deleteCustomer());

        loadCustomerData("All");
    }

    private void loadCustomerData(String filter) {
        tableModel.setRowCount(0);

        List<Customer> customers = CustomerInfo.loadCustomers();
        Map<String, LocalDate> registrationDates = loadRegistrationDates();
        Map<String, LocalDate> latestAppointmentDates = getLatestAppointmentDates();
        Map<String, String> appointmentStatus = getLatestAppointmentStatus();

        LocalDate today = LocalDate.now();

        for (Customer customer : customers) {
            String customerId = customer.getId();
            LocalDate registeredDate = registrationDates.getOrDefault(customerId, null);
            if (registeredDate == null) continue;

            LocalDate latestAppointment = latestAppointmentDates.getOrDefault(customerId, null);
            String status = appointmentStatus.getOrDefault(customerId, "N/A");

            String inactiveDisplay;
            long inactiveDays = 0;

            if (latestAppointment != null && !"Cancelled".equalsIgnoreCase(status)) {
                if (latestAppointment.equals(today) && "Assigned".equalsIgnoreCase(status)) {
                    inactiveDisplay = "Active";
                }
                else if (latestAppointment.isAfter(today)) {
                    inactiveDisplay = "Active";
                } else {
                    inactiveDays = ChronoUnit.DAYS.between(latestAppointment, today);
                    inactiveDisplay = "Inactive " +inactiveDays + " days";
                }
            } else {
                inactiveDays = ChronoUnit.DAYS.between(registeredDate, today);
                inactiveDisplay = "Inactive " +inactiveDays + " days";
            }

            boolean isActive = inactiveDisplay.equals("Active");

            if ("All".equals(filter)) {
                tableModel.addRow(new Object[]{
                        customerId,
                        registeredDate.toString(),
                        latestAppointment != null ? latestAppointment.toString() : "N/A",
                        inactiveDisplay
                });
            } else {
                if (!isActive && matchesFilter(filter, inactiveDays)) {
                    tableModel.addRow(new Object[]{
                            customerId,
                            registeredDate.toString(),
                            latestAppointment != null ? latestAppointment.toString() : "N/A",
                            inactiveDisplay
                    });
                }
            }
        }
    }

    private boolean matchesFilter(String filter, long inactiveDays) {
        switch (filter) {
            case "30 days":
                return inactiveDays >= 30;
            case "3 months":
                return inactiveDays >= 90;
            case "1 year":
                return inactiveDays >= 365;
            case "2 years":
                return inactiveDays >= 730;
            case "3 years":
                return inactiveDays >= 1095;
            case "More than 5 years":
                return inactiveDays >= 1825;
            default:
                return true; 
        }
    }

    private Map<String, LocalDate> loadRegistrationDates() {
        Map<String, LocalDate> registrationDates = new HashMap<>();
        File file = new File("customerRegDate.txt");
        if (file.exists()) {
            try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine().trim();
                    if (line.isEmpty()) continue;
                    String[] parts = line.split(",");
                    if (parts.length >= 2) {
                        try {
                            registrationDates.put(parts[0].trim(), LocalDate.parse(parts[1].trim(), DATE_FORMATTER));
                        } catch (DateTimeParseException ignored) {}
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return registrationDates;
    }

    private Map<String, LocalDate> getLatestAppointmentDates() {
        Map<String, LocalDate> latestDates = new HashMap<>();
        File file = new File("appointment.txt");
        if (file.exists()) {
            try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine().trim();
                    if (line.isEmpty()) continue;
                    String[] parts = line.split(",");
                    if (parts.length >= 6) {
                        try {
                            String customerId = parts[1].trim();
                            LocalDate appointmentDate = LocalDate.parse(parts[5].trim(), DATE_FORMATTER);
                            latestDates.compute(customerId, (id, currentDate) ->
                                    currentDate == null || appointmentDate.isAfter(currentDate) ? appointmentDate : currentDate
                            );
                        } catch (DateTimeParseException ignored) {}
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return latestDates;
    }

    private Map<String, String> getLatestAppointmentStatus() {
        Map<String, String> statusMap = new HashMap<>();
        File file = new File("appointment.txt");
        if (file.exists()) {
            try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine().trim();
                    if (line.isEmpty()) continue;
                    String[] parts = line.split(",");
                    if (parts.length >= 8) {
                        String customerId = parts[1].trim();
                        String status = parts[7].trim();
                        statusMap.put(customerId, status); // latest overrides
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return statusMap;
    }

    private void applyFilter() {
        String selected = (String) filterCombo.getSelectedItem();
        loadCustomerData(selected);
    }

    private void deleteCustomer() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String customerId = (String) tableModel.getValueAt(selectedRow, 0);

        if (hasActiveAppointments(customerId)) {
            JOptionPane.showMessageDialog(this, "Cannot delete customer with active appointments.", "Delete Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete customer ID " + customerId + "?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        boolean deletedFromCustomer = deleteFromFile("customer.txt", customerId);
        boolean deletedFromRegDate = deleteFromFile("customerRegDate.txt", customerId);

        if (deletedFromCustomer && deletedFromRegDate) {
            JOptionPane.showMessageDialog(this, "Customer ID " + customerId + " deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            applyFilter();
        } else {
            JOptionPane.showMessageDialog(this, "Error deleting customer ID " + customerId + ".", "Delete Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean hasActiveAppointments(String customerId) {
        File file = new File("appointment.txt");
        if (file.exists()) {
            try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine().trim();
                    if (line.isEmpty()) continue;
                    String[] parts = line.split(",");
                    if (parts.length >= 8 && parts[1].trim().equals(customerId) && parts[7].trim().equals("Assigned")) {
                        return true;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    private boolean deleteFromFile(String filename, String customerId) {
        File inputFile = new File(filename);
        boolean deleted = false;

        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(inputFile.toPath(), StandardCharsets.UTF_8));

            List<String> updatedLines = new ArrayList<>();
            for (String line : lines) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (!parts[0].trim().equals(customerId)) {
                    updatedLines.add(line); 
                } else {
                    deleted = true; 
                }
            }

            if (deleted) {
                Files.write(inputFile.toPath(), updatedLines, StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        return deleted;
    }
}
