package AMC_Manager;

import AMC_model.Payment;
import AMC_model.Comment;

import com.toedter.calendar.JDateChooser;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import AMC_Manager.dataIO.UserRepository;
import java.util.ArrayList;
import javax.swing.table.DefaultTableCellRenderer;

public class UserFeedbackForm {
    protected JPanel mainPanel, panel1, panel2;
    protected JTable table1, table2;
    private final DefaultTableModel tableModel1, tableModel2;
    private final JScrollPane scrollPane1, scrollPane2;
    JLabel heading, searchLabel, feedback;
    TableRowSorter<DefaultTableModel> sorter1, sorter2;
    JTextField searchField;
    JDateChooser dateChooser;
    JRadioButton staffRadio, doctorRadio;
    ButtonGroup radioBtn;
    UserRepository repo;

    public UserFeedbackForm(){
        mainPanel = new JPanel();
        mainPanel.setBackground(new Color(241, 241, 241));
        mainPanel.setLayout(new GridBagLayout());

        heading = new JLabel("Feedback / Comment");
        heading.setForeground(new Color(0x001F80));
        heading.setFont(new Font("Poppins", Font.BOLD, 50));
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        searchLabel = new JLabel("Search");
        searchLabel.setForeground(new Color(0x001F80));
        searchLabel.setFont(new Font("Poppins", Font.PLAIN, 30));
        searchLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        //Search field for searching the row in the appointments
        searchField = new JTextField(20);
        searchField.setFont(new Font("Poppins", Font.ITALIC, 18));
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

        //#####################################################################

        String[] columnNames = {"Customer ID", "Customer Name", "Role ID",
                "Name", "Comments", "Rating", "Date"};
        tableModel1 = new DefaultTableModel(columnNames, 0);
        table1 = new JTable(tableModel1);
        scrollPane1 = new JScrollPane(table1);
        table1.setFont(new Font("Poppins", Font.PLAIN, 15));
        table1.getTableHeader().setFont(new Font("Poppins", Font.BOLD, 17));
        table1.setRowHeight(27);
        table1.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, 
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        
                 c.setForeground(new Color(0x2060DD));
                 c.setFont(new Font("Poppins", Font.BOLD, 15));
                 return c;
            }
        });
        
        sorter1 = new TableRowSorter<>(tableModel1);
        table1.setRowSorter(sorter1);

        //--------

        feedback = new JLabel("Feedback");
        feedback.setForeground(new Color(0x001F80));
        feedback.setFont(new Font("Poppins", Font.PLAIN, 25));
        feedback.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        String[] columns = {"Invoice ID", "Appointment ID", "Charge", "Payment Method", "Date", "Feedback"};
        tableModel2 = new DefaultTableModel(columns, 0);
        table2 = new JTable(tableModel2);
        scrollPane2 = new JScrollPane(table2);
        table2.setFont(new Font("Poppins", Font.PLAIN, 15));
        table2.getTableHeader().setFont(new Font("Poppins", Font.BOLD, 17));
        table2.setRowHeight(27);
        tableModel2.setRowCount(0);
        sorter2 = new TableRowSorter<>(tableModel2);
        table2.setRowSorter(sorter2);
        table2.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, 
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                    c.setForeground(new Color(0x2060DD));
                    c.setFont(new Font("Poppins", Font.BOLD, 15));
                    return c;
            }
        });

        //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
        dateChooser = new JDateChooser();
        dateChooser.setFont(new Font("Poppins", Font.ITALIC, 18));
        dateChooser.getDateEditor().addPropertyChangeListener(e -> {
            if ("date".equals(e.getPropertyName())) {
                applyFilters(); // apply both filters
            }
        });
        //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
        radioBtn = new ButtonGroup();
        staffRadio = new JRadioButton("Staff");
        doctorRadio = new JRadioButton("Doctor");
        staffRadio.setFont(new Font("Poppins", Font.BOLD, 16));
        doctorRadio.setFont(new Font("Poppins", Font.BOLD, 16));
        radioBtn.add(staffRadio);
        radioBtn.add(doctorRadio);


        repo = new UserRepository();
        tableModel2.setRowCount(0);
        ArrayList<Payment> feedbacks = repo.feedbackTable();
        for (Payment feedback : feedbacks) {
            tableModel2.addRow(new Object[]{
                    feedback.getInvoiceId(),
                    feedback.getAppointmentId(),
                    feedback.getCharge(),
                    feedback.getPaymentMethod(),
                    feedback.getDate(),
                    feedback.getFeedback()
            });
        }

        ActionListener radio = event -> {
            ArrayList<Comment> comments = new ArrayList<>();
            tableModel1.setRowCount(0);
            try {
                if (staffRadio.isSelected()) {
                    comments = repo.commentTable(staffRadio.getText());
                } else if (doctorRadio.isSelected()) {
                    comments = repo.commentTable(doctorRadio.getText());
                }
                for (Comment c : comments) {
                    tableModel1.addRow(new Object[]{
                            c.getCustomerId(),
                            c.getCustomerName(),
                            c.getRoleId(),
                            c.getRoleName(),
                            c.getRating(),
                            c.getDate(),
                            c.getCommentText()
                    });
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        };

        staffRadio.addActionListener(radio);
        doctorRadio.addActionListener(radio);

        JButton btnReset = new JButton("Reset");
        ManagerMainFrame.styleButtonStandard(btnReset);
        btnReset.addActionListener(e ->{
            dateChooser.setDate(null);
            searchField.setText("");
            sorter1.setRowFilter(null);
            radioBtn.clearSelection();
            tableModel1.setRowCount(0);
        });

        mainPanel.add(heading, new GridBagConstraints(5, 0, 0,
                0, 1, 1, GridBagConstraints.EAST, GridBagConstraints.NONE,
                new Insets(10, 0, 700, 50), 0, 0));
        mainPanel.add(searchLabel, new GridBagConstraints(1, 2, 0,
                0, 1, 1, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(58, 20, 600, 0), 0, 0));
        mainPanel.add(searchField, new GridBagConstraints(1, 2, 0,
                0, 1, 1, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(60, 140, 600, 750), 0, 0));
        mainPanel.add(dateChooser, new GridBagConstraints(1, 2, 0,
                0, 1, 1, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(60, 450, 600, 500), 0, 0));
        mainPanel.add(staffRadio, new GridBagConstraints(3, 3, 0,
                0, 1, 1, GridBagConstraints.EAST, GridBagConstraints.NONE,
                new Insets(60, 230, 600, 420), 0, 0));
        mainPanel.add(doctorRadio, new GridBagConstraints(4, 4, 0,
                0, 1, 1, GridBagConstraints.EAST, GridBagConstraints.NONE,
                new Insets(60, 260, 600, 320), 0, 0));
        mainPanel.add(btnReset, new GridBagConstraints(5, 5, 0,
                0, 1, 1, GridBagConstraints.EAST, GridBagConstraints.NONE,
                new Insets(60, 290, 600, 120), 0, 0));
        mainPanel.add(scrollPane1, new GridBagConstraints(3, 3, 0,
                0, 1, 1, GridBagConstraints.NORTH, GridBagConstraints.BOTH,
                new Insets(180, 5, 360, 10), 0, 0));
        mainPanel.add(feedback, new GridBagConstraints(3, 5, 0,
                0, 1, 1, GridBagConstraints.SOUTH, GridBagConstraints.BOTH,
                new Insets(280, 20, 70, 10), 0, 0));
        mainPanel.add(scrollPane2, new GridBagConstraints(3, 6, 0,
                0, 1, 1, GridBagConstraints.SOUTH, GridBagConstraints.BOTH,
                new Insets(550, 5, 10, 10), 0, 0));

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
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String formattedDate = sdf.format(dateChooser.getDate());

            // "Date" column is index 6 or 4
            if (staffRadio.isSelected() || doctorRadio.isSelected()) {
                dateFilter = RowFilter.regexFilter(formattedDate, 6);
            } else dateFilter = RowFilter.regexFilter(formattedDate, 4);
        }

        // combine filters
        if (staffRadio.isSelected() || doctorRadio.isSelected()) {
            if (searchFilter != null && dateFilter != null) {
                sorter1.setRowFilter(RowFilter.andFilter(Arrays.asList(searchFilter, dateFilter)));
            } else if (searchFilter != null) {
                sorter1.setRowFilter(searchFilter);
            } else if (dateFilter != null) {
                sorter1.setRowFilter(dateFilter);
            } else {
                sorter1.setRowFilter(null); // no filters
            }
        } else {
            if (searchFilter != null && dateFilter != null) {
                sorter2.setRowFilter(RowFilter.andFilter(Arrays.asList(searchFilter, dateFilter)));
            } else if (searchFilter != null) {
                sorter2.setRowFilter(searchFilter);
            } else if (dateFilter != null) {
                sorter2.setRowFilter(dateFilter);
            } else {
                sorter2.setRowFilter(null); // no filters
            }
        }

    }

    public JPanel getMainPanel(){
        return mainPanel;
    }
}
