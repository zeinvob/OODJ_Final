package AMC_Staff.dataIO;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import AMC_model.Appointment;

public class ApointmentDetails {
    private static final String FILE = "appointment.txt";

    public static String generateAppointmentId() {
        File file = new File(FILE);
        try {
            if (!file.exists()) {
                System.out.println("Creating appointment.txt at: " + file.getAbsolutePath());
                file.createNewFile();
            }
            Set<String> existingIds = new HashSet<>();
            int maxIdNumber = 99;
            try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split(",");
                    if (parts.length >= 1) {
                        String id = parts[0].trim();
                        existingIds.add(id);
                        if (id.startsWith("A")) {
                            try {
                                int num = Integer.parseInt(id.substring(1));
                                maxIdNumber = Math.max(maxIdNumber, num);
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid appointment ID format: " + id);
                            }
                        }
                    }
                }
            }
            String newId;
            do {
                maxIdNumber++;
                newId = "A" + String.format("%03d", maxIdNumber);
            } while (existingIds.contains(newId));
            return newId;
        } catch (Exception e) {
            System.out.println("Error generating appointment ID: " + e.getMessage());
            e.printStackTrace();
            return "A" + String.format("%03d", (int)(Math.random() * 900 + 100));
        }
    }

    public static void saveAppointment(Appointment appointment) throws Exception {
        File file = new File(FILE);
        if (!file.exists()) {
            System.out.println("Creating appointment.txt at: " + file.getAbsolutePath());
            file.createNewFile();
        }

        List<String> lines = new ArrayList<>();
        boolean updated = false;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length >= 1 && parts[0].trim().equals(appointment.getAppointmentId())) {
                    lines.add(appointment.toString());
                    updated = true;
                } else {
                    lines.add(line);
                }
            }
        } catch (Exception e) {
            System.out.println("Error reading appointment.txt: " + e.getMessage());
            throw e;
        }
        if (!updated) {
            lines.add(appointment.toString());
        }
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file, false), StandardCharsets.UTF_8))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (Exception e) {
            System.out.println("Error writing to appointment.txt: " + e.getMessage());
            throw e;
        }
    }

    public static boolean hasAppointmentOnDate(String customerId, String date) {
        File file = new File(FILE);
        if (!file.exists()) {
            return false;
        }
        try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length >= 6 && parts[1].trim().equals(customerId) && parts[5].trim().equals(date)) {
                    return true;
                }
            }
        } catch (Exception e) {
            System.out.println("Error checking appointments: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    public static List<Appointment> loadAppointments() {
        List<Appointment> appointments = new ArrayList<>();
        File file = new File("appointment.txt");

        if (!file.exists()) {
            return appointments; 
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length == 9) {
                    String appointmentId = parts[0];
                    String customerId = parts[1];
                    String gender = parts[2];
                    String doctorId = parts[3];
                    String specialist = parts[4];
                    LocalDate date = LocalDate.parse(parts[5]);
                    LocalTime time = LocalTime.parse(parts[6]);
                    String status = parts[7];
                    String staffId = parts[8];

                    appointments.add(new Appointment(
                        appointmentId, customerId, gender,
                        doctorId, specialist, date, time,
                        status, staffId
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return appointments;
    }
    
    public static void updateAppointmentStatus(String appointmentId, String newStatus) throws Exception {
        File file = new File("appointment.txt");
        if (!file.exists()) return; 

        List<String> lines = new ArrayList<>();

        try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(",");
                if (parts.length >= 8 && parts[0].equals(appointmentId)) {
                    parts[7] = newStatus;
                    line = String.join(",", parts);
                }
                lines.add(line);
            }
        }
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file, false), StandardCharsets.UTF_8))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }
}