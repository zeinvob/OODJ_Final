package AMC_Main;

import AMC_Customer.*;
import AMC_Doctor.controller.EditDoctorProfile;
import AMC_Doctor.dataIO.DoctorRepository;
import AMC_Doctor.view.DoctorMainPage;
import AMC_Manager.ManagerMainFrame;
import AMC_Manager.dataIO.UserRepository;
import AMC_Staff.StaffHomePage;
import AMC_model.Doctor;
import AMC_model.Role;
import AMC_model.User;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Optional;
import java.util.Random;

public class LoginForm implements ActionListener{
    JPanel logoPanel, loginPanel;
    JLabel logoLabel, username, password;
    JTextField userIn; JPasswordField passIn;
    JButton login, forgotPass;
    public JFrame frame;
    private int attempts=3;
    private String userStr, passStr, role;

    public LoginForm(){

        //************** DESIGN *******************
        frame = new JFrame("Login Form");
        frame.setTitle("APU Medical Center (AMC)");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setIconImage(new ImageIcon(getClass().getResource("/resource/amc1.png")).getImage());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setBackground(new Color(241, 241, 241));
        frame.setLayout(new GridBagLayout());  // instead of BorderLayout
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel totalPanel = new JPanel(new GridLayout(1,4, 100, 0));

        logoPanel = new JPanel();
        loginPanel = new JPanel();
        loginPanel.setLayout(new BoxLayout(loginPanel, BoxLayout.Y_AXIS));

        logoLabel = new JLabel(new ImageIcon(
                new ImageIcon(getClass().getResource("/resource/amc2.png")).getImage().getScaledInstance(420,420,Image.SCALE_AREA_AVERAGING)
        ));
        logoLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoPanel.add(logoLabel);

        username = new JLabel("Username ");
        username.setFont(new Font("Poppins", Font.BOLD, 26));
        username.setForeground(new Color(0x0049AC));
        userIn = new JTextField(20);
        userIn.setMaximumSize(new Dimension(800, 40));
        userIn.setFont(new Font("Poppins", Font.PLAIN, 22));
        userIn.setBorder(BorderFactory.createBevelBorder(1, new Color(0xC3C3C3), new Color(0x898989)));
        userIn.setBackground(new Color(0xE2E7FF));

        password = new JLabel("Password ");
        password.setFont(new Font("Poppins", Font.BOLD, 26));
        password.setForeground(new Color(0x0049AC));
        passIn = new JPasswordField();
        passIn.setFont(new Font("Poppins", Font.PLAIN, 22));
        passIn.setMaximumSize(new Dimension(800, 40));
        passIn.setBorder(BorderFactory.createBevelBorder(1, new Color(0xC3C3C3), new Color(0x898989)));
        passIn.setBackground(new Color(0xE2E7FF));

        login = new JButton("Login");
        ManagerMainFrame.styleButtonStandard(login);
        login.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        login.setBackground(Color.WHITE); 
                        login.setForeground(new Color(0x0049AC));
                        login.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(0x0049AC), 2),
                        BorderFactory.createEmptyBorder(3, 30, 3, 30)));
                    }
                @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        login.setBackground(new Color(0x0049AC)); 
                        login.setForeground(Color.WHITE);
                        
                    }
        });

        forgotPass = new JButton("forgot password?");
        forgotPass.setFont(new Font("Poppins", Font.BOLD, 18));
        forgotPass.setForeground(new Color(0xD2D2FE));
        forgotPass.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
        forgotPass.setPreferredSize(new Dimension(50,50));
        forgotPass.setContentAreaFilled(false);
        forgotPass.setBorderPainted(false);
        forgotPass.setFocusPainted(false);
        forgotPass.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        forgotPass.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        forgotPass.setForeground(new Color(0xB0B0F0));
                    }
                @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        forgotPass.setForeground(new Color(0xD2D2FE));
                    }
        });

        loginPanel.add(Box.createVerticalStrut(30));
        loginPanel.add(username);
        loginPanel.add(Box.createVerticalStrut(5));
        loginPanel.add(userIn);
        loginPanel.add(Box.createVerticalStrut(20));
        loginPanel.add(password);
        loginPanel.add(Box.createVerticalStrut(5));
        loginPanel.add(passIn);
        loginPanel.add(Box.createVerticalStrut(40));
        loginPanel.add(login);
        loginPanel.add(Box.createVerticalStrut(40));
        loginPanel.add(forgotPass);

        totalPanel.add(logoPanel);
        totalPanel.add(loginPanel);
        frame.add(totalPanel, gbc);

        ManagerMainFrame.paneDesign();
        frame.setVisible(true);
        
        login.addActionListener(this);
        forgotPass.addActionListener(this);
        frame.getRootPane().setDefaultButton(login);
        backClick();
    }

    //************** PUPPY *****************
    public void actionPerformed(ActionEvent e) {
        try{
            role = Role.getRole();
            if(e.getSource()==login){
                userStr = userIn.getText();
                passStr = String.valueOf(passIn.getPassword());
                Optional<User> userOpt = UserRepository.checkLoginCredentials(userStr, passStr);
                if(!userStr.isEmpty() & !passStr.isEmpty()){
                    if(userOpt.isEmpty()){
                        JOptionPane.showMessageDialog(frame, "Wrong input! "+String.valueOf(attempts-1)+" attempts left");
                        attempts--;
                        if(attempts<=0){
                            clearFields();
                            JOptionPane.showMessageDialog(frame, "Try Later", "Warning!", JOptionPane.WARNING_MESSAGE);
                            frame.dispose();
                            WelcomeAMC welcomeScreen = new WelcomeAMC();
                        }
                    }
                    else {
                        User user = userOpt.get();
                        System.out.println("Logged in!");
                        //AdminUser.setHoldUsername(userStr);
                        JOptionPane.showMessageDialog(frame,
                                user.name + ", welcome!",
                                "Greetings",
                                JOptionPane.PLAIN_MESSAGE);
                        //AdminUser.userHome.frame.setVisible(true);
                        clearFields();
                        frame.dispose();
                        switch (role) {
                            case "super_admin", "manager" -> {
                                ManagerMainFrame manager = new ManagerMainFrame();
                                break;
                            }
                            case "staff" -> {
                                StaffHomePage staff = new StaffHomePage();
                                break;
                            }
                            case "doctors" -> {
                                DoctorRepository doctorRepo = new DoctorRepository();
                                EditDoctorProfile docCtrl = new EditDoctorProfile(doctorRepo);
                                Doctor doctor = docCtrl.getProfile(userStr);
                                DoctorMainPage page = new DoctorMainPage(doctor);
                                page.setVisible(true);
                                break;
                            }
                            case "customer" -> {
                                String enteredId = user.getId();
                                CustomerMainFrame customerMainFrame = new CustomerMainFrame(enteredId);
                                break;
                            }
                            default -> {
                                break;
                            }
                        }
                    }
                } else{
                    JOptionPane.showMessageDialog(frame, "Fill up the credentials!");
                }
            } else if(e.getSource()==forgotPass){
                String username, code;
                username = (String)JOptionPane.showInputDialog(frame,
                            "Enter you username: ",
                            "Forgot Password",
                            JOptionPane.QUESTION_MESSAGE,
                            new ImageIcon(), null, null);

                if(username==null)return;
                else if(UserRepository.checkUsername(username)!=null){
                    code = getOTP();
                    JOptionPane.showMessageDialog(frame, "Your OTP: " + code);
                    String otp = (String)JOptionPane.showInputDialog(frame,
                            "Enter you OTP: ",
                            "Verification",
                            JOptionPane.QUESTION_MESSAGE,
                            new ImageIcon(), null, null);
                    if(otp.equals(code)){
                        String value = JOptionPane.showInputDialog(frame, "Enter your new password",
                                "Reset Password", JOptionPane.PLAIN_MESSAGE);
                        JPasswordField passwordField = new JPasswordField(value);
                        String checkPass = UserRepository.passwordFormatCheck(value.toCharArray());
                        if(checkPass==null){
                            //System.out.println(role);
                            if(UserRepository.resetPassword(username, value)){
                                JOptionPane.showMessageDialog(frame, "Password resets successfully!",
                                        "Password Reset", JOptionPane.PLAIN_MESSAGE);
                                UserRepository.read();
                            }else JOptionPane.showMessageDialog(frame, "Unable to reset password",
                                    "Password Reset Error", JOptionPane.ERROR_MESSAGE);
                        }else JOptionPane.showMessageDialog(frame, checkPass,
                                "Password Format", JOptionPane.ERROR_MESSAGE);
                    }
                    else {
                        JOptionPane.showMessageDialog(frame, "Wrong OTP!!");
                    }
                }else if(username.isEmpty()){
                    JOptionPane.showMessageDialog(frame, "Fill up");
                }
                else{
                    JOptionPane.showMessageDialog(frame, "No such user found!");
                }
            }
        } catch(Exception error){
            error.printStackTrace();
            System.out.println("Error");
        }
    }

    public String getOTP(){
        Random random = new Random();
        int code;
        code = 1000 + random.nextInt(9000);
        return String.valueOf(code);
    }

    private void backClick(){
        logoLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e){
                System.out.println("Going back to WelcomeScreen page!");
                clearFields();
                frame.dispose();
                WelcomeAMC welcomeScreen = new WelcomeAMC();
            }
        });
    }

    private void clearFields(){
        userIn.setText(null);
        passIn.setText(null);
    }

}
