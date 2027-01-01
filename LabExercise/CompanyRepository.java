import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
/**
 * Control Class- Stores collections of companies 
 * @author Mun William
 * @version 311226
 */
public class CompanyRepository
{
    // instance variables 
    private List<Company> companies;

    /**
     * Default Constructor for objects of class CompanyRepository
     */
    public CompanyRepository()
    {
        // initialise instance variables
        this.companies = new ArrayList<>();
    }
    
    /**
     * Parameterized Constructor for objects of class CompanyRepository
     */
    public CompanyRepository(List<Company> existing)
    {
        this.companies = new ArrayList<>();
        addBatchAtomically(existing);
    }
    
    /**
     * Find Company object by its ID 
     * 
     * @param    companyId   Id to be found 
     * @return   Company     Company object
     */
    public Company findCompanyById(String companyId)
    {
        return findByIdInternal(companyId);
    }
    
    /**
     * Private helper function to add a new list of companies into current list
     * 
     * @param   batch  A list of Company object
     */
    private void addBatchAtomically(List<Company> batch){
        // Argument null check
        if (batch == null) {
            throw new IllegalArgumentException("Company list cannot be null.");
        }
        
        // Check duplicate list elements
        List<Company> validated = new ArrayList<>(batch.size());
        Set<String> seenIds = new HashSet<>();
        for (Company comp : batch) {
            validateCompany(comp);
            String id = comp.getCompanyId();
            if (!seenIds.add(id)) {
                throw new IllegalArgumentException("Duplicate company ID in input list: " + id);
            }
            validated.add(comp);
        }
        
        // Add new list into the current list
        companies.addAll(validated);
    }
    
    /**
     * Private helper function to validate the company list 
     * 
     * @param   comp   Company instance to be validated 
     */
    private void validateCompany(Company comp)
    {
        if(comp == null || comp.getCompanyId() == null || comp.getCompanyId().trim().isEmpty()){
            throw new IllegalArgumentException("Invalid company.");
        }
        
        if (findByIdInternal(comp.getCompanyId()) != null) {
            throw new IllegalArgumentException("Duplicate company ID: " + comp.getCompanyId());
        }
    }
    
    /** 
     * Private helper function to find company by its id inside the class
     * 
     * @param   companyId   Id to be found 
     * @return  the Company object
     */
    private Company findByIdInternal(String companyId)
    {
        if (companyId == null || companyId.trim().isEmpty()) {
            return null;
        }
        
        for (Company comp : companies) {
            if (comp != null && companyId.trim().equals(comp.getCompanyId().trim())) {
                return comp;
            }
        }
        
        return null;
    }
}