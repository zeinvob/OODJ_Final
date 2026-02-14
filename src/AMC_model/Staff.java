package AMC_model;

import AMC_model.User;

public class Staff extends User {
    public Staff(String id, String username, String password, String name, String gender, 
                 int age, String email, String contact, String ic) {
        super(id, username, password, name, gender, age, email, contact, ic, "N/A");
    }
}
