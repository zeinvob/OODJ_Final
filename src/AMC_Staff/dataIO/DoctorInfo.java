package AMC_Staff.dataIO;

import AMC_model.Doctor;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import AMC_Main.*;

public class DoctorInfo {
    private static final String FILE = "doctors.txt";

    public static List<Doctor> loadDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        File file = new File(FILE);
        try {
            if (!file.exists()) {
                System.out.println("Creating doctor.txt at: " + file.getAbsolutePath());
                file.createNewFile();
                try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                    writer.write("D100,drjohn,john123,John Doe,Male,40,john.doe@gmail.com,01234567890,123456789012,Cardiology\n");
                    writer.write("D101,drsarah,sarah456,Sarah Lee,Female,35,sarah.lee@gmail.com,09876543210,987654321098,Neurology\n");
                }
            }
            System.out.println("Reading from doctor.txt at: " + file.getAbsolutePath());
            try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split(",");
                    if (parts.length >= 10) {
                        try {
                            doctors.add(new Doctor(
                                parts[0].trim(), 
                                parts[1].trim(), 
                                parts[2].trim(), 
                                parts[3].trim(), 
                                parts[4].trim(), 
                                Integer.parseInt(parts[5].trim()), 
                                parts[6].trim(), 
                                parts[7].trim(), 
                                parts[8].trim(), 
                                parts[9].trim() 
                            ));
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid number format in doctor.txt: " + line);
                        }
                    } else {
                        System.out.println("Invalid line format in doctor.txt: " + line);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error reading doctors.txt: " + e.getMessage());
            e.printStackTrace();
        }
        return doctors;
    }
}