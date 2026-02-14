package AMC_Customer;

import AMC_Customer.theme.*;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class CustomerMainFrame extends JFrame {

    private final String customerId;
    private final JPanel sidebarPanel  = new JPanel();
    private final JPanel contentPanel  = new JPanel(new CardLayout());

    public static final String CARD_PROFILE     = "profile:";
    public static final String CARD_APPTS       = "appointments";
    public static final String CARD_ADD_COMMENT = "add_comment";
    public static final String CARD_HISTORY     = "history";

    private final Map<String, JComponent> cards = new HashMap<>();

    public CustomerMainFrame(String customerId) {
        super("AMC Customer");
        this.customerId = customerId;
        ImageIcon iconImg = new ImageIcon(Objects.requireNonNull(getClass().getResource("/resource/amc1.png")));
        setIconImage(iconImg.getImage());
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationByPlatform(true);
        buildUI();
        setLocationRelativeTo(null);
        registerShortcuts();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        setContentPane(root);

        
        sidebarPanel.setLayout(new BorderLayout());
        sidebarPanel.setBackground(Colors.BLUE_BG_SOFT);
        sidebarPanel.setPreferredSize(new Dimension(220, 100));

        CustomerSidebar sidebar = new CustomerSidebar();
        sidebar.setOpaque(false);
        sidebar.setOnNavigate(this::showCard); // 
        sidebarPanel.add(sidebar, BorderLayout.CENTER);

        
        contentPanel.setBackground(Colors.PANEL_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));

        addCard(CARD_PROFILE,     new CustomerProfilePanel(customerId));
        addCard(CARD_APPTS,       new CustomerViewAppointmentsPanel(customerId));
        addCard(CARD_ADD_COMMENT, new CustomerAddCommentPanel(customerId));
        addCard(CARD_HISTORY,     new CustomerHistoryPanel(customerId));

        root.add(sidebarPanel, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);

        showCard(CARD_PROFILE);
    }

    private void addCard(String key, JComponent comp) {
        contentPanel.add(comp, key);
        cards.put(key, comp);
    }

    /** Show by key when sidebar fires */
    private void showCard(String key) {
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, key);
    }

    
    private void registerShortcuts() {
        JRootPane rp = getRootPane();
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control 1"), "s1");
        rp.getActionMap().put("s1", new AbstractAction() { public void actionPerformed(java.awt.event.ActionEvent e) { showCard(CARD_PROFILE); }});
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control 2"), "s2");
        rp.getActionMap().put("s2", new AbstractAction() { public void actionPerformed(java.awt.event.ActionEvent e) { showCard(CARD_APPTS); }});
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control 3"), "s3");
        rp.getActionMap().put("s3", new AbstractAction() { public void actionPerformed(java.awt.event.ActionEvent e) { showCard(CARD_ADD_COMMENT); }});
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control 4"), "s4");
        rp.getActionMap().put("s4", new AbstractAction() { public void actionPerformed(java.awt.event.ActionEvent e) { showCard(CARD_HISTORY); }});
    }
}
