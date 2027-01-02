import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;

/**
 * boundary class to view selected application details and approve or reject
 */
public class ApproveApplicationDetailScreen extends JFrame
{
    private final String coordinatorId;
    private final String applicationId;
    private final OpportunityController oppControl;
    private final PlacementController placeControl;

    private final JLabel appIdValueLabel;
    private final JLabel studentIdValueLabel;
    private final JLabel oppIdValueLabel;
    private final JLabel companyValueLabel;
    private final JLabel positionValueLabel;
    private final JLabel remainingValueLabel;
    private final JLabel statusValueLabel;
    private final JLabel reviewedByValueLabel;
    private final JTextField supervisorIdField;
    private final JTextField startDateField;
    private final JTextField endDateField;

    private final JButton approveButton;
    private final JButton rejectButton;

    public ApproveApplicationDetailScreen(String coordinatorId, String applicationId, OpportunityController op, PlacementController pl) {
        if (coordinatorId == null || coordinatorId.trim().isEmpty()) {
            throw new IllegalArgumentException("Coordinator ID cannot be null or blank.");
        }
        
        if (applicationId == null || applicationId.trim().isEmpty()) {
            throw new IllegalArgumentException("Application ID cannot be null or blank.");
        }
        
        if (op == null || pl == null) {
            throw new IllegalArgumentException("Controller not defined.");
        }

        this.coordinatorId = coordinatorId.trim();
        this.applicationId = applicationId.trim();
        this.oppControl = op;
        this.placeControl = pl;

        // setup JFrame Window
        setTitle("Application Details");
        setSize(1280, 720);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // details Panel
        appIdValueLabel = new JLabel();
        studentIdValueLabel = new JLabel();
        oppIdValueLabel = new JLabel();
        companyValueLabel = new JLabel();
        positionValueLabel = new JLabel();
        remainingValueLabel = new JLabel();
        statusValueLabel = new JLabel();
        reviewedByValueLabel = new JLabel();
        supervisorIdField = new JTextField();
        startDateField = new JTextField(LocalDate.now().toString());
        endDateField = new JTextField(LocalDate.now().plusMonths(3).toString());

        JPanel detailsPanel = new JPanel(new GridLayout(11, 2, 10, 8));
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        detailsPanel.add(new JLabel("Application ID:"));
        detailsPanel.add(appIdValueLabel);
        detailsPanel.add(new JLabel("Student ID:"));
        detailsPanel.add(studentIdValueLabel);
        detailsPanel.add(new JLabel("Opportunity ID:"));
        detailsPanel.add(oppIdValueLabel);
        detailsPanel.add(new JLabel("Company:"));
        detailsPanel.add(companyValueLabel);
        detailsPanel.add(new JLabel("Position:"));
        detailsPanel.add(positionValueLabel);
        detailsPanel.add(new JLabel("Remaining Slots:"));
        detailsPanel.add(remainingValueLabel);
        detailsPanel.add(new JLabel("Status:"));
        detailsPanel.add(statusValueLabel);
        detailsPanel.add(new JLabel("Reviewed By:"));
        detailsPanel.add(reviewedByValueLabel);
        detailsPanel.add(new JLabel("Academic Supervisor ID:"));
        detailsPanel.add(supervisorIdField);
        detailsPanel.add(new JLabel("Start Date (YYYY-MM-DD):"));
        detailsPanel.add(startDateField);
        detailsPanel.add(new JLabel("End Date (YYYY-MM-DD):"));
        detailsPanel.add(endDateField);

        // buttons Panel
        approveButton = new JButton("Approve");
        approveButton.setEnabled(false);
        approveButton.addActionListener(e -> submitApproveRequest());

        rejectButton = new JButton("Reject");
        rejectButton.setEnabled(false);
        rejectButton.addActionListener(e -> submitRejectRequest());

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(closeButton);

        add(detailsPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * fetch and display selected application details
     */
    public void displayApplicationDetails()
    {
        try {
            Application app = placeControl.getApplication(applicationId);
            String oppId = app.getOpportunityId();
            Opportunity opp = oppControl.getOpportunityById(oppId);

            appIdValueLabel.setText(app.getApplicationId());
            studentIdValueLabel.setText(app.getAppliedBy());
            oppIdValueLabel.setText(oppId);
            companyValueLabel.setText(opp != null ? oppControl.getCompanyName(oppId) : "Not Found");
            positionValueLabel.setText(opp != null ? opp.getPosition() : "N/A");
            remainingValueLabel.setText(opp != null ? String.valueOf(oppControl.getRemainingSlots(oppId)) : "0");
            statusValueLabel.setText(app.getStatus());
            reviewedByValueLabel.setText(app.getReviewedBy().isEmpty() ? "-" : app.getReviewedBy());

            boolean isPending = Application.STATUS_PENDING.equals(app.getStatus());
            approveButton.setEnabled(isPending);
            rejectButton.setEnabled(isPending);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Loading Application", JOptionPane.ERROR_MESSAGE);
            approveButton.setEnabled(false);
            rejectButton.setEnabled(false);
        }
    }

    /**
     * handle approve button click
     */
    public void submitApproveRequest()
    {
        try {
            String supervisorId = supervisorIdField.getText().trim();
            if (supervisorId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Academic Supervisor ID cannot be empty.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            LocalDate startDate = LocalDate.parse(startDateField.getText().trim());
            LocalDate endDate = LocalDate.parse(endDateField.getText().trim());
            if (endDate.isBefore(startDate)) {
                JOptionPane.showMessageDialog(this, "End date cannot be before start date.", "Invalid Dates", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String result = placeControl.approveApplication(applicationId, coordinatorId, supervisorId, startDate, endDate);
            JOptionPane.showMessageDialog(this, result);
            displayApplicationDetails();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Please enter dates in YYYY-MM-DD format.", "Invalid Dates", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Approval Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * handle reject button click
     */
    public void submitRejectRequest()
    {
        try {
            String result = placeControl.rejectApplication(applicationId, coordinatorId);
            JOptionPane.showMessageDialog(this, result);
            displayApplicationDetails();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Rejection Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}