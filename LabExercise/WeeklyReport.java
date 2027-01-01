
/**
 * Entity Class- WeeklyReport
 * @author Mun William
 * @version 020127
 */
public class WeeklyReport
{
    // instance variables 
    public static final String REVIEW_STATUS_PENDING = "Pending";
    public static final String REVIEW_STATUS_REVISION_REQUIRED = "Revision Required";
    public static final String REVIEW_STATUS_APPROVED = "Approved"; 
    private String reportId;
    private int weekNo;
    private String submittedBy;
    private String placementId;
    private String reportContent;
    private String reviewStatus;
    private String feedback;

    /**
     * Constructor for objects of class WeeklyReport
     */
    public WeeklyReport(String reportId, int weekNo, String submittedBy, String placementId, String reportContent, String reviewStatus, String feedback)
    {
        // Argument null / state checking
        if (reportId == null || reportId.trim().isEmpty()) {
            throw new IllegalArgumentException("reportId cannot be null or empty");
        }
        if (weekNo <= 0) {
            throw new IllegalArgumentException("weekNo must be greater than 0");
        }
        if (submittedBy == null || submittedBy.trim().isEmpty()) {
            throw new IllegalArgumentException("submittedBy cannot be null or empty");
        }
        if (placementId == null || placementId.trim().isEmpty()) {
            throw new IllegalArgumentException("placementId cannot be null or empty");
        }
        if (reportContent == null || reportContent.trim().isEmpty()) {
            throw new IllegalArgumentException("reportContent cannot be null or empty");
        }
        if (reviewStatus == null || reviewStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("reviewStatus cannot be null or empty");
        }
        
        if (!REVIEW_STATUS_PENDING.equals(reviewStatus) && !REVIEW_STATUS_APPROVED.equals(reviewStatus) && !REVIEW_STATUS_REVISION_REQUIRED.equals(reviewStatus)) {
            throw new IllegalArgumentException("Invalid placement status");
        }
        
        // initialise variables
        this.reportId = reportId.trim();
        this.weekNo = weekNo;
        this.submittedBy = submittedBy.trim();
        this.placementId = placementId.trim();
        this.reportContent = reportContent.trim();
        this.reviewStatus = reviewStatus.trim();
        this.feedback = feedback == null ? null : feedback.trim();
    }
    
    /**
     * Constructor for objects of class WeeklyReport
     */
    public WeeklyReport(String reportId, int weekNo, String submittedBy, String placementId, String reportContent)
    {
        // Argument null / state checking
        if (reportId == null || reportId.trim().isEmpty()) {
            throw new IllegalArgumentException("reportId cannot be null or empty");
        }
        if (weekNo <= 0) {
            throw new IllegalArgumentException("weekNo must be greater than 0");
        }
        if (submittedBy == null || submittedBy.trim().isEmpty()) {
            throw new IllegalArgumentException("submittedBy cannot be null or empty");
        }
        if (placementId == null || placementId.trim().isEmpty()) {
            throw new IllegalArgumentException("placementId cannot be null or empty");
        }
        if (reportContent == null || reportContent.trim().isEmpty()) {
            throw new IllegalArgumentException("reportContent cannot be null or empty");
        }
        
        // initialise variables
        this.reportId = reportId.trim();
        this.weekNo = weekNo;
        this.submittedBy = submittedBy.trim();
        this.placementId = placementId.trim();
        this.reportContent = reportContent.trim();
        this.reviewStatus = REVIEW_STATUS_PENDING;
        this.feedback = "";
    }
    
    /**
     * Getter method for reportId 
     */
    public String getReportId() {
        return reportId;
    }
    
    /**
     * Getter method for weekNo
     */
    public int getWeekNo() {
        return weekNo;
    }
    
    /**
     * Getter method for submittedBy
     */
    public String getSubmittedBy() {
        return submittedBy;
    }
    
    /**
     * Getter method for placementId
     */
    public String getPlacementId() {
        return placementId;
    }
    
    /**
     * Getter method for reportContent
     */
    public String getReportContent() {
        return reportContent;
    }
    
    /**
     * Setter method for reportContent
     */
    public void setReportContent(String reportContent) {
        this.reportContent = reportContent;
    }
    
    /**
     * Getter method for reviewStatus
     */
    public String getReviewStatus() {
        return reviewStatus;
    }
    
    /**
     * Setter method for reviewStatus
     */
    public void setReviewStatus(String reviewStatus) {
        if (!REVIEW_STATUS_PENDING.equals(reviewStatus) && !REVIEW_STATUS_APPROVED.equals(reviewStatus) && !REVIEW_STATUS_REVISION_REQUIRED.equals(reviewStatus)) {
            throw new IllegalArgumentException("Invalid placement status");
        }
        this.reviewStatus = reviewStatus;
    }
    
    /** 
     * Getter method for feedback
     */
    public String getFeedback() {
        return feedback;
    }
    
    /**
     * Setter method for feedback
     */
    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
}