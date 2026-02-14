package AMC_Doctor.view;

import AMC_model.Doctor;
import AMC_Doctor.controller.AppointmentController;
import AMC_Doctor.controller.EditDoctorProfile;
import AMC_Doctor.dataIO.AppointmentRepository;
import AMC_Doctor.dataIO.DoctorRepository;
import AMC_Doctor.dataIO.PaymentRepository;
import AMC_Main.LoginForm;

import javax.swing.*;
import java.awt.*;

public class DoctorMainPage extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(cardLayout);

    // === Repositories & Controllers ===
    private final AppointmentRepository apptRepo = new AppointmentRepository();
    private final AppointmentController apptCtrl  = new AppointmentController(apptRepo);
    private final PaymentRepository paymentRepo   = new PaymentRepository();
    private final DoctorRepository doctorRepo     = new DoctorRepository();

    // === Panels (keep references for reloads) ===
    private DoctorViewAppointment viewApptPanel;
    private DoctorEnterCharge enterChargePanel;
    private DoctorProfile profilePanel;
    private DoctorViewHistory histApptPanel;
    private DoctorViewHistory histBillingPanel;
    private DoctorViewHistory histCommentsPanel;

    public DoctorMainPage(Doctor doctor) {
        setTitle("Doctor Home Page");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        //setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        ImageIcon iconImg = new ImageIcon(getClass().getResource("/resource/amc1.png"));
        setIconImage(iconImg.getImage());

        // Sidebar (must emit commands like HOME, VIEW_APPT, ENTER_CHARGE, HIST_APPT, HIST_BILLING, HIST_COMMENTS, EDIT_PROFILE, LOGOUT)
        DoctorSidebar sidebar = new DoctorSidebar(doctor);
        sidebar.setOnNavigate(this::navigate);
        add(sidebar, BorderLayout.WEST);

        // ==== Content cards ====
        contentCards.add(makeWelcomeCard(doctor), "HOME");

        // View Appointments (uses controller for filters & updates)
        viewApptPanel = new DoctorViewAppointment(doctor, apptCtrl);
        contentCards.add(viewApptPanel, "VIEW_APPT");

        // Enter Charge & Feedback (writes payment.txt + Confirmed status)
        enterChargePanel = new DoctorEnterCharge(doctor, apptCtrl, paymentRepo);
        contentCards.add(enterChargePanel, "ENTER_CHARGE");

        // --- History panels (re-usable generic table) ---

        // 1) Appointment History (appointment.txt)
        histApptPanel = new DoctorViewHistory(
                doctor,
                "appointment.txt",
                "Appointment History",
                new String[]{"Appt ID","Customer ID","Gender","Doctor ID","Specialist","Date","Time","Status","Staff ID"}
        );
        contentCards.add(histApptPanel, "HIST_APPT");

        // 2) Billing History (payment.txt) — charges + feedback together
        histBillingPanel = new DoctorViewHistory(
                doctor,
                "payment.txt",
                "Billing History",
                new String[]{"Invoice ID","Appt ID","Amount","Method","Date","Feedback"}
        );
        contentCards.add(histBillingPanel, "HIST_BILLING");

        // 3) Comment History (comment.txt) — shows only doctor rows, skips staff S...
        histCommentsPanel = new DoctorViewHistory(
                doctor,
                "comment.txt",
                "Comment History",
                new String[]{"Customer ID","Doctor ID","Comment","Rating","Date"}
        );
        contentCards.add(histCommentsPanel, "HIST_COMMENTS");

        // Edit Profile (real panel)
        EditDoctorProfile editCtrl = new EditDoctorProfile(doctorRepo);
        profilePanel = new DoctorProfile(doctor, editCtrl);
        contentCards.add(profilePanel, "EDIT_PROFILE");

        // Add content to frame
        add(contentCards, BorderLayout.CENTER);
        cardLayout.show(contentCards, "HOME");
    }

    private void navigate(String cmd) {
        if ("LOGOUT".equals(cmd)) {
            dispose(); // or navigate back to your login screen
            LoginForm login = new LoginForm();
        }

        // Refresh panels on entry so data is always up-to-date
        switch (cmd) {
            case "VIEW_APPT" -> {
                if (viewApptPanel != null) viewApptPanel.reloadTable();
            }
            case "ENTER_CHARGE" -> {
                if (enterChargePanel != null) enterChargePanel.reloadTable();
            }
            case "HIST_APPT" -> {
                if (histApptPanel != null) histApptPanel.reloadTable();
            }
            case "HIST_BILLING" -> {
                if (histBillingPanel != null) histBillingPanel.reloadTable();
            }
            case "HIST_COMMENTS" -> {
                if (histCommentsPanel != null) histCommentsPanel.reloadTable();
            }
        }

        cardLayout.show(contentCards, cmd);
    }

    private JPanel makeWelcomeCard(Doctor d) {
        JPanel p = new JPanel(new GridBagLayout()) {
            private Image bg = new ImageIcon(getClass().getResource("/resource/background1.jpg")).getImage();


            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();

                int w = getWidth(), h = getHeight();
                double scale = Math.max(
                        w / (double) bg.getWidth(null),
                        h / (double) bg.getHeight(null)
                );
                int sw = (int) (bg.getWidth(null) * scale);
                int sh = (int) (bg.getHeight(null) * scale);
                int x = (w - sw) / 2;
                int y = (h - sh) / 2;

                // Draw background with transparency
                g2.setComposite(AlphaComposite.SrcOver.derive(0.8f)); // 80% visible
                g2.drawImage(bg, x, y, sw, sh, this);
                g2.dispose();
            }
        };

        JLabel l = new JLabel("Welcome Doctor " + d.getName() + "!");
        l.setFont(new Font("Poppins", Font.BOLD, 32));
        l.setForeground(Color.WHITE);
        p.add(l);

        return p;
    }

    private JPanel makePlaceholder(String title) {
        JPanel p = new JPanel(new GridBagLayout());
        JLabel l = new JLabel(title);
        l.setFont(new Font("Poppins", Font.BOLD, 22));
        l.setForeground(new Color(0x003B80));
        p.add(l);
        return p;
    }
}