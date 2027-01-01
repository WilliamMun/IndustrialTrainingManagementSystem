import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;
/**
 * Control Class- Stores the collections of available opportunities
 * @author Mun William
 * @version 311226
 */
public class OpportunityRepository
{
    // instance variables 
    private List<Opportunity> opportunities;

    /**
     * Default Constructor for objects of class OpportunityRepository
     */
    public OpportunityRepository()
    {
        // initialise instance variables
        this.opportunities = new ArrayList<>(); 
    }
    
    /**
     * Parameterized constructor for objects of class OpportunityRepository
     */
    public OpportunityRepository(List<Opportunity> existing)
    {
        this.opportunities = new ArrayList<>();
        addBatchAtomically(existing);
    }
    
    /**
     * Getter method of opportunities
     *
     * @return    An unmodifiable list of opportunities which are active
     */
    public List<Opportunity> getActiveOpportunities()
    {
        List<Opportunity> activeOpportunities = new ArrayList<>();
        
        for (Opportunity opp : opportunities) {
            if (opp != null && !opp.isDeleted()) {
                activeOpportunities.add(opp);
            }
        }
        
        return Collections.unmodifiableList(activeOpportunities);
    }
    
    /**
     * Get Opportunity object based on ID
     */
    public Opportunity findOpportunityById(String opportunityId)
    {
        Opportunity opp = findByIdInternal(opportunityId);
        
        if(opp == null || opp.isDeleted()){
            return null;
        }
        
        return opp; 
    }
    
    /**
     * Private helper function to add a new list of opportunities into current list
     * 
     * @param   batch  A list of Opportunity object
     */
    private void addBatchAtomically(List<Opportunity> batch){
        // Argument null check
        if (batch == null) {
            throw new IllegalArgumentException("Opportunity list cannot be null.");
        }
        
        // Check duplicate list elements
        List<Opportunity> validated = new ArrayList<>(batch.size());
        Set<String> seenIds = new HashSet<>();
        for (Opportunity opp : batch) {
            validateOpportunity(opp);
            String id = opp.getOpportunityId();
            if (!seenIds.add(id)) {
                throw new IllegalArgumentException("Duplicate opportunity ID in input list: " + id);
            }
            validated.add(opp);
        }
        
        // Add new list into the current list
        opportunities.addAll(validated);
    }
    
    /**
     * Private helper function to validate the opportunities list 
     * 
     * @param   opp   Opportunity instance to be validated 
     */
    private void validateOpportunity(Opportunity opp)
    {
        if(opp == null || opp.getOpportunityId() == null || opp.getOpportunityId().trim().isEmpty()){
            throw new IllegalArgumentException("Invalid opportunity.");
        }
        
        if (findByIdInternal(opp.getOpportunityId()) != null) {
            throw new IllegalArgumentException("Duplicate opportunity ID: " + opp.getOpportunityId());
        }
    }
    
    /** 
     * Private helper function to find opportunity by its id inside the class
     * 
     * @param   opportunityId   Id to be found 
     * @return  the Opportunity object
     */
    private Opportunity findByIdInternal(String opportunityId)
    {
        if (opportunityId == null || opportunityId.trim().isEmpty()) {
            return null;
        }
        
        for (Opportunity opp : opportunities) {
            if (opp != null && opportunityId.trim().equals(opp.getOpportunityId().trim())) {
                return opp;
            }
        }
        
        return null;
    }
}