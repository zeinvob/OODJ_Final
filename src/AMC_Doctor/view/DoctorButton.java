package AMC_Doctor.view;

import javax.swing.*;
import java.awt.*;

public class DoctorButton extends JButton {
    private boolean hover = false;
    private final Color normalColor = new Color(0x67AEF0);   // normal light blue
    private final Color hoverColor  = new Color(0x5A9BD8);   // darker blue on hover

    public DoctorButton(String text) {
        super(text);
        setFont(new Font("Poppins", Font.BOLD, 14));
        setBackground(normalColor);
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(true);
        setOpaque(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                hover = true;
                setBackground(hoverColor); // change color on hover
                repaint();
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                hover = false;
                setBackground(normalColor); // restore original color
                repaint();
            }
        });
    }
}
