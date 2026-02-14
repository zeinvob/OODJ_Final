package AMC_Manager;

import AMC_Main.LoginForm;
import AMC_Main.AMC_Manager;
import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Objects;

public class ManagerMainFrame implements ActionListener{
    protected String[] buttonName;
    protected static JPanel leftPanel, logoPanel, mainPanel;
    protected JLabel logoLabel;
    private final JFrame frame;
    CardLayout cardLayout;
    JPanel cardPanel;
    UserAddForm userAddForm;
    UserHome userHome;
    UserReadForm userReadForm;
    UserProfileForm managerProfile;
    UserFeedbackForm userFeedbackForm;
    UserReportForm userReportForm;
    UserAppointmentsForm userAppointmentsForm;

    public ManagerMainFrame(){
        frame = new JFrame("APU Medical Center");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLayout(new BorderLayout());
        ImageIcon iconImg = new ImageIcon(Objects.requireNonNull(getClass().getResource("/resource/amc1.png")));
        frame.setIconImage(iconImg.getImage());
        //frame.setBackground(new Color(240, 245, 250));

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        userHome = new UserHome();
        cardPanel.add(userHome.getMainPanel(), "HOME");
        userAddForm = new UserAddForm();
        cardPanel.add(userAddForm.getMainPanel(), "ADD");
        userReadForm = new UserReadForm();
        cardPanel.add(userReadForm.getMainPanel(), "READ");
        managerProfile = new UserProfileForm();
        cardPanel.add(managerProfile.getMainPanel(), "UPDATE");
        userFeedbackForm = new UserFeedbackForm();
        cardPanel.add(userFeedbackForm.getMainPanel(),"FEEDBACK/COMMENT");
        userReportForm = new UserReportForm();
        cardPanel.add(userReportForm.getMainPanel(), "REPORT");
        userAppointmentsForm = new UserAppointmentsForm();
        cardPanel.add(userAppointmentsForm.getMainPanel(), "APPOINTMENT");

        frame.add(cardPanel, BorderLayout.CENTER);
        frame.add(getLeftPanel(), BorderLayout.WEST);
        frame.setVisible(true);
    }

    private JPanel getLeftPanel(){
        // ####### left button panel #######
        leftPanel = new JPanel();
        leftPanel.setBackground(new Color(0x0049AC));
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(30,60,50,60));

        logoLabel = new JLabel(new ImageIcon(
                new ImageIcon(Objects.requireNonNull(getClass().getResource("/resource/amc3.png"))).getImage().getScaledInstance(222,222,Image.SCALE_AREA_AVERAGING)
        ));
        logoPanel = new JPanel();
        logoPanel.setBackground(new Color(0x0049AC));
        logoPanel.setAlignmentX((Component.CENTER_ALIGNMENT));
        //logoPanel.setAlignmentY((Component.CENTER_ALIGNMENT));
        logoPanel.add(logoLabel);
        leftPanel.add(logoPanel);

        leftPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        buttonName = new String[]{"Home", "Add", "Read/Update/Delete", "Update Profile", "Appointments", "Feedback/Comment", "Reports", "Logout"};
        for(String buttons : buttonName){
            JButton button = new JButton(buttons);
            button.setFont(new Font("Poppins", Font.PLAIN, 19));
            button.setBackground(new Color(241, 241, 241));
            button.setForeground(new Color(0x0049AC));
            button.setFocusPainted(false);
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setAlignmentY(Component.CENTER_ALIGNMENT);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            button.setMaximumSize(new Dimension(270,80));
            button.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        button.setBackground(new Color(0x003B80)); // deep blue
                        button.setForeground(Color.WHITE);         // white text
                    }

                @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        button.setBackground(new Color(241, 241, 241)); // back to light grey
                        button.setForeground(new Color(0x0049AC));      // back to blue text
                    }
            });
            leftPanel.add(button);
            leftPanel.add(Box.createVerticalStrut(20));
            button.addActionListener(this);
        }
        return leftPanel;
    }
    public static void styleButtonStandard(JButton button){
        button.setPreferredSize(new Dimension(180,20));
        button.setFont(new Font("Poppins", Font.PLAIN, 20));
        button.setBackground(new Color(0x0049AC));  // Blue
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.DARK_GRAY, 2),
                BorderFactory.createEmptyBorder(3, 30, 3, 30)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void paneDesign(){
        UIManager.put("OptionPane.background", new Color(0xE4ECFC));
        UIManager.put("Panel.background", new Color(0xE4ECFC));
        UIManager.put("OptionPane.messageFont", new Font("Poppins", Font.PLAIN, 15));
        UIManager.put("OptionPane.messageForeground", new Color(0x0049AC));
        UIManager.put("Button.font", new Font("Poppins", Font.PLAIN, 14));
        UIManager.put("Button.Foreground", new Color(0xFFFFFF));
    }

    public void actionPerformed(ActionEvent event){
        switch (((JButton)event.getSource()).getText()) {
            case "Home" -> {
                frame.setTitle("APU Medical Center");
                cardPanel.remove(userHome.getMainPanel());
                userHome = new UserHome();
                cardPanel.add(userHome.getMainPanel(), "HOME");
                cardLayout.show(cardPanel, "HOME");
                break;
            }
            case "Add" -> {
                userAddForm.clearFields();
                frame.setTitle("APU Medical Center - Add User");
                cardLayout.show(cardPanel, "ADD");
                break;
            }
            case "Read/Update/Delete" -> {
                userReadForm.clearFields(userReadForm);
                frame.setTitle("APU Medical Center - Read/Update/Delete");
                cardLayout.show(cardPanel, "READ");
                break;
            }
            case "Update Profile" -> {
                //managerProfile.clearFields(managerProfile);
                frame.setTitle("APU Medical Center - Update Profile");
                cardLayout.show(cardPanel, "UPDATE");
                break;
            }
            case "Appointments" -> {
                frame.setTitle("APU Medical Center - Appointment");
                cardLayout.show(cardPanel, "APPOINTMENT");
                break;
            }
            case "Feedback/Comment" ->{
                frame.setTitle("APU Medical Center - Feedback & Comments");
                cardLayout.show(cardPanel, "FEEDBACK/COMMENT");
                break;
            }
            case "Reports" -> {
                frame.setTitle("APU Medical Center - Report Analysis");
                cardPanel.remove(userReportForm.getMainPanel());
                userReportForm = new UserReportForm();
                cardPanel.add(userReportForm.getMainPanel(), "REPORT");
                cardLayout.show(cardPanel, "REPORT");
                break;
            }
            case "Logout" -> {
                System.out.println("Logging Out!");
                frame.dispose();
                AMC_Manager.loginForm = new LoginForm();
                AMC_Manager.loginForm.frame.setVisible(true);
                break;
            }
            default -> {
                break;
            }
        }
    }
}
