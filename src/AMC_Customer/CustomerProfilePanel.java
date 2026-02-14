package AMC_Customer;

import AMC_Customer.theme.*;
import AMC_model.*;
import AMC_Customer.util.*;
import AMC_Customer.dataIO.*;

import javax.swing.*;
import java.awt.*;

public class CustomerProfilePanel extends JPanel {
    private final String customerId;
    private Customer currentCustomer;


    private final JTextField txtFullName = new JTextField(22);
    private final JComboBox<String> cboGender = new JComboBox<>(new String[]{"Male","Female"});
    private final JTextField txtAge   = new JTextField(6);
    private final JTextField txtEmail = new JTextField(22);
    private final JTextField txtPhone = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);
    private final JButton btnSaveProfile = new JButton("Save Changes");

    public CustomerProfilePanel(String customerId) {
        this.customerId = customerId;
        setLayout(new GridBagLayout());
        setBackground(Colors.PANEL_BG);
        buildUI();
        System.out.println("DATA DIR = " + Paths.defaultProjectData());
        currentCustomer = CustomerRepository.findById(customerId);


        currentCustomer = CustomerRepository.findById(customerId);
        if (currentCustomer != null) {
            txtFullName.setText(currentCustomer.getName());
            cboGender.setSelectedItem(currentCustomer.getGender());
            txtAge.setText(String.valueOf(currentCustomer.getAge()));
            txtEmail.setText(currentCustomer.getEmail());
            txtPhone.setText(currentCustomer.getContact());
            txtPassword.setText(currentCustomer.getPassword());
        }


        btnSaveProfile.addActionListener(e -> {
            if (!validateForm()) return;
            if (currentCustomer == null) {
                JOptionPane.showMessageDialog(this, "Customer not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            currentCustomer = new Customer(
                    currentCustomer.getId(),
                    currentCustomer.getUsername(),
                    new String(txtPassword.getPassword()),
                    txtFullName.getText().trim(),
                    (String) cboGender.getSelectedItem(),
                    Integer.parseInt(txtAge.getText().trim()),
                    txtEmail.getText().trim(),
                    txtPhone.getText().trim(),
                    currentCustomer.getIc()
            );
            CustomerRepository.update(currentCustomer);
            JOptionPane.showMessageDialog(this, "Profile updated successfully!");
        });

        btnSaveProfile.addActionListener(e -> {
            if (!validateForm()) return;
            JOptionPane.showMessageDialog(this, "Validation OK (saving will be added next).");
        });

    }

    private void buildUI() {
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8,8,8,8);
        gc.anchor = GridBagConstraints.WEST;

        JLabel title = new JLabel("Profile");
        title.setFont(Fonts.TITLE);
        title.setForeground(Colors.BLUE_DARK_TEXT);

        gc.gridx=0; gc.gridy=0; gc.gridwidth=2; add(title, gc);
        gc.gridwidth=1;

        gc.gridy++; add(new JLabel("Full Name:"), gc);
        gc.gridx=1; add(txtFullName, gc);

        gc.gridx=0; gc.gridy++; add(new JLabel("Gender:"), gc);
        gc.gridx=1; add(cboGender, gc);

        gc.gridx=0; gc.gridy++; add(new JLabel("Age:"), gc);
        gc.gridx=1; add(txtAge, gc);

        gc.gridx=0; gc.gridy++; add(new JLabel("Email:"), gc);
        gc.gridx=1; add(txtEmail, gc);

        gc.gridx=0; gc.gridy++; add(new JLabel("Phone:"), gc);
        gc.gridx=1; add(txtPhone, gc);

        gc.gridx=0; gc.gridy++; add(new JLabel("Password:"), gc);
        gc.gridx=1; add(txtPassword, gc);

        gc.gridx=1; gc.gridy++;
        style(btnSaveProfile); add(btnSaveProfile, gc);
        
        
    }
    
    private boolean validateForm() {
        StringBuilder sb = new StringBuilder();

        if (!Validate.notBlank(txtFullName.getText()))
            sb.append("- Full Name is required.\n");

        if (!Validate.age(txtAge.getText()))
            sb.append("- Age must be a number between 1 and 120.\n");

        if (!Validate.email(txtEmail.getText()))
            sb.append("- Invalid email format.\n");

        if (!Validate.phone(txtPhone.getText()))
            sb.append("- Phone must be digits (9–15).\n");

        String pw = new String(txtPassword.getPassword());
        if (!Validate.passwordBasic(pw))
            sb.append("- Password must be ≥ 6 chars and include letters & digits.\n");

        if (sb.length() > 0) {
            JOptionPane.showMessageDialog(this, sb.toString(), "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

        
    
    private void style(JButton b){
        b.setFont(Fonts.BTN);
        b.setBackground(Colors.BLUE_MEDIUM);
        b.setForeground(Colors.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8,16,8,16));
    }
    
    
}
