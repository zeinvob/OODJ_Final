package AMC_model;


public class Customer extends User {
    public Customer(String id, String username, String password, String name, String gender,
                    int age, String email, String contact, String ic) {
        super(id, username, password, name, gender, age, email, contact, ic, "N/A");
    }
}
