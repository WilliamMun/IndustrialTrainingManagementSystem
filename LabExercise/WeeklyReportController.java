import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
/**
 * Control Class - Coordinates action related to WeeklyReport 
 * @author Mun William
 * @version 020127
 */
public class WeeklyReportController
{
    // instance variables 
    private WeeklyReportRepository weeklyReportRepo;
    private PlacementRepository placementRepo;

    /**
     * Constructor for objects of class WeeklyReportController
     */
    public WeeklyReportController(WeeklyReportRepository weeklyReportRepo, PlacementRepository placementRepo)
    {
        if(weeklyReportRepo == null || placementRepo == null){
            throw new IllegalArgumentException("Controller not defined.");
        }
        
        // initialise instance variables
        this.weeklyReportRepo = weeklyReportRepo;
        this.placementRepo = placementRepo;
    }
    
    public List<WeeklyReport> getWeeklyReportsByPlacementId(String placementId)
    {
        if(placementId == null || placementId.trim().isEmpty()){
            throw new IllegalArgumentException("Placement ID cannot be null or empty.");
        }
        return weeklyReportRepo.findReportByPlacementId(placementId.trim());
    }
    
    /**
     * Get a single weekly report for a specific placement and week number
     * @param placementId Placement ID to look up
     * @param weekNo Week number to match (must be greater than 0)
     * @return Matching WeeklyReport object, or null if none exists
     * @throws IllegalArgumentException if placementId is blank or weekNo is invalid
     */
    public WeeklyReport getReportByPlacementAndWeek(String placementId, int weekNo)
    {
        // Argument checking
        if(placementId == null || placementId.trim().isEmpty()){
            throw new IllegalArgumentException("Invalid placement ID");
        }
        if (weekNo <= 0) {
            throw new IllegalArgumentException("weekNo must be greater than 0.");
        }
        
        List<WeeklyReport> reports = getWeeklyReportsByPlacementId(placementId);
        // Verify report is null 
        if (reports == null) {
            return null;
        }
        
        for (WeeklyReport report : reports) {
            if (report != null && report.getWeekNo() == weekNo) {
                return report;
            }
        }
        
        // If report not found for that week
        return null;
    }
    
    public void submitWeeklyReport(int weekNo, String submittedBy, String placementId, String reportContent)
    {
        // Argument null check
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
        
        // Verify placement status
        Placement placement = placementRepo.findPlacementById(placementId.trim());
        if(placement == null){
            throw new IllegalStateException("Placement not found: "+placementId.trim());
        }
        if(placement.getStudentId() == null || !submittedBy.trim().equals(placement.getStudentId().trim())){
            throw new IllegalStateException("This placement does not belongs to student: " + submittedBy.trim());
        }
        if(!Placement.STATUS_ACTIVE.equals(placement.getStatus())){
            throw new IllegalStateException("Report can only submit when placement is active!");
        }
        
        // Verify placement period
        if(placement.getStartDate() == null || placement.getEndDate() == null || placement.getEndDate().isBefore(placement.getStartDate())){
            throw new IllegalStateException("Placement has an invalid placement period.");
        }
        long maxWeeks = (ChronoUnit.DAYS.between(placement.getStartDate(), placement.getEndDate()) / 7) + 1;
        if (weekNo > maxWeeks) {
            throw new IllegalArgumentException("Week " + weekNo + " is outside the placement period (1 to " + maxWeeks + ").");
        }
        
        // Verify whether this student submitted a report for the week
        List<WeeklyReport> studentSubmittedReports = weeklyReportRepo.findReportByPlacementId(placementId.trim());
        if(studentSubmittedReports != null && !studentSubmittedReports.isEmpty()){
            for(WeeklyReport report : studentSubmittedReports){
                if(report == null){
                    continue;
                }
                if(weekNo == report.getWeekNo()){
                    throw new IllegalStateException("Student already has a submitted report for Week "+weekNo+". Please submit the revision of this week report.");
                }
            }
        }
        
        String newRepId = weeklyReportRepo.generateNextReportId();
        WeeklyReport report = new WeeklyReport(newRepId, weekNo, submittedBy.trim(), placementId.trim(), reportContent.trim());
        weeklyReportRepo.addNewWeeklyReport(report);
    }
    
    public void editWeeklyReport(String reportId, String submittedBy, String newReportContent)
    {
        // Argument null checking
        if (reportId == null || reportId.trim().isEmpty()) {
            throw new IllegalArgumentException("reportId cannot be null or empty.");
        }
        if (submittedBy == null || submittedBy.trim().isEmpty()) {
            throw new IllegalArgumentException("submittedBy cannot be null or empty.");
        }
        if (newReportContent == null || newReportContent.trim().isEmpty()) {
            throw new IllegalArgumentException("Report is empty. Please re-enter your report content.");
        }
        
        WeeklyReport report = weeklyReportRepo.findReportById(reportId);
        if(report == null){
            throw new IllegalStateException("Report not found, please try again later.");
        }
        
        if(report.getSubmittedBy() == null || !submittedBy.trim().equals(report.getSubmittedBy().trim())){
            throw new IllegalStateException("You are not authorized to edit another student's weekly report.");
        }
        
        if(!WeeklyReport.REVIEW_STATUS_REVISION_REQUIRED.equals(report.getReviewStatus())){
            throw new IllegalStateException("This report does not requires any revision.");
        }
        
        Placement placement = placementRepo.findPlacementById(report.getPlacementId());
        if(placement == null || !Placement.STATUS_ACTIVE.equals(placement.getStatus())){
            throw new IllegalStateException("Weekly reports can only be revised while the placement is active.");
        }
        
        String trimmedCurrentReportContent = report.getReportContent() == null ? "" : report.getReportContent().trim();
        if(newReportContent.trim().equals(trimmedCurrentReportContent)){
            throw new IllegalArgumentException("Report is same as last. Please make your edits based on supervisor's feedback before submit it.");
        }
        
        report.setReportContent(newReportContent);
        report.setReviewStatus(WeeklyReport.REVIEW_STATUS_PENDING);
    }
}