package AMC_Customer.dataIO;

import AMC_model.*;
import AMC_Customer.util.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentRepository {
    private static final String[] CANDIDATES = { "appointment.txt"};

    private static File resolveFile() {
        for (String n : CANDIDATES) {
            File f = Paths.file(n);
            if (f.exists()) return f;
        }
        return Paths.file(CANDIDATES[0]);
    }

    public static Appointment findById(String apptId) {
        java.io.File file = resolveFile();
        if (!file.exists()) return null;
        try (java.io.BufferedReader br = new java.io.BufferedReader(
                new java.io.InputStreamReader(new java.io.FileInputStream(file), java.nio.charset.StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length >= 9 && p[0].trim().equalsIgnoreCase(apptId.trim())) {
                    for (int i=0;i<9;i++) p[i] = p[i].trim();
                    return new Appointment(
                        p[0], p[1], p[2], p[3], p[4], LocalDate.parse(p[5]), LocalTime.parse(p[6]), p[7], p[8]
                    );
                }
            }
        } catch (Exception ignore) {}
        return null;
    }

    public static List<Appointment> loadByCustomer(String customerId) {
        List<Appointment> list = new ArrayList<>();
        File file = resolveFile();
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (line.toLowerCase().startsWith("apptid,")) continue; // skip header if present

                String[] p = line.split(",", -1);
                if (p.length >= 9 && p[1].trim().equalsIgnoreCase(customerId.trim())) {
                    for (int i=0; i<9; i++) p[i] = p[i].trim();
                    Appointment a = new Appointment(
                            p[0], // AppointmentID
                            p[1], // CustomerID
                            p[2], // Gender
                            p[3], // DoctorID
                            p[4], // Specialist
                            LocalDate.parse(p[5]), // Date
                            LocalTime.parse(p[6]), // Time
                            p[7], // Status
                            p[8]  // StaffID
                    );
                    list.add(a);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}

