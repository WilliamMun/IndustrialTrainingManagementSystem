import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;

/**
 * Control Class - Stores the collections of Placement objects
 * @author Mun William
 * @version 311226
 */
public class PlacementRepository
{
    // instance variables
    private List<Placement> placements;

    /**
     * Default Constructor for objects of class PlacementRepository
     */
    public PlacementRepository()
    {
        this.placements = new ArrayList<>();
    }

    /**
     * Parameterized Constructor for objects of class PlacementRepository
     */
    public PlacementRepository(List<Placement> existing)
    {
        this.placements = new ArrayList<>();
        addBatchAtomically(existing);
    }

    /**
     * Find Placement objects by studentId
     *
     * @param studentId Student to be found
     * @return List of matching Placement objects
     */
    public List<Placement> findPlacementByStudentId(String studentId)
    {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be null or blank.");
        }

        String cleanStudentId = studentId.trim();
        List<Placement> matches = new ArrayList<>();

        for (Placement placement : placements) {
            if (placement != null &&
                placement.getStudentId() != null &&
                cleanStudentId.equals(placement.getStudentId().trim())) {

                matches.add(placement);
            }
        }

        return Collections.unmodifiableList(matches);
    }

    /**
     * Find Placement object by studentId
     *
     * @param studentId Student to be found
     * @return matching Placement object
     */
    public Placement findActivePlacementByStudentId(String studentId)
    {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be null or blank.");
        }

        String cleanStudentId = studentId.trim();

        for (Placement placement : placements) {
            if (placement != null &&
                placement.getStudentId() != null &&
                cleanStudentId.equals(placement.getStudentId().trim()) && 
                Placement.STATUS_ACTIVE.equals(placement.getStatus())) {

                return placement;
            }
        }

        return null;
    }
    
    /**
     * Find Placement object by its ID
     *
     * @param placementId ID to be found
     * @return Placement object
     */
    public Placement findPlacementById(String placementId)
    {
        return findByIdInternal(placementId);
    }

    /**
     * Add a new Placement object into the list
     *
     * @param placement New Placement object to be added
     */
    public void addNewPlacement(Placement placement)
    {
        validatePlacement(placement);
        placements.add(placement);
    }

    /**
     * Generate new placementId
     *
     * @return New PlacementId
     */
    public String generateNextPlacementId()
    {
        int maxNumber = 0;

        for (Placement placement : placements) {
            if (placement == null || placement.getPlacementId() == null) {
                continue;
            }

            String id = placement.getPlacementId().trim();

            if (id.startsWith("PLA")) {
                String suffix = id.substring(3);

                if (isAllAsciiDigits(suffix) && suffix.length() <= 9) {
                    int num = Integer.parseInt(suffix);

                    if (num > maxNumber) {
                        maxNumber = num;
                    }
                }
            }
        }

        return String.format("PLA%03d", maxNumber + 1);
    }

    /**
     * Private helper function to add a new list of placements into current list
     *
     * @param batch A list of Placement objects
     */
    private void addBatchAtomically(List<Placement> batch)
    {
        // Argument null check
        if (batch == null) {
            throw new IllegalArgumentException("Placement list cannot be null.");
        }

        // Check duplicate list elements
        List<Placement> validated = new ArrayList<>(batch.size());
        Set<String> seenIds = new HashSet<>();

        for (Placement placement : batch) {
            validatePlacement(placement);

            String id = placement.getPlacementId().trim();

            if (!seenIds.add(id)) {
                throw new IllegalArgumentException(
                    "Duplicate placement ID in input list: " + id);
            }

            validated.add(placement);
        }

        // Add new list into the current list
        placements.addAll(validated);
    }

    /**
     * Private helper function to validate the Placement object
     *
     * @param placement Placement instance to be validated
     */
    private void validatePlacement(Placement placement)
    {
        if (placement == null ||
            placement.getPlacementId() == null ||
            placement.getPlacementId().trim().isEmpty()) {

            throw new IllegalArgumentException("Invalid placement.");
        }

        if (findByIdInternal(placement.getPlacementId().trim()) != null) {
            throw new IllegalArgumentException(
                "Duplicate placement ID: " + placement.getPlacementId());
        }
    }

    /**
     * Private helper function to find placement by its ID inside the class
     *
     * @param placementId ID to be found
     * @return The Placement object
     */
    private Placement findByIdInternal(String placementId)
    {
        if (placementId == null) {
            return null;
        }

        String cleanId = placementId.trim();

        for (Placement placement : placements) {
            if (placement != null &&
                placement.getPlacementId() != null &&
                cleanId.equals(placement.getPlacementId().trim())) {

                return placement;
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
