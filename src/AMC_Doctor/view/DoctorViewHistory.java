package AMC_Doctor.view;

import AMC_model.Doctor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class DoctorViewHistory extends JPanel {
    private final Doctor currentDoctor;
    private final String filename;
    private final String title;

    private final String[] effectiveColumns;
    private final DefaultTableModel model;
    private final JTable table;

    private final JComboBox<String> rangeCombo;
    private final JTextField searchField;

    public DoctorViewHistory(Doctor currentDoctor, String filename, String title, String[] columns) {
        this.currentDoctor = currentDoctor;
        this.filename = filename;
        this.title = title;

        // Adjust headers if it's payment/billing
        String lower = filename == null ? "" : filename.toLowerCase();
        boolean isPayment = lower.contains("payment") || lower.contains("billing");
        if (isPayment) {
            this.effectiveColumns = new String[]{"Invoice ID","Appt ID","Amount","Method","Date","Feedback"};
        } else {
            this.effectiveColumns = columns.clone();
        }

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // === Top bar: title + filter + search ===
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);

        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Poppins", Font.BOLD, 25));
        lbl.setForeground(new Color(0x003B80));
        lbl.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        top.add(lbl, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        rightPanel.setBackground(Color.WHITE);

        // Search label (bold 16, same as Date)
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Poppins", Font.BOLD, 16));
        rightPanel.add(searchLabel);

        // Search field (height matches combo box)
        searchField = new JTextField(15);
        searchField.setFont(new Font("Poppins", Font.PLAIN, 16));
        searchField.setPreferredSize(new Dimension(220, 34));
        searchField.setToolTipText("Search...");
        searchField.addActionListener(e -> reloadTable());
        rightPanel.add(searchField);

        // Date label
        JLabel dateLabel = new JLabel("Date:");
        dateLabel.setFont(new Font("Poppins", Font.BOLD, 16));
        rightPanel.add(dateLabel);

        // Date combo
        rangeCombo = new JComboBox<>(new String[]{"All", "Last 7 days", "Last 30 days"});
        rangeCombo.setFont(new Font("Poppins", Font.PLAIN, 16));
        rangeCombo.setPreferredSize(new Dimension(170, 34));
        rangeCombo.setPrototypeDisplayValue("Last 30 days     ");
        rangeCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel item = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                item.setFont(new Font("Poppins", Font.PLAIN, 16));
                item.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                return item;
            }
        });
        rangeCombo.addActionListener(e -> reloadTable());
        rightPanel.add(rangeCombo);

        top.add(rightPanel, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // === Table ===
        model = new DefaultTableModel(effectiveColumns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Poppins", Font.BOLD, 14));
        table.setFont(new Font("Poppins", Font.PLAIN, 13));
        add(new JScrollPane(table), BorderLayout.CENTER);

        reloadTable();
    }

    public void reloadTable() {
        model.setRowCount(0);

        String lower = filename.toLowerCase();
        boolean isAppointment = lower.contains("appointment");
        boolean isPayment     = lower.contains("payment") || lower.contains("billing");
        boolean isComment     = lower.contains("comment");

        int dateIdx = isAppointment ? 5 : (isPayment ? 4 : (isComment ? 4 : -1));

        Set<String> myApptIds = isPayment
                ? loadDoctorAppointmentIds("appointment.txt", currentDoctor.getId())
                : new HashSet<>();

        // date cutoff
        LocalDate cutoff = null;
        String sel = (String) rangeCombo.getSelectedItem();
        if ("Last 7 days".equals(sel))      cutoff = LocalDate.now().minusDays(7);
        else if ("Last 30 days".equals(sel)) cutoff = LocalDate.now().minusDays(30);

        // search text
        String keyword = searchField.getText().trim().toLowerCase();

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                String s = line.trim();
                if (s.isEmpty()) continue;
                String[] p = s.split(",", -1);

                if (isAppointment) {
                    if (p.length < 9) continue;
                    if (!p[3].trim().equalsIgnoreCase(currentDoctor.getId())) continue;
                    if (!"Completed".equalsIgnoreCase(p[7].trim())) continue;
                    if (!datePasses(p, dateIdx, cutoff)) continue;
                    if (!matchesSearch(p, keyword)) continue;
                    model.addRow(copyToLength(p, effectiveColumns.length));

                } else if (isPayment) {
                    if (p.length < 6) continue;
                    String apptId = p[1].trim();
                    String method = p[3].trim();
                    if (!myApptIds.contains(apptId)) continue;
                    if (method.isEmpty()) continue;
                    if (!datePasses(p, dateIdx, cutoff)) continue;
                    if (!matchesSearch(p, keyword)) continue;
                    Object[] row = {p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim(), p[4].trim(), p[5].trim()};
                    model.addRow(copyToLength(row, effectiveColumns.length));

                } else if (isComment) {
                    if (p.length < 5) continue;
                    String targetId = p[1].trim();
                    if (targetId.startsWith("S")) continue;
                    if (!targetId.equalsIgnoreCase(currentDoctor.getId())) continue;
                    if (!datePasses(p, dateIdx, cutoff)) continue;
                    if (!matchesSearch(p, keyword)) continue;
                    model.addRow(copyToLength(p, effectiveColumns.length));

                } else {
                    if (p.length < effectiveColumns.length) continue;
                    if (dateIdx >= 0 && !datePasses(p, dateIdx, cutoff)) continue;
                    if (!matchesSearch(p, keyword)) continue;
                    model.addRow(copyToLength(p, effectiveColumns.length));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Failed to load " + title + " from: " + filename,
                    "Read Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ===== helpers =====
    private boolean matchesSearch(String[] parts, String keyword) {
        if (keyword.isEmpty()) return true;
        for (String part : parts) {
            if (part != null && part.toLowerCase().contains(keyword)) return true;
        }
        return false;
    }

    private boolean datePasses(String[] p, int dateIdx, LocalDate cutoff) {
        if (cutoff == null || dateIdx < 0 || dateIdx >= p.length) return true;
        String s = p[dateIdx].trim();
        if (s.isEmpty()) return false;
        try {
            LocalDate d = LocalDate.parse(s);
            return !d.isBefore(cutoff);
        } catch (Exception e) {
            return false;
        }
    }

    private Object[] copyToLength(Object[] src, int len) {
        Object[] out = new Object[len];
        for (int i = 0; i < len; i++) out[i] = (i < src.length) ? (src[i] instanceof String ? ((String) src[i]).trim() : src[i]) : "";
        return out;
    }
    private Object[] copyToLength(String[] src, int len) {
        Object[] out = new Object[len];
        for (int i = 0; i < len; i++) out[i] = (i < src.length) ? src[i].trim() : "";
        return out;
    }

    private Set<String> loadDoctorAppointmentIds(String apptFile, String doctorId) {
        Set<String> ids = new HashSet<>();
        try (BufferedReader br = new BufferedReader(new FileReader(apptFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String s = line.trim();
                if (s.isEmpty()) continue;
                String[] a = s.split(",", -1);
                if (a.length < 9) continue;
                if (doctorId.equalsIgnoreCase(a[3].trim())) {
                    ids.add(a[0].trim());
                }
            }
        } catch (Exception ignored) {}
        return ids;
    }

    public JTable getTable() { return table; }
}