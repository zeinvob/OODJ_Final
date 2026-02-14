package AMC_Customer;

import AMC_Customer.theme.*;
import AMC_Customer.dataIO.*;
import AMC_model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerViewAppointmentsPanel extends JPanel {

    private final String customerId;

    // data + table
    private List<Appointment> all = new ArrayList<>();
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;

    // ui
    private final JTable tblAppointments = new JTable();
    private final JComboBox<String> cboFilter =
            new JComboBox<>(new String[]{"All","Upcoming","Completed","Cancelled","Assigned","In Progress","Pending","Confirmed"});
    private final JTextField txtSearch = new JTextField(18);
    private final JButton btnRefresh = new JButton("Refresh");

    public CustomerViewAppointmentsPanel(String customerId) {
        this.customerId = customerId;
        setLayout(new BorderLayout(10,10));
        setBackground(Colors.PANEL_BG);
        buildUI();
    }

    private void buildUI() {
        // title row
        JLabel title = new JLabel("My Appointments");
        title.setFont(Fonts.TITLE);
        title.setForeground(Colors.BLUE_DARK_TEXT);
        title.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Colors.BLUE_BG_SOFT));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.setOpaque(false);
        top.add(title);
        top.add(Box.createHorizontalStrut(16));
        top.add(new JLabel("Filter:"));
        top.add(cboFilter);
        top.add(new JLabel("Search:"));
        top.add(txtSearch);
        styleButton(btnRefresh);
        top.add(btnRefresh);

        // 9-column model (matches appointment.txt)
        model = new DefaultTableModel(
                new Object[][]{},
                new String[]{"ApptID","CustomerID","Gender","DoctorID","Specialist","Date","Time","Status","StaffID"}
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tblAppointments.setModel(model);
        tblAppointments.setRowHeight(24);

        sorter = new TableRowSorter<>(model);
        tblAppointments.setRowSorter(sorter);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(tblAppointments), BorderLayout.CENTER);

        // listeners
        btnRefresh.addActionListener(e -> reload());
        cboFilter.addActionListener(e -> applyFilters());
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
        });

        // first load
        reload();
    }

    private void reload() {
        // load this customer's appointments
        all = AppointmentRepository.loadByCustomer(customerId);

        // rebuild table
        model.setRowCount(0);
        for (Appointment a : all) {
            model.addRow(new Object[]{
                    a.getAppointmentId(), a.getCustomerId(), a.getGender(), a.getDoctorId(),
                    a.getSpecialist(), a.getDate(), a.getTime(), a.getStatus(), a.getStaffId()
            });
        }

        // optional: simple column widths
        for (int c = 0; c < tblAppointments.getColumnCount(); c++) {
            tblAppointments.getColumnModel().getColumn(c).setPreferredWidth(120);
        }

        applyFilters();

        // debug (remove later)
        System.out.println("[ApptsPanel] customerId=" + customerId + ", loaded=" + all.size());
    }

    private void applyFilters() {
        java.util.List<RowFilter<DefaultTableModel, Object>> filters = new java.util.ArrayList<>();

        // status filter
        String f = (String) cboFilter.getSelectedItem();
        if (f != null && !"All".equalsIgnoreCase(f)) {
            // Status is column index 7
            filters.add(RowFilter.regexFilter("(?i)^" + java.util.regex.Pattern.quote(f) + "$", 7));
        }

        // search across multiple columns (DoctorID, Specialist, Date, Time, StaffID)
        String q = txtSearch.getText().trim();
        if (!q.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q), 3, 4, 5, 6, 8));
        }

        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    private void styleButton(JButton b){
        b.setFont(Fonts.BTN);
        b.setBackground(Colors.BLUE_MEDIUM);
        b.setForeground(Colors.WHITE);
        b.setFocusPainted(false);
    }
}
