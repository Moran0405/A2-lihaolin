/**
 * A ride attraction (Part 2, operated in Part 5).
 *
 * <p>A ride only runs a cycle when it has an operator, when at least one
 * visitor is waiting, and when it is not closed for inspection. A ride is
 * inspectable for technical reasons, so it implements {@link Inspectable}.</p>
 */
public class Ride extends Attraction implements Inspectable {

    private boolean closedForInspection;
    private String lastInspectionOutcome = "no inspection yet";

    /**
     * @param id               unique identifier, e.g. "R-01"
     * @param name             display name
     * @param visitorsPerCycle visitors boarded per cycle
     */
    public Ride(String id, String name, int visitorsPerCycle) {
        super(id, name, visitorsPerCycle);
    }

    /**
     * A ride runs only with an operator, someone waiting, and the ride open.
     *
     * @return true when all three conditions hold
     */
    @Override
    protected boolean canRun() {
        return getOperator() != null && !closedForInspection && !getWaitingLine().isEmpty();
    }

    /** @return which of the three preconditions is missing */
    @Override
    protected String cannotRunReason() {
        if (getOperator() == null) {
            return "no operator is assigned";
        }
        if (closedForInspection) {
            return "the ride is closed for inspection (" + lastInspectionOutcome + ")";
        }
        if (getWaitingLine().isEmpty()) {
            return "nobody is waiting in the line";
        }
        return "unknown reason";
    }

    // ------------------------------------------------------------------
    // Inspectable (Part 2)
    // ------------------------------------------------------------------

    /** @return true while the ride is closed because an inspection is running */
    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    /** Closes the ride so no visitor can board while the inspection runs. */
    @Override
    public void closeForInspection() {
        if (closedForInspection) {
            System.out.println("  [" + getName() + "] is already closed for inspection.");
            return;
        }
        closedForInspection = true;
        System.out.println("  [" + getName() + "] is now CLOSED for inspection - no visitor may board.");
    }

    /** Reopens the ride after the inspection has finished. */
    @Override
    public void reopenAfterInspection() {
        if (!closedForInspection) {
            System.out.println("  [" + getName() + "] is already open.");
            return;
        }
        closedForInspection = false;
        System.out.println("  [" + getName() + "] has been REOPENED (last inspection outcome: "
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
        System.out.println("  [" + getName() + "] inspection recorded: " + lastInspectionOutcome);
    }

    /** @return a short description of the ride's inspection state */
    @Override
    public String getInspectionStatus() {
        if (closedForInspection) {
            return "CLOSED for inspection";
        }
        return "OPEN (last inspection: " + lastInspectionOutcome + ")";
    }
}
