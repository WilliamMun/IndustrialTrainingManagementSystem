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

    /**
     * Constructor for objects of class WeeklyReportController
     */
    public WeeklyReportController(WeeklyReportRepository weeklyReportRepo)
    {
        if(weeklyReportRepo == null){
            throw new IllegalArgumentException("Controller not defined.");
        }
        
        // initialise instance variables
        this.weeklyReportRepo = weeklyReportRepo;
    }
    
    public List<WeeklyReport> getWeeklyReportsByPlacementId(String placementId)
    {
        if(placementId == null || placementId.trim().isEmpty()){
            throw new IllegalArgumentException("Placement ID cannot be null or empty.");
        }
        return weeklyReportRepo.findReportByPlacementId(placementId);
    }
    
    public void submitWeeklyReport(int weekNo, String submittedBy, String placementId, String reportContent)
    {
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
        
        List<WeeklyReport> studentSubmittedReports = weeklyReportRepo.findReportByPlacementId(placementId.trim());
        if(studentSubmittedReports != null || !studentSubmittedReports.isEmpty()){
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
    
    public void editWeeklyReport(String reportId, String newReportContent)
    {
        WeeklyReport report = weeklyReportRepo.findReportById(reportId);
        if(report == null){
            throw new IllegalStateException("Report not found, please try again later.");
        }
        
        if(newReportContent == null || newReportContent.trim().isEmpty()){
            throw new IllegalArgumentException("Report is empty. Please reenter your report content.");
        }
        
        if(!WeeklyReport.REVIEW_STATUS_REVISION_REQUIRED.equals(report.getReviewStatus())){
            throw new IllegalStateException("This report does not requires any revision.");
        }
        
        String trimmedCurrentReportContent = report.getReportContent() == null ? "" : report.getReportContent().trim();
        if(newReportContent.trim().equals(trimmedCurrentReportContent)){
            throw new IllegalArgumentException("Report is same as last. Please make your edits based on supervisor's feedback before submit it.");
        }
        
        report.setReportContent(newReportContent);
        
    }
}