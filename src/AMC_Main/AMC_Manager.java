package AMC_Main;

import AMC_Manager.ManagerMainFrame;
import AMC_Manager.UserAddForm;
import AMC_Manager.UserAppointmentsForm;
import AMC_Manager.UserReportForm;

public class AMC_Manager {

    static ManagerMainFrame base;
    static WelcomeAMC welcomeScreen;
    public static LoginForm loginForm;
    static UserAppointmentsForm appointmentsForm;
    static UserAddForm add;
    static UserReportForm userReportForm;
   
    public static void main(String[] args) {
        //welcomeScreen = new WelcomeScreen();
        //add = new UserAddForm();
        //loginForm = new LoginForm();
        base = new ManagerMainFrame();
        //base = new ManagerMainFrame();
        //userReportForm = new UserReportForm();
        //appointmentsForm = new UserAppointmentsForm();
    }
}
