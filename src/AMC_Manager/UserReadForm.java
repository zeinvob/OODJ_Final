package AMC_Manager;

import AMC_model.Role;
import AMC_Manager.dataIO.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.io.IOException;
import java.util.Objects;


public class UserReadForm implements ActionListener {
    private int row1, row, result, modelRow;
    private String username, role, selectedItem, selectedRole;
    private static String[] colNames = UserProfileForm.colNames;
    static String[] updateName = {"username", "password", "name", "age", "email", "contact", "ic", "specialism"};
    static DefaultTableModel tableModel;
    static JTable table;
    JPanel mainPanel;
    JLabel heading, update;
    JButton btnDelete, btnSubmit;
    JComboBox<String> roleCombo, updateCombo;
    TableRowSorter<DefaultTableModel> sorter;
    JTextField searchField, updateField;
    UserRepository repo;

    public UserReadForm(){
        repo = new UserRepository();
        row1 = -1;
        mainPanel = new JPanel();
        mainPanel.setBackground(new Color(241, 241, 241));
        mainPanel.setLayout(new GridBagLayout());

        heading = new JLabel("Read/Update/Delete");
        heading.setForeground(new Color(0x001F80));
        heading.setFont(new Font("Poppins", Font.BOLD, 50));
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        String[] role = {"manager", "staff", "doctors", "customer"};
        roleCombo = new JComboBox<>(role);
        roleCombo.setFont(new Font("Poppins", Font.BOLD, 18));
        roleCombo.setForeground(new Color(0x001F7F));
        roleCombo.setMaximumSize(new Dimension(200, 30));
        roleCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        //roleCombo.setSelectedItem("manager");
        mainPanel.add(Box.createRigidArea(new Dimension(10, 0)));

        update = new JLabel("Update Users -");
        update.setForeground(new Color(0x001F80));
        update.setFont(new Font("Poppins", Font.BOLD, 22));

        updateCombo = new JComboBox<>(updateName);
        updateCombo.setForeground(new Color(0x001F7F));
        updateCombo.setMaximumSize(new Dimension(200, 30));
        updateCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateCombo.setFont(new Font("Poppins", Font.BOLD, 18));
        updateCombo.setSelectedIndex(-1);
        updateCombo.setVisible(false);

        tableModel = new DefaultTableModel(colNames, 0);
        table = new JTable(tableModel);
        table.setFont(new Font("Poppins", Font.PLAIN, 15));
        table.getTableHeader().setFont(new Font("Poppins", Font.BOLD, 17));
        table.setRowHeight(27);

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        updateField = new JTextField(20);
        updateField.setFont(new Font("Poppins", Font.PLAIN, 20));
        searchField = new JTextField(20);
        searchField.setFont(new Font("Poppins", Font.ITALIC, 18));
        searchField.getDocument().addDocumentListener(new DocumentListener(){
            @Override
            public void insertUpdate(DocumentEvent e){searchUsername(searchField.getText());}
            @Override
            public void removeUpdate(DocumentEvent e){searchUsername(searchField.getText());}
            @Override
            public void changedUpdate(DocumentEvent e){searchUsername(searchField.getText());}
        });

        JScrollPane scrollPane = new JScrollPane(table);
        roleCombo.addActionListener(e->{{
                repo.readTable(tableModel, (String)roleCombo.getSelectedItem());
            }
        });

        btnDelete = new JButton("Delete");
        ManagerMainFrame.styleButtonStandard(btnDelete);
        btnSubmit = new JButton("Submit");
        ManagerMainFrame.styleButtonStandard(btnSubmit);

        roleCombo.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                row1 = -1;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()){
                row1 = table.getSelectedRow();
                if(row1 != -1){
                    updateCombo.setVisible(true);
                }else {
                    updateCombo.setVisible(false);
                    updateCombo.setSelectedIndex(-1);
                }
            }
        });

        mainPanel.add(heading, new GridBagConstraints(5, 0, 0,
                0, 1, 1, GridBagConstraints.EAST, GridBagConstraints.NONE,
                new Insets(80, 0, 700, 50), 0, 0));
        mainPanel.add(roleCombo, new GridBagConstraints(1, 2, 0,
                0, 1, 1, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(100, 0, 700, 0), 0, 0));
        mainPanel.add(searchField, new GridBagConstraints(1, 2, 0,
                0, 1, 1, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(100, 140, 700, 750), 0, 0));
        mainPanel.add(scrollPane, new GridBagConstraints(3, 3, 0,
                0, 1, 1, GridBagConstraints.NORTH, GridBagConstraints.BOTH,
                new Insets(150, 0, 300, 10), 0, 0));
        mainPanel.add(btnDelete, new GridBagConstraints(5, 4, 0, 0,
                1, 1, GridBagConstraints.EAST, GridBagConstraints.NONE,
                new Insets(300, 0, 0, 10), 0, 0));
        mainPanel.add(update, new GridBagConstraints(1, 4, 0, 0,
                1, 1, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(300, 0, 0, 10), 0, 0));
        mainPanel.add(updateCombo, new GridBagConstraints(5, 4, 0, 0,
                1, 1, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(300, 180, 0, 10), 0, 0));
        mainPanel.add(updateField, new GridBagConstraints(1, 5, 0, 0,
                1, 1, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(380, 0, 0, 868), 0, 0));
        mainPanel.add(btnSubmit, new GridBagConstraints(1, 6, 0, 0,
                1, 1, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(480, 1, 0, 0), 0, 0));

        btnDelete.addActionListener(this);
        btnSubmit.addActionListener(this);
    }

    public void actionPerformed(ActionEvent event){
        try{
            if (event.getSource() == btnDelete) {
                if (!"super_admin".equals(Role.getRole())) {
                    if (!"manager".equals(roleCombo.getSelectedItem())) {
                        deleteRow();
                    } else {
                        JOptionPane.showMessageDialog(null,
                                "Managers are not allowed to delete managers",
                                "Info", JOptionPane.WARNING_MESSAGE);
                    }
                } else {
                    deleteRow();
                    //JOptionPane.showMessageDialog(null, "Deleted by Super Admin");
                }
            }
            else if (event.getSource() == btnSubmit) {
                System.out.println("Submit button clicked!");
                if (!"super_admin".equals(Role.getRole())) {
                    if (!"manager".equals(roleCombo.getSelectedItem())) {
                        submitRow();
                    } else {
                        JOptionPane.showMessageDialog(null,
                                "Managers are not allowed to edit managers",
                                "Info", JOptionPane.WARNING_MESSAGE);
                    }
                } else {
                    submitRow();
                    //JOptionPane.showMessageDialog(null, "Edited by Super Admin");
                }
            }
        }catch (HeadlessException | IOException error){
            error.printStackTrace();
            JOptionPane.showMessageDialog(null, "Found Issue", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void submitRow(){
        if (updateCombo.getSelectedIndex() != -1 && updateField.getText() != null && !updateField.getText().isEmpty()) {
            updateRow();
        } else {
            JOptionPane.showMessageDialog(null,
                    "Do select the type and fill the text box for update",
                    "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }
    public JPanel getMainPanel(){
        return mainPanel;
    }

    public void clearFields(UserReadForm obj){
        tableModel.setRowCount(0);
        roleCombo.setSelectedIndex(-1);
        searchField.setText(null);
    }

    private void searchUsername(String text){
        if(text == null || text.trim().isEmpty()){
            sorter.setRowFilter(null);
        }else{
            sorter.setRowFilter(RowFilter.regexFilter("(?i)"+text));
        }
    }

    private void deleteRow() throws IOException {
        row = table.getSelectedRow();
        if(row == -1){
            JOptionPane.showMessageDialog(null, "Please select a row to delete", "Information", JOptionPane.PLAIN_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        username = tableModel.getValueAt(modelRow, 1).toString();
        role = (String)roleCombo.getSelectedItem();

        int choice = JOptionPane.showConfirmDialog(null,
                "Do you really want to delete the user?",
        "Delete Confirmation", JOptionPane.YES_NO_OPTION);

        if(choice == JOptionPane.YES_OPTION){
            if(repo.deleteUser(role, username)){
                tableModel.removeRow(modelRow);
                JOptionPane.showMessageDialog(null, "User has been deleted!",
                        "Confirmation Message", JOptionPane.PLAIN_MESSAGE);
            }else {
                JOptionPane.showMessageDialog(null, "User deletion unsuccessful",
                        "Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    private void updateRow(){
        UserRepository repo = new UserRepository();
        row = table.getSelectedRow();
        if(row == -1){
            JOptionPane.showMessageDialog(null, "Please select a row to delete", "Information", JOptionPane.PLAIN_MESSAGE);
            return;
        }
        modelRow = table.convertRowIndexToModel(row);
        selectedItem = (String)updateCombo.getSelectedItem();
        selectedRole = (String)roleCombo.getSelectedItem();
        int result = JOptionPane.showConfirmDialog(null, "Do you confirm the change?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if(Objects.equals(selectedItem, "specialism") && !Objects.equals(selectedRole, "Doctor")) {
            JOptionPane.showMessageDialog(null, "Specialism is only for Doctors", "Not Allowed",
                    JOptionPane.WARNING_MESSAGE);
        }else{
            if(result == JOptionPane.YES_OPTION) {
                String id = tableModel.getValueAt(modelRow, 0).toString();
                if (repo.updateUser(id, selectedItem, updateField.getText(), selectedRole)) {
                    JOptionPane.showMessageDialog(null, "Updated Successfully!", "Confirmation",
                            JOptionPane.PLAIN_MESSAGE);
                    updateCombo.setSelectedIndex(-1);
                    updateField.setText(null);
                    tableModel.setRowCount(0);
                    repo.readTable(tableModel, (String)roleCombo.getSelectedItem());
                } else JOptionPane.showMessageDialog(null, "Error noticed!", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}



