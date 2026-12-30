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

    /**
     * Constructor for objects of class OpportunityController
     */
    public OpportunityController(OpportunityRepository op)
    {
        // initialise instance variables
        this.opportunityRepo = op;
    }

    /**
     * Query and return all opportunities available in repository
     *
     * @return    List of opportunities
     */
    public List<Opportunity> getAllOpportunities()
    {
        opportunityRepo.getOpportunities(); 
    }
    
    /**
     * Filter the opportunities list by keyword 
     */
    public List<Opportunity> filterOpportunities(String keyword){
        List<Opportunity> all = opportunityRepo.getOpportunities();
        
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
            
            String company = safeLower(opp.getCompanyName());
            String position = safeLower(opp.getPosition());
            
            if (company.contains(filter) || position.contains(filter)) {
                matched.add(opp);
            }
        }
        return Collections.unmodifiableList(matched);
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
     * Private Helper Function- Check whether argument is blank 
     * 
     * @param   value  String to be checked
     */
    private boolean isBlank(String value){
        return value == null || value.trim().isEmpty();
    }
}