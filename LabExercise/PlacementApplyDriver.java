import java.time.LocalDate;
import java.util.Arrays;
import javax.swing.SwingUtilities;
public class PlacementApplyDriver {
    public static void main(String[] args) {
        Company com1 = new Company("COM001", "TechCorp Sdn Bhd");
        Company com2 = new Company("COM002", "DataSoft Malaysia");
        Company com3 = new Company("COM003", "CloudWave Solutions");
        CompanyRepository companyRepo = new CompanyRepository(Arrays.asList(com1, com2, com3));
        Opportunity opp1 = new Opportunity("OPP001", "COM001", "Software Engineer Intern", 3, 1, "COORD001");
        Opportunity opp2 = new Opportunity("OPP002", "COM002", "Data Analyst Intern", 2, 0, "COORD001");
        Opportunity opp3 = new Opportunity("OPP003", "COM003", "QA Tester Intern", 2, 1, "COORD001");
        Opportunity opp4 = new Opportunity("OPP004", "COM001", "Backend Developer Intern", 2, 2, "COORD001");
        Opportunity opp5 = new Opportunity("OPP005", "COM002", "Deleted Legacy Role", 5, 0, "COORD001");
        opp5.setDeleted(true);
        OpportunityRepository opportunityRepo = new OpportunityRepository(Arrays.asList(opp1, opp2, opp3, opp4, opp5));
        Application app1 = new Application("APP001", "STU001", "OPP002", Application.STATUS_PENDING, "");
        Application app2 = new Application("APP002", "STU001", "OPP003", Application.STATUS_REJECTED, "COORD001");
        ApplicationRepository applicationRepo = new ApplicationRepository(Arrays.asList(app1, app2));
        Placement pla1 = new Placement("PLA001", "STU002", "SUP001", "CSUP001", "OPP001", LocalDate.of(2026, 11, 2), LocalDate.of(2027, 2, 26), Placement.STATUS_ACTIVE, "");
        Placement pla2 = new Placement("PLA002", "STU001", "SUP001", "CSUP002", "OPP004", LocalDate.of(2026, 5, 4), LocalDate.of(2026, 8, 28), Placement.STATUS_ENDED, "EVAL001");
        PlacementRepository placementRepo = new PlacementRepository(Arrays.asList(pla1, pla2));
        OpportunityController oppControl = new OpportunityController(opportunityRepo, companyRepo);
        PlacementController placeControl = new PlacementController(placementRepo, applicationRepo, opportunityRepo);
        String testStudentId = "STU001";
        SwingUtilities.invokeLater(() -> {
            ViewOpportunityScreen screen = new ViewOpportunityScreen(testStudentId, oppControl, placeControl);
            screen.displayOpportunities();
            screen.setVisible(true);
        });
    }
}
