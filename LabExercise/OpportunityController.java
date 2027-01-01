import java.util.List;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Collections;
/**
 * Control Class- Coordinates action related to opportunity
 * @author Mun William
 * @version 311226
 */
public class OpportunityController
{
    // instance variables 
    private OpportunityRepository opportunityRepo;
    private CompanyRepository companyRepo;

    /**
     * Constructor for objects of class OpportunityController
     */
    public OpportunityController(OpportunityRepository op, CompanyRepository comp)
    {
        // Argument null checking 
        if(op == null || comp == null){
            throw new IllegalArgumentException("Invalid repository pointing.");
        }
        
        // initialise instance variables
        this.opportunityRepo = op;
        this.companyRepo = comp;
    }

    /**
     * Query and return all opportunities available in repository
     *
     * @return    List of opportunities
     */
    public List<Opportunity> getAllOpportunities()
    {
        return opportunityRepo.getActiveOpportunities(); 
    }
    
    /**
     * Filter the opportunities list by keyword 
     */
    public List<Opportunity> filterOpportunities(String keyword){
        List<Opportunity> all = opportunityRepo.getActiveOpportunities();
        
        // Argument null check
        if (isBlank(keyword)) {
            return all;
        }
        
        // Process received argument to be usable
        String filter = keyword.trim().toLowerCase(Locale.ROOT);
        
        // Search the related opportunities and stores into a new array list
        List<Opportunity> matched = new ArrayList<>();
        
        for (Opportunity opp : all) {
            if (opp == null) {
                continue;
            }
            
            String company = safeLower(getCompanyName(opp.getOpportunityId()));
            String position = safeLower(opp.getPosition());
            
            if (company.contains(filter) || position.contains(filter)) {
                matched.add(opp);
            }
        }
        return Collections.unmodifiableList(matched);
    }
    
    /**
     * Get companyName who created/owned the opportunity 
     * 
     * @param   opportunityId   Opportunity to be found its company 
     */
    public String getCompanyName(String opportunityId)
    {
        Opportunity opp = opportunityRepo.findOpportunityById(opportunityId);
        if(opp == null){
            throw new IllegalArgumentException("Opportunity not found.");
        }
        
        Company comp = companyRepo.findCompanyById(opp.getCompanyId());
        if(comp == null){
            throw new IllegalArgumentException("Company not found.");
        }
        
        return comp.getCompanyName();
    }
    
    /**
     * Get the opportunity remaining slots
     */
    public int getRemainingSlots(String opportunityId){
        Opportunity opp = opportunityRepo.findOpportunityById(opportunityId);
        
        if(opp == null){
            return 0;
        }
        
        return(opp.getCapacity() - opp.getApprovedCount()); 
    }
    
    /**
     * Get Opportunity object by its id
     * 
     * @param   opportunityId   OpportunityId to be found its object
     * @return  Opportunity 
     */
    public Opportunity getOpportunityById(String opportunityId)
    {
        return opportunityRepo.findOpportunityById(opportunityId);
    }
    
    /**
     * Private Helper Function- Check whether argument is blank 
     * 
     * @param   value  String to be checked
     */
    private boolean isBlank(String value){
        return value == null || value.trim().isEmpty();
    }
    
    /**
     * Private Helper Functin- Convert the string to all lowercase with conditional checking
     */
    private String safeLower(String text) {
        return text == null ? "" : text.toLowerCase(Locale.ROOT);
    }
}