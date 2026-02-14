package AMC_Manager;

import javax.swing.*;
import java.awt.*;
import AMC_model.AdminUser;

public class UserHome {

    private JPanel mainPanel;
    private Image image;

    public UserHome() {
        image = new ImageIcon(getClass().getResource("/resource/managercover.png")).getImage();

        mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                // scale image to fit panel size
                g.drawImage(image, 0, 0, getWidth(), getHeight(), this);

                // draw welcome text centered
                String text = String.format("Welcome %s !", AdminUser.getName());
                g.setFont(new Font("Montserrat Bold", Font.BOLD, 45));
                g.setColor(new Color(0x0049AC));

                FontMetrics fm = g.getFontMetrics();
                int textWidth = fm.stringWidth(text);
                int textHeight = fm.getHeight();

                int textX = (getWidth() - textWidth) / 2;
                int textY = (getHeight() + textHeight - 25) / 2; // from top

                g.drawString(text, textX, textY);
            }
        };

        mainPanel.setLayout(new BorderLayout());
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}