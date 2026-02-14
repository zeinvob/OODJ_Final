package AMC_Staff.model;

public class CustomerModel {
    private String id;
    private String username;
    private String password;
    private String fullName;
    private String gender;
    private int age;
    private String email;
    private String phone;
    private String ic;

    public CustomerModel(String id, String username, String password, String fullName,
                    String gender, int age, String email, String phone,
                    String ic) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.gender = gender;
        this.age = age;
        this.email = email;
        this.phone = phone;
        this.ic = ic;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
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

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getIc() {
        return ic;
    }

    public void setIc(String ic) {
        this.ic = ic;
    }

    @Override
    public String toString() {
        return id + "," + username + "," + password + "," + fullName + "," +
               gender + "," + age + "," + email + "," + phone + "," + ic +",N/A";
    }
}

