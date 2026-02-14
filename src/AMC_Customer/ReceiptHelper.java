package AMC_Customer;

import AMC_model.*;
import AMC_Customer.dataIO.*;

import javax.swing.*;
import java.awt.*;

public class ReceiptHelper {

    public static void showReceiptWindow(Component parent, Payment payment) {
        JDialog receiptDialog = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(parent),
                "Receipt", true
        );
        receiptDialog.setSize(420, 540);
        receiptDialog.setLayout(new BorderLayout());

        JLabel logoLabel;
        try {
            java.net.URL url = ReceiptHelper.class.getResource("/resource/amc2.png");
            if (url != null) {
                Image img = new ImageIcon(url).getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                logoLabel = new JLabel(new ImageIcon(img));
            } else {
                logoLabel = new JLabel("APU Medical Center");
                logoLabel.setFont(new Font("Arial", Font.BOLD, 20));
                logoLabel.setForeground(new Color(0x0049AC));
            }
        } catch (Exception ex) {
            logoLabel = new JLabel("APU Medical Center");
            logoLabel.setFont(new Font("Arial", Font.BOLD, 20));
            logoLabel.setForeground(new Color(0x0049AC));
        }
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        logoPanel.add(logoLabel);

        String customerId = "-";
        try {
            Appointment a = AppointmentRepository.findById(payment.getAppointmentId());
            if (a != null) customerId = a.getCustomerId();
        } catch (Exception ignore) {}

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("Jalan Teknologi 5 Technology Park\n");
        sb.append("Malaysia, Bukit Jalil, 57000 Kuala Lumpur\n");
        sb.append("========================================\n");
        sb.append(String.format("Invoice ID     : %s%n",  payment.getAppointmentId()));
        sb.append(String.format("Appointment ID : %s%n",  payment.getAppointmentId()));
        sb.append(String.format("Customer ID    : %s%n",  customerId));
        sb.append(String.format("Charge         : RM %s%n", payment.getCharge()));
        sb.append(String.format("Payment Method : %s%n",  payment.getPaymentMethod()));
        sb.append(String.format("Date           : %s%n",  payment.getDate()));
        sb.append("========================================\n");
        sb.append("   Thank you for your payment!\n");
        sb.append("========================================\n");

        JTextArea area = new JTextArea(sb.toString());
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));
        area.setEditable(false);
        area.setOpaque(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(logoPanel);
        content.add(Box.createVerticalStrut(12));
        content.add(area);

        receiptDialog.add(new JScrollPane(content), BorderLayout.CENTER);

        JButton close = new JButton("Close");
        close.setPreferredSize(new Dimension(120, 36));
        close.setFont(new Font("Arial", Font.BOLD, 14));
        close.addActionListener(e -> receiptDialog.dispose());

        JPanel south = new JPanel();
        south.add(close);
        receiptDialog.add(south, BorderLayout.SOUTH);

        receiptDialog.setLocationRelativeTo(parent);
        receiptDialog.setVisible(true);
    }
}
