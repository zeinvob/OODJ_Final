package AMC_Staff;

import AMC_model.Payment;
import AMC_Staff.dataIO.ApointmentDetails;
import AMC_Staff.dataIO.CollectPayment;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import AMC_Main.*;
import AMC_model.Appointment;
import javax.swing.table.DefaultTableModel;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class CollectPaymentPage extends JPanel {
    private JTable paymentTable;
    private DefaultTableModel tableModel;
    private JButton collectBtn, historyBtn, receiptBtn, refreshBtn;
    private boolean showingHistory = false;

    public CollectPaymentPage() {
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Collect Payment", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 32));
        add(title, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{
                "Invoice ID", "Appointment ID", "Charge", "Payment Method", "Date", "Feedback"
        }, 0);
        paymentTable = new JTable(tableModel);
        add(new JScrollPane(paymentTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        collectBtn = new JButton("Collect Payment");
        collectBtn.setPreferredSize(new Dimension(250, 50)); 
        collectBtn.setFont(new Font("Arial", Font.BOLD, 18)); 
        historyBtn = new JButton("Show Payment History");
        historyBtn.setPreferredSize(new Dimension(250, 50)); 
        historyBtn.setFont(new Font("Arial", Font.BOLD, 18));
        receiptBtn = new JButton("Generate Receipt");
        receiptBtn.setPreferredSize(new Dimension(250, 50));
        receiptBtn.setFont(new Font("Arial", Font.BOLD, 18)); 
        refreshBtn = new JButton("Refresh");
        refreshBtn.setPreferredSize(new Dimension(250, 50)); 
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 18)); 

        btnPanel.add(collectBtn);
        btnPanel.add(historyBtn);
        btnPanel.add(receiptBtn);
        btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.SOUTH);

        receiptBtn.setVisible(false);

        loadPendingPayments();

        collectBtn.addActionListener(e -> openCollectWindow());
        historyBtn.addActionListener(e -> showPaymentHistory());
        receiptBtn.addActionListener(e -> generateReceipt());
        refreshBtn.addActionListener(e -> refreshPage());
    }

    private void loadPendingPayments() {
        tableModel.setRowCount(0);
        List<Payment> payments = CollectPayment.loadPayments();
        List<Appointment> appointments = ApointmentDetails.loadAppointments();

        List<Payment> pending = payments.stream()
            .filter(p -> (p.getPaymentMethod() == null || p.getPaymentMethod().isBlank()) &&
                    appointments.stream()
                            .anyMatch(a -> a.getAppointmentId().equals(p.getAppointmentId()) &&
                                           "Confirmed".equalsIgnoreCase(a.getStatus())))
            .collect(Collectors.toList());

        for (Payment p : pending) {
            tableModel.addRow(new Object[]{
                    p.getInvoiceId(),
                    p.getAppointmentId(),
                    p.getCharge(),
                    p.getPaymentMethod(),
                    p.getDate(),
                    p.getFeedback()
            });
        }

        showingHistory = false;
        collectBtn.setVisible(true);
        historyBtn.setVisible(true);
        receiptBtn.setVisible(false);
    }

    private void showPaymentHistory() {
        tableModel.setRowCount(0);
        List<Appointment> appointments = ApointmentDetails.loadAppointments();
        List<Payment> payments = CollectPayment.loadPayments();

        List<String> completedIds = appointments.stream()
                .filter(a -> "Completed".equalsIgnoreCase(a.getStatus()))
                .map(Appointment::getAppointmentId)
                .collect(Collectors.toList());

        List<Payment> history = payments.stream()
                .filter(p -> completedIds.contains(p.getAppointmentId()) &&
                             p.getPaymentMethod() != null &&
                             !p.getPaymentMethod().isBlank())
                .collect(Collectors.toList());

        for (Payment p : history) {
            tableModel.addRow(new Object[]{
                    p.getInvoiceId(),
                    p.getAppointmentId(),
                    p.getCharge(),
                    p.getPaymentMethod(),
                    p.getDate(),
                    p.getFeedback()
            });
        }

        showingHistory = true;
        historyBtn.setVisible(false);
        collectBtn.setVisible(false);
        receiptBtn.setVisible(true);
    }

    private void refreshPage() {
        loadPendingPayments();
    }

    private void openCollectWindow() {
        int row = paymentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a payment to collect.");
            return;
        }

        String invoiceId = (String) tableModel.getValueAt(row, 0);
        String appointmentId = (String) tableModel.getValueAt(row, 1);
        double charge = Double.parseDouble(tableModel.getValueAt(row, 2).toString());
        String method = (String) tableModel.getValueAt(row, 3);
        LocalDate date = LocalDate.parse(tableModel.getValueAt(row, 4).toString());
        String feedback = (String) tableModel.getValueAt(row, 5);

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                                     "Collect Payment", true);
        dialog.setSize(250, 300);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; dialog.add(new JLabel("Invoice ID:"), gbc);
        gbc.gridx = 1; dialog.add(new JLabel(invoiceId), gbc);

        gbc.gridx = 0; gbc.gridy = 1; dialog.add(new JLabel("Appointment ID:"), gbc);
        gbc.gridx = 1; dialog.add(new JLabel(appointmentId), gbc);

        gbc.gridx = 0; gbc.gridy = 2; dialog.add(new JLabel("Charge:"), gbc);
        gbc.gridx = 1; dialog.add(new JLabel(String.valueOf(charge)), gbc);

        gbc.gridx = 0; gbc.gridy = 3; dialog.add(new JLabel("Date:"), gbc);
        gbc.gridx = 1; dialog.add(new JLabel(date.toString()), gbc);

        gbc.gridx = 0; gbc.gridy = 4; dialog.add(new JLabel("Feedback:"), gbc);
        gbc.gridx = 1; dialog.add(new JLabel(feedback), gbc);

        gbc.gridx = 0; gbc.gridy = 5; dialog.add(new JLabel("Payment Method:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> methodCombo = new JComboBox<>(new String[]{"Cash", "Credit Card", "E-Wallet","Others"});
        methodCombo.setSelectedItem(method);
        dialog.add(methodCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton confirmBtn = new JButton("Collect Payment");
        dialog.add(confirmBtn, gbc);

        confirmBtn.addActionListener(e -> {
            try {
                String newMethod = (String) methodCombo.getSelectedItem();
                Payment updated = new Payment(invoiceId, appointmentId, charge, newMethod, date, feedback);
                CollectPayment.updatePayment(updated);

                ApointmentDetails.updateAppointmentStatus(appointmentId, "Completed");

                int choice = JOptionPane.showConfirmDialog(dialog,
                        "Payment successful. Do you want to generate a receipt?",
                        "Success", JOptionPane.YES_NO_OPTION);

                if (choice == JOptionPane.YES_OPTION) {
                    showReceiptWindow(updated);
                }

                dialog.dispose();
                loadPendingPayments();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void generateReceipt() {
        int row = paymentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a payment to generate receipt.");
            return;
        }

        String invoiceId = (String) tableModel.getValueAt(row, 0);
        String appointmentId = (String) tableModel.getValueAt(row, 1);
        double charge = Double.parseDouble(tableModel.getValueAt(row, 2).toString());
        String method = (String) tableModel.getValueAt(row, 3);
        LocalDate date = LocalDate.parse(tableModel.getValueAt(row, 4).toString());
        String feedback = (String) tableModel.getValueAt(row, 5);

        Payment p = new Payment(invoiceId, appointmentId, charge, method, date, feedback);
        showReceiptWindow(p);
    }

    private void showReceiptWindow(Payment payment) {
        JDialog receiptDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                                            "Receipt", true);
        receiptDialog.setSize(400, 530); 
        receiptDialog.setLayout(new BorderLayout());

        JLabel logoLabel;
        try {
            ImageIcon logoIcon = new ImageIcon(getClass().getResource("/resource/amc2.png"));
            if (logoIcon.getImage() != null && logoIcon.getIconWidth() > 0) {
                Image scaledImage = logoIcon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH); 
                logoLabel = new JLabel(new ImageIcon(scaledImage));
                System.out.println("Loaded amc3.png successfully for receipt");
            } else {
                System.out.println("Warning: /resource/amc3.png not found, using text placeholder");
                logoLabel = new JLabel("AMC Logo");
                logoLabel.setFont(new Font("Arial", Font.BOLD, 24)); // Bigger text logo
                logoLabel.setForeground(new Color(0x0049AC));
            }
        } catch (Exception e) {
            System.out.println("Error loading amc3.png for receipt: " + e.getMessage());
            logoLabel = new JLabel("AMC Logo");
            logoLabel.setFont(new Font("Arial", Font.BOLD, 24));
            logoLabel.setForeground(new Color(0x0049AC));
        }
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        logoPanel.add(logoLabel);

        String customerId = "N/A";
        try {
            List<Appointment> appointments = ApointmentDetails.loadAppointments();
            for (Appointment a : appointments) {
                if (a.getAppointmentId().equals(payment.getAppointmentId())) {
                    customerId = a.getCustomerId();
                    break;
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading customerID: " + e.getMessage());
        }

        StringBuilder receipt = new StringBuilder();
        receipt.append("========================================\n");
        receipt.append("Jalan Teknologi 5 Technology Park \n"
                + "Malaysia, Bukit Jalil, 57000 Kuala Lumpur\n");
        receipt.append("========================================\n");
        receipt.append(String.format("Invoice ID     : %s%n", payment.getInvoiceId()));
        receipt.append(String.format("Appointment ID : %s%n", payment.getAppointmentId()));
        receipt.append(String.format("Customer ID    : %s%n", customerId));
        receipt.append(String.format("Charge         : RM %.2f%n", payment.getCharge()));
        receipt.append(String.format("Payment Method : %s%n", payment.getPaymentMethod()));
        receipt.append(String.format("Date           : %s%n", payment.getDate()));
        receipt.append("========================================\n");
        receipt.append("   Thank you for your payment!\n");
        receipt.append("========================================\n");

        JTextArea receiptArea = new JTextArea(receipt.toString());
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 14)); 
        receiptArea.setEditable(false);
        receiptArea.setOpaque(false);
        receiptArea.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.add(logoPanel);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(receiptArea);

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        receiptDialog.add(scrollPane, BorderLayout.CENTER);

        JButton closeBtn = new JButton("Close");
        closeBtn.setPreferredSize(new Dimension(120, 40));
        closeBtn.setFont(new Font("Arial", Font.BOLD, 16));
        closeBtn.addActionListener(e -> receiptDialog.dispose());
        JPanel btnPanel = new JPanel();
        btnPanel.add(closeBtn);
        receiptDialog.add(btnPanel, BorderLayout.SOUTH);

        receiptDialog.setLocationRelativeTo(this);
        receiptDialog.setVisible(true);
    }
}



