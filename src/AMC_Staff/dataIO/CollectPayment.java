package AMC_Staff.dataIO;

import AMC_model.Payment;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import AMC_Main.*;

public class CollectPayment {
    private static final String FILE = "payment.txt";

    public static void updatePayment(Payment updated) throws Exception {
        File file = new File(FILE);
        if (!file.exists()) return;

        List<String> lines = new ArrayList<>();
        try (Scanner sc = new Scanner(file, StandardCharsets.UTF_8)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split(",");
                if (parts.length >= 1 && parts[0].equals(updated.getInvoiceId())) {
                    // Replace old record with updated payment info
                    lines.add(updated.toString());
                } else {
                    lines.add(line);
                }
            }
        }

        try (Writer writer = new OutputStreamWriter(
                new FileOutputStream(file, false), StandardCharsets.UTF_8)) {
            for (String l : lines) {
                writer.write(l + System.lineSeparator());
            }
        }
    }

    public static List<Payment> loadPayments() {
        List<Payment> payments = new ArrayList<>();
        File file = new File(FILE);

        try {
            if (!file.exists()) {
                file.createNewFile();
                try (Writer writer = new OutputStreamWriter(
                        new FileOutputStream(file, true), StandardCharsets.UTF_8)) {
                    writer.write("I100,A100,123.0,,2025-07-15,Take Care\n");
                    writer.write("I101,A101,456.0,,2025-07-16,All Good\n");
                }
                return payments;
            }

            try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split(",");
                    if (parts.length == 6) {
                        String invoiceId = parts[0];
                        String appointmentId = parts[1];
                        double charge = Double.parseDouble(parts[2]);
                        String paymentMethod = parts[3];
                        LocalDate date = LocalDate.parse(parts[4]);
                        String feedback = parts[5];

                        payments.add(new Payment(invoiceId, appointmentId, charge,
                                                 paymentMethod, date, feedback));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return payments;
    }

    public static boolean hasPaymentForAppointment(String appointmentId) {
        File file = new File(FILE);
        if (!file.exists()) return false;

        try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length >= 2 && parts[1].trim().equals(appointmentId)) {
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}



