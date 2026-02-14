package AMC_Customer.dataIO;

import AMC_model.*;
import AMC_Customer.util.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CommentRepository {
    // accept either name
    private static final String[] CANDIDATES = { "comment.txt"};

    private static File resolveFile() {
        for (String n : CANDIDATES) {
            File f = Paths.file(n);
            if (f.exists()) return f;
        }
        return Paths.file(CANDIDATES[0]);
    }

    /** tolerant loader for several comment line layouts */
    public static List<Comment> loadByCustomer(String customerId) {
        List<Comment> list = new ArrayList<>();
        File file = resolveFile();
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {

            String line;
            String id = customerId == null ? "" : customerId.trim();

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                // skip a possible header
                String low = line.toLowerCase();
                if (low.startsWith("customer") || low.startsWith("custid")) continue;

                String[] p = line.split(",", -1);
                for (int i = 0; i < p.length; i++) p[i] = p[i].trim();
                if (p.length < 5) continue; // not enough fields

                // If first column doesn't match this customer, skip quickly
                if (!p[0].equalsIgnoreCase(id)) continue;
                list.add(new Comment(p[0], "", p[1], "", p[2], p[3], p[4]));
                // Try known formats:

                // A) Cid, TargetId, Type, Text, Rating, Date
                /*if (p.length >= 6 && isType(p[2]) && isRating(p[4])) {
                    list.add(new Comment(p[0], p[1], p[2], p[3], p[4], p[5], p[6]));
                    continue;
                }

                // B) Cid, TargetId, Type, Rating, Text, Date
                if (p.length >= 6 && isType(p[2]) && isRating(p[3])) {
                    list.add(new Comment(p[0], p[1], p[2], p[4], p[3], p[5], p[6]));
                    continue;
                }

                // C) Cid, TargetId, Rating, Text, Date   (no explicit Type)
                //    infer Type from TargetId prefix (D... -> Doctor, S... -> Staff)
                if (p.length >= 5 && isRating(p[2])) {
                    String type = inferTypeFromId(p[1]);
                    list.add(new Comment(p[0], p[1], type, p[3], p[2], p[4], type));
                    continue;
                }

                // D) Cid, TargetId, Text, Rating, Date   (no Type, text before rating)
                if (p.length >= 5 && isRating(p[3])) {
                    String type = inferTypeFromId(p[1]);
                    list.add(new Comment(p[0], p[1], type, p[2], p[3], p[4], type));
                    continue;
                }

                // E) Cid, TargetId, Type, Text, Date   (no rating) -> set "-" as rating
                if (p.length >= 5 && isType(p[2]) && !isRating(p[3])) {
                    list.add(new Comment(p[0], p[1], p[2], p[3], "-", p[4]));
                }*/
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void add(Comment c) {
        File file = resolveFile();
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file, true), StandardCharsets.UTF_8))) {
            pw.println(c.toWrite());
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static String today() {
        return LocalDate.now().toString();
    }

    // ---- helpers ----
    private static boolean isType(String s) {
        String t = s == null ? "" : s.trim().toLowerCase();
        return t.equals("doctor") || t.equals("staff");
    }

    private static boolean isRating(String s) {
        try {
            int r = Integer.parseInt(s.trim());
            return r >= 1 && r <= 5;
        } catch (Exception e) {
            return false;
        }
    }

    private static String inferTypeFromId(String id) {
        if (id == null) return "Doctor";
        String t = id.trim().toUpperCase();
        if (t.startsWith("S")) return "Staff";
        return "Doctor";
    }
}
