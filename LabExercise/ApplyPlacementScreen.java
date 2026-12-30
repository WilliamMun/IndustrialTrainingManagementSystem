import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.*;
/**
 * Boundary Class- View selected opportunity screen and apply the opportunity
 * @author Mun William
 * @version 301226
 */
public class ApplyPlacementScreen extends JFrame
{
    private final String opportunityId;
    private final String studentId;
    private final OpportunityController oppControl;
    private final PlacementController placeControl;
    private final JLabel idValueLabel;
    private final JLabel companyNameValueLabel;
    private final JLabel positionValueLabel;
    private final JLabel capacityValueLabel;
    private final JLabel remainingValueLabel;
    private final JLabel statusValueLabel;
    private JButton applyButton;

    /**
     * Constructor for objects of class ApplyPlacementScreen
     */
    public ApplyPlacementScreen(String studentId, String opportunityId, OpportunityController op, PlacementController pl)
    {
        // Argument null check
        if(studentId == null || studentId.trim().isEmpty()){
            throw new IllegalArgumentException("Student ID cannot be null or blank.");
        }
        
        if(opportunityId == null){
            throw new IllegalArgumentException("Selected opportunity ID is null. Please try again!");
        }
        
        if(op == null || pl == null){
            throw new IllegalArgumentException("Controller not defined.");
        }
        
        // Initialise instance variables
        this.opportunityId = opportunityId;
        this.studentId = studentId;
        this.oppControl = op;
        this.placeControl = pl;
        
        // Creating GUI 
        
            // Setup Jframe Window
            setTitle("Opportunity Details");
            setSize(1280, 720);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLocationRelativeTo(null);
            
                // Setup Center Panel
                // Setup Empty Display Text Field
                idValueLabel = new JLabel();
                companyNameValueLabel = new JLabel();
                positionValueLabel = new JLabel();
                capacityValueLabel = new JLabel();
                remainingValueLabel = new JLabel();
                statusValueLabel = new JLabel();
                
                JPanel detailsPanel = new JPanel(new GridLayout(6, 2, 10, 8));
                detailsPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
                detailsPanel.add(new JLabel("Opportunity ID:"));
                detailsPanel.add(idValueLabel);
                detailsPanel.add(new JLabel("Company:"));
                detailsPanel.add(companyNameValueLabel);
                detailsPanel.add(new JLabel("Position:"));
                detailsPanel.add(positionValueLabel);
                detailsPanel.add(new JLabel("Capacity:"));
                detailsPanel.add(capacityValueLabel);
                detailsPanel.add(new JLabel("Remaining Slots:"));
                detailsPanel.add(remainingValueLabel);
                detailsPanel.add(new JLabel("Status:"));
                detailsPanel.add(statusValueLabel);
                
                // Setup Button
                applyButton = new JButton("Apply");
                applyButton.setEnabled(false);
                applyButton.addActionListener(e -> handleApplyPlacement());
                JButton closeButton = new JButton("Close");
                closeButton.addActionListener(e -> dispose());
                
                // Setup Button Panel
                JPanel buttonPanel = new JPanel();
                buttonPanel.add(applyButton);
                buttonPanel.add(closeButton);
                
            add(detailsPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Display Opportunity Details Method
     */
    public void displayOpportunityDetails()
    {
        // Get the Opportunity instance selected by user
        Opportunity opp = opportunityController.getOpportunityById(opportunityID);
        
        // Error handling 
        if (opp == null) {
            idValueLabel.setText(opportunityID);
            companyValueLabel.setText("Not Found");
            positionValueLabel.setText("N/A");
            capacityValueLabel.setText("0");
            remainingValueLabel.setText("0");
            statusValueLabel.setText("Unavailable");
            applyButton.setText("Unavailable");
            applyButton.setEnabled(false);
            return;
        }
        
        // Get remaining slots, evaluate opportunity status
        int remaining = opportunityController.getRemainingSlots(opportunityID);
        String status = remaining > 0 ? "Open" : "Closed";
        
        // Normal Flow of Data Retrieval 
        idValueLabel.setText(opp.getOpportunityId());
        companyNameValueLabel.setText(opp.getCompanyName());
        positionValueLabel.setText(opp.getPosition());
        capacityValueLabel.setText(String.valueOf(opp.getCapacity()));
        remainingValueLabel.setText(String.valueOf(remaining));
        statusValueLabel.setText(status);
        applyButton.setEnabled(true);
    }
    
    /**
     * Apply Placement 
     */
    public void handleApplyPlacement() {
        // Execute apply process
        boolean success = placeControl.applyForPlacement(studentId, opportunityId);
        
        // Handle output
        if (success) {
            JOptionPane.showMessageDialog(this, "Application submitted for this opportunity. Your application will be processed in three(3) to five(5) business days.");
            displayOpportunityDetails();
            applyButton.setEnabled(false);
            applyButton.setText("Applied");
        } else {
            JOptionPane.showMessageDialog(this, "Unable to apply this opportunity. Please try again.");
        }
    }
}