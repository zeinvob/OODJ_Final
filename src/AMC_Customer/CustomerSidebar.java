package AMC_Customer;

import AMC_Customer.theme.*;
import AMC_Main.LoginForm;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.function.Consumer;
import javax.imageio.ImageIO;

public class CustomerSidebar extends JPanel {

    private Consumer<String> onNavigate;

    private final JButton btnProfile      = makeNavButton("Profile",      CustomerMainFrame.CARD_PROFILE);
    private final JButton btnAppointments = makeNavButton("Appointments", CustomerMainFrame.CARD_APPTS);
    private final JButton btnAddComment   = makeNavButton("Add Comment",  CustomerMainFrame.CARD_ADD_COMMENT);
    private final JButton btnHistory      = makeNavButton("History",      CustomerMainFrame.CARD_HISTORY);
    private final JButton btnLogout       = makeSecondaryButton("Logout");

    public CustomerSidebar() {
        setLayout(new BorderLayout());
        setBackground(Colors.BLUE_BG_SOFT);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // --- TOP: Logo + title ---
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel(loadScaledIcon("/resource/amc2.png", 96, 96));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("APU Medical Center");
        title.setFont(Fonts.TITLE);
        title.setForeground(Colors.BLUE_DARK_TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(logo);
        top.add(Box.createVerticalStrut(8));
        top.add(title);
        top.add(Box.createVerticalStrut(12));
        top.add(new JSeparator());
        top.add(Box.createVerticalStrut(12));

        // --- CENTER: Navigation buttons with section labels ---
        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));

        nav.add(sectionLabel("My Account"));
        nav.add(btnProfile);
        nav.add(Box.createVerticalStrut(8));

        nav.add(sectionLabel("Appointments"));
        nav.add(btnAppointments);
        nav.add(Box.createVerticalStrut(8));

        nav.add(sectionLabel("Feedback"));
        nav.add(btnAddComment);
        nav.add(Box.createVerticalStrut(8));

        nav.add(sectionLabel("History"));
        nav.add(btnHistory);
        nav.add(Box.createVerticalGlue());

        // --- BOTTOM: Secondary actions (Logout) ---
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(btnLogout, BorderLayout.SOUTH);

        // logout action (go back to login form)
        btnLogout.addActionListener(e -> {
            Window w = SwingUtilities.getWindowAncestor(this);
            if (w != null) w.dispose();
            LoginForm loginForm = new LoginForm();
        });

        add(top, BorderLayout.NORTH);
        add(nav, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    // === helpers ===

    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Fonts.TAB);
        lbl.setForeground(new Color(70, 95, 130));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
        return lbl;
    }

    private static JButton makeNavButton(String text, String cardKey) {
        JButton b = new JButton(text);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setFont(Fonts.BTN);
        b.setBackground(Colors.BLUE_MEDIUM);
        b.setForeground(Colors.WHITE);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        // simple hover effect
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(new Color(48, 108, 190));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(Colors.BLUE_MEDIUM);
            }
        });

        // navigation wiring happens in setOnNavigate
        b.addActionListener(e -> {
            Container c = b.getParent();
            while (c != null && !(c instanceof CustomerSidebar)) c = c.getParent();
            if (c instanceof CustomerSidebar) {
                CustomerSidebar sb = (CustomerSidebar) c;
                if (sb.onNavigate != null) sb.onNavigate.accept(cardKey);
            }
        });
        return b;
    }

    private static JButton makeSecondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(Fonts.BTN);
        b.setBackground(new Color(230, 239, 252));
        b.setForeground(new Color(32, 64, 110));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        return b;
    }

    private static Icon loadScaledIcon(String resourcePath, int w, int h) {
        try (InputStream in = CustomerSidebar.class.getResourceAsStream(resourcePath)) {
            if (in == null) return emptyIcon(w, h);
            BufferedImage img = ImageIO.read(in);
            Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception ex) {
            ex.printStackTrace();
            return emptyIcon(w, h);
        }
    }

    private static Icon emptyIcon(int w, int h) {
        BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = bi.createGraphics();
        g.setColor(new Color(0,0,0,0));
        g.fillRect(0,0,w,h);
        g.dispose();
        return new ImageIcon(bi);
    }

    public void setOnNavigate(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
    }
}
