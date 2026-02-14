package AMC_Staff;

import AMC_model.AdminUser;
import AMC_Main.LoginForm;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.util.Objects;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;

public class StaffHomePage {
    JFrame frame;
    JPanel LeftPanel;
    JPanel RightPanel;
    JButton homeBtn;
    JButton btn;
    JLabel lbl;
    JLabel logo;

    public StaffHomePage() {
        frame = new JFrame("APU Medical Center(AMC)");
        Toolkit tk = Toolkit.getDefaultToolkit();
        int width = ((int) tk.getScreenSize().getWidth());
        int height = ((int) tk.getScreenSize().getHeight());
        //frame.setSize(width, height);
        ImageIcon iconImg = new ImageIcon(Objects.requireNonNull(getClass().getResource("/resource/amc1.png")));
        frame.setIconImage(iconImg.getImage());
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        ImageIcon originalIcon = null;
        try {
            if (getClass().getResource("/resource/amc4.png") != null) {
                originalIcon = new ImageIcon(getClass().getResource("/resource/amc4.png"));
                System.out.println("Loaded amc3.png successfully");
            } else {
                System.out.println("Warning: /resource/amc4.png not found, using placeholder");
                originalIcon = new ImageIcon(); 
            }
        } catch (Exception e) {
            System.out.println("Error loading amc4.png: " + e.getMessage());
            originalIcon = new ImageIcon(); 
        }

        if (originalIcon.getImage() != null && originalIcon.getIconWidth() > 0) {
            Image scaledImage = originalIcon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
            logo = new JLabel(new ImageIcon(scaledImage));
        } else {
            logo = new JLabel("AMC Logo");
            logo.setFont(new Font("Arial", Font.BOLD, 20));
            logo.setForeground(Color.BLUE);
        }
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        LeftPanel = new JPanel();
        LeftPanel.setBackground(Color.pink);
        LeftPanel.setLayout(new BoxLayout(LeftPanel, BoxLayout.Y_AXIS));
        LeftPanel.setPreferredSize(new Dimension(250, height));
        LeftPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        LeftPanel.add(logo);
        LeftPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        homeBtn = createMenuButton("Home");
        LeftPanel.add(homeBtn);

        homeBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                RightPanel.removeAll();
                RightPanel.setLayout(new GridBagLayout());
                String userName = AdminUser.getName() != null ? AdminUser.getName() : "User";
                JLabel welcomeLbl = new JLabel(String.format("Welcome %s", userName));
                welcomeLbl.setFont(new Font("Arial", Font.BOLD, 26));
                welcomeLbl.setForeground(Color.BLUE);
                RightPanel.add(welcomeLbl);
                RightPanel.revalidate();
                RightPanel.repaint();
            }
        });

        JButton manageCustomerBtn = createMenuButton("Manage Customer");
        LeftPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        LeftPanel.add(manageCustomerBtn);

        JPanel customerSubPanel = new JPanel();
        customerSubPanel.setLayout(new BoxLayout(customerSubPanel, BoxLayout.Y_AXIS));
        customerSubPanel.setBackground(Color.BLACK);
        customerSubPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        customerSubPanel.setVisible(false);

        JLabel addCustomerLbl = createSubMenu("+ Add Customer");
        JLabel readCustomerLbl = createSubMenu("+ Read&Edit Customer");
        JLabel deleteCustomerLbl = createSubMenu("+ Delete Customer");

        customerSubPanel.add(addCustomerLbl);
        customerSubPanel.add(createSeparator());
        customerSubPanel.add(readCustomerLbl);
        customerSubPanel.add(createSeparator());
        customerSubPanel.add(deleteCustomerLbl);
        customerSubPanel.add(createSeparator());

        LeftPanel.add(customerSubPanel);

        JButton manageAppointmentBtn = createMenuButton("Manage Appointment");
        LeftPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        LeftPanel.add(manageAppointmentBtn);

        manageAppointmentBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                RightPanel.removeAll();
                RightPanel.setLayout(new BorderLayout());
                RightPanel.add(new ManageAppointment(frame), BorderLayout.CENTER);
                RightPanel.revalidate();
                RightPanel.repaint();
            }
        });

        JButton collectReceiptBtn = createMenuButton("Collect Payment");
        LeftPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        LeftPanel.add(collectReceiptBtn);

        collectReceiptBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                RightPanel.removeAll();
                RightPanel.setLayout(new BorderLayout());
                RightPanel.add(new CollectPaymentPage(), BorderLayout.CENTER);
                RightPanel.revalidate();
                RightPanel.repaint();
            }
        });

        JButton logoutBtn = createMenuButton("Log out");
        LeftPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        LeftPanel.add(logoutBtn);

        logoutBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int choice = JOptionPane.showConfirmDialog(
                        null,
                        "Are you sure you want to log out?",
                        "Logout Confirmation",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );
                if (choice == JOptionPane.YES_OPTION) {
                    frame.dispose();
                    LoginForm loginForm = new LoginForm();
                }
            }
        });

        manageCustomerBtn.addActionListener(e -> {
            customerSubPanel.setVisible(!customerSubPanel.isVisible());
            LeftPanel.revalidate();
            LeftPanel.repaint();
        });

        RightPanel = new JPanel();
        RightPanel.setBackground(Color.white);
        RightPanel.setLayout(new GridBagLayout());

        String userName = AdminUser.getName() != null ? AdminUser.getName() : "User";
        JLabel welcomeLbl = new JLabel(String.format("Welcome %s", userName));
        welcomeLbl.setFont(new Font("Arial", Font.BOLD, 26));
        welcomeLbl.setForeground(Color.BLUE);
        RightPanel.add(welcomeLbl);

        frame.add(LeftPanel, BorderLayout.WEST);
        frame.add(RightPanel, BorderLayout.CENTER);
        frame.setVisible(true);

        addCustomerLbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                RightPanel.removeAll();
                RightPanel.setLayout(new BorderLayout());
                RightPanel.add(new CustomerRegistration(), BorderLayout.CENTER);
                RightPanel.revalidate();
                RightPanel.repaint();
            }
        });

        readCustomerLbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                RightPanel.removeAll();
                RightPanel.setLayout(new BorderLayout());
                RightPanel.add(new ReadCustomer(), BorderLayout.CENTER);
                RightPanel.revalidate();
                RightPanel.repaint();
            }
        });

        deleteCustomerLbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                RightPanel.removeAll();
                RightPanel.setLayout(new BorderLayout());
                RightPanel.add(new DeleteCustomer(), BorderLayout.CENTER);
                RightPanel.revalidate();
                RightPanel.repaint();
            }
        });
    }

    private JButton createMenuButton(String text) {
        btn = new JButton(text);
        btn.setMaximumSize(new Dimension(185, 40));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBackground(Color.WHITE);
        btn.setFont(new Font("Poppins", Font.BOLD, 13));
        return btn;
    }

    private JLabel createSubMenu(String text) {
        JLabel lbl1 = new JLabel(text);
        lbl1.setFont(new Font("Arial", Font.PLAIN, 14));
        lbl1.setForeground(Color.WHITE);
        lbl1.setAlignmentX(Component.LEFT_ALIGNMENT);

        lbl1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                lbl1.setForeground(Color.BLUE);
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                lbl1.setForeground(Color.WHITE);
            }
        });

        return lbl1;
    }

    private JSeparator createSeparator() {
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(160, 1));
        separator.setForeground(Color.GRAY);
        separator.setAlignmentX(Component.LEFT_ALIGNMENT);
        return separator;
    }

    private void showPage(String pageTitle) {
        RightPanel.removeAll();
        JLabel pageLbl = new JLabel(pageTitle);
        pageLbl.setFont(new Font("Arial", Font.BOLD, 22));
        pageLbl.setForeground(Color.DARK_GRAY);
        RightPanel.add(pageLbl);
        RightPanel.revalidate();
        RightPanel.repaint();
    }
}