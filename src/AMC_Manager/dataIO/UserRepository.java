package AMC_Manager.dataIO;

import AMC_model.AppointmentWithName;
import AMC_model.Customer;
import AMC_model.Manager;
import AMC_model.Doctor;
import AMC_model.Role;
import AMC_model.User;
import AMC_model.Staff;
import AMC_model.AdminUser;
import AMC_model.Payment;
import AMC_model.Comment;

import java.awt.HeadlessException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Objects;
import java.util.Optional;

public class UserRepository {
    private static final ArrayList<User> allUser = new ArrayList<>();
    private static String line, role;
    private static Boolean[] bool;

    public static void read(){
        try{
            allUser.clear();
            role = Role.getRole();
            Scanner scanner = new Scanner(new File(role+".txt"));
            while(scanner.hasNext()){
                line = scanner.nextLine().trim();
                if(line.isEmpty()) continue;
                String[] part = line.split(",");
                if(part.length >= 9){
                    allUser.add(new User(part[0], part[1], part[2], part[3], part[4],
                            Integer.parseInt(part[5]), part[6], part[7], part[8], part[9]));
                } else {
                    System.out.println("Invalid Line : " + line);
                }
            }
            System.out.println("Users are stored!");
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }

    }

    public static Optional<User> checkLoginCredentials(String username, String password){
        for(User users:allUser){
            if(users.username.equals(username) & password.equals(users.password)) {
                User user = new User(users.id, users.username, users.password, users.name, users.gender, users.age, users.email, users.contact, users.ic, users.spec);
                AdminUser adminUser = new AdminUser(users.id, users.name);
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    public static User checkUsername(String username){
        for(User user: allUser){
            if(username.equals(user.username)){
                System.out.println("Found!");
                return user;
            }
        }
        return null;
    }

    public void readTable(DefaultTableModel tableModel, String role){
        tableModel.setRowCount(0);
        try{
            Scanner scanner = new Scanner(new File(role+".txt"));
            while(scanner.hasNext()){
                line = scanner.nextLine().trim();
                if(line.isEmpty()) continue;
                String[] parts = line.split(",");
                tableModel.addRow(parts);
            }
        }
        catch(FileNotFoundException error){
            System.out.println("File reading error!");
        }
    }

    public Boolean[] userICCheck(String username, String IC){
        ArrayList<User> tempList = new ArrayList<>();
        try {
            String[] files = {"manager", "staff", "doctors", "customer"};
            for (String filename : files) {
                Scanner scanner = new Scanner(new File(filename + ".txt"));
                while (scanner.hasNext()) {
                    line = scanner.nextLine().trim();
                    if (line.isEmpty()) continue;
                    String[] hold = line.split(",");
                    if (hold.length == 10) {
                        tempList.add(new User(
                                hold[0], hold[1], hold[2], hold[3],
                                hold[4], Integer.parseInt(hold[5]),
                                hold[6], hold[7], hold[8], hold[9]));
                    }
                }
            }

            boolean usernameMatch = false, icMatch = false;
            for (User user : tempList) {
                if (Objects.equals(username, user.username)) usernameMatch = true;
                if (Objects.equals(IC, user.ic)) icMatch = true;
            }
            return new Boolean[]{usernameMatch, icMatch};
        } catch (FileNotFoundException | NumberFormatException e) {}
        return new Boolean[]{false, false};
    }

    public Boolean writeNewUser(String filename, User receive){
        
        try(FileWriter writer = new FileWriter(filename+".txt", true)){
            writer.write(receive.toString() + System.lineSeparator());
            JOptionPane.showMessageDialog(null, "User added successfully!",
                    "Successful", JOptionPane.PLAIN_MESSAGE);
            return false;
        }catch(IOException error){
            JOptionPane.showMessageDialog(null, "Error in file writing",
                    "File Writing", JOptionPane.ERROR_MESSAGE);
            return true;
        }
    }
    public Boolean writeNewUser(User receive) {
        return writeNewUser("manager", receive);
    }

    public static Boolean resetPassword(String username, String newPassword){
        allUser.clear();
        try(Scanner scanner = new Scanner(new File(Role.getRole()+".txt"))){
            while(scanner.hasNext()){
                line = scanner.nextLine().trim();
                if(line.isEmpty()) continue;
                String[] hold = line.split(",");
                if(username.equals(hold[1])) hold[2] = newPassword;
                allUser.add(new User(hold[0], hold[1], hold[2], hold[3], hold[4],
                        Integer.parseInt(hold[5]), hold[6], hold[7], hold[8], hold[9]));
            }
        }catch(Exception e){
            System.out.println("Error in finding username in Reset Password in UserRepository");
        }
        try(PrintWriter writer = new PrintWriter(new File(Role.getRole()+".txt"))){
            for(User all: allUser){
                writer.println(all);
            }
            return true;
        }catch(Exception e){
            System.out.println("Error in writing in Reset Password in UserRepository");
        }
        return false;
    }

    public Boolean deleteUser(String role, String username) throws IOException {
        boolean bool = false;
        allUser.clear();
        try (Scanner scanner = new Scanner(new File(role + ".txt"))) {
            while (scanner.hasNext()) {
                line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                User user = buildUser(parts, role);

                if (!user.getUsername().equals(username)) {
                    allUser.add(user);
                }
            }
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(role + ".txt"))) {
            for (User u : allUser) {
                writer.println(u.toString()); // uses your User.toString()
                bool = true;
            }
        }
        return bool;
    }

    private User buildUser(String[] parts, String role) {
        String id = parts[0];
        String username = parts[1];
        String password = parts[2];
        String name = parts[3];
        String gender = parts[4];
        int age = Integer.parseInt(parts[5]);
        String email = parts[6];
        String contact = parts[7];
        String ic = parts[8];
        String spec = parts.length > 9 ? parts[9] : "N/A";

        return switch (role.toLowerCase()) {
            case "manager" -> new Manager(id, username, password, name, gender, age, email, contact, ic);
            case "staff" -> new Staff(id, username, password, name, gender, age, email, contact, ic);
            case "doctors" -> new Doctor(id, username, password, name, gender, age, email, contact, ic, spec);
            case "customer" -> new Customer(id, username, password, name, gender, age, email, contact, ic);
            default -> new User(id, username, password, name, gender, age, email, contact, ic, spec);
        };
    }

    public Boolean updateUser(String id, String changeItem, String changeValue, String role) {
        allUser.clear();

        try (Scanner scanner = new Scanner(new File(role + ".txt"))) {
            while (scanner.hasNext()) {
                line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split(",");
                bool = new Boolean[]{false, false};

                // Match the user ID to update
                if (id.equals(parts[0])) {
                    switch (changeItem.toLowerCase()) {
                        case "username":
                            bool = userICCheck(changeValue, parts[8]);
                            if (!bool[0] || changeValue.equals(parts[1])) {
                                parts[1] = changeValue;
                            } else {
                                JOptionPane.showMessageDialog(null, "Username exists!");
                                return false;
                            }
                            break;

                        case "ic":
                            try {
                                Long.valueOf(changeValue);
                            } catch (NumberFormatException e) {
                                JOptionPane.showMessageDialog(null, "IC must be numeric",
                                        "IC Number", JOptionPane.ERROR_MESSAGE);
                                return false;
                            }
                            bool = userICCheck(parts[1], changeValue);
                            if (!bool[1] || changeValue.equals(parts[8])) {
                                if (changeValue.length() == 12) {
                                    parts[8] = changeValue;
                                } else {
                                    JOptionPane.showMessageDialog(null,
                                            "IC must be exactly 12 digits",
                                            "IC Number", JOptionPane.ERROR_MESSAGE);
                                    return false;
                                }
                            } else {
                                JOptionPane.showMessageDialog(null,
                                        "IC already exists!", "Error", JOptionPane.ERROR_MESSAGE);
                                return false;
                            }
                            break;

                        case "name":
                            parts[3] = changeValue.trim();
                            break;

                        case "password":
                            String check = UserRepository.passwordFormatCheck(changeValue.toCharArray());
                            if (check != null) {
                                JOptionPane.showMessageDialog(null, check,
                                        "Error", JOptionPane.ERROR_MESSAGE);
                                return false;
                            }
                            parts[2] = changeValue;
                            break;

                        case "age":
                            int age = Integer.parseInt(changeValue);
                            if (age > 0) {
                                parts[5] = changeValue;
                            } else {
                                JOptionPane.showMessageDialog(null,
                                        "Age must be greater than 0",
                                        "Age Error", JOptionPane.ERROR_MESSAGE);
                                return false;
                            }
                            break;

                        case "email":
                            if (UserRepository.emailCheck(changeValue)) {
                                parts[6] = changeValue;
                            } else {
                                JOptionPane.showMessageDialog(null,
                                        "Input the correct email",
                                        "Email Format Error", JOptionPane.ERROR_MESSAGE);
                                return false;
                            }
                            break;

                        case "contact":
                            try {
                                Long.valueOf(changeValue);
                            } catch (NumberFormatException e) {
                                JOptionPane.showMessageDialog(null,
                                        "Contact must be numeric",
                                        "Contact Number", JOptionPane.ERROR_MESSAGE);
                                return false;
                            }
                            if (changeValue.length() == 11 && changeValue.startsWith("0")) {
                                parts[7] = changeValue;
                            } else {
                                JOptionPane.showMessageDialog(null,
                                        "Contact must be 11 digits & start with 0",
                                        "Contact Number", JOptionPane.ERROR_MESSAGE);
                                return false;
                            }
                            break;

                        case "specialism":
                            if (role.equalsIgnoreCase("doctors")) {
                                parts[9] = changeValue;
                            } else {
                                parts[9] = "N/A";
                            }
                            break;

                        default:
                            JOptionPane.showMessageDialog(null,
                                    "Invalid field to update",
                                    "Error", JOptionPane.ERROR_MESSAGE);
                            return false;
                    }
                }

                // Rebuild correct subclass object
                if (parts.length == 10) {
                    allUser.add(buildUser(parts, role));
                } else {
                    JOptionPane.showMessageDialog(null,
                            "Invalid line format in file",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            }
        } catch (HeadlessException | FileNotFoundException | NumberFormatException e) {
            System.out.println("Problem in scanning at updateUser Data.IO");
            JOptionPane.showMessageDialog(null, "Check the input format",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Save back updated list
        try (FileWriter writer = new FileWriter(role + ".txt", false)) {
            for (User user : allUser) {
                writer.write(user.toString() + System.lineSeparator()); // polymorphic toString()
            }
        } catch (Exception error) {
            return false;
        }

        return true;
    }

    public static String passwordFormatCheck(char[] chars) {
        boolean hasUpper = false;
        boolean hasDigit = false;
        boolean hasSymbol = false;
        int count = 0;

        for (char c : chars) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else if (!Character.isLetterOrDigit(c)) hasSymbol = true;
            count++;
        }
        if (count < 8 || count > 15) return "Password is not between 8 to 15 characters.";
        if (!hasUpper) return "Password must contain at least one uppercase letter (A-Z)";
        if (!hasDigit) return "Password must contain at least one digit";
        if (!hasSymbol) return "Password must contain at least one symbol";

        return null;
    }

    public static Boolean emailCheck(String email){
        return email.contains("@") && email.endsWith(".com");
    }

    public static Boolean[] contactICLengthCheck(char[] contact, char[] ic){
        int contactLen=0;
        int icLen=0;
        if(contact[0] == '0'){
            for(char c : contact) contactLen++;
        }
        for(char c : ic) icLen++;
        //System.out.println(contactLen + " " + icLen);
        return new Boolean[] {contactLen == 11, icLen == 12};
    }

    public String idGenerate(String role){
        int lastId = 0;
        char prefix = Character.toUpperCase(role.charAt(0)); // e.g. 'M' for Manager

        try (Scanner scanner = new Scanner(new File(role + ".txt"))) {
            while (scanner.hasNextLine()) {
                line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                lastId = Integer.parseInt(parts[0].substring(1));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return prefix + String.valueOf(lastId + 1);
    }

    public ArrayList<Payment> feedbackTable() {
        ArrayList<Payment> feedbackList = new ArrayList<>();
        try (Scanner scanner = new Scanner(new File("payment.txt"))) {
            while (scanner.hasNextLine()) {
                line = scanner.nextLine();
                if (line.isEmpty()) continue;

                String[] parts = line.split(",");
                if (parts.length == 6) {
                    Payment feedback = new Payment(
                            parts[0],                      // Invoice ID
                            parts[1],                      // AppointmentWithName ID
                            Double.parseDouble(parts[2]),  // Amount
                            parts[3],                      // Payment Method
                            LocalDate.parse(parts[4]),     // Date
                            parts[5]                       // Description
                    );
                    feedbackList.add(feedback);
                }
            }
            Collections.reverse(feedbackList); // latest first
            return feedbackList;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public ArrayList<Comment> commentTable(String btn) throws IOException {
        ArrayList<Comment> comments = new ArrayList<>();
        Map<String, String> customerMap = roleMap("customer");
        Map<String, String> doctorMap   = roleMap("doctors");
        Map<String, String> staffMap    = roleMap("staff");

        try (Scanner scanner = new Scanner(new File("comment.txt"))) {
            while (scanner.hasNextLine()) {
                line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split(",");

                String customerId   = parts[0];
                String roleId       = parts[1];
                String rating       = parts[2];
                String date         = parts[3];
                String commentText  = parts[4];

                String customerName = customerMap.getOrDefault(customerId, "Unknown");
                String roleName     = "Unknown";

                if (btn.equals("Staff") && staffMap.containsKey(roleId)) {
                    roleName = staffMap.get(roleId);
                } else if (btn.equals("Doctor") && doctorMap.containsKey(roleId)) {
                    roleName = doctorMap.get(roleId);
                } else {
                    continue; // skip invalid mapping
                }

                Comment comment = new Comment(
                        customerId, customerName, roleId, roleName,
                        rating, date, commentText
                );
                comments.add(comment);
            }
            Collections.reverse(comments);
            return comments;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Error reading comments file.\nCheck file format.",
                    "File Error",
                    JOptionPane.ERROR_MESSAGE);
        }
        return new ArrayList<>();
    }

    private Map<String, String> roleMap(String filename) throws IOException{
        Map<String, String> customerMap = new HashMap<>();
        try(Scanner scanner = new Scanner(new File(filename+".txt"))){
            while(scanner.hasNextLine()){
                line = scanner.nextLine();
                if(line.isEmpty()) continue;
                String[] parts = line.split(",");
                customerMap.put(parts[0], parts[3]);
            }
        }
        return customerMap;
    }

    public ArrayList<AppointmentWithName> appointmentTable() throws IOException {
        Map<String, String> customerMap = roleMap("customer");
        Map<String, String> doctorMap   = roleMap("doctors");
        Map<String, String> staffMap    = roleMap("staff");

        ArrayList<AppointmentWithName> appointments = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader("appointment.txt"))) {

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");

                // extract IDs
                String appointmentId = parts[0];
                String customerId    = parts[1];
                String gender        = parts[2];
                String doctorId      = parts[3];
                String specialism    = parts[4];
                LocalDate date       = LocalDate.parse(parts[5]);
                LocalTime time       = LocalTime.parse(parts[6]);
                String status        = parts[7];
                String staffId       = parts[8];

                // lookup names using maps
                String customerName = customerMap.getOrDefault(customerId, "Unknown");
                String doctorName   = doctorMap.getOrDefault(doctorId, "Unknown");
                String staffName    = staffMap.getOrDefault(staffId, "Unknown");

                // build AppointmentWithName object
                AppointmentWithName appt = new AppointmentWithName(
                        appointmentId, customerId, customerName, gender,
                        doctorId, doctorName, specialism, date, time,
                        status, staffId, staffName
                );

                appointments.add(appt);
            }

            Collections.reverse(appointments);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return appointments;
    }
}
