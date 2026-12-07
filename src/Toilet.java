/**
 * A park facility that is not an attraction (Part 2).
 *
 * <p>A toilet shares no ancestor with Ride or Show, but staff must inspect it,
 * so it implements the shared {@link Inspectable} contract and can be closed for
 * the duration of an inspection. Because it is not an attraction it has no
 * waiting line, no history and no operator.</p>
 */
public class Toilet implements Inspectable {

    private final String id;
    private final String name;
    private boolean closedForInspection;
    private String lastInspectionOutcome = "no inspection yet";

    /**
     * @param id   unique identifier, e.g. "T-01"
     * @param name non-blank display name, e.g. "North Gate Toilet"
     * @throws IllegalArgumentException when the arguments are invalid
     */
    public Toilet(String id, String name) {
        this.id = Validation.requireText(id, "Toilet id");
        this.name = Validation.requireText(name, "Toilet name");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /** @return true while the toilet is closed because an inspection is running */
    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    /** Closes the toilet while the inspection runs. */
    @Override
    public void closeForInspection() {
        if (closedForInspection) {
            System.out.println("  [" + name + "] is already closed for inspection.");
            return;
        }
        closedForInspection = true;
        System.out.println("  [" + name + "] is now CLOSED for inspection - visitors may not use it.");
    }

    /** Reopens the toilet after the inspection has finished. */
    @Override
    public void reopenAfterInspection() {
        if (!closedForInspection) {
            System.out.println("  [" + name + "] is already open.");
            return;
        }
        closedForInspection = false;
        System.out.println("  [" + name + "] has been REOPENED (last inspection outcome: "
                + lastInspectionOutcome + ").");
    }

    /**
     * Stores the result of the inspection.
     *
     * @param outcome a short description of the inspection result
     */
    @Override
    public void recordInspectionOutcome(String outcome) {
        lastInspectionOutcome = Validation.requireText(outcome, "Inspection outcome");
        System.out.println("  [" + name + "] inspection recorded: " + lastInspectionOutcome);
    }

    /** @return a short description of the toilet's inspection state */
    @Override
    public String getInspectionStatus() {
        if (closedForInspection) {
            return "CLOSED for inspection";
        }
        return "OPEN (last inspection: " + lastInspectionOutcome + ")";
    }

    /** @return a readable description including the current inspection state */
    @Override
    public String toString() {
        return "Toilet{id=" + id
                + ", name=" + name
                + ", closedForInspection=" + closedForInspection
                + ", lastInspection=" + lastInspectionOutcome + '}';
    }
}
