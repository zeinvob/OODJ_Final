// controller/EditDoctorProfile.java
package AMC_Doctor.controller;

import AMC_model.Doctor;
import AMC_Doctor.dataIO.DoctorRepository;
import AMC_Main.*;

public class EditDoctorProfile {
    private final DoctorRepository repo;

    public EditDoctorProfile(DoctorRepository repo) {
        this.repo = repo;
    }

    public Doctor getProfile(String username) {
        return repo.findByUsername(username);
    }

    /** Persist the whole doctor object back to file */
    public boolean updateProfile(Doctor doctor) {
        return repo.update(doctor);
    }
}
