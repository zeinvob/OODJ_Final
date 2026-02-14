package AMC_model;

public class AdminUser {

    public static String userName, userID;
    public AdminUser(String id, String name){
        AdminUser.userName = name;
        AdminUser.userID = id;
    }

    public static String getName(){
        return userName;
    }
    public static String getID(){
        return userID;
    }

    public static void setName(String name) { userName = name; }
    public static void setID(String id) { userID = id; }
    
    @Override
    public String toString() {
        return userName + "," + userID;
    }
}
