package AMC_Customer;

import AMC_Customer.theme.*;
import AMC_model.*;
import AMC_Customer.dataIO.*;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

public class CustomerAddCommentPanel extends JPanel {
    private final String customerId;
    private java.util.List<Appointment> myAppointments = new java.util.ArrayList<>();
    private final java.util.Set<String> doctorIds = new java.util.LinkedHashSet<>();
    private final java.util.Set<String> staffIds  = new java.util.LinkedHashSet<>();


    private final JComboBox<String> cboTargetType = new JComboBox<>(new String[]{"Doctor","Staff"});
    private final JComboBox<String> cboTargetId   = new JComboBox<>();
    private final JTextArea txtComment = new JTextArea(5, 24);
    private final JComboBox<Integer> cboRating = new JComboBox<>(new Integer[]{1,2,3,4,5});
    private final JButton btnSubmitComment = new JButton("Submit");

    public CustomerAddCommentPanel(String customerId) {
        this.customerId = customerId;
        setLayout(new GridBagLayout());
        setBackground(Colors.PANEL_BG);
        buildUI();
        // Load this customer's appointments
        myAppointments = AppointmentRepository.loadByCustomer(customerId);


        doctorIds.clear(); staffIds.clear();
        for (Appointment a : myAppointments) {
            if (a.getDoctorId() != null && !a.getDoctorId().isBlank()) doctorIds.add(a.getDoctorId());
            if (a.getStaffId()  != null && !a.getStaffId().isBlank())  staffIds.add(a.getStaffId());
        }

        refreshTargetList();

        cboTargetType.addActionListener(e -> refreshTargetList());

        btnSubmitComment.addActionListener(e -> submitComment());

    }

    private void buildUI() {
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8,8,8,8);
        gc.anchor = GridBagConstraints.WEST;

        JLabel title = new JLabel("Add Comment");
        title.setFont(Fonts.TITLE);
        title.setForeground(Colors.BLUE_DARK_TEXT);

        gc.gridx=0; gc.gridy=0; gc.gridwidth=2; add(title, gc);
        gc.gridwidth=1;

        gc.gridy++; add(new JLabel("Target Type:"), gc);
        gc.gridx=1; add(cboTargetType, gc);

        gc.gridx=0; gc.gridy++; add(new JLabel("Target ID:"), gc);
        gc.gridx=1; add(cboTargetId, gc);

        gc.gridx=0; gc.gridy++; add(new JLabel("Comment:"), gc);
        txtComment.setLineWrap(true); txtComment.setWrapStyleWord(true);
        gc.gridx=1; add(new JScrollPane(txtComment), gc);

        gc.gridx=0; gc.gridy++; add(new JLabel("Rating (1–5):"), gc);
        gc.gridx=1; add(cboRating, gc);

        gc.gridx=1; gc.gridy++;
        style(btnSubmitComment); add(btnSubmitComment, gc);
    }
    
    private void refreshTargetList() {
        cboTargetId.removeAllItems();
        String type = (String) cboTargetType.getSelectedItem();
        java.util.Set<String> src = "Staff".equalsIgnoreCase(type) ? staffIds : doctorIds;
        for (String id : src) cboTargetId.addItem(id);
    }

    private boolean validateComment() {
        String type = (String) cboTargetType.getSelectedItem();
        Object target = cboTargetId.getSelectedItem();
        String text = txtComment.getText().trim();
        Object rating = cboRating.getSelectedItem();

        StringBuilder sb = new StringBuilder();
        if (type == null || type.isBlank()) sb.append("- Select target type (Doctor/Staff).\n");
        if (target == null || target.toString().isBlank()) sb.append("- Select a target ID.\n");
        if (text.length() < 3) sb.append("- Comment must be at least 3 characters.\n");
        if (rating == null) sb.append("- Choose a rating 1–5.\n");

    
        if (rating != null) {
            try {
                int r = Integer.parseInt(rating.toString());
                if (r < 1 || r > 5) sb.append("- Rating must be between 1 and 5.\n");
            } catch (NumberFormatException ex) {
                sb.append("- Invalid rating value.\n");
            }
        }

        if (!sb.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, sb.toString(),
                    "Validation", javax.swing.JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void submitComment() {
        if (!validateComment()) return;

        String type   = (String) cboTargetType.getSelectedItem();
        String target = (String) cboTargetId.getSelectedItem();
        String text   = txtComment.getText().trim();
        String rating = Objects.requireNonNull(cboRating.getSelectedItem()).toString();
        String date   = CommentRepository.today();

        Comment c = new Comment(
            customerId, "",target, type, rating, date,text
        );

        CommentRepository.add(c);
        javax.swing.JOptionPane.showMessageDialog(this, "Comment submitted. Thank you!");

    
        txtComment.setText("");
        cboRating.setSelectedIndex(0);
    }


    private void style(JButton b){
        b.setFont(Fonts.BTN);
        b.setBackground(Colors.BLUE_MEDIUM);
        b.setForeground(Colors.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8,16,8,16));
    }
}
