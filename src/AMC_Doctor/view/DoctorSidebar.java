package AMC_Doctor.view;

import AMC_model.Doctor;
import AMC_Main.*;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

public class DoctorSidebar extends JPanel {
    private Consumer<String> onNavigate;
    private JPanel subHistoryPanel, buttonsPanel;
    private boolean historyExpanded;

    // Colors
    private final Color COL_BG          = new Color(0x0049AC);
    private final Color COL_HOVER       = new Color(211, 211, 211);
    private final Color COL_TEXT_IDLE   = Color.WHITE;
    private final Color COL_TEXT_ACTIVE = Color.BLACK;

    // Keep button refs to toggle "active" state
    private final Map<String, NavButton> navMap = new LinkedHashMap<>();

    public DoctorSidebar(Doctor currentDoctor) {
        setBackground(COL_BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(300, 600));

        // === Top picture (centered INSIDE a full-width panel; tiny gap; no vertical stretch) ===
        ImageIcon icon = new ImageIcon(getClass().getResource("/resource/amc3.png")); // adjust if needed
        final int LOGO_SIZE = 200;
        Image img = icon.getImage().getScaledInstance(LOGO_SIZE, LOGO_SIZE, Image.SCALE_SMOOTH);
        JLabel pictureLabel = new JLabel(new ImageIcon(img));

        JPanel picWrap = new JPanel(new GridBagLayout()); // full width, center child
        picWrap.setOpaque(false);
        picWrap.setAlignmentX(LEFT_ALIGNMENT); // keep the section itself left, so buttons align left next
        picWrap.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0)); // small bottom gap

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0;
        g.weightx = 1.0; g.weighty = 0.0;
        g.fill = GridBagConstraints.NONE;
        g.anchor = GridBagConstraints.CENTER; // center the logo inside
        picWrap.add(pictureLabel, g);

        int lockedHeight = pictureLabel.getPreferredSize().height + 4;
        // Make picWrap fill width but never grow tall
        picWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, lockedHeight));
        picWrap.setPreferredSize(new Dimension(Integer.MAX_VALUE, lockedHeight));

        add(picWrap); // logo sits centered, tiny gap below

        // === Buttons column ===
        buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new BoxLayout(buttonsPanel, BoxLayout.Y_AXIS));
        buttonsPanel.setOpaque(false);
        buttonsPanel.setAlignmentX(LEFT_ALIGNMENT);

        // Add top padding only (e.g., 15px)
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));
        add(buttonsPanel);

        // Main buttons (with your larger gaps)
        buttonsPanel.add(makeButton("Home", "HOME", true));
        buttonsPanel.add(Box.createVerticalStrut(12));

        buttonsPanel.add(makeButton("View Appointment", "VIEW_APPT", true));
        buttonsPanel.add(Box.createVerticalStrut(12));

        buttonsPanel.add(makeButton("Enter Charge & Feedback", "ENTER_CHARGE", true));
        buttonsPanel.add(Box.createVerticalStrut(18));

        // Collapsible group
        NavButton btnHistoryGroup = makeButton("View History ▸", "TOGGLE_HISTORY", true);
        buttonsPanel.add(btnHistoryGroup);

        subHistoryPanel = new JPanel();
        subHistoryPanel.setLayout(new BoxLayout(subHistoryPanel, BoxLayout.Y_AXIS));
        subHistoryPanel.setOpaque(false);
        subHistoryPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        subHistoryPanel.setAlignmentX(LEFT_ALIGNMENT);
        subHistoryPanel.setVisible(false);

        subHistoryPanel.add(makeButton("Appointments", "HIST_APPT", false));
        subHistoryPanel.add(Box.createVerticalStrut(8));
        subHistoryPanel.add(makeButton("Billing History", "HIST_BILLING", false));
        subHistoryPanel.add(Box.createVerticalStrut(8));
        subHistoryPanel.add(makeButton("Comments", "HIST_COMMENTS", false));

        buttonsPanel.add(subHistoryPanel);
        buttonsPanel.add(Box.createVerticalStrut(18));

        buttonsPanel.add(makeButton("Edit Profile", "EDIT_PROFILE", true));
        buttonsPanel.add(Box.createVerticalGlue()); // keeps Logout at bottom
        buttonsPanel.add(makeButton("Logout", "LOGOUT", true));

        // Default highlight
        setActive("HOME");
    }

    // ===== Full-width flat button (blue idle, grey on hover/active) =====
    private class NavButton extends JButton {
        private final boolean primary;
        private boolean active;
        private boolean hover;

        NavButton(String text, boolean primary) {
            super(text);
            this.primary = primary;

            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            setFont(primary ? new Font("Poppins", Font.BOLD, 16)
                            : new Font("Poppins", Font.PLAIN, 14));
            setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 12));
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44)); // fill width
            setForeground(COL_TEXT_IDLE);

            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e){ hover = true; repaint(); }
                @Override public void mouseExited (java.awt.event.MouseEvent e){ hover = false; repaint(); }
            });
        }

        void setActive(boolean v) { active = v; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();

            if (hover || active) {
                g2.setColor(COL_HOVER);
                setForeground(COL_TEXT_ACTIVE);
            } else {
                g2.setColor(COL_BG);
                setForeground(COL_TEXT_IDLE);
            }
            g2.fillRect(0, 0, w, h);

            super.paintComponent(g2);
            g2.dispose();
        }
    }

    // ===== helpers =====
    private NavButton makeButton(String text, String cmd, boolean primary) {
        NavButton b = new NavButton(text, primary);
        b.setActionCommand(cmd);
        b.addActionListener(e -> handleAction((NavButton) e.getSource()));
        navMap.put(cmd, b);
        return b;
    }

    private void handleAction(NavButton src) {
        String cmd = src.getActionCommand();
        switch (cmd) {
            case "TOGGLE_HISTORY" -> {
                historyExpanded = !historyExpanded;
                subHistoryPanel.setVisible(historyExpanded);
                src.setText(historyExpanded ? "View History ▾" : "View History ▸");
            }
            default -> {
                setActive(cmd);                 // keep active item grey
                if (onNavigate != null) onNavigate.accept(cmd);
            }
        }
        revalidate();
        repaint();
    }

    private void setActive(String cmd) {
        navMap.forEach((k, btn) -> btn.setActive(k.equals(cmd)));
    }

    public void setOnNavigate(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
    }
}
