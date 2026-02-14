package AMC_Doctor.dataIO;

import java.io.*;
import java.time.LocalDate;

public class PaymentRepository {
    private final String paymentFile;

    public PaymentRepository() {
        this("payment.txt"); // default path
    }

    public PaymentRepository(String paymentFile) {
        this.paymentFile = paymentFile;
    }

    /*
     * Append one payment row:
     * Format: Ixxx,ApptId,Amount,,YYYY-MM-DD,Feedback
     * (CustomerId removed, still keep empty for Payment Method if needed later)
     */
    public boolean appendPayment(String invoiceId,
                                 String appointmentId,
                                 double amount,
                                 String feedback) {
        String today = LocalDate.now().toString();
        String safeFeedback = feedback == null ? "" : feedback.replace(",", " ");

        String amountDou = String.format("%.1f", amount); // always show .0

        String line = String.join(",",
                invoiceId,
                appointmentId,
                amountDou,
                "",       // empty Payment Method placeholder
                today,
                safeFeedback
        );

        try (PrintWriter pw = new PrintWriter(new FileWriter(paymentFile, true))) {
            pw.println(line);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /* Next invoice id continuing from last Ixxx in the file (starts at I100). */
    public String generateNextInvoiceId() {
        int max = 99; // so first becomes I100
        File f = new File(paymentFile);
        if (!f.exists()) return "I100";
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String s;
            while ((s = br.readLine()) != null) {
                s = s.trim();
                if (s.isEmpty()) continue;
                String[] parts = s.split(",", -1);
                if (parts.length > 0 && parts[0].startsWith("I")) {
                    try {
                        int n = Integer.parseInt(parts[0].substring(1));
                        if (n > max) max = n;
                    } catch (NumberFormatException ignore) {}
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "I" + (max + 1);
    }
}