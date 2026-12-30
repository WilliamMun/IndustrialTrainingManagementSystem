
/**
 * Entity Class- Opportunity
 * @author Mun William
 * @version 311226
 */
public class Opportunity
{
    // instance variables 
    private String opportunityId;
    private String companyId;
    private String position;
    private int capacity;
    private int approvedCount;
    private String createdBy;
    private boolean isDeleted; 

    /**
     * Constructor for objects of class Opportunity
     */
    public Opportunity(String opportunityId, String companyId, String position, int capacity, int approvedCount, String createdBy)
    {
        // initialise instance variables
        if(opportunityId == null || companyId == null || position == null || createdBy == null){
            throw new IllegalArgumentException("Null opportunityId / companyId / position / createdBy");
        }
        this.opportunityId = opportunityId;
        this.companyId = companyId;
        this.position = position;
        this.capacity = capacity;
        this.approvedCount = approvedCount;
        this.createdBy = createdBy;
        this.isDeleted = false; 
    }

    // TO-DO: getOpportunities() - about isDeleted, companyName retrieval + Company class
    public String getOpportunityId() 
    {
        return opportunityId;
    }

    public void setOpportunityId(String opportunityId) 
    {
        this.opportunityId = opportunityId;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getApprovedCount() {
        return approvedCount;
    }

    public void incrementApprovedCount() {
        this.approvedCount += 1;
    }
    
    public void decrementApprovedCount() {
        this.approvedCount -= 1;
    }

    public String getCreatedBy() {
        return createdBy;
    }  
    
    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        this.isDeleted = deleted;
    }
}