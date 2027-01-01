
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

    /**
     * Getter method for opportunityId
     *
     * @return   opportunity ID
     */
    public String getOpportunityId() 
    {
        return opportunityId;
    }

    /**
     * Getter method for companyId
     *
     * @return   company ID
     */
    public String getCompanyId() {
        return companyId;
    }

    /**
     * Setter method for companyId
     *
     * @param   companyId  New company ID to pass in
     */
    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    /**
     * Getter method for position
     * 
     * @return   position  
     */
    public String getPosition() {
        return position;
    }
    
    /**
     * Setter method for position
     * 
     * @param  position  New position to pass in
     */
    public void setPosition(String position) {
        this.position = position;
    }

    /**
     * Getter method for capacity 
     * 
     * @return   capacity 
     */
    public int getCapacity() {
        return capacity;
    }
    
    /**
     * Setter method for capacity 
     * 
     * @param   capacity  new capacity to pass in
     */
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
    
    /**
     * Getter method for approvedCount 
     * 
     * @return  approvedCount 
     */
    public int getApprovedCount() {
        return approvedCount;
    }
    
    /**
     * Increment the approvedCount by 1
     */
    public void incrementApprovedCount() {
        if(approvedCount < capacity){
            this.approvedCount += 1;
        } else {
            throw new IllegalArgumentException("Opportunity capacity is full.");
        }
    }
    
    /**
     * Decrement the approvedCount by 1
     */
    public void decrementApprovedCount() {
        if(approvedCount > 0){
            this.approvedCount -= 1;
        } else {
            throw new IllegalArgumentException("Opportunity is still empty.");
        }
    }
    
    /**
     * Getter method for createdBy 
     * 
     * @return  createdBy
     */
    public String getCreatedBy() {
        return createdBy;
    }  
    
    /** 
     * Getter method for isDeleted 
     * 
     * @return   isDeleted
     */
    public boolean isDeleted() {
        return isDeleted;
    }
    
    /**
     * Setter method for isDeleted
     * 
     * @param  deleted   New boolean to pass in
     */
    public void setDeleted(boolean deleted) {
        this.isDeleted = deleted;
    }
}