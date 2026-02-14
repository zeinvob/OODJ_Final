package AMC_Manager;

import AMC_model.Manager;
import AMC_model.Staff;
import AMC_model.Doctor;
import AMC_model.Customer;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Objects;

import AMC_Manager.dataIO.UserRepository;
import AMC_model.User;

public class UserAddForm implements ActionListener {

    protected JFrame frame;
    JPanel mainPanel;
    protected JTextField userIn, nameIn, ageIn, emailIn, contactIn, icIn, specIn;
    protected JPasswordField passIn;
    protected JLabel heading, name, username, email, contact, age, gender, password, ic, role, spec, iPass, iCon, iEmail;
    protected JButton eye, submit, reset;
    protected JComboBox<String> genderCombo, roleCombo;
    protected String[] genderValue = {"Male", "Female", "Other"};
    protected String[] roleValue = {"manager", "staff", "doctors", "customer"};
    protected Boolean[] bool;
    private String id;
    int ageNum;
    long contactNum, icNum;
    UserRepository repository;

    public UserAddForm() {
        repository = new UserRepository();
        mainPanel = new JPanel();
        mainPanel.setBackground(new Color(241, 241, 241));
        mainPanel.setLayout(new GridBagLayout());

        heading = new JLabel("Add User");
        heading.setForeground(new Color(0x001F80));
        heading.setFont(new Font("Poppins", Font.BOLD, 50));
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        eye = new JButton(new ImageIcon(
                new ImageIcon(Objects.requireNonNull(getClass().getResource("/resource/eye.png"))).getImage().getScaledInstance(25, 15, Image.SCALE_SMOOTH)));
        eye.setMaximumSize(new Dimension(20, 20));
        eye.setContentAreaFilled(false);
        eye.setBorderPainted(false);
        eye.setFocusPainted(false);
        eye.setCursor(new Cursor(Cursor.HAND_CURSOR));


        // ####### combo box declaration ######

        genderCombo = new JComboBox<>(genderValue);
        genderCombo.setFont(new Font("Poppins", Font.BOLD, 18));
        genderCombo.setForeground(new Color(0x001F7F));
        roleCombo = new JComboBox<>(roleValue);
        roleCombo.setFont(new Font("Poppins", Font.BOLD, 18));
        roleCombo.setForeground(new Color(0x001F7F));
        // ####### --------------------- ######

        layoutComponents();
        positionComponents();

        spec.setVisible(false);
        specIn.setVisible(false);
        roleCombo.addActionListener(e->{
            if(roleCombo.getSelectedIndex()==2){
                spec.setVisible(true);
                specIn.setVisible(true);
            }else{
                spec.setVisible(false);
                specIn.setVisible(false);
            }
        });

        eye.addActionListener(e -> {
            passIn.setEchoChar((char) 0);
            Timer timer = new Timer(3000, new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    passIn.setEchoChar('•');
                }
            });
            timer.setRepeats(false);
            timer.start();
        });

    }

    public void inputDesign(JTextField hold) {
        hold.setFont(new Font("Poppins", Font.PLAIN, 22));
        hold.setBorder(BorderFactory.createBevelBorder(1, new Color(0xC3C3C3), new Color(0x898989)));
    }

    public void passInDesign(JPasswordField hold) {
        hold.setFont(new Font("Poppins", Font.PLAIN, 22));
        hold.setBorder(BorderFactory.createBevelBorder(1, new Color(0xC3C3C3), new Color(0x898989)));
    }

    public void labelDesign(JLabel hold) {
        hold.setForeground(new Color(0x001F80));
        hold.setFont(new Font("Poppins", Font.PLAIN, 26));
    }
    public void egLabelDesign(JLabel label){
        label.setForeground(new Color(0xAEB2B8));
        label.setFont(new Font("Poppins", Font.ITALIC, 12));
    }

    private void layoutComponents() {
        password = new JLabel("Password");
        labelDesign(password);
        iPass = new JLabel("e.g.  APUMedical@12");
        egLabelDesign(iPass);
        passIn = new JPasswordField(20);
        passInDesign(passIn);
        passIn.setEchoChar('•');
        name = new JLabel("Full Name");
        labelDesign(name);
        nameIn = new JTextField(90);
        inputDesign(nameIn);
        username = new JLabel("Username");
        labelDesign(username);
        userIn = new JTextField(20);
        inputDesign(userIn);
        age = new JLabel("Age");
        labelDesign(age);
        ageIn = new JTextField(3);
        inputDesign(ageIn);
        email = new JLabel("Email");
        labelDesign(email);
        emailIn = new JTextField(50);
        inputDesign(emailIn);
        iEmail = new JLabel("e.g. apumedical@mail.com");
        egLabelDesign(iEmail);
        contact = new JLabel("Contact");
        labelDesign(contact);
        contactIn = new JTextField(50);
        inputDesign(contactIn);
        iCon = new JLabel("e.g. 01112931454");
        egLabelDesign(iCon);
        ic = new JLabel("IC");
        labelDesign(ic);
        icIn = new JTextField(12);
        inputDesign(icIn);
        gender = new JLabel("Gender");
        labelDesign(gender);
        role = new JLabel("Role");
        labelDesign(role);
        spec = new JLabel("Specialism");
        labelDesign(spec);
        specIn = new JTextField();
        inputDesign(specIn);
        submit = new JButton("Submit");
        ManagerMainFrame.styleButtonStandard(submit);
        submit.addActionListener(this);
        reset = new JButton("Reset");
        ManagerMainFrame.styleButtonStandard(reset);
        reset.addActionListener(this);
    }

    private void positionComponents() {
        mainPanel.add(heading, new GridBagConstraints(1, 0, 1, 1,
                0, 0, GridBagConstraints.CENTER, GridBagConstraints.NONE,
                new Insets(-50, 200, 160, 129), 0, 0));

        mainPanel.add(name, new GridBagConstraints(0, 2, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(-300, 100, 2, 10), 0, 0));
        mainPanel.add(nameIn, new GridBagConstraints(0, 2, 1, 1,
                1.0, 0, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(-300, 250, 10, 10), 0, 0));

        mainPanel.add(username, new GridBagConstraints(0, 3, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(-180, 100, 2, 199), 0, 0));
        mainPanel.add(userIn, new GridBagConstraints(0, 3, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(-180, 250, 2, 10), 0, 0));

        mainPanel.add(password, new GridBagConstraints(0, 4, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(-60, 100, 2, 199), 0, 0));
        mainPanel.add(passIn, new GridBagConstraints(0, 4, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(-60, 250, 2, 10), 0, 0));
        mainPanel.add(eye, new GridBagConstraints(0, 4, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(-60, 610, 2, -90), 0, 0));
        mainPanel.add(iPass, new GridBagConstraints(0, 5, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(-55, 490, 2, 10), 0, 0));

        mainPanel.add(age, new GridBagConstraints(0, 5, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(10, 100, 2, 199), 0, 0));
        mainPanel.add(ageIn, new GridBagConstraints(0, 5, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(10, 250, 2, 290), 0, 0));

        mainPanel.add(email, new GridBagConstraints(0, 6, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(20, 100, 2, 199), 0, 0));
        mainPanel.add(emailIn, new GridBagConstraints(0, 6, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(20, 250, 2, 10), 0, 0));
        mainPanel.add(iEmail, new GridBagConstraints(0, 7, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(-55, 450, 2, 10), 0, 0));        

        mainPanel.add(contact, new GridBagConstraints(0, 7, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(25, 100, 2, 199), 0, 0));
        mainPanel.add(contactIn, new GridBagConstraints(0, 7, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(25, 250, 2, 10), 0, 0));
        mainPanel.add(iCon, new GridBagConstraints(0, 8, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(-55, 520, 2, 10), 0, 0));        

        mainPanel.add(ic, new GridBagConstraints(0, 8, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(30, 100, 2, 199), 0, 0));
        mainPanel.add(icIn, new GridBagConstraints(0, 8, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(30, 250, 2, 10), 0, 0));

        mainPanel.add(gender, new GridBagConstraints(0, 9, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(35, 100, 2, 199), 0, 0));
        mainPanel.add(genderCombo, new GridBagConstraints(0, 9, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(35, 250, 2, 10), 0, 0));

        mainPanel.add(role, new GridBagConstraints(0, 9, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(35, 410, 2, 100), 0, 0));
        mainPanel.add(roleCombo, new GridBagConstraints(0, 9, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(35, 500, 2, 10), 0, 0));

        mainPanel.add(spec, new GridBagConstraints(0, 10, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(20, 250, 2, 199), 0, 0));
        mainPanel.add(specIn, new GridBagConstraints(0, 10, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(20, 400, 2, 10), 0, 0));

        mainPanel.add(submit, new GridBagConstraints(0, 11, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(40, 100, 2, 199), 0, 0));
        mainPanel.add(reset, new GridBagConstraints(0, 11, 1, 1,
                0, 0, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(40, 300, 2, 199), 0, 0));
    }

    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == submit) {

                if (!nameIn.getText().isEmpty()
                        && !userIn.getText().isEmpty()
                        && !String.valueOf(passIn.getPassword()).isEmpty()
                        && !ageIn.getText().isEmpty()
                        && !emailIn.getText().isEmpty()
                        && !contactIn.getText().isEmpty()
                        && !icIn.getText().isEmpty()) {

                    ageNum = Integer.parseInt(ageIn.getText());
                    contactNum = Long.parseLong(contactIn.getText());
                    icNum = Long.parseLong(icIn.getText());
                    String check = UserRepository.passwordFormatCheck(String.valueOf(passIn.getPassword()).toCharArray());

                    if(check == null){
                        if(!UserRepository.emailCheck(emailIn.getText())){
                            JOptionPane.showMessageDialog(frame, "Input valid email", "Email Error", JOptionPane.ERROR_MESSAGE);
                        }else{
                            bool = (UserRepository.contactICLengthCheck(contactIn.getText().toCharArray(), icIn.getText().toCharArray()));
                            if(!bool[0]) JOptionPane.showMessageDialog(frame, "More or less than 11 digits & must start wiht 0", "Contact Number", JOptionPane.ERROR_MESSAGE);
                            if(!bool[1]) JOptionPane.showMessageDialog(frame, "More or less than 12 digits", "IC Number", JOptionPane.ERROR_MESSAGE);
                            if(bool[0] && bool[1]){
                                String role = (String)roleCombo.getSelectedItem();
                                System.out.println(role);
                                bool = repository.userICCheck(userIn.getText(), icIn.getText());
                                if(bool[0]) JOptionPane.showMessageDialog(frame, "Username already exists!", "Duplicate username", JOptionPane.ERROR_MESSAGE);
                                if(bool[1]) JOptionPane.showMessageDialog(frame, "IC already exists!", "Duplicate IC", JOptionPane.ERROR_MESSAGE);
                                if(!bool[0] && !bool[1]){
                                    if(ageNum > 0){
                                        assert role != null;
                                        id = repository.idGenerate(role);
                                        User send = switch (role.toLowerCase()) {
                                            case "manager" ->
                                                    new Manager(id, userIn.getText(), String.valueOf(passIn.getPassword()),
                                                            nameIn.getText(), (String) genderCombo.getSelectedItem(),
                                                            ageNum, emailIn.getText(), contactIn.getText(), icIn.getText());
                                            case "staff" ->
                                                    new Staff(id, userIn.getText(), String.valueOf(passIn.getPassword()),
                                                            nameIn.getText(), (String) genderCombo.getSelectedItem(),
                                                            ageNum, emailIn.getText(), contactIn.getText(), icIn.getText());
                                            case "doctors" ->
                                                    new Doctor(id, userIn.getText(), String.valueOf(passIn.getPassword()),
                                                            nameIn.getText(), (String) genderCombo.getSelectedItem(),
                                                            ageNum, emailIn.getText(), contactIn.getText(), icIn.getText(),
                                                            specIn.getText()); // only Doctor has specialization
                                            case "customer" ->
                                                    new Customer(id, userIn.getText(), String.valueOf(passIn.getPassword()),
                                                            nameIn.getText(), (String) genderCombo.getSelectedItem(),
                                                            ageNum, emailIn.getText(), contactIn.getText(), icIn.getText());
                                            default -> null; // in case no valid role is selected
                                        };
                                        if(role.equals("manager")) {
                                            if(!repository.writeNewUser(send))clearFields();
                                        }
                                        else if(send != null && !repository.writeNewUser(role, send))clearFields();
                                    }else JOptionPane.showMessageDialog(null, "Age should be greater than zero", "Age Error", JOptionPane.ERROR_MESSAGE);
                                }
                            }
                        }
                    } else JOptionPane.showMessageDialog(null, check, "Error", JOptionPane.ERROR_MESSAGE);

                } else {
                    JOptionPane.showMessageDialog(frame, "All are required to be filled up", "Incomplete", JOptionPane.WARNING_MESSAGE);
                }
            } else if (e.getSource() == reset) {
                clearFields();
            }
        } catch (HeadlessException | NumberFormatException e1) {
            e1.printStackTrace();
            JOptionPane.showMessageDialog(frame,
                "The input type is error!",
                "Error",
                JOptionPane.WARNING_MESSAGE);
        }
    }
    public void clearFields(){
        userIn.setText(null);
        passIn.setText(null);
        nameIn.setText(null);
        ageIn.setText(null);
        emailIn.setText(null);
        contactIn.setText(null);
        icIn.setText(null);
        genderCombo.setSelectedIndex(0);
        roleCombo.setSelectedItem("Manager");
    }

    public JPanel getMainPanel(){
        return  mainPanel;
    }
}