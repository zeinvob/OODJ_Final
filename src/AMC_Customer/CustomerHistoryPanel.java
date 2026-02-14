package AMC_Customer;

import AMC_Customer.theme.*;
import AMC_model.*;
import AMC_Customer.dataIO.*;
import AMC_Customer.util.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.*;

public class CustomerHistoryPanel extends JPanel {

    private final String customerId;

    private final JComboBox<String> cboHistoryType =
            new JComboBox<>(new String[]{"Appointments","Charges","Comments","Doctors' Feedback"});
    private final JTable tblHistory = new JTable();
    private final JButton btnExport = new JButton("Export");
    private final JTextField txtSearch = new JTextField(18);
    private final JButton btnViewReceipt = new JButton("View Receipt");


    // table bits
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private java.util.List<Payment> currentPayments = new java.util.ArrayList<>();


    private java.util.List<Appointment> myAppointments = new ArrayList<>();
    private Map<String, Appointment> apptById = new HashMap<>();

    public CustomerHistoryPanel(String customerId) {
        this.customerId = customerId;
        setLayout(new BorderLayout(8, 8));
        setBackground(Colors.PANEL_BG);
        buildUI();
    }

    private void buildUI() {
        JLabel title = new JLabel("History");
        title.setFont(Fonts.TITLE);
        title.setForeground(Colors.BLUE_DARK_TEXT);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.setOpaque(false);
        top.add(title);
        top.add(Box.createHorizontalStrut(16));
        top.add(new JLabel("View:"));
        top.add(cboHistoryType);
        top.add(new JLabel("Search:"));
        top.add(txtSearch);
        style(btnExport);
        top.add(btnExport);
        style(btnViewReceipt);
        top.add(btnViewReceipt);


        model = new DefaultTableModel(new Object[][]{}, new String[]{"Col1"}) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblHistory.setModel(model);
        tblHistory.setRowHeight(24);
        sorter = new TableRowSorter<>(model);
        tblHistory.setRowSorter(sorter);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(tblHistory), BorderLayout.CENTER);

        // --- listeners ---
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { applySearchFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { applySearchFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applySearchFilter(); }
        });
        cboHistoryType.addActionListener(e -> { reloadTable(); applySearchFilter(); });
        btnExport.addActionListener(e -> exportCurrentTable());
        
        btnViewReceipt.addActionListener(e -> {
            String mode = (String) cboHistoryType.getSelectedItem();
            if (!"Charges".equalsIgnoreCase(mode)) {
                JOptionPane.showMessageDialog(this, "Switch to 'Charges' and select a row.");
                return;
            }
            int vrow = tblHistory.getSelectedRow();
            if (vrow < 0) {
                JOptionPane.showMessageDialog(this, "Please select a charge row first.");
                return;
            }
            int mrow = tblHistory.convertRowIndexToModel(vrow);
            if (mrow >= 0 && mrow < currentPayments.size()) {
                 Payment p = currentPayments.get(mrow);
                 ReceiptHelper.showReceiptWindow(this, p);
        }
    });

        myAppointments = AppointmentRepository.loadByCustomer(customerId);
        apptById.clear();
        for (Appointment a : myAppointments) apptById.put(a.getAppointmentId(), a);

        reloadTable();
    }

    private void reloadTable() {
        String mode = (String) cboHistoryType.getSelectedItem();
        if (mode == null) mode = "Appointments";

        switch (mode) {
            case "Appointments":       loadAppointmentsHistory();      break;
            case "Charges":            loadChargesHistory();           break;
            case "Comments":           loadCommentsHistory();          break;
            case "Doctors' Feedback":  loadDoctorsFeedbackHistory();   break;
            default:                   loadAppointmentsHistory();
        }
        // keep current search applied after reload
        applySearchFilter();
    }

    private void applySearchFilter() {
        String q = txtSearch.getText().trim();
        if (q.isEmpty()) {
            sorter.setRowFilter(null);
            return;
        }
        sorter.setRowFilter(javax.swing.RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q)));
    }

    private void loadAppointmentsHistory() {
        String[] cols = {"ApptID","CustomerID","Gender","DoctorID","Specialist","Date","Time","Status","StaffID"};
        model.setDataVector(new Object[0][0], cols);
        for (Appointment a : myAppointments) {
            model.addRow(new Object[]{
                a.getAppointmentId(), a.getCustomerId(), a.getGender(), a.getDoctorId(),
                a.getSpecialist(), a.getDate(), a.getTime(), a.getStatus(), a.getStaffId()
            });
        }
    }

    private void loadChargesHistory() {
        String[] cols = {"InvoiceID","AppointmentID","Charge","Method","Date"};
        model.setDataVector(new Object[0][0], cols);

        java.util.Set<String> ids = new java.util.LinkedHashSet<>();
        for (Appointment a : myAppointments) ids.add( a.getAppointmentId());

        currentPayments = PaymentRepository.loadByAppointmentIds(ids);

        for (Payment p : currentPayments) {
            model.addRow(new Object[]{  p.getAppointmentId(), p.getAppointmentId(), p.getCharge(), p.getPaymentMethod(), p.getDate() });
        }
    }



    private void loadCommentsHistory() {
        String[] cols = {"TargetID","Type","Rating","Date","Comment"};
        model.setDataVector(new Object[0][0], cols);

        java.util.List<Comment> cs =
                CommentRepository.loadByCustomer(customerId);
        String type = null;
        for (Comment c : cs) {
            if(c.getRoleId().charAt(0) == 'S') type = "Staff";
            else type = "Doctor";
            model.addRow(new Object[]{ c.getRoleId(), type, c.getRating(), c.getDate(), c.getCommentText()  });
        }
    }


    private void loadDoctorsFeedbackHistory() {
        String[] cols = {"AppointmentID","DoctorID","Date","Feedback"};
        model.setDataVector(new Object[0][0], cols);

        Set<String> ids = new LinkedHashSet<>();
        for (Appointment a : myAppointments) ids.add(a.getAppointmentId());

        java.util.List<Payment> pays =
                PaymentRepository.loadByAppointmentIds(ids);

        for (Payment p : pays) {
            Appointment a = apptById.get(p.getAppointmentId());
            String doctorId = (a != null) ? a.getDoctorId() : "-";
            String fb = (p.getFeedback() == null || p.getFeedback().isBlank()) ? "-" : p.getFeedback();
            model.addRow(new Object[]{ p.getAppointmentId(), doctorId, p.getDate(), fb });
        }
    }

    private void exportCurrentTable() {
        String mode = (String) cboHistoryType.getSelectedItem();
        if (mode == null || mode.isBlank()) mode = "history";
        String safeMode = mode.toLowerCase().replaceAll("[^a-z0-9]+", "_");

        java.io.File out = Paths.file("export_" + safeMode + "_" + customerId + ".csv");
        try (java.io.PrintWriter pw = new java.io.PrintWriter(
                new java.io.OutputStreamWriter(new java.io.FileOutputStream(out), java.nio.charset.StandardCharsets.UTF_8))) {

            int cols = model.getColumnCount();
            // header
            for (int c = 0; c < cols; c++) {
                if (c > 0) pw.print(',');
                pw.print(model.getColumnName(c));
            }
            pw.println();

            for (int vr = 0; vr < tblHistory.getRowCount(); vr++) {
                int mr = tblHistory.convertRowIndexToModel(vr);
                for (int c = 0; c < cols; c++) {
                    if (c > 0) pw.print(',');
                    Object val = model.getValueAt(mr, c);
                    String cell = (val == null) ? "" : val.toString();
                    if (cell.contains(",") || cell.contains("\"") || cell.contains("\n")) {
                        cell = "\"" + cell.replace("\"", "\"\"") + "\"";
                    }
                    pw.print(cell);
                }
                pw.println();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to export CSV:\n" + ex.getMessage(),
                    "Export", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, "Exported to:\n" + out.getAbsolutePath(),
                "Export", JOptionPane.INFORMATION_MESSAGE);
    }

    private void style(JButton b){
        b.setFont(Fonts.BTN);
        b.setBackground(Colors.BLUE_MEDIUM);
        b.setForeground(Colors.WHITE);
        b.setFocusPainted(false);
    }
}
