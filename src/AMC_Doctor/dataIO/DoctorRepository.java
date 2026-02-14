package AMC_Doctor.dataIO;

import AMC_model.Doctor;
import AMC_Main.*;
import java.io.*;
import java.util.*;

public class DoctorRepository {
    private final String filename = "doctors.txt"; 
    private final List<Doctor> doctors = new ArrayList<>();

    public DoctorRepository() {
        loadFromFile();
    }
    
    public Doctor findByUsername(String username) {
        for (Doctor d : doctors) {
            if (d.getUsername().equals(username)) {
                return d;
            }
        }
        return null;
    }

    private void loadFromFile() {
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("File not found: " + filename);
            return;
        }
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) 
                    continue; 

                // split by comma
                String[] parts = line.split(",");
                if (parts.length < 10) {
                    System.out.println("Invalid record: " + line);
                    continue;
                }

                String doctorId    = parts[0].trim();
                String username    = parts[1].trim();
                String password    = parts[2].trim();
                String name        = parts[3].trim();
                String gender      = parts[4].trim();
                int age            = Integer.parseInt(parts[5].trim());
                String gmail       = parts[6].trim();
                String phoneNumber = parts[8].trim();
                String ic          = parts[7].trim();
                String specialist  = parts[9].trim();

                doctors.add(new Doctor(doctorId, username, password, name,
                                       gender, age, gmail, phoneNumber, ic, specialist));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean saveAll() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            for (Doctor d : doctors) {
                pw.printf("%s,%s,%s,%s,%s,%d,%s,%s,%s,%s%n",
                    d.getId(),
                    d.getUsername(),
                    d.getPassword(),
                    d.getName(),
                    d.getGender(),
                    d.getAge(),
                    d.getEmail(),     
                    d.getContact(),
                    d.getIc(),
                    d.getSpec()
                );
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
     public boolean update(Doctor updated) {
        for (int i = 0; i < doctors.size(); i++) {
            Doctor d = doctors.get(i);
            if (d.getId().equals(updated.getId())) {  // match by doctorId
                doctors.set(i, updated);
                return saveAll();
            }
        }
        return false;
    }


    public List<Doctor> getAll() {
        return new ArrayList<>(doctors);
    }
}
