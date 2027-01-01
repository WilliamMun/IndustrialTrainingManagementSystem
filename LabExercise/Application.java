
/**
 * Entity class- Application
 * @author Mun William
 * @version 311226
 */
public class Application
{
    // instance variables 
    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_APPROVED = "Approved";
    public static final String STATUS_REJECTED = "Rejected";
    public static final String STATSUS_CANCELLED = "Cancelled";
    private String applicationId;
    private String appliedBy;
    private String opportunityId;
    private String status;
    private String reviewedBy;

    /**
     * Parameterized Constructor for objects of class Application
     */
    public Application(String applicationId, String appliedBy, String opportunityId, String status, String reviewedBy)
    {
        if(applicationId != null && appliedBy != null && opportunityId != null && status != null && reviewedBy != null){
            this.applicationId = applicationId;
            this.appliedBy = appliedBy;
            this.opportunityId = opportunityId;
            
            if (!STATUS_PENDING.equals(status) && !STATUS_APPROVED.equals(status) && !STATUS_REJECTED.equals(status)) {
                throw new IllegalArgumentException("Invalid placement status");
            }
            this.status = status;
            this.reviewedBy = reviewedBy;
        } else {
            throw new IllegalArgumentException("Application data cannot be blank.");
        }
    }
    
    /**
     * Parameterized Constructor for objects of class Application
     */
    public Application(String applicationId, String appliedBy, String opportunityId)
    {
        if(applicationId != null && appliedBy != null && opportunityId != null){
            this.applicationId = applicationId;
            this.appliedBy = appliedBy;
            this.opportunityId = opportunityId;
            this.status = "Pending";
            this.reviewedBy = "";
        } else {
            throw new IllegalArgumentException("Application data cannot be blank.");
        }
    }
    
    /**
     * Getter method for applicationId
     * 
     * @return  applicationId
     */
    public String getApplicationId() {
        return applicationId;
    }
    
    /**
     * Getter method for appliedBy 
     * 
     * @return appliedBy
     */
    public String getAppliedBy() {
        return appliedBy;
    }
    
    /**
     * Getter method for opportunityId 
     * 
     * @return opportunityId
     */
    public String getOpportunityId() {
        return opportunityId;
    }
    
    /**
     * Getter method for status
     * 
     * @return status
     */
    public String getStatus() {
        return status;
    }     
    
    /**
     * Setter method for status
     * 
     * @param   status   new status to pass in
     */
    public void setStatus(String status) {
        if (!STATUS_PENDING.equals(status) && !STATUS_APPROVED.equals(status) && !STATUS_REJECTED.equals(status)) {
            throw new IllegalArgumentException("Invalid placement status");
        }
        this.status = status;
    }
    
    /**
     * Getter method for reviewedBy
     * 
     * @return   status   reviwedBy
     */
    public String getReviewedBy() {
        return reviewedBy;
    }
    
    /**
     * Setter method for reviewedBy
     * 
     * @param   reviewedBy   new reviewedBy to pass in
     */
    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }
}