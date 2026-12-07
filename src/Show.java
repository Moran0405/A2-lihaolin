/**
 * A show attraction (Part 2, operated in Part 5).
 *
 * <p>A show runs a cycle whenever it has an operator - a performance goes ahead
 * even to an empty house, and an empty performance still counts as a cycle.</p>
 *
 * <p>Note: the brief's table says a show is <em>not</em> inspectable (it is only
 * performers on a stage), so this class deliberately does <strong>not</strong>
 * implement {@link Inspectable}. Ride does, and so does Toilet, even though
 * those two share no ancestor - which is exactly why the inspection contract is
 * an interface instead of a superclass.</p>
 */
public class Show extends Attraction {

    /**
     * @param id               unique identifier, e.g. "S-01"
     * @param name             display name
     * @param visitorsPerCycle visitors admitted per performance
     */
    public Show(String id, String name, int visitorsPerCycle) {
        super(id, name, visitorsPerCycle);
    }

    /**
     * A show needs an operator and nothing else - an empty house still performs.
     *
     * @return true when an operator is assigned
     */
    @Override
    protected boolean canRun() {
        return getOperator() != null;
    }

    /** @return why the show could not run */
    @Override
    protected String cannotRunReason() {
        if (getOperator() == null) {
            return "no operator is assigned";
        }
        return "unknown reason";
    }
}
