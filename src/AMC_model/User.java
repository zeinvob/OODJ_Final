package AMC_model;

public class User {
    public String id, username, password, name, gender, email, contact, ic, spec;
    public int age;

    public User(String id,String username, String password, String name, String gender, int age,
                String email, String contact, String ic, String spec) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.gender = gender;
        this.email = email;
        this.contact = contact;
        this.ic = ic;
        this.age = age;
        this.spec = spec;
        this.id = id;
    }
    public String getId() {
        return id;
    }

    public void setID(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getIc() {
        return ic;
    }

    public void setIc(String ic) {
        this.ic = ic;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getSpec() {
        return spec;
    }
    
    public void setSpec(String spec) {
        this.spec= spec;
    }


    @Override
    public String toString() {
        return id + "," +
                username + "," +
                password + "," +
                name + "," +
                gender + "," +
                age + "," +
                email + "," +
                contact + "," +
                ic + "," +
                spec;
    }

}
