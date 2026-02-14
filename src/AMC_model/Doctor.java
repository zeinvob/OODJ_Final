package AMC_model;


public class Doctor extends User {
    private String specialization;

    public Doctor(String id, String username, String password, String name, String gender, 
                  int age, String email, String contact, String ic, String specialization) {
        super(id, username, password, name, gender, age, email, contact, ic, specialization);
        this.specialization = specialization;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
}
