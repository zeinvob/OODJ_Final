package AMC_Doctor.dataIO;

import AMC_model.Appointment;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

public class AppointmentRepository {
    private final String filename = "appointment.txt";
    private final List<Appointment> all = new ArrayList<>();

    public AppointmentRepository() {
        load();
    }

    private void load() {
        File f = new File(filename);
        if (!f.exists()) {
            System.out.println("appointments file not found: " + filename);
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String s = line.trim();
                if (s.isEmpty()) continue;

                String[] p = s.split(",", -1);
                if (p.length < 9) {
                    System.out.println("Invalid appointment line: " + s);
                    continue;
                }

                Appointment a = new Appointment(p[0].trim(),p[1].trim(),p[2].trim(),p[3].trim(),p[4].trim()
                ,LocalDate.parse(p[5].trim()), LocalTime.parse(p[6].trim()), p[7].trim(), p[8].trim());
                a.setAppointmentId(p[0].trim());
                a.setCustomerId(p[1].trim());
                a.setGender(p[2].trim());
                a.setDoctorId(p[3].trim());
                a.setSpecialist(p[4].trim());
                a.setDate(LocalDate.parse(p[5].trim()));   // e.g. 2025-07-01
                a.setTime(LocalTime.parse(p[6].trim()));   // e.g. 15:12
                a.setStatus(p[7].trim());
                a.setStaffId(p[8].trim());

                all.add(a);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private int parseIntSafe(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }

    public List<Appointment> getByDoctorId(String doctorId) {
        List<Appointment> out = new ArrayList<>();
        for (Appointment a : all) {
            if (doctorId.equalsIgnoreCase(a.getDoctorId())) out.add(a);
        }
        return out;
    }

    public List<Appointment> getAll() {
        return new ArrayList<>(all);
    }
    
    public boolean updateStatus(String appointmentId, String newStatus) {
        for (Appointment a : all) {
            if (a.getAppointmentId().equals(appointmentId)) {
                a.setStatus(newStatus);
                return saveAll();  // persist changes
            }
        }
        return false;
    }

    private boolean saveAll() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            for (Appointment a : all) {
                pw.printf("%s,%s,%s,%s,%s,%s,%s,%s,%s%n",
                    a.getAppointmentId(),
                    a.getCustomerId(),
                    a.getGender(),
                    a.getDoctorId(),
                    a.getSpecialist(),
                    a.getDate(),
                    a.getTime(),
                    a.getStatus(),
                    a.getStaffId()
                );
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
