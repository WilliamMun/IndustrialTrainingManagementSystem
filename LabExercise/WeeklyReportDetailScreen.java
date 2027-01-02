import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
/**
 * Boundary Class- View report details screen
 * @author Mun William
 * @version 020127
 */
public class WeeklyReportDetailScreen extends JFrame {
    
    private final String studentId;
    private final String placementId;
    private final int weekNo;
    private final LocalDate weekStart;
    private final LocalDate weekEnd;
    private final WeeklyReportController reportControl;
    private final JLabel weekValueLabel;
    private final JLabel periodValueLabel;
    private final JLabel statusValueLabel;
    private final JTextArea reportContentArea;
    private final JButton actionButton;
    private String currentReportId;
    private boolean isViewOnly;
    
    public WeeklyReportDetailScreen(String studentId, String placementId, int weekNo, LocalDate weekStart, LocalDate weekEnd, WeeklyReportController reportControl) {
        // Argument null check
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be null or blank.");
        }
        if (placementId == null || placementId.trim().isEmpty()) {
            throw new IllegalArgumentException("Placement ID cannot be null or blank.");
        }
        if (weekNo <= 0 || weekStart == null || weekEnd == null || weekEnd.isBefore(weekStart)) {
            throw new IllegalArgumentException("Invalid internship week range.");
        }
        if (reportControl == null) {
            throw new IllegalArgumentException("WeeklyReportController cannot be null.");
        }
        
        // initialise variable
        this.studentId = studentId.trim();
        this.placementId = placementId.trim();
        this.weekNo = weekNo;
        this.weekStart = weekStart;
        this.weekEnd = weekEnd;
        this.reportControl = reportControl;
        
        // Creating GUI
        // Setup JFrame Window
        setSize(720, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
            // Setup Info Panel
            weekValueLabel = new JLabel();
            periodValueLabel = new JLabel();
            statusValueLabel = new JLabel();
            JPanel infoPanel = new JPanel(new GridLayout(3, 2, 10, 6));
            infoPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
            infoPanel.add(new JLabel("Week:"));
            infoPanel.add(weekValueLabel);
            infoPanel.add(new JLabel("Period:"));
            infoPanel.add(periodValueLabel);
            infoPanel.add(new JLabel("Status:"));
            infoPanel.add(statusValueLabel);
            
            // Setup Content Panel
            reportContentArea = new JTextArea(12, 45);
            reportContentArea.setLineWrap(true);
            reportContentArea.setWrapStyleWord(true);
            JPanel contentPanel = new JPanel(new BorderLayout(0, 6));
            contentPanel.setBorder(BorderFactory.createEmptyBorder(5, 20, 10, 20));
            contentPanel.add(new JLabel("Report Content:"), BorderLayout.NORTH);
            contentPanel.add(new JScrollPane(reportContentArea), BorderLayout.CENTER);
            
            // Setup Button Panel
            actionButton = new JButton();
            actionButton.addActionListener(e -> handleReportAction());
            JButton backButton = new JButton("Back");
            backButton.addActionListener(e -> dispose());
            JPanel buttonPanel = new JPanel();
            buttonPanel.add(actionButton);
            buttonPanel.add(backButton);
            
        add(infoPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    public void loadReportDetails() {
        WeeklyReport report = reportControl.getReportByPlacementAndWeek(placementId, weekNo);
        weekValueLabel.setText("Week " + weekNo);
        periodValueLabel.setText(weekStart + " to " + weekEnd);
        
        if (report == null) {
            currentReportId = null;
            isViewOnly = false;
            setTitle("Submit Weekly Report - Week " + weekNo);
            statusValueLabel.setText("Not Submitted");
            reportContentArea.setText("");
            reportContentArea.setEditable(true);
            actionButton.setText("Submit Report");
            actionButton.setVisible(true);
            
        } else if (WeeklyReport.REVIEW_STATUS_REVISION_REQUIRED.equals(report.getReviewStatus())) {
            currentReportId = report.getReportId();
            isViewOnly = false;
            setTitle("Revise Weekly Report - Week " + weekNo);
            statusValueLabel.setText(WeeklyReport.REVIEW_STATUS_REVISION_REQUIRED);
            reportContentArea.setText(report.getReportContent() == null ? "" : report.getReportContent());
            reportContentArea.setEditable(true);
            actionButton.setText("Submit Revision");
            actionButton.setVisible(true);
            
        } else {
            currentReportId = report.getReportId();
            isViewOnly = true;
            setTitle("View Weekly Report - Week " + weekNo);
            statusValueLabel.setText((report.getReviewStatus() == null || report.getReviewStatus().trim().isEmpty()) ? "Submitted" : report.getReviewStatus());
            reportContentArea.setText(report.getReportContent() == null ? "" : report.getReportContent());
            reportContentArea.setEditable(false);
            actionButton.setVisible(false);
        }
    }
    
    public void handleReportAction() {
        if (isViewOnly) {
            return;
        }
        
        try {
            String content = reportContentArea.getText();
            if (currentReportId == null) {
                reportControl.submitWeeklyReport(weekNo, studentId, placementId, content);
                JOptionPane.showMessageDialog(this, "Weekly report for Week " + weekNo + " submitted.");
            } else {
                reportControl.editWeeklyReport(currentReportId, studentId, content);
                JOptionPane.showMessageDialog(this, "Revised weekly report for Week " + weekNo + " submitted.");
            }
            dispose();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Weekly Report Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
