import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;

/**
 * Control Class- Stores the collections of WeeklyReport objects
 * @author Mun William
 * @version 020127
 */
public class WeeklyReportRepository
{
    // instance variables 
    private List<WeeklyReport> reports;

    /**
     * Default Constructor for objects of class WeeklyReportRepository
     */
    public WeeklyReportRepository()
    {
        this.reports = new ArrayList<>();
    }

    /**
     * Parameterized Constructor for objects of class WeeklyReportRepository
     */
    public WeeklyReportRepository(List<WeeklyReport> existing)
    {
        this.reports = new ArrayList<>();
        addBatchAtomically(existing);
    }
    
    /**
     * Private helper function to add a new list of reports into current list
     *
     * @param batch A list of WeeklyReport objects
     */
    private void addBatchAtomically(List<WeeklyReport> batch)
    {
        // Argument null check
        if (batch == null) {
            throw new IllegalArgumentException("Weekly report list cannot be null.");
        }

        // Check duplicate list elements
        List<WeeklyReport> validated = new ArrayList<>(batch.size());
        Set<String> seenIds = new HashSet<>();

        for (WeeklyReport report : batch) {
            validateWeeklyReport(report);

            String id = report.getReportId().trim();

            if (!seenIds.add(id)) {
                throw new IllegalArgumentException(
                    "Duplicate weekly report ID in input list: " + id);
            }

            validated.add(report);
        }

        // Add new list into the current list
        reports.addAll(validated);
    }
    
    /**
     * Find WeeklyReport objects by studentId
     *
     * @param studentId Student to be found
     * @return List of matching WeeklyReport objects
     */
    public List<WeeklyReport> findReportByStudentId(String studentId)
    {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be null or blank.");
        }

        String cleanStudentId = studentId.trim();
        List<WeeklyReport> matches = new ArrayList<>();

        for (WeeklyReport report : reports) {
            if (report != null &&
                report.getSubmittedBy() != null &&
                cleanStudentId.equals(report.getSubmittedBy().trim())) {

                matches.add(report);
            }
        }

        return Collections.unmodifiableList(matches);
    }
    
    /**
     * Find WeeklyReport objects by placementId
     *
     * @param placementId Placement to be found
     * @return List of matching WeeklyReport objects
     */
    public List<WeeklyReport> findReportByPlacementId(String placementId)
    {
        if (placementId == null || placementId.trim().isEmpty()) {
            throw new IllegalArgumentException("Placement ID cannot be null or blank.");
        }

        String cleanPlacementId = placementId.trim();
        List<WeeklyReport> matches = new ArrayList<>();

        for (WeeklyReport report : reports) {
            if (report != null &&
                report.getPlacementId() != null &&
                cleanPlacementId.equals(report.getPlacementId().trim())) {

                matches.add(report);
            }
        }

        return Collections.unmodifiableList(matches);
    }
    
    /**
     * Find WeeklyReport object by its ID
     *
     * @param reportId ID to be found
     * @return WeeklyReport object
     */
    public WeeklyReport findReportById(String reportId)
    {
        return findByIdInternal(reportId);
    }
    
    /**
     * Add a new WeeklyReport object into the list 
     * 
     * @param   rep  New weekly report object to be added into list 
     */
    public void addNewWeeklyReport(WeeklyReport rep)
    {
        validateWeeklyReport(rep);
        reports.add(rep);
    }
    
    /**
     * Generate new reportId
     *
     * @return New ReportId
     */
    public String generateNextReportId()
    {
        int maxNumber = 0;

        for (WeeklyReport report : reports) {
            if (report == null || report.getReportId() == null) {
                continue;
            }

            String id = report.getReportId().trim();

            if (id.startsWith("WRP")) {
                String suffix = id.substring(3);

                if (isAllAsciiDigits(suffix) && suffix.length() <= 9) {
                    int num = Integer.parseInt(suffix);

                    if (num > maxNumber) {
                        maxNumber = num;
                    }
                }
            }
        }

        return String.format("WRP%03d", maxNumber + 1);
    }
    
    /**
     * Private helper function to validate the WeeklyReport object
     *
     * @param report  WeeklyReport instance to be validated
     */
    private void validateWeeklyReport(WeeklyReport report)
    {
        if (report == null ||
            report.getReportId() == null ||
            report.getReportId().trim().isEmpty()) {

            throw new IllegalArgumentException("Invalid weekly report.");
        }

        if (findByIdInternal(report.getReportId().trim()) != null) {
            throw new IllegalArgumentException(
                "Duplicate report ID: " + report.getReportId());
        }
    }

    /**
     * Private helper function to find WeeklyReport by its ID inside the class
     *
     * @param reportId ID to be found
     * @return The WeeklyReport object
     */
    private WeeklyReport findByIdInternal(String reportId)
    {
        if (reportId == null) {
            return null;
        }

        String cleanId = reportId.trim();

        for (WeeklyReport report : reports) {
            if (report != null &&
                report.getReportId() != null &&
                cleanId.equals(report.getReportId().trim())) {

                return report;
            }
        }

        return null;
    }
    
    /**
     * Private helper function to verify if all characters are ASCII digits
     *
     * @param text Text to be verified
     * @return Boolean value true or false
     */
    private boolean isAllAsciiDigits(String text)
    {
        if (text.isEmpty()) {
            return false;
        }

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (c < '0' || c > '9') {
                return false;
            }
        }

        return true;
    }
}