// view/DoctorProfile.java
package AMC_Doctor.view;

import AMC_model.Doctor;
import AMC_Doctor.controller.EditDoctorProfile;

import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;

public class DoctorProfile extends JPanel {

    private final Doctor currentDoctor;
    private final EditDoctorProfile controller;

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtIc;
    private JTextField txtContact;
    private JTextField txtName;
    private JTextField txtEmail;

    public DoctorProfile(Doctor currentDoctor, EditDoctorProfile controller) {
        this.currentDoctor = currentDoctor;
        this.controller = controller;

        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);

        // ===== Title (left-aligned) =====
        JPanel titleBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 12));
        titleBar.setBackground(Color.WHITE);

        JLabel pageTitle = new JLabel("Profile");
        pageTitle.setFont(new Font("Poppins", Font.BOLD, 28));
        pageTitle.setForeground(new Color(0x003B80));
        pageTitle.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        titleBar.add(pageTitle);

        add(titleBar, BorderLayout.NORTH);

        // ===== Main content =====
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        GridBagConstraints rootGC = new GridBagConstraints();
        rootGC.gridy = 0;
        rootGC.insets = new Insets(0, 0, 0, 0);
        rootGC.fill = GridBagConstraints.BOTH;
        rootGC.weighty = 1.0;

        // -- Left picture
        JPanel leftPicCol = new JPanel(new BorderLayout());
        leftPicCol.setBackground(Color.WHITE);
        leftPicCol.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 40));

        ImageIcon icon = new ImageIcon(getClass().getResource("/resource/doctor.png"));
        Image img = icon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
        JLabel picLabel = new JLabel(new ImageIcon(img));
        picLabel.setHorizontalAlignment(SwingConstants.LEFT);
        picLabel.setVerticalAlignment(SwingConstants.CENTER);

        JPanel picWrap = new JPanel(new GridBagLayout());
        picWrap.setBackground(Color.WHITE);
        GridBagConstraints picGC = new GridBagConstraints();
        picGC.gridx = 0; picGC.gridy = 0;
        picGC.weightx = 0; picGC.weighty = 1;
        picGC.anchor = GridBagConstraints.CENTER;
        picWrap.add(picLabel, picGC);

        leftPicCol.add(picWrap, BorderLayout.CENTER);
        leftPicCol.setPreferredSize(new Dimension(300, 320));

        rootGC.gridx = 0;
        rootGC.weightx = 0;
        content.add(leftPicCol, rootGC);

        // -- Right form
        JPanel rightFormCol = new JPanel(new GridBagLayout());
        rightFormCol.setBackground(Color.WHITE);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 0, 50, 0);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;
        int row = 0;

        Font labelFont = new Font("Poppins", Font.PLAIN, 20);
        Font fieldFont = new Font("Poppins", Font.PLAIN, 20);
        Dimension fieldSize = new Dimension(340, 30);

        // Username
        gc.gridx = 0; gc.gridy = row;
        rightFormCol.add(makeLabeledField("Username:", labelFont, () -> {
            txtUsername = new JTextField();
            txtUsername.setPreferredSize(fieldSize);
            txtUsername.setFont(fieldFont);
            txtUsername.setText(currentDoctor.getUsername());
            return txtUsername;
        }), gc);

        // Password
        row++;
        gc.gridy = row;
        rightFormCol.add(makeLabeledField("Password:", labelFont, () -> {
            txtPassword = new JPasswordField();
            txtPassword.setText(currentDoctor.getPassword());
            return makePasswordFieldWithEye(txtPassword, fieldFont, fieldSize);
        }), gc);

        // IC (12 digits)
        row++;
        gc.gridy = row;
        rightFormCol.add(makeLabeledField("IC:", labelFont, () -> {
            txtIc = new JTextField();
            txtIc.setPreferredSize(fieldSize);
            txtIc.setFont(fieldFont);
            txtIc.setText(String.valueOf(currentDoctor.getIc()));
            ((AbstractDocument) txtIc.getDocument()).setDocumentFilter(new DigitLimitFilter(12));
            return txtIc;
        }), gc);

        // Contact No (11 digits, must start with 0)
        row++;
        gc.gridy = row;
        rightFormCol.add(makeLabeledField("Contact No:", labelFont, () -> {
            txtContact = new JTextField();
            txtContact.setPreferredSize(fieldSize);
            txtContact.setFont(fieldFont);
            txtContact.setText(String.valueOf(currentDoctor.getContact()));
            ((AbstractDocument) txtContact.getDocument()).setDocumentFilter(new DigitLimitFilter(11));
            return txtContact;
        }), gc);

        // Name
        row++;
        gc.gridy = row;
        rightFormCol.add(makeLabeledField("Name:", labelFont, () -> {
            txtName = new JTextField();
            txtName.setPreferredSize(fieldSize);
            txtName.setFont(fieldFont);
            txtName.setText(currentDoctor.getName());
            return txtName;
        }), gc);

        // Email (must be @gmail.com)
        row++;
        gc.gridy = row;
        rightFormCol.add(makeLabeledField("Email:", labelFont, () -> {
            txtEmail = new JTextField();
            txtEmail.setPreferredSize(fieldSize);
            txtEmail.setFont(fieldFont);
            txtEmail.setText(currentDoctor.getEmail());
            return txtEmail;
        }), gc);

        rootGC.gridx = 1;
        rootGC.weightx = 1.0;
        content.add(rightFormCol, rootGC);

        add(content, BorderLayout.CENTER);

        // ===== Buttons (Cancel + Save) =====
        DoctorButton btnCancel = new DoctorButton("Cancel");
        btnCancel.setPreferredSize(new Dimension(140, 42));

        DoctorButton btnSave = new DoctorButton("Save Changes");
        btnSave.setPreferredSize(new Dimension(160, 42));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 16));
        bottom.setBackground(Color.WHITE);
        bottom.add(btnCancel);
        bottom.add(btnSave);
        add(bottom, BorderLayout.SOUTH);

        btnSave.addActionListener(e -> handleSave());
        btnCancel.addActionListener(e -> handleCancel());
    }

    private JPanel makeLabeledField(String label, Font labelFont, FieldBuilder builder) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);

        JLabel lbl = new JLabel(label);
        lbl.setFont(labelFont);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComponent field = builder.build();
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(lbl);
        panel.add(Box.createVerticalStrut(4));
        panel.add(field);
        return panel;
    }

    @FunctionalInterface
    private interface FieldBuilder {
        JComponent build();
    }

    private JPanel makePasswordFieldWithEye(JPasswordField field, Font fieldFont, Dimension fieldSize) {
        field.setFont(fieldFont);
        field.setPreferredSize(fieldSize);

        final char defaultEcho = field.getEchoChar();

        ImageIcon viewIcon = new ImageIcon(getClass().getResource("/resource/view.png"));
        ImageIcon hideIcon = new ImageIcon(getClass().getResource("/resource/hide.png"));
        int iconSize = 20;
        ImageIcon viewScaled = new ImageIcon(viewIcon.getImage().getScaledInstance(iconSize, iconSize, Image.SCALE_SMOOTH));
        ImageIcon hideScaled = new ImageIcon(hideIcon.getImage().getScaledInstance(iconSize, iconSize, Image.SCALE_SMOOTH));

        JToggleButton eye = new JToggleButton(hideScaled);
        eye.setFocusable(false);
        eye.setBorderPainted(false);
        eye.setContentAreaFilled(false);
        eye.setOpaque(false);
        eye.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        eye.addItemListener(e -> {
            boolean show = eye.isSelected();
            field.setEchoChar(show ? (char) 0 : defaultEcho);
            eye.setIcon(show ? viewScaled : hideScaled);
        });

        JPanel wrap = new JPanel(new BorderLayout(6, 0));
        wrap.setBackground(Color.WHITE);
        wrap.add(field, BorderLayout.CENTER);
        wrap.add(eye, BorderLayout.EAST);
        return wrap;
    }

    // ---------- NEW: Email validator (must be @gmail.com) ----------
    private static boolean isValidGmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9._%+-]+@mail\\.com$");
    }

    private void handleSave() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String icStr    = txtIc.getText().trim();
        String phoneStr = txtContact.getText().trim();
        String name     = txtName.getText().trim();
        String email    = txtEmail.getText().trim().toLowerCase(); // normalize

        if (username.isEmpty() || password.isEmpty() || name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username, Password, Name, and Email cannot be empty.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // IC must be exactly 12 digits
        if (!icStr.matches("\\d{12}")) {
            JOptionPane.showMessageDialog(this, "IC must be exactly 12 digits.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Contact must be exactly 11 digits AND start with 0
        if (!phoneStr.matches("^0\\d{10}$")) {
            JOptionPane.showMessageDialog(this, "Contact No must be 11 digits and start with 0 (e.g., 01XXXXXXXXX).",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Email must be a Gmail address ending with .com
        if (!isValidGmail(email)) {
            JOptionPane.showMessageDialog(this, "Email must be a valid Gmail address ending with @mail.com.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        currentDoctor.setUsername(username);
        currentDoctor.setPassword(password);
        currentDoctor.setIc(icStr);
        currentDoctor.setContact(phoneStr);
        currentDoctor.setName(name);
        currentDoctor.setEmail(email);

        boolean ok = controller.updateProfile(currentDoctor);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Profile updated successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save changes.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Cancel: revert the fields to the current model values (no save). */
    private void handleCancel() {
        int opt = JOptionPane.showConfirmDialog(
                this,
                "Discard your changes?",
                "Cancel Editing",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (opt == JOptionPane.YES_OPTION) {
            resetFieldsFromModel();
        }
    }

    /** Restore UI fields from the currentDoctor object. */
    private void resetFieldsFromModel() {
        txtUsername.setText(currentDoctor.getUsername());
        txtPassword.setText(currentDoctor.getPassword());
        txtIc.setText(String.valueOf(currentDoctor.getIc()));
        txtContact.setText(String.valueOf(currentDoctor.getContact()));
        txtName.setText(currentDoctor.getName());
        txtEmail.setText(currentDoctor.getEmail());
    }

    /** Filter: digits only + max length */
    private static class DigitLimitFilter extends DocumentFilter {
        private final int maxLen;
        DigitLimitFilter(int maxLen) { this.maxLen = maxLen; }

        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {
            if (string == null) return;
            String digits = string.replaceAll("\\D", "");
            if (digits.isEmpty()) return;
            if (fb.getDocument().getLength() + digits.length() <= maxLen) {
                super.insertString(fb, offset, digits, attr);
            } else {
                int space = maxLen - fb.getDocument().getLength();
                if (space > 0) super.insertString(fb, offset, digits.substring(0, space), attr);
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            String digits = (text == null) ? "" : text.replaceAll("\\D", "");
            int curLen = fb.getDocument().getLength();
            int newLen = curLen - length + digits.length();
            if (newLen <= maxLen) {
                super.replace(fb, offset, length, digits, attrs);
            } else {
                int space = maxLen - (curLen - length);
                if (space > 0) super.replace(fb, offset, length, digits.substring(0, Math.min(space, digits.length())), attrs);
            }
        }
    }
}
