import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

/** 
 *boundary class to view pending applications list for coordinator
 */

public class ApproveApplicationScreen extends JFrame{
    private final String coordinatorId;
    private final OpportunityController oppControl;
    private final PlacementController placeControl;
    private final DefaultTableModel tableModel;
    private final JTable applicationDisplayTable;
    
    public ApproveApplicationScreen(String coordinatorId, OpportunityController op, PlacementController pl){
        if (coordinatorId == null || coordinatorId.trim().isEmpty()){
            throw new IllegalArgumentException("Coordinator ID cannot be null or blank.");
        }
        
        if (op == null || pl == null){
            throw new IllegalArgumentException("Controller not defined.");
        }
        
        this.coordinatorId = coordinatorId.trim();
        this.oppControl = op;
        this.placeControl = pl;
        
        // setup jframe window
        setTitle("Pending Placement Applications");
        setSize(1280, 720);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // setup top panel 
        JPanel topPanel = new JPanel();
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> displayApplication());
        topPanel.add(new JLabel("Coordinator: " + this.coordinatorId));
        topPanel.add(refreshButton);
        
        // setup table
        String[] columns = {"Application ID", "Student ID", "Company", "Position", "Status", "Action"};
        tableModel = new DefaultTableModel(columns, 0){
            @Override
            public boolean isCellEditable(int row, int column){
                return column == 5;
            }
        };
        
        applicationDisplayTable = new JTable(tableModel) {
            @Override
            protected void paintComponent(Graphics g){
                super.paintComponent(g);
                if (getRowCount() == 0){
                    String message = "No Pending Applications.";
                    FontMetrics fm = g.getFontMetrics();
                    int x = Math.max(0, (getWidth() - fm.stringWidth(message)) / 2);
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g.setColor(Color.GRAY);
                    g.drawString(message, x, y);
                }
            }
        };
        
        applicationDisplayTable.setFillsViewportHeight(true);
        applicationDisplayTable.setRowHeight(30);
        applicationDisplayTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        applicationDisplayTable.getColumn("Action").setCellRenderer(new ButtonRenderer());
        applicationDisplayTable.getColumn("Action").setCellEditor(new ButtonEditor());

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(applicationDisplayTable), BorderLayout.CENTER);
    }
    
    /**
     * load and display all pending applications
     */
    
    public void displayApplication(){
        if (applicationDisplayTable.isEditing()){
            applicationDisplayTable.getCellEditor().cancelCellEditing();
        }
        
        tableModel.setRowCount(0);

        List<Application> pendingApps = placeControl.getUnapprovedApplications();
        if (pendingApps == null || pendingApps.isEmpty()){
            return;
        }
        
        for (Application app : pendingApps){
            if (app == null) { continue; }
            
            String oppId = app.getOpportunityId();
            Opportunity opp = oppControl.getOpportunityById(oppId);
            String companyName = opp != null ? oppControl.getCompanyName(oppId) : "Unknown";
            String position = opp != null ? opp.getPosition() : "N/A";

            tableModel.addRow(new Object[]{
                app.getApplicationId(),
                app.getAppliedBy(),
                companyName,
                position,
                app.getStatus(),
                "Review"
            });
        }
    }
    
    /**
     * open detail screen for the selected application
     */
    
    public void openApplicationDetails(String applicationId){
        ApproveApplicationDetailScreen detailScreen = new ApproveApplicationDetailScreen(coordinatorId, applicationId, oppControl, placeControl);

        detailScreen.addWindowListener(new WindowAdapter(){
            @Override
            public void windowClosed(WindowEvent e){
                displayApplication();
            }
        });
        
        detailScreen.displayApplicationDetails();
        detailScreen.setVisible(true);
    }
    
    private static class ButtonRenderer extends JButton implements TableCellRenderer{
        public ButtonRenderer(){
            setOpaque(true);
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
            setText(value == null ? "Review" : value.toString());
            setForeground(UIManager.getColor("Button.foreground"));
            setBackground(UIManager.getColor("Button.background"));
            return this;
        }
    }
    
    private class ButtonEditor extends AbstractCellEditor implements TableCellEditor{
        private final JButton button;
        private String label = "Review";
        private String currentApplicationId = "";

        public ButtonEditor(){
            button = new JButton();
            button.addActionListener(e ->{
                String selectedId = currentApplicationId;
                fireEditingStopped();
                if (!selectedId.isEmpty()){
                    openApplicationDetails(selectedId);
                }
            });
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column){
            label = value == null ? "Review" : value.toString();
            button.setText(label);
            int modelRow = table.convertRowIndexToModel(row);
            Object idValue = table.getModel().getValueAt(modelRow, 0);
            currentApplicationId = idValue == null ? "" : idValue.toString();
            return button;
        }
        
        @Override
        public Object getCellEditorValue(){
            return label;
        }
    }
}