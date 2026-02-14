package AMC_Doctor.view;

import AMC_model.Appointment;
import AMC_model.Doctor;
import AMC_Doctor.controller.AppointmentController;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class DoctorViewAppointment extends JPanel {
    private final Doctor currentDoctor;
    private final AppointmentController ctrl;
    private final DefaultTableModel model;
    private final JTable table;

    private final JComboBox<String> rangeCombo;
    private final List<String> defaultStatuses = Arrays.asList("Assigned", "In Progress");

    public DoctorViewAppointment(Doctor currentDoctor, AppointmentController ctrl) {
        this.currentDoctor = currentDoctor;
        this.ctrl = ctrl;

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Top bar with title + filters
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);

        JLabel title = new JLabel("Appointments");
        title.setFont(new Font("Poppins", Font.BOLD, 25));
        title.setForeground(new Color(0x003B80));
        title.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        top.add(title, BorderLayout.WEST);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        filters.setBackground(Color.WHITE);

        JLabel dateLbl = new JLabel("Date:");
        dateLbl.setFont(new Font("Poppins", Font.BOLD, 16));
        filters.add(dateLbl);

        rangeCombo = new JComboBox<>(new String[]{"All", "Today", "Next 7 Days"});
        rangeCombo.setFont(new Font("Poppins", Font.PLAIN, 16));
        rangeCombo.setPrototypeDisplayValue("Next 7 Days      ");
        rangeCombo.setPreferredSize(new Dimension(170, 34));

        rangeCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(new Font("Poppins", Font.PLAIN, 16));
                lbl.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                return lbl;
            }
        });
        filters.add(rangeCombo);

        top.add(filters, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        rangeCombo.addItemListener(e -> reloadTable());

        // ===== Table Model =====
        model = new DefaultTableModel(new Object[]{
                "Appt ID", "Customer ID", "Gender", "Date", "Time", "Status"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Poppins", Font.BOLD, 14));
        table.setFont(new Font("Poppins", Font.PLAIN, 13));

        // Color + left align Status (col 5)
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {

                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = value == null ? "" : value.toString();
                if ("Assigned".equalsIgnoreCase(status)) {
                    lbl.setForeground(new Color(0xE67E22)); // orange
                } else if ("In Progress".equalsIgnoreCase(status)) {
                    lbl.setForeground(new Color(0x2980B9)); // blue
                } else {
                    lbl.setForeground(Color.BLACK);
                }
                lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                if (!isSelected) lbl.setBackground(Color.WHITE);
                return lbl;
            }
        });

        // ===== Double-click Customer ID to view visit history =====
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.rowAtPoint(e.getPoint());
                    int col = table.columnAtPoint(e.getPoint());
                    if (row >= 0 && col == 1) { // column 1 = "Customer ID"
                        String customerId = String.valueOf(model.getValueAt(row, 1));
                        List<String[]> history = loadVisitHistory(customerId);
                        showHistoryDialog(customerId, history);
                    }
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== Bottom button =====
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        DoctorButton btnNext = new DoctorButton("Next ➜");
        btnNext.setPreferredSize(new Dimension(150, 40));
        btnNext.addActionListener(e -> handleNext());
        bottom.add(btnNext);
        add(bottom, BorderLayout.SOUTH);

        reloadTable();
    }

    public void reloadTable() {
        model.setRowCount(0);
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter tf = DateTimeFormatter.ofPattern("HH:mm");

        List<Appointment> list;
        String sel = (String) rangeCombo.getSelectedItem();
        if ("Today".equals(sel)) {
            list = ctrl.getToday(currentDoctor.getId(), defaultStatuses);
        } else if ("Next 7 Days".equals(sel)) {
            list = ctrl.getNextSevenDays(currentDoctor.getId(), defaultStatuses);
        } else {
            list = ctrl.getByDoctorAndStatuses(currentDoctor.getId(), defaultStatuses);
        }

        for (Appointment a : list) {
            if (!"Assigned".equalsIgnoreCase(a.getStatus())
                    && !"In Progress".equalsIgnoreCase(a.getStatus())) {
                continue;
            }
            model.addRow(new Object[]{
                    a.getAppointmentId(),
                    a.getCustomerId(),
                    a.getGender(),
                    a.getDate() != null ? a.getDate().format(df) : "",
                    a.getTime() != null ? a.getTime().format(tf) : "",
                    a.getStatus()
            });
        }
    }

    private void handleNext() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appointment.");
            return;
        }

        String apptId        = String.valueOf(model.getValueAt(row, 0));
        String customerId    = String.valueOf(model.getValueAt(row, 1));
        String currentStatus = String.valueOf(model.getValueAt(row, 5)); // status column

        if ("Assigned".equalsIgnoreCase(currentStatus)) {
            int opt = JOptionPane.showConfirmDialog(
                    this,
                    "Confirm that the customer " + customerId + " has arrived?",
                    "Confirm Arrival",
                    JOptionPane.YES_NO_OPTION
            );
            if (opt != JOptionPane.YES_OPTION) return;

            // 1) Optimistically mark as In Progress in backend
            boolean progressed = ctrl.updateStatus(apptId, "In Progress");
            if (!progressed) {
                JOptionPane.showMessageDialog(this, "Failed to update status.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 2) Reflect in UI immediately
            model.setValueAt("In Progress", row, 5);

            setNextButtonEnabled(false);
            try {
                boolean saved = showVisitInformationForm(customerId, apptId);

                // 3) Revert if the doctor cancels the form
                if (!saved) {
                    boolean reverted = ctrl.updateStatus(apptId, "Assigned");
                    if (!reverted) {
                        JOptionPane.showMessageDialog(this,
                                "Visit info canceled but failed to revert status.\nPlease refresh or contact admin.",
                                "Warning", JOptionPane.WARNING_MESSAGE);
                    }
                }
            } finally {
                setNextButtonEnabled(true);
                reloadTable();
            }

        } else if ("In Progress".equalsIgnoreCase(currentStatus)) {
            JOptionPane.showMessageDialog(this,
                    "This appointment is already in progress. It cannot be changed back.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /** Enable/disable the Next button on this panel (helper). */
    private void setNextButtonEnabled(boolean enabled) {
        // assuming only one button in bottom panel:
        for (Component c : ((JPanel) getComponent(2)).getComponents()) {
            if (c instanceof JButton) c.setEnabled(enabled);
        }
    }

    /** Visit Information form, saves to information.txt using commas
     *  Empty or '-' entries are saved as 'N/A' so every field is written. */
    private boolean showVisitInformationForm(String customerId, String apptId) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        JTextField tfCustomer = new JTextField(customerId);
        tfCustomer.setEditable(false);

        JTextField tfDateTime = new JTextField(sdf.format(new Date()), 18);
        JTextField tfReason = new JTextField(24);
        JTextArea taHPI = new JTextArea(4, 24);
        JTextArea taPMH = new JTextArea(3, 24);
        JTextArea taAllergy = new JTextArea(3, 24);

        taHPI.setLineWrap(true); taHPI.setWrapStyleWord(true);
        taPMH.setLineWrap(true); taPMH.setWrapStyleWord(true);
        taAllergy.setLineWrap(true); taAllergy.setWrapStyleWord(true);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        int r = 0;

        gc.gridx = 0; gc.gridy = r; p.add(new JLabel("Customer ID:"), gc);
        gc.gridx = 1; p.add(tfCustomer, gc);

        r++;
        gc.gridx = 0; gc.gridy = r; p.add(new JLabel("Date & Time:"), gc);
        gc.gridx = 1; p.add(tfDateTime, gc);

        r++;
        gc.gridx = 0; gc.gridy = r; p.add(new JLabel("Reason for Visit:"), gc);
        gc.gridx = 1; p.add(tfReason, gc);

        r++;
        gc.gridx = 0; gc.gridy = r; gc.anchor = GridBagConstraints.NORTHWEST;
        p.add(new JLabel("History of Present Illness:"), gc);
        gc.gridx = 1; p.add(new JScrollPane(taHPI), gc);

        r++;
        gc.gridx = 0; gc.gridy = r; p.add(new JLabel("Past Medical History:"), gc);
        gc.gridx = 1; p.add(new JScrollPane(taPMH), gc);

        r++;
        gc.gridx = 0; gc.gridy = r; p.add(new JLabel("Allergies:"), gc);
        gc.gridx = 1; p.add(new JScrollPane(taAllergy), gc);

        int choice = JOptionPane.showConfirmDialog(
                this, p, "Visit Information", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (choice != JOptionPane.OK_OPTION) return false;

        // Validate date
        try {
            sdf.parse(tfDateTime.getText().trim());
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format (yyyy-MM-dd HH:mm).",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Normalize all fields: if empty or "-", store "N/A". Also sanitize commas/newlines.
        String reason  = normalizeText(tfReason.getText());
        String hpi     = normalizeText(taHPI.getText());
        String pmh     = normalizeText(taPMH.getText());
        String allergy = normalizeText(taAllergy.getText());

        String line = String.join(",",
                customerId,
                apptId,
                String.valueOf(currentDoctor.getId()),
                tfDateTime.getText().trim(),
                reason,
                hpi,
                pmh,
                allergy
        );

        File f = new File("information.txt");

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f, true))) {
            bw.write(line);
            bw.newLine();
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to save visit info.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /* Load past visit info for a given customerId from information.txt */
    private List<String[]> loadVisitHistory(String customerId) {
        File f = new File("information.txt");
        java.util.ArrayList<String[]> rows = new java.util.ArrayList<>();

        if (!f.exists()) return rows;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Format:
                // customerId, apptId, doctorId, dateTime, reason, HPI, PMH, Allergy
                String[] parts = line.split(",", -1);
                if (parts.length < 8) continue;
                if (!customerId.equals(parts[0])) continue;

                String apptId   = parts[1];
                String doctorId = parts[2];
                String dateTime = parts[3];
                String reason   = parts[4];
                String hPI      = parts[5];
                String pMH      = parts[6];
                String allergy  = parts[7];

                rows.add(new String[]{dateTime, apptId, doctorId, reason, hPI, pMH, allergy});
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to read visit history.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        // Sort by datetime desc (yyyy-MM-dd HH:mm sorts lexicographically)
        rows.sort((a, b) -> b[0].compareTo(a[0]));
        return rows;
    }

    /** Show a small dialog listing past visits for this customer (or "No record") */
    private void showHistoryDialog(String customerId, List<String[]> history) {
        if (history.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No record for customer " + customerId + ".",
                    "Visit History", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] cols = {"Date & Time", "Appt ID", "Doctor ID", "Reason", "HPI", "PMH", "Allergy"};
        DefaultTableModel tm = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (String[] row : history) tm.addRow(row);

        JTable t = new JTable(tm);
        t.setRowHeight(22);
        t.getTableHeader().setFont(new Font("Poppins", Font.BOLD, 13));
        t.setFont(new Font("Poppins", Font.PLAIN, 12));

        // Show long text as tooltip
        javax.swing.table.TableCellRenderer def = t.getDefaultRenderer(Object.class);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) def.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) lbl.setToolTipText(value.toString());
                return lbl;
            }
        });

        JScrollPane sp = new JScrollPane(t);
        sp.setPreferredSize(new Dimension(900, 300));

        JOptionPane.showMessageDialog(
                this,
                sp,
                "Visit History - Customer " + customerId,
                JOptionPane.PLAIN_MESSAGE
        );
    }

    private static String sanitize(String s) {
        return s == null ? "" : s.replace("\n", " ").replace("\r", " ").replace(",", "/").trim();
    }

    /** If blank or '-', return "N/A"; otherwise sanitize. */
    private static String normalizeText(String s) {
        String t = s == null ? "" : s.trim();
        if (t.isEmpty() || t.equals("-")) return "N/A";
        return sanitize(t);
    }

    public JTable getTable() { return table; }
}