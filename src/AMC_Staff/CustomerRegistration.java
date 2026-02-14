package AMC_Staff;

import AMC_model.Customer;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.util.function.Consumer;

public class CustomerRegistration extends JPanel {
    private JTextField usernameField, fullNameField, ageField, emailField, phoneField, icField;
    private JPasswordField passwordField;
    private JComboBox<String> genderBox;
    private static final String FILE = "customer.txt";
    private Consumer<Customer> onRegisterCallback;

    public CustomerRegistration() {
        this("", "", null);
    }

    public CustomerRegistration(String initialName, String initialIc, Consumer<Customer> onRegisterCallback) {
        this.onRegisterCallback = onRegisterCallback;
        setLayout(new GridBagLayout());
        setBackground(Color.white);

        GridBagConstraints con = new GridBagConstraints();
        con.insets = new Insets(10, 10, 10, 10);
        con.anchor = GridBagConstraints.WEST;

        JLabel title = new JLabel("Customer Registration Form");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        con.gridx = 0;
        con.gridy = 0;
        con.gridwidth = 2;
        add(title, con);
        con.gridwidth = 1;

        con.gridx = 0; con.gridy = 1;
        add(new JLabel("Username:"), con);
        usernameField = new JTextField(20);
        con.gridx = 1;
        add(usernameField, con);

        con.gridx = 0; con.gridy = 2;
        add(new JLabel("Password:"), con);
        passwordField = new JPasswordField(20);
        con.gridx = 1;
        add(passwordField, con);

        con.gridx = 0; con.gridy = 4;
        add(new JLabel("Full Name:"), con);
        fullNameField = new JTextField(20);
        fullNameField.setText(initialName);
        con.gridx = 1;
        add(fullNameField, con);

        con.gridx = 0; con.gridy = 5;
        add(new JLabel("Gender:"), con);
        genderBox = new JComboBox<>(new String[]{"", "Male", "Female"});
        con.gridx = 1;
        add(genderBox, con);

        con.gridx = 0; con.gridy = 6;
        add(new JLabel("Age:"), con);
        ageField = new JTextField(5);
        con.gridx = 1;
        add(ageField, con);

        con.gridx = 0; con.gridy = 7;
        add(new JLabel("Email:"), con);
        emailField = new JTextField(20);
        con.gridx = 1;
        add(emailField, con);

        con.gridx = 0; con.gridy = 8;
        add(new JLabel("Phone:"), con);
        phoneField = new JTextField(15);
        con.gridx = 1;
        add(phoneField, con);

        con.gridx = 0; con.gridy = 9;
        add(new JLabel("IC/Passport:"), con);
        icField = new JTextField(15);
        icField.setText(initialIc);
        con.gridx = 1;
        add(icField, con);

        JCheckBox showPass = new JCheckBox("Show Password");
        con.gridx = 1;
        con.gridy = 3;
        add(showPass, con);

        JButton autoBtn = new JButton("Auto Generate username and password");
        con.gridx = 1;
        con.gridy = 11;
        add(autoBtn, con);

        JButton regBtn = new JButton("Register");
        con.gridx = -1;
        con.gridy = 11;
        con.anchor = GridBagConstraints.CENTER;
        add(regBtn, con);

        JButton clearBtn = new JButton("Clear");
        con.gridx = 0;
        con.gridy = 11;
        con.anchor = GridBagConstraints.CENTER;
        add(clearBtn, con);

        showPass.addActionListener(e -> {
            if (showPass.isSelected()) {
                passwordField.setEchoChar((char) 0); 
            } else {
                passwordField.setEchoChar('•');
            }
        });

        autoBtn.addActionListener(e -> {
            String fullName = fullNameField.getText().trim();
            if (fullName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter full name before generating username and password.");
                return;
            }
            String username = generateUsername(fullName);
            String password = generatePassword(fullName);
            usernameField.setText(username);
            passwordField.setText(password);
        });

        regBtn.addActionListener(e -> saveCustomer());
        clearBtn.addActionListener(e -> clearForm());
    }

    private void saveCustomer() {
        try {
            File file = new File(FILE);
            if (!file.exists()) {
                file.createNewFile();
            }

            Set<String> existingId = new HashSet<>();
            int maxIdNumber = 99;
            try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split(",");
                    if (parts.length >= 1) {
                        String id = parts[0].trim();
                        existingId.add(id);
                        if (id.startsWith("A")) {
                            try {
                                int num = Integer.parseInt(id.substring(1));
                                maxIdNumber = Math.max(maxIdNumber, num);
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid ID format: " + id);
                            }
                        }
                    }
                }
            }
            String newId;
            do {
                maxIdNumber++;
                newId = "C" + String.format("%03d", maxIdNumber);
            } while (existingId.contains(newId));

            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String fullName = fullNameField.getText().trim();
            String gender = genderBox.getSelectedItem().toString();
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
            if (gender.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a gender!");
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

            Customer customer = new Customer(
                newId, username, password, fullName, gender, age, email, phone, ic
            );

            try (Writer writer = new OutputStreamWriter(new FileOutputStream(file, true), StandardCharsets.UTF_8)) {
                writer.write(customer.toString() + System.lineSeparator());
            }

            File regFile = new File("customerRegDate.txt");
            if (!regFile.exists()) {
                regFile.createNewFile();
            }
            String registerDate = LocalDate.now().toString(); 
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(regFile, true), StandardCharsets.UTF_8)) {
                writer.write(newId + "," + registerDate + System.lineSeparator());
            }

            JOptionPane.showMessageDialog(this, "Customer registered successfully!\nID: " + newId);

            if (onRegisterCallback != null) {
                onRegisterCallback.accept(customer);
            }

            clearForm();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving customer: " + ex.getMessage());
        }
    }

    private void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
        fullNameField.setText("");
        ageField.setText("");
        emailField.setText("");
        phoneField.setText("");
        icField.setText("");
        genderBox.setSelectedIndex(0);
    }

    private String generateUsername(String fullName) {
        String base = fullName.replaceAll("\\s+", "").toLowerCase();
        if (base.length() > 5) {
            base = base.substring(0, 5);
        }
        int randomNum = (int)(Math.random() * 900 + 100);
        return base + randomNum;
    }

    private String generatePassword(String fullName) {
        String base = fullName.replaceAll("\\s+", "");
        if (base.length() < 3) {
            base = base + "user";
        }
        String prefix = base.substring(0, 3);
        int randomNum = (int)(Math.random() * 9000 + 1000);
        return prefix + "@" + randomNum;
    }
}