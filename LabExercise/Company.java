
/**
 * Entity Class- Company
 * @author Mun William
 * @version 311226
 */
public class Company
{
    // instance variables 
    private String companyId;
    private String companyName;

    /**
     * Constructor for objects of class Company
     */
    public Company(String companyId, String companyName)
    {
        // initialise instance variables
        this.companyId = companyId;
        this.companyName = companyName;
    }

    /**
     * Getter method for companyId
     *
     * @return    companyId
     */
    public String getCompanyId()
    {
        return companyId;
    }
    
    /**
     * Setter method for companyId
     * 
     * @param   companyId   New companyId to pass in 
     */
    public void setCompanyId(String companyId)
    {
        this.companyId = companyId;
    }
    
    /**
     * Getter method for companyName 
     * 
     * @return   companyName 
     */
    public String getCompanyName()
    {
        return companyName;
    }
    
    /** 
     * Setter method for companyName 
     * 
     * @param   companyName   New companyName to pass in 
     */
    public void setCompanyName(String companyName)
    {
        this.companyName = companyName; 
    }
}