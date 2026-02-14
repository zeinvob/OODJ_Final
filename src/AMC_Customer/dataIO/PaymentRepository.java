package AMC_Customer.dataIO;

import AMC_model.*;
import AMC_Customer.util.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PaymentRepository {
    private static final String[] CANDIDATES = { "payment.txt" };

    private static File resolveFile() {
        for (String n : CANDIDATES) {
            File f = Paths.file(n);
            if (f.exists()) return f;
        }
        return Paths.file(CANDIDATES[0]);
    }

    /* Load all payments */
    public static List<Payment> loadAll() {
        List<Payment> list = new ArrayList<>();
        File file = resolveFile();
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                // Optional header skip
                if (line.toLowerCase().startsWith("invoice")) continue;

                String[] p = line.split(",", -1);
                // expect 6 columns: invoiceId, appointmentId, charge, method, date, feedback
                if (p.length >= 6) {
                    for (int i=0;i<6;i++) p[i] = p[i].trim();
                    list.add(new Payment(p[0], p[1], Double.parseDouble(p[2]), p[3], LocalDate.parse(p[4]), p[5]));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    /* Load only payments where appointmentId ∈ apptIds */
    public static List<Payment> loadByAppointmentIds(Set<String> apptIds) {
        if (apptIds == null || apptIds.isEmpty()) return new ArrayList<>();
        Set<String> set = new HashSet<>(apptIds);
        List<Payment> out = new ArrayList<>();
        for (Payment p : loadAll()) {
            if (set.contains(p.getAppointmentId())) out.add(p);
        }
        return out;
    }
}
