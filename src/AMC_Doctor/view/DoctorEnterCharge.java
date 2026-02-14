package AMC_Doctor.view;

import AMC_model.Appointment;
import AMC_model.Doctor;
import AMC_Doctor.controller.AppointmentController;
import AMC_Doctor.dataIO.PaymentRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DoctorEnterCharge extends JPanel {

    private final Doctor currentDoctor;
    private final AppointmentController apptCtrl;
    private final PaymentRepository paymentRepo;
    private final DefaultTableModel model;
    private final JTable table;

    public DoctorEnterCharge(Doctor currentDoctor, AppointmentController apptCtrl, PaymentRepository paymentRepo) {
        this.currentDoctor = currentDoctor;
        this.apptCtrl = apptCtrl;
        this.paymentRepo = paymentRepo;

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JLabel title = new JLabel("Enter Charge & Feedback");
        title.setFont(new Font("Poppins", Font.BOLD, 25));
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        title.setForeground(new Color(0x003B80));
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{
                "Appt ID", "Customer ID", "Gender", "Specialist",
                "Date", "Time", "Status", "Staff ID"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Poppins", Font.BOLD, 14));
        table.setFont(new Font("Poppins", Font.PLAIN, 13));

        // ---- Status color renderer (column 6) ----
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {

                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = value == null ? "" : value.toString();

                if ("In Progress".equalsIgnoreCase(status)) {
                    lbl.setForeground(new Color(0x2980B9)); // blue
                } else if ("Assigned".equalsIgnoreCase(status)) {
                    lbl.setForeground(new Color(0xE67E22)); // orange
                } else {
                    lbl.setForeground(Color.BLACK);
                }

                lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                if (!isSelected) lbl.setBackground(Color.WHITE);
                return lbl;
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Footer with Next
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        DoctorButton btnNext = new DoctorButton("Next ➜"); // import if needed
        btnNext.setPreferredSize(new Dimension(150, 40));
        btnNext.addActionListener(e -> handleNext());
        footer.add(btnNext);
        add(footer, BorderLayout.SOUTH);

        reloadTable();
    }

    /** Show only In Progress appointments for this doctor */
    public void reloadTable() {
        model.setRowCount(0);
        // Use getDoctorId() (not getId())
        List<Appointment> list = apptCtrl.getByDoctorId(currentDoctor.getId());

        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter tf = DateTimeFormatter.ofPattern("HH:mm");

        for (Appointment a : list) {
            if (!"In Progress".equalsIgnoreCase(a.getStatus())) continue;

            model.addRow(new Object[]{
                    a.getAppointmentId(),
                    a.getCustomerId(),
                    a.getGender(),
                    a.getSpecialist(),
                    a.getDate() != null ? a.getDate().format(df) : "",
                    a.getTime() != null ? a.getTime().format(tf) : "",
                    a.getStatus(),
                    a.getStaffId()
            });
        }
    }

    /** Next → ask amount & feedback → append to payment.txt → set status Confirmed */
    private void handleNext() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an appointment first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String apptId = String.valueOf(model.getValueAt(row, 0));

        // Build form (amount + feedback)
        JTextField amountField = new JTextField(12);
        amountField.setFont(new Font("Poppins", Font.PLAIN, 14));
        JTextArea feedbackArea = new JTextArea(4, 20);
        feedbackArea.setFont(new Font("Poppins", Font.PLAIN, 14));
        feedbackArea.setLineWrap(true);
        feedbackArea.setWrapStyleWord(true);
        JScrollPane feedbackScroll = new JScrollPane(feedbackArea);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.anchor = GridBagConstraints.WEST;

        gc.gridx = 0; gc.gridy = 0; panel.add(new JLabel("Amount:"), gc);
        gc.gridx = 1; gc.gridy = 0; panel.add(amountField, gc);
        gc.gridx = 0; gc.gridy = 1; gc.anchor = GridBagConstraints.NORTHWEST;
        panel.add(new JLabel("Feedback:"), gc);
        gc.gridx = 1; gc.gridy = 1; panel.add(feedbackScroll, gc);

        int opt = JOptionPane.showConfirmDialog(
                this, panel, "Enter Charge & Feedback", JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;

        String amountStr = amountField.getText().trim();
        String feedback  = feedbackArea.getText() == null ? "" : feedbackArea.getText().trim();

        if (amountStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Amount cannot be empty.",
                    "Invalid Amount", JOptionPane.ERROR_MESSAGE);
            return;
        }

        final double amt;
        try {
            amt = Double.parseDouble(amountStr);
            if (amt < 0) throw new NumberFormatException("negative");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid positive number.",
                    "Invalid Amount", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String invoiceId = paymentRepo.generateNextInvoiceId();
        boolean wrote = paymentRepo.appendPayment(invoiceId, apptId, amt, feedback);

        if (!wrote) {
            JOptionPane.showMessageDialog(this,
                    "Failed to write to payment file.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean ok = apptCtrl.updateStatus(apptId, "Confirmed");
        if (!ok) {
            JOptionPane.showMessageDialog(this,
                    "Payment saved, but failed to update appointment status.",
                    "Partial Success", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Charge & feedback saved. Appointment confirmed.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        }

        reloadTable(); // Confirmed appt disappears from this list
    }

    public JTable getTable() { return table; }
}