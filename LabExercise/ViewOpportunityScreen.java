import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
/**
 * Boundary Class- View available opportunities list screen 
 * @author Mun William
 * @version 291226
 */
public class ViewOpportunityScreen extends JFrame
{
    private final String studentId; 
    private final OpportunityController oppControl; 
    private final PlacementController placeControl;
    private final DefaultTableModel tableModel;
    private final JTextField searchField;
    private final JTable opportunityDisplayTable; 

    /**
     * Constructor for objects of class ViewOpportunityScreen
     * 
     * @param  studentId  Student ID input from student (user)
     * @param  op OpportunityController instance
     * @throws IllegalArgumentException 
     */
    public ViewOpportunityScreen(String studentId, OpportunityController op, PlacementController pl)
    {
        // Argument null check
        if(studentId == null || studentId.trim().isEmpty()){
            throw new IllegalArgumentException("Student ID cannot be null or blank.");
        }
        
        if(op == null || pl == null){
            throw new IllegalArgumentException("Controller not defined.");
        }
        
        // Variable instantiation
        this.studentId = studentId.trim();
        this.oppControl = op; 
        this.placeControl = pl; 
        
        // Creating GUI 
        
            // Setup JFrame Window
            setTitle("Available Opportunities to Apply");
            setSize(1280, 720);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLocationRelativeTo(null);
        
                // Setup Top Panel and respective action listener 
                JPanel topPanel = new JPanel();
                searchField = new JTextField(30){
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        if (getText().isEmpty()) {
                            String placeholder = "Search by company name, or position";
                            
                            Insets insets = getInsets();
                            FontMetrics fm = g.getFontMetrics();
                            int x = insets.left;
                            int y = insets.top + (getHeight() - insets.top - insets.bottom - fm.getHeight()) / 2 + fm.getAscent();
                            Color oldColor = g.getColor();
                            g.setColor(Color.GRAY);
                            g.drawString(placeholder, x, y);
                            g.setColor(oldColor);
                        }
                    }
                };
                JButton searchButton = new JButton("Search");
                searchButton.addActionListener(e -> handleSearchOpportunities());
                JButton showAllButton = new JButton("Show All");
                showAllButton.addActionListener(e -> {
                    searchField.setText("");
                    displayOpportunities();
                });
                topPanel.add(new JLabel("Filter: "));
                topPanel.add(searchField);
                topPanel.add(searchButton);
                topPanel.add(showAllButton);
                
                // Setup Center Panel 
                    // Setup Table Format
                    String[] columns = {"ID", "Company", "Position", "Capacity", "Remaining", "Status", "Action"};
                    tableModel = new DefaultTableModel(columns, 0){
                        @Override
                        public boolean isCellEditable(int row, int column){
                            return column == 6; 
                        }
                    };
                opportunityDisplayTable = new JTable(tableModel){
                    @Override
                    protected void paintComponent(Graphics g){
                        super.paintComponent(g);
                        if(getRowCount() == 0){
                            String message = "No Available Opportunities.";
                            FontMetrics fm = g.getFontMetrics();
                            int x = Math.max(0, (getWidth() - fm.stringWidth(message)) / 2);
                            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                            g.setColor(Color.GRAY);
                            g.drawString(message, x, y);
                        }
                    }
                };
                opportunityDisplayTable.setFillsViewportHeight(true);
                opportunityDisplayTable.setRowHeight(30);
                opportunityDisplayTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
                opportunityDisplayTable.getColumn("Action").setCellRenderer(new ButtonRenderer());
                opportunityDisplayTable.getColumn("Action").setCellEditor(new ButtonEditor());
                opportunityDisplayTable.removeColumn(opportunityDisplayTable.getColumn("ID"));
            
            add(topPanel, BorderLayout.NORTH);
            add(new JScrollPane(opportunityDisplayTable), BorderLayout.CENTER);
    }

    /**
     * Display Opportunity List By Default (Without Parameter, Display All Available Opportunities Created by All)
     */
    public void displayOpportunities()
    {
        displayOpportunities(oppControl.getAllOpportunities());
    }
    
    /**
     * Search Opportunity
     */
    public void handleSearchOpportunities()
    {
        // Get filter keyword
        String keyword = searchField.getText().trim();
        
        // Check whether keyword is empty, if empty, return full list 
        if(keyword.isEmpty()){
            displayOpportunities();
            return; 
        }
        
        // Return opportunity list accordingly 
        displayOpportunities(oppControl.filterOpportunities(keyword));
    }
    
    /**
     * Open New Window for Viewing its Details 
     * 
     * @param  opportunityId  Selected opportunityId is passed in 
     */
    public void openOpportunityDetails(String opportunityId)
    {
        ApplyPlacementScreen applyScreen = new ApplyPlacementScreen(studentId, opportunityId, oppControl, placeControl);
        // To allow data update after student apply for placement (if any)
        applyScreen.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                handleSearchOpportunities();
            }
        });
        
        applyScreen.displayOpportunityDetails();
        applyScreen.setVisible(true);
    }
    
    /**
     * A Helper Function to Populate the Opportunity List Table 
     *
     * @param  opportunities  A list of opportunities want to be populated inside the table
     */
    private void displayOpportunities(List<Opportunity> opportunities)
    {
        // Check whether is table cell still in editing mode, if yes, cancel it
        if(opportunityDisplayTable.isEditing()){
            opportunityDisplayTable.getCellEditor().cancelCellEditing();
        }
        
        // Clear all existing table rows 
        tableModel.setRowCount(0);
        
        if(opportunities == null || opportunities.isEmpty()){
            return; 
        }
        
        for(Opportunity opp : opportunities){
            if(opp == null) { continue; }
            int remaining = oppControl.getRemainingSlots(opp.getOpportunityId());
            String status = remaining > 0 ? "Open" : "Closed";
            tableModel.addRow(new Object[]{opp.getOpportunityId(), oppControl.getCompanyName(opp.getOpportunityId()), opp.getPosition(), opp.getCapacity(), remaining, status, "View"});
        }
    }
    
    /**
     * A Class To Render Button Inside DefaultTableModel, Setup Button's Visual Appearance
     */
    private static class ButtonRenderer extends JButton implements TableCellRenderer
    {
        /**
         * Constructor for button renderer 
         */
        public ButtonRenderer(){
            setOpaque(true);
        }
        
        /**
         * Function to setup the button appearance, call by Java Swing whenever needed
         *
         * @param  table  
         * @param  value
         * @param  isSelected
         * @param  hasFocus
         * @param  row
         * @param  column
         */
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
            // Set text inside button 
            setText(value == null ? "View" : value.toString());
            
            setForeground(UIManager.getColor("Button.foreground"));
            setBackground(UIManager.getColor("Button.background"));
            return this;
        }
    }
    
    /**
     * A Class To Setup Rendered Button Interactivity
     */
    private class ButtonEditor extends AbstractCellEditor implements TableCellEditor
    {
        private final JButton button;
        private String label = "View";
        private String currentOpportunityId = "";
        
        /**
         * Constructor for button editor
         */
        public ButtonEditor() {
            button = new JButton();
            button.addActionListener(e -> {
                String selectedId = currentOpportunityId;
                fireEditingStopped();
                if (!selectedId.isEmpty()) {
                    openOpportunityDetails(selectedId);
                }
            });
        }
        
        /**
         * Function to setup button interactivity, call by Java Swing whenever needed
         * 
         * @param  table
         * @param  value
         * @param  isSelected
         * @param  row
         * @param  column
         */
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            // Setup button labelling
            label = value == null ? "View" : value.toString();
            button.setText(label);
            
            int modelRow = table.convertRowIndexToModel(row);
            Object idValue = table.getModel().getValueAt(modelRow, 0);
            currentOpportunityId = idValue == null ? "" : idValue.toString();
            return button;
        }
        
        /**
         * Function to render back the button in JTable
         */
        @Override
        public Object getCellEditorValue() {
            return label;
        }
    }
}