import java.time.LocalDate;
/**
 * Entity Class- Placement
 * @author Mun William
 * @version 311226
 */
public class Placement
{
    // instance variables 
    public static final String STATUS_ACTIVE = "Active";
    public static final String STATUS_ENDED = "Ended";
    public static final String STATUS_WAITING = "Waiting"; 
    private String placementId;
    private String studentId;
    private String academicSupervisorId;
    private String companySupervisorId;
    private String opportunityId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private String evaluationId;
    
    /**
     * Constructor for objects of class Placement
     */
    public Placement(String placementId, String studentId, String academicSupervisorId, String companySupervisorId, String opportunityId, LocalDate startDate, LocalDate endDate, String status, String evaluationId) {

        if (placementId == null || placementId.trim().isEmpty()) {
            throw new IllegalArgumentException("placementId cannot be null or empty");
        }
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("studentId cannot be null or empty");
        }
        if (academicSupervisorId == null || academicSupervisorId.trim().isEmpty()) {
            throw new IllegalArgumentException("academicSupervisorId cannot be null or empty");
        }
        if (companySupervisorId == null || companySupervisorId.trim().isEmpty()) {
            throw new IllegalArgumentException("companySupervisorId cannot be null or empty");
        }
        if (opportunityId == null || opportunityId.trim().isEmpty()) {
            throw new IllegalArgumentException("opportunityId cannot be null or empty");
        }
        if (startDate == null) {
            throw new IllegalArgumentException("startDate cannot be null");
        }
        if (endDate == null) {
            throw new IllegalArgumentException("endDate cannot be null");
        }
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("status cannot be null or empty");
        }

        if (!STATUS_ACTIVE.equals(status) && !STATUS_ENDED.equals(status) && !STATUS_WAITING.equals(status)) {
            throw new IllegalArgumentException("Invalid placement status");
        }

        this.placementId = placementId;
        this.studentId = studentId;
        this.academicSupervisorId = academicSupervisorId;
        this.companySupervisorId = companySupervisorId;
        this.opportunityId = opportunityId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.evaluationId = evaluationId;
    }
    
    /**
     * Constructor for objects of class Placement
     */
    public Placement(String placementId, String studentId, String academicSupervisorId, String opportunityId, LocalDate startDate, LocalDate endDate) {

        if (placementId == null || placementId.trim().isEmpty()) {
            throw new IllegalArgumentException("placementId cannot be null or empty");
        }
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("studentId cannot be null or empty");
        }
        if (academicSupervisorId == null || academicSupervisorId.trim().isEmpty()) {
            throw new IllegalArgumentException("academicSupervisorId cannot be null or empty");
        }
        if (opportunityId == null || opportunityId.trim().isEmpty()) {
            throw new IllegalArgumentException("opportunityId cannot be null or empty");
        }
        if (startDate == null) {
            throw new IllegalArgumentException("startDate cannot be null");
        }
        if (endDate == null) {
            throw new IllegalArgumentException("endDate cannot be null");
        }
        
        this.placementId = placementId;
        this.studentId = studentId;
        this.academicSupervisorId = academicSupervisorId;
        this.companySupervisorId = "";
        this.opportunityId = opportunityId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = STATUS_WAITING;
        this.evaluationId = "";
    }
    
    public String getPlacementId() {
        return placementId;
    }

    public void setPlacementId(String placementId) {
        this.placementId = placementId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getAcademicSupervisorId() {
        return academicSupervisorId;
    }

    public void setAcademicSupervisorId(String academicSupervisorId) {
        this.academicSupervisorId = academicSupervisorId;
    }

    public String getCompanySupervisorId() {
        return companySupervisorId;
    }

    public void setCompanySupervisorId(String companySupervisorId) {
        this.companySupervisorId = companySupervisorId;
    }

    public String getOpportunityId() {
        return opportunityId;
    }

    public void setOpportunityId(String opportunityId) {
        this.opportunityId = opportunityId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        validateDateRange(startDate, this.endDate);
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        validateDateRange(this.startDate, endDate);
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (!STATUS_ACTIVE.equals(status) && !STATUS_ENDED.equals(status) && !STATUS_WAITING.equals(status)) {
            throw new IllegalArgumentException("Invalid placement status");
        }
        
        this.status = status;
    }

    public String getEvaluationId() {
        return evaluationId;
    }

    public void setEvaluationId(String evaluationId) {
        this.evaluationId = evaluationId;
    }
    
    private static void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            throw new IllegalArgumentException("startDate cannot be null");
        }
        if (endDate == null) {
            throw new IllegalArgumentException("endDate cannot be null");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("endDate cannot be before startDate");
        }
    }

}