import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.*;

/**
 * Boundary Class- View available report screen
 * @author Mun William
 * @version 020127
 */
public class ViewWeeklyReportScreen extends JFrame {
    
    private final String studentId;
    private final PlacementController placeControl;
    private final WeeklyReportController reportControl;
    private final DefaultTableModel tableModel;
    private final JTable weeklyReportTable;
    private LocalDate currentStartDate;
    private LocalDate currentEndDate;
    private String currentPlacementId;
    
    public ViewWeeklyReportScreen(String studentId, PlacementController pl, WeeklyReportController wr) {
        // initialise variables
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be null or blank.");
        }
        if (pl == null || wr == null) {
            throw new IllegalArgumentException("Controller not defined.");
        }
        this.studentId = studentId.trim();
        this.placeControl = pl;
        this.reportControl = wr;
        
        // Creating GUI 
            // Setup JFrame Window
            setTitle("Weekly Internship Reports");
            setSize(1000, 600);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLocationRelativeTo(null);
                
                // Define table model 
                String[] columns = {"Week", "Period", "Status", "Action"};
                tableModel = new DefaultTableModel(columns, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return column == 3;
                    }
                };
                
                // Create table 
                weeklyReportTable = new JTable(tableModel) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        if (getRowCount() == 0) {
                            String message = "No active internship period found.";
                            FontMetrics fm = g.getFontMetrics();
                            int x = Math.max(0, (getWidth() - fm.stringWidth(message)) / 2);
                            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                            g.setColor(Color.GRAY);
                            g.drawString(message, x, y);
                        }
                    }
                };
                weeklyReportTable.setFillsViewportHeight(true);
                weeklyReportTable.setRowHeight(32);
                weeklyReportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
                weeklyReportTable.getColumn("Week").setPreferredWidth(80);
                weeklyReportTable.getColumn("Period").setPreferredWidth(220);
                weeklyReportTable.getColumn("Status").setPreferredWidth(180);
                weeklyReportTable.getColumn("Action").setPreferredWidth(150);
                weeklyReportTable.getColumn("Action").setCellRenderer(new ButtonRenderer());
                weeklyReportTable.getColumn("Action").setCellEditor(new ButtonEditor());
                
                // Setup Bottom Panel
                JButton refreshButton = new JButton("Refresh");
                refreshButton.addActionListener(e -> displayWeeks());
                JButton closeButton = new JButton("Close");
                closeButton.addActionListener(e -> dispose());
                JPanel bottomPanel = new JPanel();
                bottomPanel.add(refreshButton);
                bottomPanel.add(closeButton);
                
            add(new JScrollPane(weeklyReportTable), BorderLayout.CENTER);
            add(bottomPanel, BorderLayout.SOUTH);
    }
    
    public void displayWeeks() {
        
        if (weeklyReportTable.isEditing()) {
            weeklyReportTable.getCellEditor().cancelCellEditing();
        }
        
        tableModel.setRowCount(0);
        currentStartDate = null;
        currentEndDate = null;
        currentPlacementId = null;
        
        Placement placement = placeControl.getActivePlacementByStudentId(studentId);
        if (placement == null || placement.getPlacementId() == null || placement.getPlacementId().trim().isEmpty() || placement.getStartDate() == null || placement.getEndDate() == null || placement.getEndDate().isBefore(placement.getStartDate())) {
            return;
        }
        currentPlacementId = placement.getPlacementId().trim();
        currentStartDate = placement.getStartDate();
        currentEndDate = placement.getEndDate();
        
        List<WeeklyReport> existingReports = reportControl.getWeeklyReportsByPlacementId(currentPlacementId);
        int weekNumber = 1;
        LocalDate weekStart = currentStartDate;
        while (!weekStart.isAfter(currentEndDate)) {
            LocalDate weekEnd = weekStart.plusDays(6);
            if (weekEnd.isAfter(currentEndDate)) {
                weekEnd = currentEndDate;
            }
            
            WeeklyReport report = findReportForWeek(existingReports, weekNumber);
            String status;
            String actionLabel;
            if (report == null) {
                status = "Not Submitted";
                actionLabel = "Submit Report";
            } else if (WeeklyReport.REVIEW_STATUS_REVISION_REQUIRED.equals(report.getReviewStatus())) {
                status = WeeklyReport.REVIEW_STATUS_REVISION_REQUIRED;
                actionLabel = "Revise Report";
            } else {
                status = (report.getReviewStatus() == null || report.getReviewStatus().trim().isEmpty()) ? "Submitted" : report.getReviewStatus();
                actionLabel = "View Report";
            }
            String period = weekStart + " to " + weekEnd;
            tableModel.addRow(new Object[]{weekNumber, period, status, actionLabel});
            weekStart = weekStart.plusDays(7);
            weekNumber++;
        }
    }
    public void openWeeklyReportDetails(int weekNumber) {
        if (currentPlacementId == null || currentStartDate == null || currentEndDate == null) {
            JOptionPane.showMessageDialog(this, "No active internship period found.", "Unavailable", JOptionPane.ERROR_MESSAGE);
            displayWeeks();
            return;
        }
        
        if (weekNumber < 1) {
            JOptionPane.showMessageDialog(this, "Selected week is invalid.", "Invalid Week", JOptionPane.ERROR_MESSAGE);
            displayWeeks();
            return;
        }
        
        LocalDate weekStart = currentStartDate.plusDays((long) (weekNumber - 1) * 7);
        if (weekStart.isAfter(currentEndDate)) {
            JOptionPane.showMessageDialog(this, "Selected week is outside the internship period.", "Invalid Week", JOptionPane.ERROR_MESSAGE);
            displayWeeks();
            return;
        }
        
        LocalDate weekEnd = weekStart.plusDays(6);
        if (weekEnd.isAfter(currentEndDate)) {
            weekEnd = currentEndDate;
        }
        
        WeeklyReportDetailScreen detailScreen = new WeeklyReportDetailScreen(studentId, currentPlacementId, weekNumber, weekStart, weekEnd, reportControl);
        detailScreen.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                displayWeeks();
                setVisible(true);
            }
        });
        detailScreen.loadReportDetails();
        setVisible(false);
        detailScreen.setVisible(true);
    }
    
    private WeeklyReport findReportForWeek(List<WeeklyReport> reports, int weekNo) {
        if (reports == null) {
            return null;
        }
        for (WeeklyReport report : reports) {
            if (report != null && report.getWeekNo() == weekNo) {
                return report;
            }
        }
        return null;
    }
    
    private static class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setText(value == null ? "Submit Report" : value.toString());
            setForeground(UIManager.getColor("Button.foreground"));
            setBackground(UIManager.getColor("Button.background"));
            return this;
        }
    }
    
    private class ButtonEditor extends AbstractCellEditor implements TableCellEditor {
        private final JButton button;
        private String label = "Submit Report";
        private int currentWeekNumber = -1;
        public ButtonEditor() {
            button = new JButton();
            button.addActionListener(e -> {
                int selectedWeek = currentWeekNumber;
                fireEditingStopped();
                if (selectedWeek >= 1) {
                    openWeeklyReportDetails(selectedWeek);
                }
            });
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            label = value == null ? "Submit Report" : value.toString();
            button.setText(label);
            int modelRow = table.convertRowIndexToModel(row);
            Object weekValue = table.getModel().getValueAt(modelRow, 0);
            currentWeekNumber = (weekValue instanceof Integer) ? (Integer) weekValue : -1;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            return label;
        }
    }
}
