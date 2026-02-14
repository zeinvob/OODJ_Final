package AMC_Manager;

import AMC_Manager.dataIO.ReportGenerator;
import AMC_Manager.dataIO.ReportRepository;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;

import org.knowm.xchart.*;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.PieChart;
import org.knowm.xchart.PieChartBuilder;

public class UserReportForm {
    protected JPanel mainPanel, panel1, panel2;
    protected JTable table;
    private final DefaultTableModel tableModel;
    private final JScrollPane scrollPane;
    private final JLabel selectionLabel;

    // chart swapping
    private JPanel chartContainer;
    private CardLayout chartCards;
    private static final String CARD_GENDER_BAR = "gender_bar";
    private static final String CARD_RATING_PIE = "rating_pie";
    private static final String CARD_INCOME_BAR   = "income_bar";

    private static final Color APP_BG = new Color(241, 241, 241);
    private static final Color PRIMARY = new Color(0x0049AC);

    private double[] genderPercent;
    ReportRepository reportRepository;
    
    public UserReportForm() {
        mainPanel = new JPanel();
        mainPanel.setBackground(APP_BG);

        reportRepository = new ReportGenerator();

        String[] columnNames = {"Field", "Value"};
        String[][] data = {
                {"  Total Employee", "  " + String.valueOf(reportRepository.calculateTotalEmployee())},
                {"  Total Manager",  "  " + reportRepository.calculateTotalPeople("manager")},
                {"  Total Staff",    "  " + reportRepository.calculateTotalPeople("staff")},
                {"  Total Doctor",   "  " + reportRepository.calculateTotalPeople("doctors")},
                {"  Total Customer", "  " + reportRepository.calculateTotalPeople("customer")}
        };

        tableModel = new DefaultTableModel(data, columnNames);
        table = new JTable(tableModel);
        scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(APP_BG);

        table.setRowHeight(50);
        table.setFont(new Font("Poppins", Font.PLAIN, 20));
        table.setGridColor(Color.DARK_GRAY);
        table.setFillsViewportHeight(false);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(true);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Poppins", Font.BOLD, 22));
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);

        panel1 = new JPanel();
        panel2 = new JPanel();
        panel1.setBorder(BorderFactory.createLineBorder(new Color(2), 1));
        panel1.setPreferredSize(new Dimension(600, 400));
        panel1.setBackground(PRIMARY);


        // ---------------- Charts ----------------
        XChartPanel<CategoryChart> genderBarPanel = new XChartPanel<>(buildGenderBarChart());
        XChartPanel<PieChart>      ratingPiePanel = new XChartPanel<>(buildRatingPieChart());
        XChartPanel<CategoryChart> incomeBarPanel   = new XChartPanel<>(buildIncomeBarChart());

        reportRepository.addPdfExport(genderBarPanel); // User Gender Distribution
        reportRepository.addPdfExport(ratingPiePanel); // Rating Distribution
        reportRepository.addPdfExport(incomeBarPanel); // Monthly Income
        
        chartCards = new CardLayout();
        chartContainer = new JPanel(chartCards);
        chartContainer.setBackground(APP_BG);
        chartContainer.add(new JPanel(), "EMPTY");
        chartContainer.add(genderBarPanel, CARD_GENDER_BAR);
        chartContainer.add(ratingPiePanel, CARD_RATING_PIE);
        chartContainer.add(incomeBarPanel, CARD_INCOME_BAR);

        // Wrapper for chart area
        JPanel chartWrapper = new JPanel(new BorderLayout());
        chartWrapper.setBackground(APP_BG);
        chartWrapper.add(chartContainer, BorderLayout.CENTER);
        chartCards.show(chartContainer, "EMPTY");

        // ---------------- Label ---------------
        selectionLabel = new JLabel ("S   E   L   E   C   T      R   E   P   O   R   T");
        selectionLabel.setForeground(PRIMARY);
        selectionLabel.setFont(new Font("Poppins", Font.BOLD, 30));
        
        // ---------------- VERTICAL animated button stack UNDER the table ----------------
        // Outer container: toggle on top, animated panel below (collapsible)
        JPanel buttonsContainer = new JPanel();
        buttonsContainer.setLayout(new BorderLayout());
        buttonsContainer.setBackground(APP_BG);

        JButton toggle = new JButton("Charts       >");
        styleToggle(toggle);
        buttonsContainer.add(toggle, BorderLayout.NORTH);

        // Panel that actually slides open/closed
        JPanel slidingPanel = new JPanel();
        slidingPanel.setBackground(APP_BG);
        slidingPanel.setLayout(new BoxLayout(slidingPanel, BoxLayout.Y_AXIS));

        // vertical buttons (same visual style)
        JButton btnGenderBar = makeSwitchButton("Gender");
        btnGenderBar.addActionListener((ActionEvent e) -> chartCards.show(chartContainer, CARD_GENDER_BAR));

        JButton btnGenderPie = makeSwitchButton("Ratings");
        btnGenderPie.addActionListener((ActionEvent e) -> chartCards.show(chartContainer, CARD_RATING_PIE));

        JButton btnRoleBar = makeSwitchButton("Monthly Income");
        btnRoleBar.addActionListener((ActionEvent e) -> chartCards.show(chartContainer, CARD_INCOME_BAR));

        // add with tiny gaps
        
        slidingPanel.add(wrapForFullWidth(btnGenderBar));
        slidingPanel.add(Box.createVerticalStrut(16));
        slidingPanel.add(wrapForFullWidth(btnGenderPie));
        slidingPanel.add(Box.createVerticalStrut(16));
        slidingPanel.add(wrapForFullWidth(btnRoleBar));

        // Start collapsed
        JPanel slidingMask = new JPanel(new BorderLayout());
        slidingMask.setBackground(APP_BG);
        slidingMask.add(slidingPanel, BorderLayout.NORTH); // important: lets height shrink to content
        Dimension collapsed = new Dimension(450, 0);
        slidingMask.setPreferredSize(collapsed);
        buttonsContainer.add(slidingMask, BorderLayout.CENTER);

        // Animation (expand/collapse) similar to your snippet
        final int STEP = 8;       // px per tick
        final int DELAY = 15;     // ms
        final boolean[] expanded = {false};

        // Figure out final expanded height (pack the content’s preferred height)
        int expandedHeight = slidingPanel.getPreferredSize().height;

        Timer expandTimer = new Timer(DELAY, e -> {
            Dimension d = slidingMask.getPreferredSize();
            int h = Math.min(expandedHeight, d.height + STEP);
            slidingMask.setPreferredSize(new Dimension(d.width, h));
            slidingMask.revalidate();
            if (h >= expandedHeight) ((Timer) e.getSource()).stop();
        });

        Timer collapseTimer = new Timer(DELAY, e -> {
            Dimension d = slidingMask.getPreferredSize();
            int h = Math.max(0, d.height - STEP);
            slidingMask.setPreferredSize(new Dimension(d.width, h));
            slidingMask.revalidate();
            if (h <= 0) ((Timer) e.getSource()).stop();
        });

        toggle.addActionListener(e -> {
            if (!expanded[0]) {
                toggle.setText("Charts       <");
                expandTimer.start();
            } else {
                toggle.setText("Charts       >");
                collapseTimer.start();
            }
            expanded[0] = !expanded[0];
        });

        // ----------------
        mainPanel.setLayout(new GridBagLayout());
        
        // LEFT: animated vertical buttons (under the table)
        mainPanel.add(selectionLabel, new GridBagConstraints(0, 1, 1, 1, 0.6, 0.0,
        GridBagConstraints.NORTHWEST, GridBagConstraints.HORIZONTAL, new Insets(-110, 0, 0, 100), 0, 0));

        // LEFT: animated vertical buttons (under the table)
        mainPanel.add(buttonsContainer, new GridBagConstraints(0, 1, 1, 1, 0.6, 0.0,
        GridBagConstraints.NORTHWEST, GridBagConstraints.NONE, new Insets(-60, 0, 0, 0), 0, 0));

        // LEFT: table (top-left)
        mainPanel.add(scrollPane, new GridBagConstraints(0, 0, 1, 1, 0.6, 0.0,
        GridBagConstraints.NORTHWEST, GridBagConstraints.NONE, new Insets(0, -5, 10, 20), 0, 0));
        
        // RIGHT: chart (east side, vertically centered)
        mainPanel.add(chartWrapper, new GridBagConstraints(1, 0, 1, 2, 0.0, 1.0,
        GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(50, 10, 0, 10), 0, 0));

    }

    // --- helpers ---
    private JPanel wrapForFullWidth(JButton b) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(APP_BG);
        p.add(b, BorderLayout.CENTER);
        return p;
    }

    private void styleToggle(JButton b) {
        b.setFocusPainted(false);
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD0D0D0)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        b.setFont(new Font("Poppins", Font.BOLD, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JButton makeSwitchButton(String text) {
        JButton b = new JButton(text);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setFocusPainted(false);
        b.setBackground(Color.WHITE);
        b.setForeground(Color.DARK_GRAY);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD0D0D0)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        b.setFont(new Font("Poppins", Font.PLAIN, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        b.setBackground(PRIMARY); 
                        b.setForeground(Color.WHITE);      
                    }

                @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        b.setBackground(Color.WHITE);
                        b.setForeground(Color.DARK_GRAY);
                    }
            });
        return b;
    }

    private CategoryChart buildGenderBarChart() {
        genderPercent = reportRepository.calculateGenderPercentage();
        CategoryChart chart = new CategoryChartBuilder()
                .width(580).height(600)
                .title("User Gender Distribution (%)")
                .xAxisTitle("Gender")
                .yAxisTitle("Percentage")
                .build();

        ArrayList<String> genders = new ArrayList<>();
        genders.add("Male");
        genders.add("Female");

        ArrayList<Double> percentages = new ArrayList<>();
        percentages.add(genderPercent[0]);
        percentages.add(genderPercent[1]);

        chart.addSeries(
                String.format("Users\n \nMale - %.1f%%\nFemale - %.1f%%",
                        genderPercent[0], genderPercent[1]),
                genders, percentages);

        chart.getStyler().setSeriesColors(new Color[]{PRIMARY, Color.LIGHT_GRAY});
        chart.getStyler().setChartBackgroundColor(APP_BG);
        chart.getStyler().setPlotBackgroundColor(Color.WHITE);
        chart.getStyler().setAnnotationTextFont(new Font("Poppins", Font.PLAIN, 20));
        chart.getStyler().setChartTitleFont(new Font("Poppins", Font.PLAIN, 18));
        chart.getStyler().setLegendFont(new Font("Poppins", Font.PLAIN, 16));
        chart.getStyler().setAxisTitleFont(new Font("Poppins", Font.PLAIN, 16));
        chart.getStyler().setAxisTickLabelsFont(new Font("Poppins", Font.PLAIN, 14));
        return chart;
    }

    private PieChart buildRatingPieChart() {
        PieChart pie = new PieChartBuilder()
                .width(550).height(520)
                .title("Rating Distribution")
                .build();
        Map<Integer, Integer> ratingCount = reportRepository.calculateRating();
        
        for(Map.Entry<Integer, Integer> entry : ratingCount.entrySet()){
            pie.addSeries(entry.getKey()+" star", entry.getValue());
        }
        
        Color[] sliceColors = new Color[] {
            new Color(0xD9E3F0),    // very light neutral
            new Color(0xA8C4DD),    // soft pale blue
            new Color(0x7AA5D2),    // muted blue-gray
            new Color(0x4679BD),    // lighter blue
            new Color(0x0049AC),    // deep blue  
        };
        
        pie.getStyler().setChartBackgroundColor(APP_BG);
        pie.getStyler().setPlotContentSize(0.92);
        pie.getStyler().setChartTitleFont(new Font("Poppins", Font.PLAIN, 18));
        pie.getStyler().setLegendFont(new Font("Poppins", Font.PLAIN, 16));
        pie.getStyler().setAnnotationTextFont(new Font("Poppins", Font.PLAIN, 16));
        pie.getStyler().setSeriesColors(sliceColors);
        return pie;
    }

    private CategoryChart buildIncomeBarChart() {
        Object[] result = reportRepository.calculateMonthlyIncome();
        double[] monthly = (double[]) result[0];
        String[] months = (String[]) result[1];
        int year = (Integer) result[2];
        ArrayList<Double> monthlyList = new ArrayList<>();
        
        for(double d : monthly){
            monthlyList.add(d);
        }
        
        CategoryChart chart = new CategoryChartBuilder()
                .width(600).height(400)
                .title("Monthly Income - " + year)
                .xAxisTitle("Month")
                .yAxisTitle("Income")
                .build();

        chart.addSeries(
            "Income",
            Arrays.asList(months),             
            monthlyList
        );

        chart.getStyler().setSeriesColors(new Color[]{PRIMARY, Color.LIGHT_GRAY});
        chart.getStyler().setChartBackgroundColor(APP_BG);
        chart.getStyler().setPlotBackgroundColor(Color.WHITE);
        chart.getStyler().setAnnotationTextFont(new Font("Poppins", Font.PLAIN, 20));
        chart.getStyler().setChartTitleFont(new Font("Poppins", Font.PLAIN, 18));
        chart.getStyler().setLegendFont(new Font("Poppins", Font.PLAIN, 16));
        chart.getStyler().setAxisTitleFont(new Font("Poppins", Font.PLAIN, 16));
        chart.getStyler().setAxisTickLabelsFont(new Font("Poppins", Font.PLAIN, 13));

        return chart;
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}
