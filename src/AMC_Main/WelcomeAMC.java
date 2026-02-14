package AMC_Main;

import AMC_model.Role;
import AMC_Manager.dataIO.UserRepository;
import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;

public class WelcomeAMC extends JFrame implements ActionListener{

    private JPanel logoPanel, buttonPanel, closePanel;
    private JLabel logoLabel, welcomeLabel;
    private JButton manager, staff, doctor, customer, close;
    private JCheckBox superAdmin;
    LoginForm loginForm;
    GridBagConstraints gbc1;

    public WelcomeAMC(){
        setTitle("APU Medical Center (AMC)");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ImageIcon iconImg = new ImageIcon(getClass().getResource("/resource/amc1.png"));
        setIconImage(iconImg.getImage());

        logoPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets =new Insets(30, 0,0,0);

        logoLabel = new JLabel(new ImageIcon(
                new ImageIcon(getClass().getResource("/resource/amc2.png"))
                        .getImage()
                        .getScaledInstance(420,420,Image.SCALE_AREA_AVERAGING)
        ));

        superAdmin = new JCheckBox("Super Admin");
        superAdmin.setBorderPainted(false);
        superAdmin.setFocusPainted(false);
        superAdmin.setFont(new Font("Poppins", Font.ITALIC, 13));
        superAdmin.setForeground(new Color(0x0048AB));
        superAdmin.setContentAreaFilled(false);
        superAdmin.setOpaque(false);
        gbc.gridx =0;gbc.gridy=0;
        logoPanel.add(logoLabel, gbc);

        welcomeLabel = new JLabel("W e l c o m e   t o   A M C");
        welcomeLabel.setForeground(new Color(0x0049AC));
        welcomeLabel.setFont(new Font("Poppins", Font.PLAIN, 30));
        gbc.gridx=0; gbc.gridy=1;
        logoPanel.add(welcomeLabel, gbc);
        gbc.gridx=0; gbc.gridy=2;
        logoPanel.add(superAdmin, gbc);

        //buttons implementation ........
        manager = new JButton("Manager");
        staff = new JButton(" Staff ");
        doctor = new JButton(" Doctor");
        customer = new JButton(" Customer ");

        styleButtonWel(manager);
        styleButtonWel(staff);
        styleButtonWel(doctor);
        styleButtonWel(customer);

        buttonPanel = new JPanel(new GridBagLayout());
        gbc1 = new GridBagConstraints();
        gbc1.insets = new Insets(0, 10, 30, 10);

        gbc1.gridx =0;gbc1.gridy=0;
        buttonPanel.add(manager, gbc1);
        gbc1.gridx =1;gbc1.gridy=0;
        buttonPanel.add(staff, gbc1);
        gbc1.gridx =0;gbc1.gridy=1;
        buttonPanel.add(doctor, gbc1);
        gbc1.gridx =1;gbc1.gridy=1;
        buttonPanel.add(customer, gbc1);


        //close panel
        closePanel = new JPanel();
        closePanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        closePanel.setBorder(BorderFactory.createEmptyBorder(0,0,15,0));
        close = new JButton(new ImageIcon(getClass().getResource("/resource/close.png")));
        close.setBorderPainted(false);
        close.setContentAreaFilled(false);
        close.setFocusPainted(false);
        close.setCursor(new Cursor(Cursor.HAND_CURSOR));

        closePanel.add(close);

        add(logoPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
        add(closePanel, BorderLayout.SOUTH);

        manager.addActionListener(this);
        staff.addActionListener(this);
        doctor.addActionListener(this);
        customer.addActionListener(this);

        setVisible(true);

        close.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(null,
                    "Want to close?",
                    "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

            if(result == JOptionPane.YES_OPTION){
                logoPanel.removeAll(); buttonPanel.removeAll(); closePanel.removeAll();
                logoPanel.revalidate();buttonPanel.revalidate();closePanel.revalidate();
                buttonPanel.repaint();

                gbc1.gridx =0;gbc1.gridy=0;
                buttonPanel.add(logoLabel, gbc1);

                JLabel thankLabel = new JLabel("Thank you!");
                thankLabel.setFont(new Font("Poppins", Font.PLAIN, 40));
                thankLabel.setForeground(new Color(0x0049AC));

                gbc1.gridx =0;gbc1.gridy=2;
                buttonPanel.add(thankLabel, gbc1);
                add(buttonPanel, BorderLayout.CENTER);

                Timer timer = new Timer(2000, close -> {
                    System.exit(0);
                });
                timer.setRepeats(false);
                timer.start();
            }
        });
    }
    private static void styleButtonWel(JButton button){
        button.setPreferredSize(new Dimension(180,50));
        button.setFont(new Font("Poppins", Font.BOLD, 20));
        button.setBackground(new Color(0x0049AC));  // Blue
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.DARK_GRAY, 2, true),  // Outer rounded border
                BorderFactory.createEmptyBorder(10, 30, 10, 30) // Inner padding
        ));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        button.setBackground(Color.WHITE); 
                        button.setForeground(new Color(0x0049AC));
                        button.setBorder(BorderFactory.createCompoundBorder(
                                new LineBorder(new Color(0x0049AC), 1, true),
                                BorderFactory.createEmptyBorder(10, 30, 10, 30)));
                    }

                @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        button.setBackground(new Color(0x0049AC)); 
                        button.setForeground(Color.WHITE);    
                    }
        });
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    @Override
    public void actionPerformed(ActionEvent event){
        try{
            if(event.getSource()==manager && superAdmin.isSelected()){
                Role.setRole("super_admin");
            } else if(event.getSource()==manager){
                Role.setRole("manager");
            } else if(event.getSource()==staff) {
                Role.setRole("staff");
            } else if(event.getSource()==doctor){
                Role.setRole("doctors");
            } else if(event.getSource()==customer){
                Role.setRole("customer");
            } else{
                throw new Exception();
            }
            UserRepository.read();
            this.dispose();
            loginForm = new LoginForm();
        }
        catch(Exception error){
            JOptionPane.showMessageDialog(null, "Invalid Selection!");
        }
    }
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            new WelcomeAMC().setVisible(true);
        });
    }
}
