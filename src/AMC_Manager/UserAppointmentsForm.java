package AMC_Manager;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import AMC_Manager.dataIO.UserRepository;
import AMC_model.AppointmentWithName;
import com.toedter.calendar.JDateChooser;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.IOException;

public class UserAppointmentsForm {
    protected JPanel mainPanel, panel1, panel2;
    protected JTable table1;
    private DefaultTableModel tableModel1;
    private JScrollPane scrollPane;
    JLabel heading, searchLabel;
    TableRowSorter<DefaultTableModel> sorter;
    JTextField searchField;
    JDateChooser dateChooser;
    UserRepository repo = new UserRepository();

    public UserAppointmentsForm(){
        mainPanel = new JPanel();
        mainPanel.setBackground(new Color(241, 241, 241));
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setVisible(true);

        heading = new JLabel("View Appointments");
        heading.setForeground(new Color(0x001F80));
        heading.setFont(new Font("Poppins", Font.BOLD, 50));
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        searchLabel = new JLabel("Search");
        searchLabel.setForeground(new Color(0x001F80));
        searchLabel.setFont(new Font("Poppins", Font.PLAIN, 30));
        searchLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // search field for searching the row in the appointments
        searchField = new JTextField(20);
        searchField.setFont(new Font("Poppins", Font.ITALIC, 18));


        String[] columnNames = {"Appointment ID", "Customer ID", "Customer Name", "Gender",
                "Doctor ID", "Doctor Name", "Specialism", "Date", "Time",
                "Status", "Staff ID", "Staff Name"};
        tableModel1 = new DefaultTableModel(columnNames, 0);
        table1 = new JTable(tableModel1);
        scrollPane = new JScrollPane(table1);
        table1.setFont(new Font("Poppins", Font.PLAIN, 15));
        table1.getTableHeader().setFont(new Font("Poppins", Font.BOLD, 17));
        table1.setRowHeight(27);

        sorter = new TableRowSorter<>(tableModel1);
        table1.setRowSorter(sorter);
        try {
            for(AppointmentWithName appt: repo.appointmentTable()) {
                tableModel1.addRow(new Object[]{
                        appt.getAppointmentId(),
                        appt.getCustomerId(),
                        appt.getCustomerName(),
                        appt.getGender(),
                        appt.getDoctorId(),
                        appt.getDoctorName(),
                        appt.getSpecialist(),
                        appt.getDate(),
                        appt.getTime(),
                        appt.getStatus(),
                        appt.getStaffId(),
                        appt.getStaffName()
                });
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        dateChooser = new JDateChooser();
        dateChooser.setFont(new Font("Poppins", Font.ITALIC, 18));
        dateChooser.getDateEditor().addPropertyChangeListener(e -> {
            if ("date".equals(e.getPropertyName())) {
                applyFilters(); // apply both filters
            }
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event){
                applyFilters();
            }
            @Override
            public void removeUpdate(DocumentEvent event) {
                applyFilters();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilters();
            }
        });


        JButton btnReset = new JButton("Reset");
        ManagerMainFrame.styleButtonStandard(btnReset);
        btnReset.addActionListener(e ->{
           dateChooser.setDate(null);
           searchField.setText("");
           sorter.setRowFilter(null);
        });

        mainPanel.add(heading, new GridBagConstraints(5, 0, 0,
                0, 1, 1, GridBagConstraints.EAST, GridBagConstraints.NONE,
                new Insets(10, 0, 700, 50), 0, 0));
        mainPanel.add(searchLabel, new GridBagConstraints(1, 2, 0,
                0, 1, 1, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(98, 20, 600, 0), 0, 0));
        mainPanel.add(searchField, new GridBagConstraints(1, 2, 0,
                0, 1, 1, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(100, 140, 600, 750), 0, 0));
        mainPanel.add(dateChooser, new GridBagConstraints(1, 2, 0,
                0, 1, 1, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(100, 450, 600, 500), 0, 0));
        mainPanel.add(btnReset, new GridBagConstraints(3, 2, 0,
                0, 1, 1, GridBagConstraints.EAST, GridBagConstraints.NONE,
                new Insets(100, 250, 600, 350), 0, 0));
        mainPanel.add(scrollPane, new GridBagConstraints(3, 3, 0,
                0, 1, 1, GridBagConstraints.NORTH, GridBagConstraints.BOTH,
                new Insets(200, 5, 70, 10), 0, 0));
    }

    private void applyFilters() {
        RowFilter<DefaultTableModel, Object> searchFilter = null;
        RowFilter<DefaultTableModel, Object> dateFilter = null;

        // search filter (from searchField)
        String searchText = searchField.getText();
        if (searchText != null && !searchText.trim().isEmpty()) {
            searchFilter = RowFilter.regexFilter("(?i)" + searchText);
        }

        // date filter (from dateChooser)
        if (dateChooser.getDate() != null) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
            String formattedDate = sdf.format(dateChooser.getDate());

            // "Date" column is index 7
            dateFilter = RowFilter.regexFilter(formattedDate, 7);
        }

        // combine filters
        if (searchFilter != null && dateFilter != null) {
            sorter.setRowFilter(RowFilter.andFilter(java.util.Arrays.asList(searchFilter, dateFilter)));
        } else if (searchFilter != null) {
            sorter.setRowFilter(searchFilter);
        } else if (dateFilter != null) {
            sorter.setRowFilter(dateFilter);
        } else {
            sorter.setRowFilter(null); // no filters
        }
    }


    public JPanel getMainPanel(){
        return mainPanel;
    }
}
