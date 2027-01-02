import java.util.List;
import java.time.LocalDate;
/**
 * Control Class- Coordinates action related to Placement
 * @author Mun William
 * @version 311226
 */
public class PlacementController
{
    // instance variables
    private PlacementRepository placementRepo;
    private ApplicationRepository applicationRepo;
    private OpportunityRepository opportunityRepo;

    /**
     * Constructor for objects of class PlacementController
     */
    public PlacementController(PlacementRepository pl, ApplicationRepository app, OpportunityRepository op)
    {
        // Argument null checking
        if(pl == null || app == null || op == null){
            throw new IllegalArgumentException("Invalid repository pointing.");
        }
        
        // initialise instance variables
        this.placementRepo = pl;
        this.applicationRepo = app;
        this.opportunityRepo = op;
    }

    /**
     * Apply for placement 
     * 
     * @param   opportunityId   Opportunity to be applied
     * @param   studentId       Student want to apply 
     */
    public void applyForPlacement(String studentId, String opportunityId)
    {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be null or blank.");
        }
        
        if (opportunityId == null || opportunityId.trim().isEmpty()) {
            throw new IllegalArgumentException("Opportunity ID cannot be null or blank.");
        }
        
        String cleanStudentId = studentId.trim();
        String cleanOpportunityId = opportunityId.trim();
        Opportunity opp = opportunityRepo.findOpportunityById(cleanOpportunityId);
        if (opp == null) {
            throw new IllegalArgumentException("Opportunity not found or unavailable: " + cleanOpportunityId);
        }
        
        String targetOppId = opp.getOpportunityId().trim();
        if (opp.getCapacity() - opp.getApprovedCount() <= 0) {
            throw new IllegalStateException("Opportunity is full: " + targetOppId);
        }
        
        List<Placement> studentPlacements = placementRepo.findPlacementByStudentId(cleanStudentId);
        for (Placement placement : studentPlacements) {
            if (placement != null && (Placement.STATUS_ACTIVE.equals(placement.getStatus()) || Placement.STATUS_WAITING.equals(placement.getStatus()))) {
                throw new IllegalStateException("Student already has an active placement.");
            }
        }
        
        List<Application> studentApps = applicationRepo.findByStudentId(cleanStudentId);
        for (Application existing : studentApps) {
            if (Application.STATUS_PENDING.equals(existing.getStatus()) && existing.getOpportunityId() != null && targetOppId.equals(existing.getOpportunityId().trim())) {
                throw new IllegalStateException("You already have a pending application for " + targetOppId + ".");
            }
        }
        
        String newAppId = applicationRepo.generateNextApplicationId();
        Application application = new Application(newAppId, cleanStudentId, targetOppId);
        applicationRepo.addNewApplication(application);
    }
    
    /**
     * Get all pending applications for review
     * 
     * @return list of pending applications
     */
    public List<Application> getUnapprovedApplications(){
        return applicationRepo.findUnapprovedApplications();
    }
    
    /**
     * Get a single application by Id
     * 
     * @param application id to look up
     * @return matching application object
     */
    
    public Application getApplication(String applicationId){
        if (applicationId == null || applicationId.trim().isEmpty()){
            throw new IllegalArgumentException("Application Id cannot be null or blank.");
        }
        Application app = applicationRepo.findApplicationById(applicationId.trim());
        if (app == null){
            throw new IllegalArgumentException("Application not found: ");
        }
        return app;
    }
    
    /**
     * Get Placement object by student Id
     * 
     * @param  studentId  
     * @return matching placement object 
     */
    public Placement getActivePlacementByStudentId(String studentId){
        if(studentId == null || studentId.trim().isEmpty()){
            throw new IllegalArgumentException("Invalid studentId.");
        }
        
        return placementRepo.findActivePlacementByStudentId(studentId.trim()); 
    }
  
    /**
     * Reject a pending application
     * 
     * @param application Id to reject
     * @param  coordinatot Id of the reviewing coordinator
     */
    public String rejectApplication(String applicationId, String coordinatorId){
        Application app = getApplication(applicationId);
        if  (coordinatorId == null || coordinatorId.trim().isEmpty()){
            throw new IllegalArgumentException("Coordinator ID cannot be null or blank.");
        }
        
        if (!Application.STATUS_PENDING.equals(app.getStatus())){
            throw new IllegalStateException("No change: application is not Pending.");
        }
        
        app.setStatus(Application.STATUS_REJECTED);
        app.setReviewedBy(coordinatorId.trim());
        return "Application Rejected.";
    }
    
    /**
     * Approve a pending application, create a placement and autocance other pending applications
     * 
     * @param application Id to approve
     * @param coordinatot Id of the reviewing coordinator
     * @param startDate placement start date
     * @param endDate placement end date
     * @return status message for the coordinator UI
     */
    
    public String approveApplication(String applicationId, String coordinatorId, String academicSupervisorId, LocalDate startDate, LocalDate endDate){
        Application app = getApplication(applicationId);
        if (coordinatorId == null || coordinatorId.trim().isEmpty()){
            throw new IllegalArgumentException("Coordinator ID cannot be null or blank.");
        }
        
        // 1. only pending application can be approved
        if (!Application.STATUS_PENDING.equals(app.getStatus())) {
            return "No change: application is not Pending.";
        }
        
        String studentId = app.getAppliedBy().trim();
        String oppId = app.getOpportunityId().trim();
        String cleanCoordId = coordinatorId.trim();
        
        Opportunity opp = opportunityRepo.findOpportunityById(oppId);
        if (opp == null) {
            throw new IllegalArgumentException("Opportunity not found: " + oppId);
        }
        
        // 2. check if the student already has an active placement
        List<Placement> studentPlacements = placementRepo.findByStudentId(studentId);
        for (Placement existing : studentPlacements) {
            if (existing != null && Placement.STATUS_ACTIVE.equals(existing.getStatus())) {
                return "Student already has an active placement.";
            }
        }
        
        // 3. check capacity 
        if (opp.getCapacity() - opp.getApprovedCount() <= 0) {
            app.setStatus(Application.STATUS_REJECTED);
            app.setReviewedBy(cleanCoordId);
            return "Capacity full — application Rejected.";
        }
        
        // 4. approve application and update opportunity count 
        app.setStatus(Application.STATUS_APPROVED);
        app.setReviewedBy(cleanCoordId);
        opp.incrementApprovedCount();
        
        // 5. create and store placement
        String newPlacementId = placementRepo.generateNextPlacementId();
        Placement placement = new Placement(newPlacementId, studentId, academicSupervisorId, oppId, startDate, endDate);
        placementRepo.addNewPlacement(placement);
        
        // 6. autocancel other pending applications
        List<Application> studentApps = applicationRepo.findByStudentId(studentId);
        for (Application other : studentApps) {
            if (other != null && !other.getApplicationId().equals(app.getApplicationId()) && Application.STATUS_PENDING.equals(other.getStatus())) {
                other.setStatus(Application.STATUS_CANCELLED);
            }
        }
        return "Approved; Placement created and other Pending applications Cancelled.";
    }
}