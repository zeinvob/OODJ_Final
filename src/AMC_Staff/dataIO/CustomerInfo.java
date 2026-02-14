package AMC_Staff.dataIO;

import AMC_model.Customer;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CustomerInfo {
    private static final String FILE = "customer.txt";

    public static Customer findCustomer(String fullName, String ic) {
        try (Scanner scanner = new Scanner(new File(FILE), StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length >= 9) {
                    String fileName = parts[3].trim();
                    String fileIc = parts[8].trim();
                    if (fileName.equalsIgnoreCase(fullName) && fileIc.equals(ic)) {
                        return new Customer(
                            parts[0].trim(), 
                            parts[1].trim(), 
                            parts[2].trim(), 
                            fileName,        
                            parts[4].trim(), 
                            Integer.parseInt(parts[5].trim()), 
                            parts[6].trim(), 
                            parts[7].trim(), 
                            fileIc
                        );
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public static List<Customer> loadCustomers() {
        List<Customer> customers = new ArrayList<>();
        File file = new File("customer.txt");
        if (file.exists()) {
            try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine().trim();
                    if (line.isEmpty()) continue;
                    String[] parts = line.split(",");
                    if (parts.length >= 9) {
                        try {
                            customers.add(new Customer(
                                    parts[0].trim(),
                                    parts[1].trim(),
                                    parts[2].trim(),
                                    parts[3].trim(),
                                    parts[4].trim(),
                                    Integer.parseInt(parts[5].trim()),
                                    parts[6].trim(),
                                    parts[7].trim(),
                                    parts[8].trim()
                            ));
                        } catch (NumberFormatException ignored) {}
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return customers;
    }
}
