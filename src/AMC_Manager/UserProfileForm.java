package AMC_Manager;

import AMC_Manager.dataIO.UserRepository;
import AMC_model.Role;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.Scanner;
import AMC_model.AdminUser;

public class UserProfileForm implements ActionListener {
    private int row;
    private String selectedRole, selectValue, role;
    public static String[] colNames = {"ID", "Username", "Password", "Name", "Gender",
                                       "Age", "Email", "Contact", "IC", "Specialism"};
    protected String[] updateName = {"username", "password", "name",
                                     "age", "email", "contact", "ic"};
    private int row1;
    UserRepository repo;
    JPanel mainPanel;
    JLabel heading, update;
    JButton btnSubmit;
    JComboBox<String> updateCombo;
    JTextField updateField;
    static DefaultTableModel tableModel;
    static JTable table;

    public UserProfileForm(){
        row1 = -1;
        mainPanel = new JPanel();
        mainPanel.setBackground(new Color(241, 241, 241));
        mainPanel.setLayout(new GridBagLayout());

        heading = new JLabel("Update Own Profile");
        heading.setForeground(new Color(0x001F80));
        heading.setFont(new Font("Poppins", Font.BOLD, 50));
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        mainPanel.add(Box.createRigidArea(new Dimension(10, 0)));

        update = new JLabel("Update Your -");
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

        updateField = new JTextField(20);
        updateField.setFont(new Font("Poppins", Font.PLAIN, 20));

        JScrollPane scrollPane = new JScrollPane(table);

        btnSubmit = new JButton("Submit");
        ManagerMainFrame.styleButtonStandard(btnSubmit);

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
        getUser(AdminUser.getID());
       
        mainPanel.add(heading, new GridBagConstraints(5, 0, 0,
                0, 1, 1, GridBagConstraints.EAST, GridBagConstraints.NONE,
                new Insets(80, 0, 700, 50), 0, 0));
        mainPanel.add(scrollPane, new GridBagConstraints(3, 3, 0,
                0, 1, 1, GridBagConstraints.NORTH, GridBagConstraints.BOTH,
                new Insets(150, 0, 388, 10), 0, 0));
        mainPanel.add(update, new GridBagConstraints(1, 4, 0, 0,
                1, 1, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(120, 0, 0, 10), 0, 0));
        mainPanel.add(updateCombo, new GridBagConstraints(5, 4, 0, 0,
                1, 1, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(120, 180, 0, 10), 0, 0));
        mainPanel.add(updateField, new GridBagConstraints(1, 5, 0, 0,
                1, 1, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL,
                new Insets(210, 0, 0, 868), 0, 0));
        mainPanel.add(btnSubmit, new GridBagConstraints(1, 6, 0, 0,
                1, 1, GridBagConstraints.WEST, GridBagConstraints.NONE,
                new Insets(310, 1, 0, 0), 0, 0));

        btnSubmit.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent event){
        try{
            if (event.getSource() == btnSubmit) {
                System.out.println("Submit button clicked!");
                if (updateCombo.getSelectedIndex() != -1 && updateField.getText() != null && !updateField.getText().isEmpty()) {
                    updateRow();
                } else {
                    JOptionPane.showMessageDialog(null,
                            "Do select the type and fill the text box for update",
                            "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        }catch (HeadlessException error){
            error.printStackTrace();
            JOptionPane.showMessageDialog(null, "Submission Error", "Submission Issue", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateRow(){
        repo = new UserRepository();
        row = table.getSelectedRow();
        if(row == -1){
            JOptionPane.showMessageDialog(null, "Please select a row to delete", "Information", JOptionPane.PLAIN_MESSAGE);
            return;
        }
        table.convertRowIndexToModel(row);
        selectedRole = Role.getRole();
        selectValue = (String)updateCombo.getSelectedItem();
        int result = JOptionPane.showConfirmDialog(null, "Do you confirm the change?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if(result == JOptionPane.YES_OPTION){
            String id = AdminUser.getID();  // always current logged in user

            if (repo.updateUser(id, selectValue, updateField.getText(), selectedRole)) {
                JOptionPane.showMessageDialog(null, "Updated Successfully!", "Confirmation",
                    JOptionPane.PLAIN_MESSAGE);

            // clear UI
            updateCombo.setSelectedIndex(-1);
            updateField.setText(null);

            // refresh table to reflect latest file data
            getUser(id);
        }
        }
    }
    private void getUser(String id){
        tableModel.setRowCount(0);
        role = Role.getRole();
        //System.out.println(role+id);
        try(Scanner scanner = new Scanner(new File(role+".txt"))){
            while(scanner.hasNext()){
                String line = scanner.nextLine();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");

                if (parts[0].equals(id)) {
                // Clear old model, redefine columns for vertical display
                    tableModel.setColumnIdentifiers(new String[]{"Field", "Value"});
                    AdminUser user = new AdminUser(parts[0], parts[3]);
                    for (int i = 0; i < colNames.length && i < parts.length; i++) {
                        tableModel.addRow(new Object[]{colNames[i], parts[i]});
                    }
                break; // stop after finding the user
            }
            }
        }catch(Exception e){
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "File Reading Error", "File", JOptionPane.ERROR_MESSAGE);
        }
    }
    public JPanel getMainPanel(){
        return mainPanel;
    }
}
