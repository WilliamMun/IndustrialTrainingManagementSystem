import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;
/**
 * Control Class- Stores the collections of Application objects
 * @author Mun William
 * @version 311226
 */
public class ApplicationRepository
{
    // instance variables 
    private List<Application> applications;

    /**
     * Default Constructor for objects of class ApplicationRepository
     */
    public ApplicationRepository()
    {
        // initialise instance variables
        this.applications = new ArrayList<>();
    }
    
    /**
     * Parameterized Constructor for objects of class ApplicationRepository
     */
    public ApplicationRepository(List<Application> existing)
    {
        this.applications = new ArrayList<>();
        addBatchAtomically(existing);
    }
    
    /**
     * Find Application object by studentId
     * 
     * @param  studentId  Student to be found 
     */
    public List<Application> findByStudentId(String studentId) 
    {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be null or blank.");
        }
        
        String cleanStudentId = studentId.trim();
        List<Application> matches = new ArrayList<>();
        for (Application app : applications) {
            if (app != null && app.getAppliedBy() != null && cleanStudentId.equals(app.getAppliedBy().trim())) {
                matches.add(app);
            }
        }
        
        return Collections.unmodifiableList(matches);
    }
    
    /**
     * Find Application object by its ID 
     * 
     * @param    applicationId   Id to be found 
     * @return   Application     Application object
     */
    public Application findApplicationById(String applicationId)
    {
        return findByIdInternal(applicationId);
    }
    
    /**
     * Add a new Application object into the list 
     * 
     * @param   app  New application object to be added into list 
     */
    public void addNewApplication(Application app)
    {
        validateApplication(app);
        applications.add(app);
    }
    
    /**
     * Generate new applicationId
     * 
     * @return   new ApplicationId 
     */
    public String generateNextApplicationId() 
    {
        int maxNumber = 0;
        
        for (Application app : applications) {
            if (app == null || app.getApplicationId() == null) {
                continue;
            }
            String id = app.getApplicationId().trim();
            if (id.startsWith("APP")) {
                
                String suffix = id.substring(3);
                if (isAllAsciiDigits(suffix) && suffix.length() <= 9) {
                    int num = Integer.parseInt(suffix);
                    if (num > maxNumber) {
                        maxNumber = num;
                    }
                    
                }
                
            }
        }
        return String.format("APP%03d", maxNumber + 1);
    }
    
    /**
     * Private helper function to add a new list of applications into current list
     * 
     * @param   batch  A list of Application object
     */
    private void addBatchAtomically(List<Application> batch){
        // Argument null check
        if (batch == null) {
            throw new IllegalArgumentException("Application list cannot be null.");
        }
        
        // Check duplicate list elements
        List<Application> validated = new ArrayList<>(batch.size());
        Set<String> seenIds = new HashSet<>();
        for (Application app : batch) {
            validateApplication(app);
            String id = app.getApplicationId();
            if (!seenIds.add(id)) {
                throw new IllegalArgumentException("Duplicate application ID in input list: " + id);
            }
            validated.add(app);
        }
        
        // Add new list into the current list
        applications.addAll(validated);
    }
    
    /**
     * Private helper function to validate the application list 
     * 
     * @param   app   Application instance to be validated 
     */
    private void validateApplication(Application app)
    {
        if(app == null || app.getApplicationId() == null || app.getApplicationId().trim().isEmpty()){
            throw new IllegalArgumentException("Invalid application.");
        }
        
        if (findByIdInternal(app.getApplicationId()) != null) {
            throw new IllegalArgumentException("Duplicate application ID: " + app.getApplicationId());
        }
    }
    
    /** 
     * Private helper function to find application by its id inside the class
     * 
     * @param   applicationId   Id to be found 
     * @return  the Application object
     */
    private Application findByIdInternal(String applicationId)
    {
        if (applicationId == null || applicationId.trim().isEmpty()) {
            return null;
        }
        
        for (Application app : applications) {
            if (app != null && applicationId.trim().equals(app.getApplicationId().trim())) {
                return app;
            }
        }
        
        return null;
    }
    
    /** 
     * Private helper function to verify is all digits are ASCII value
     * 
     * @param  text  Text to be verified
     * @return  boolean value true or false 
     */
    private boolean isAllAsciiDigits(String text) {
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
    
    /**
     * Find all pending/unapproved applications
     * 
     * @return list of pending application objects
     */
    public List<Application> findUnapprovedApplications(){
        List<Application> matches = new ArrayList<>();
        for (Application app : applications) {
            if (app != null && Application.STATUS_PENDING.equals(app.getStatus())){
                matches.add(app);
            }
        }
        return matches;
    }
}