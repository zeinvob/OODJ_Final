package AMC_Manager.dataIO;

import java.util.Map;
import org.knowm.xchart.XChartPanel;

public abstract class ReportRepository {
    public abstract int calculateTotalEmployee();
    public abstract int calculateTotalPeople(String filename);
    public abstract double[] calculateGenderPercentage();
    public abstract Map<Integer, Integer> calculateRating();
    public abstract Object[] calculateMonthlyIncome();
    public abstract void addPdfExport(XChartPanel<?> chartPanel);
}