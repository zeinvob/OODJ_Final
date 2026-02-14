package AMC_Customer.dataIO;

import AMC_model.*;
import AMC_Customer.util.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CustomerRepository {

    private static final String[] CANDIDATE_FILES = { "customers.txt", "customer.txt" };

    private static File resolveFile() {
        for (String name : CANDIDATE_FILES) {
            File f = Paths.file(name);
            if (f.exists()) return f;
        }
        // default to the first name
        return Paths.file(CANDIDATE_FILES[0]);
    }

    /** load all customers (skip blank lines, trim fields) */
    public static List<Customer> loadAll() {
        List<Customer> list = new ArrayList<>();
        File file = resolveFile();
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                // skip header if present
                if (line.toLowerCase().startsWith("id,")) continue;

                String[] p = line.split(",", -1);
                if (p.length >= 8) {
                    // trim all fields
                    for (int i = 0; i < 8; i++) p[i] = p[i].trim();
                    Customer c = new Customer(
                            p[0], p[1], p[2], p[3], p[4],
                            Integer.parseInt(p[5]), p[6], p[7], p[8]
                    );
                    list.add(c);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static Customer findById(String id) {
        String needle = id == null ? "" : id.trim();
        return loadAll().stream()
                .filter(c -> c.getId().equalsIgnoreCase(needle))
                .findFirst().orElse(null);
    }

    /** overwrite the same file where we read from */
    public static void update(Customer updated) {
        File file = resolveFile();
        List<Customer> list = loadAll();
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file, false), StandardCharsets.UTF_8))) {
            for (Customer c : list) {
                if (c.getId().equalsIgnoreCase(updated.getId())) {
                    pw.println(updated.toString());
                } else {
                    pw.println(c.toString());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
