package AMC_Staff;

import AMC_model.Customer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

public class ReadCustomer extends JPanel {
    private static final String FILE = "customer.txt";
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> genderFilter;
    private JComboBox<String> fieldFilter;
    private List<Customer> customers = new ArrayList<>();
    private List<Customer> filteredCustomers = new ArrayList<>(); // New field to store filtered customers

    public ReadCustomer() {
        setLayout(new BorderLayout());
        setBackground(Color.white);

        JPanel topPanel = new JPanel(new BorderLayout());

        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(Color.white);
        JLabel title = new JLabel("Customer List");
        title.setFont(new Font("Arial", Font.BOLD, 32));
        titlePanel.add(title);

        JPanel secondPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        secondPanel.setBackground(Color.WHITE);
        
        JLabel searchLbl = new JLabel("Search: ");
        secondPanel.add(searchLbl);

        searchField = new JTextField(35);
        secondPanel.add(searchField);
        searchField.setText("Please choose a category from the filter before searching.");
        searchField.setEnabled(false);

        JLabel fieldLbl = new JLabel(" Filter: ");
        secondPanel.add(fieldLbl);

        fieldFilter = new JComboBox<>(new String[]{
                "All", "ID", "Username", "Full Name", "Age", "IC"
        });
        secondPanel.add(fieldFilter);

        JLabel filterLbl = new JLabel(" Gender: ");
        secondPanel.add(filterLbl);

        genderFilter = new JComboBox<>(new String[]{"All", "Male", "Female"});
        secondPanel.add(genderFilter);

        JButton editBtn = new JButton("Edit");
        secondPanel.add(editBtn);

        topPanel.add(titlePanel, BorderLayout.NORTH);
        topPanel.add(secondPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Username", "Password", "Full Name", "Gender",
                            "Age", "Email", "Phone", "IC"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        customers = loadCustomers();
        filteredCustomers = new ArrayList<>(customers); // Initialize filtered list

        updateTable(filteredCustomers);

        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                applyFilters();
            }
        });
        fieldFilter.addActionListener(e -> {
            String selected = (String) fieldFilter.getSelectedItem();

            if ("All".equals(selected)) {
                searchField.setText("Please choose a category from the filter before searching.");
                searchField.setEnabled(false);
                updateTable(customers); // show full list instead of filtering
            } else {
                searchField.setEnabled(true);
                searchField.setText("");
                applyFilters();
            }
        });
        genderFilter.addActionListener(e -> applyFilters());
        
        editBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select the row of the customer you want to edit.");
                return;
            }

            // Use filteredCustomers instead of customers
            Customer selectedCustomer = filteredCustomers.get(selectedRow);
            // Find the index in the original customers list
            int originalIndex = customers.indexOf(selectedCustomer);

            showEditForm(selectedCustomer, originalIndex);
        });
    }

    private void applyFilters() {
        String keyword = searchField.getText().toLowerCase().trim();
        String selectedField = fieldFilter.getSelectedItem().toString();
        String selectedGender = genderFilter.getSelectedItem().toString();

        filteredCustomers.clear(); // Clear the filtered list
        for (Customer c : customers) {
            boolean matchesSearch = false;

            switch (selectedField) {
                case "ID":
                    matchesSearch = c.getId().toLowerCase().startsWith(keyword);
                    break;
                case "Username":
                    matchesSearch = c.getUsername().toLowerCase().startsWith(keyword);
                    break;
                case "Full Name":
                    matchesSearch = c.getName().toLowerCase().startsWith(keyword);
                    break;
                case "Age":
                    matchesSearch = String.valueOf(c.getAge()).startsWith(keyword);
                    break;
                case "IC":
                    matchesSearch = c.getIc().toLowerCase().startsWith(keyword);
                    break;
                case "All":
                default:
                    matchesSearch =
                            c.getId().toLowerCase().contains(keyword) ||
                            c.getUsername().toLowerCase().contains(keyword) ||
                            c.getName().toLowerCase().contains(keyword) ||
                            String.valueOf(c.getAge()).contains(keyword) ||
                            c.getIc().toLowerCase().contains(keyword);
                    break;
            }

            boolean matchesGender =
                    selectedGender.equals("All") ||
                    c.getGender().equalsIgnoreCase(selectedGender);

            if (matchesSearch && matchesGender) {
                filteredCustomers.add(c);
            }
        }

        updateTable(filteredCustomers);
    }

    private void updateTable(List<Customer> list) {
        tableModel.setRowCount(0); 
        for (Customer c : list) {
            tableModel.addRow(new Object[]{
                    c.getId(),
                    c.getUsername(),
                    c.getPassword(),
                    c.getName(),
                    c.getGender(),
                    c.getAge(),
                    c.getEmail(),
                    c.getContact(),
                    c.getIc()
            });
        }
    }

    private List<Customer> loadCustomers() {
        List<Customer> list = new ArrayList<>();
        try {
            File file = new File(FILE);
            if (!file.exists()) {
                JOptionPane.showMessageDialog(this, "Customer.txt not found!",
                        "File Error", JOptionPane.ERROR_MESSAGE);
                return list;
            }

            try (Scanner sc = new Scanner(file, "UTF-8")) {
                while (sc.hasNextLine()) {
                    String line = sc.nextLine().trim();
                    if (line.isEmpty()) continue;

                    String[] parts = line.split(",");
                    if (parts.length >= 9) {
                        try {
                            Customer c = new Customer(
                                    parts[0].trim(), 
                                    parts[1].trim(), 
                                    parts[2].trim(), 
                                    parts[3].trim(),
                                    parts[4].trim(), 
                                    Integer.parseInt(parts[5].trim()), 
                                    parts[6].trim(), 
                                    parts[7].trim(), 
                                    parts[8].trim() 
                            );
                            list.add(c);
                        } catch (NumberFormatException nfe) {
                            System.out.println("Invalid age in line: " + line);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error reading Customer.txt: " + e.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
        return list;
    }
    
    private void showEditForm(Customer customer, int rowIndex) {
        JPanel editPanel = new JPanel(new GridLayout(10, 2, 10, 10));
        editPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField idField = new JTextField(customer.getId());
        idField.setEnabled(false); 

        JTextField usernameField = new JTextField(customer.getUsername());
        JTextField passwordField = new JTextField(customer.getPassword());
        JTextField fullNameField = new JTextField(customer.getName());
        JTextField genderField = new JTextField(customer.getGender());
        JTextField ageField = new JTextField(String.valueOf(customer.getAge()));
        JTextField emailField = new JTextField(customer.getEmail());
        JTextField phoneField = new JTextField(customer.getContact());
        JTextField icField = new JTextField(customer.getIc());

        editPanel.add(new JLabel("ID:")); editPanel.add(idField);
        editPanel.add(new JLabel("Username:")); editPanel.add(usernameField);
        editPanel.add(new JLabel("Password:")); editPanel.add(passwordField);
        editPanel.add(new JLabel("Full Name:")); editPanel.add(fullNameField);
        editPanel.add(new JLabel("Gender:")); editPanel.add(genderField);
        editPanel.add(new JLabel("Age:")); editPanel.add(ageField);
        editPanel.add(new JLabel("Email:")); editPanel.add(emailField);
        editPanel.add(new JLabel("Phone:")); editPanel.add(phoneField);
        editPanel.add(new JLabel("IC:")); editPanel.add(icField);

        boolean saved = false;
        while (!saved) {
            String[] options = {"Submit", "Cancel"};
            int option = JOptionPane.showOptionDialog(
                    this, editPanel, "Edit Customer",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, options, options[0]);

            if (option == 1 || option == -1) { // Cancel or close
                return;
            }

            boolean changed = false;
            if (!usernameField.getText().equals(customer.getUsername())) changed = true;
            if (!passwordField.getText().equals(customer.getPassword())) changed = true;
            if (!fullNameField.getText().equals(customer.getName())) changed = true;
            if (!genderField.getText().equals(customer.getGender())) changed = true;
            if (!ageField.getText().equals(String.valueOf(customer.getAge()))) changed = true;
            if (!emailField.getText().equals(customer.getEmail())) changed = true;
            if (!phoneField.getText().equals(customer.getContact())) changed = true;
            if (!icField.getText().equals(customer.getIc())) changed = true;

            if (!changed) {
                JOptionPane.showMessageDialog(this, "Please make changes before pressing submit.");
                continue;
            }
            
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();
            String fullName = fullNameField.getText().trim();
            String gender = genderField.getText().trim();
            String ageText = ageField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String ic = icField.getText().trim();
            
            if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() ||
                ageText.isEmpty() || email.isEmpty() || phone.isEmpty() || ic.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all required fields!");
                return;
            }
            if (!fullName.matches("[A-Za-z ]+")) {
                JOptionPane.showMessageDialog(this, "Full name must contain only letters (no numbers).");
                return;
            }
            if (gender.isEmpty() || 
                !(gender.equalsIgnoreCase("Male") || gender.equalsIgnoreCase("Female"))) {
                 JOptionPane.showMessageDialog(this, "Please enter the gender either Male or Female.");
                 return;
             }
            int age;
            try {
                age = Integer.parseInt(ageText);
                if (age <= 0) {
                    JOptionPane.showMessageDialog(this, "Age must be a positive number!");
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Age must be a number!");
                return;
            }
            if (!email.contains("@") || email.indexOf("@") == 0 || !email.endsWith(".com")) {
                JOptionPane.showMessageDialog(this, "Email must contain '@' and end with '.com' (e.g. sarah@gmail.com).");
                return;
            }
            if (!phone.matches("0\\d{10,11}")) {
                JOptionPane.showMessageDialog(this, "Phone number must start with 0 and be 10 or 11 digits long.");
                return;
            }
            if (!ic.matches("\\d{12}")) {
                JOptionPane.showMessageDialog(this, "IC number must be exactly 12 digits.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to save changes?",
                    "Confirm Edit", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    customer.setUsername(usernameField.getText());
                    customer.setPassword(passwordField.getText());
                    customer.setName(fullNameField.getText());
                    customer.setGender(genderField.getText());
                    customer.setAge(Integer.parseInt(ageField.getText()));
                    customer.setEmail(emailField.getText());
                    customer.setContact(phoneField.getText());
                    customer.setIc(icField.getText());

                    saveCustomersToFile();

                    updateTable(filteredCustomers); // Update with filtered list

                    JOptionPane.showMessageDialog(this, "Customer updated successfully!");
                    saved = true;
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Invalid data: " + ex.getMessage());
                }
            }
        }
    }
    
    private void saveCustomersToFile() {
        try {
            java.io.PrintWriter writer = new java.io.PrintWriter(new File(FILE));
            for (Customer c : customers) {
                writer.println(c.getId() + "," + c.getUsername() + "," + c.getPassword() + "," +
                               c.getName() + "," + c.getGender() + "," + c.getAge() + "," +
                               c.getEmail() + "," + c.getContact() + "," + c.getIc() + ",N/A");
            }
            writer.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving customers: " + e.getMessage());
        }
    }
}


