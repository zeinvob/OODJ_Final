package AMC_Manager.dataIO;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.XChartPanel;

public class ReportGenerator extends ReportRepository {
    private String[] filenames;

    @Override
    public int calculateTotalEmployee() {
        filenames = new String[]{"manager", "staff", "doctors"};
        return allCalculation(filenames);
    }

    @Override
    public int calculateTotalPeople(String filename){
        filenames = new String[]{filename};
        return allCalculation(filenames);
    }

    @Override
    public double[] calculateGenderPercentage(){
        int maleCount = 0;
        int femaleCount = 0;

        String[] fileNames = {"manager", "customer", "staff", "doctors"};
        for (String file : fileNames) {
            try (Scanner scanner = new Scanner(new File(file + ".txt"))) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    if (line.isEmpty()) continue;
                    String[] parts = line.split(",");
                    String gender = parts[4]; // 5th column holds gender
                    if (gender.equalsIgnoreCase("male")) maleCount++;
                    else if (gender.equalsIgnoreCase("female")) femaleCount++;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        int total = maleCount + femaleCount;
        double malePercent = total == 0 ? 0 : (maleCount * 100.0) / total;
        double femalePercent = total == 0 ? 0 : (femaleCount * 100.0) / total;
        return new double[]{malePercent, femalePercent};
    }
    
    @Override
    public Map<Integer, Integer> calculateRating(){
        Map<Integer, Integer> ratingCount = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader("comment.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Split CSV line
                String[] parts = line.split(",");

                // Rating is the 4th column (index 3)
                int rating = Integer.parseInt(parts[3]);

                // Count rating
                ratingCount.put(rating, ratingCount.getOrDefault(rating, 0) + 1);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return ratingCount;
    }
    
    @Override
    public Object[] calculateMonthlyIncome(){
        double[] monthly = new double[12];
        
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        int year = LocalDate.now().getYear();
        
        try {
            for (String line : Files.readAllLines(Paths.get("payment.txt"))) {
                String[] parts = line.split(",");
                if (parts.length < 5) continue;
                
                double amount = Double.parseDouble(parts[2]);
                LocalDate date = LocalDate.parse(parts[4], dateFormatter);
                
                if (date.getYear() == year) {
                    int monthIndex = date.getMonthValue() - 1;
                    monthly[monthIndex] += amount;
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        
        String[] months = {"Jan","Feb","Mar","Apr","May","Jun",
                           "Jul","Aug","Sep","Oct","Nov","Dec"};
        
        return new Object[]{monthly, months, year};
    }

    public int allCalculation(String[] filename){
        int count = 0;
        filenames = filename;

        for (String file : filenames) {
            File f = new File(file + ".txt");
            try (Scanner scanner = new Scanner(f)) {
                while (scanner.hasNextLine()) {
                    //System.out.println(count);
                    scanner.nextLine();
                    count++;
                }
            } catch (Exception e) {
                System.out.println("Could not read " + f.getName());
            }
        }
        return count;
    }
    
    @Override
    public void addPdfExport(XChartPanel<?> chartPanel) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem exportItem = new JMenuItem("Export to PDF");
        
        exportItem.addActionListener(e -> {
        try {
            var chart = chartPanel.getChart();
            String fileName = chart.getTitle().replace(" ", "_") + ".pdf";
            String userHome = System.getProperty("user.home"); 
            String documentsPath = userHome + File.separator + "Documents"; 
            File pdfFile = new File(documentsPath + File.separator + fileName);

            System.out.println("Saving to: " + pdfFile.getAbsolutePath());

            // Save chart as PNG
            String tempImg = "temp_chart.png";
            BitmapEncoder.saveBitmap(chart, tempImg, BitmapEncoder.BitmapFormat.PNG);

            com.itextpdf.text.Document document = new com.itextpdf.text.Document();
            com.itextpdf.text.pdf.PdfWriter.getInstance(document, new FileOutputStream(pdfFile));
            document.open();

            document.add(new com.itextpdf.text.Paragraph("📊 " + chart.getTitle() + "\n\n"));

            com.itextpdf.text.Image chartImg = com.itextpdf.text.Image.getInstance(tempImg);
            chartImg.scaleToFit(600, 500);
            document.add(chartImg);

            document.close();
            new File(tempImg).delete();

            JOptionPane.showMessageDialog(chartPanel,
                    "Exported: " + pdfFile.getAbsolutePath(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {
                ex.printStackTrace(); // show real error in console
                JOptionPane.showMessageDialog(chartPanel,
                        "Error: " + ex.getMessage(),
                        "Export Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        menu.add(exportItem);
        chartPanel.setComponentPopupMenu(menu);
    }
}
