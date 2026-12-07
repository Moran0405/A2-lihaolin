import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The shared core of every park attraction (Parts 2-5).
 *
 * <p>Holds the state every attraction has in common - identifier, name, waiting
 * line, visit history, operator, batch size and cycle counter - and implements
 * the shared serving machinery once, in {@link #runCycle()}. Ride and Show only
 * supply their own rule for whether a cycle may run.</p>
 *
 * <p>Collection choices and why:</p>
 * <ul>
 *   <li>waiting line: {@link ArrayDeque} used through the {@link Queue}
 *       interface. A queue is exactly first-in-first-out, it has no fixed
 *       capacity, and adding at the back / removing from the front is O(1). A
 *       {@code PriorityQueue} would re-order visitors, and a {@code List} would
 *       make removing the front O(n).</li>
 *   <li>visit history: {@link ArrayList}. It only grows, it keeps the order in
 *       which visitors were served, it allows the same visitor more than once,
 *       and it can be copied cheaply before sorting by age or by name.</li>
 * </ul>
 */
public abstract class Attraction {

    /**
     * A single park-wide tally of visitors served, shared by every attraction
     * (Part 8). {@link AtomicInteger} makes each update atomic, so concurrent
     * attractions cannot lose an increment.
     */
    private static final AtomicInteger PARK_WIDE_SERVED = new AtomicInteger();

    private final String id;              // unique; Part 6 looks attractions up by this
    private final String name;
    private final int visitorsPerCycle;

    private final Queue<Visitor> waitingLine;    // Part 3 - arrivals, served in order
    private final List<Visitor> servedHistory;   // Part 4 - grows, may contain repeats

    private Staff operator;
    private int cyclesRun;

    /**
     * Attractions use a short prefixed code as their identifier (R-01, S-01)
     * because it is unique and readable in the console log; the digits-only ID
     * rule in the brief applies to people, who are given plain numeric IDs.
     *
     * @param id               unique identifier, e.g. "R-01"
     * @param name             non-blank display name
     * @param visitorsPerCycle how many visitors one cycle serves; at least 1
     * @throws IllegalArgumentException when the arguments are invalid
     */
    protected Attraction(String id, String name, int visitorsPerCycle) {
        this.id = Validation.requireText(id, "Attraction id");
        this.name = Validation.requireText(name, "Attraction name");
        if (visitorsPerCycle < 1) {
            throw new IllegalArgumentException("visitorsPerCycle must be at least 1, but was " + visitorsPerCycle);
        }
        this.visitorsPerCycle = visitorsPerCycle;
        this.waitingLine = new ArrayDeque<>();
        this.servedHistory = new ArrayList<>();
    }

    // ------------------------------------------------------------------
    // Part 3 - the waiting line
    // ------------------------------------------------------------------

    /**
     * Adds a visitor to the back of the line (FIFO, no capacity limit) and logs
     * the change.
     *
     * @param visitor the visitor joining the line
     */
    public void joinQueue(Visitor visitor) {
        Validation.requireNotNull(visitor, "Visitor");
        waitingLine.add(visitor);
        System.out.println("  [" + name + "] " + visitor.getName() + " (id " + visitor.getId()
                + ") joined the waiting line; " + waitingLine.size() + " waiting.");
    }

    /**
     * Removes and returns the visitor at the front of the line.
     *
     * @return the next visitor, or null when nobody is waiting
     */
    public Visitor serveNextVisitor() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("  [" + name + "] cannot serve the next visitor: the waiting line is empty.");
            return null;
        }
        System.out.println("  [" + name + "] next visitor to be served: " + next.getName()
                + " (id " + next.getId() + "); " + waitingLine.size() + " still waiting.");
        return next;
    }

    /** Prints every waiting visitor in the order they joined (front first). */
    public void displayWaitingLine() {
        System.out.println("  [" + name + "] waiting line (" + waitingLine.size() + " visitor(s), front first):");
        if (waitingLine.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("    " + position + ". " + visitor);
            position++;
        }
    }

    // ------------------------------------------------------------------
    // Part 4 - the visit history
    // ------------------------------------------------------------------

    /**
     * Records a served visitor. The history deliberately allows the same
     * visitor more than once: a visitor may ride the same attraction twice in
     * one day, and every visit counts as a separate "seat".
     *
     * @param visitor the visitor that has just been served
     */
    public void recordServed(Visitor visitor) {
        Validation.requireNotNull(visitor, "Visitor");
        servedHistory.add(visitor);
        System.out.println("  [" + name + "] recorded " + visitor.getName() + " (id " + visitor.getId()
                + ") in the visit history; " + servedHistory.size() + " visit(s) recorded.");
    }

    /**
     * @param visitor the visitor to look for
     * @return true when this visitor already appears in the history
     */
    public boolean hasServed(Visitor visitor) {
        boolean found = visitor != null && servedHistory.contains(visitor);
        System.out.println("  [" + name + "] history contains visitor "
                + (visitor == null ? "null" : visitor.getId()) + "? " + found);
        return found;
    }

    /** @return the number of visits (seats) recorded in the history. */
    public int servedCount() {
        System.out.println("  [" + name + "] visit history holds " + servedHistory.size() + " visit(s).");
        return servedHistory.size();
    }

    /** Prints the history in the order visitors were served. */
    public void displayHistory() {
        System.out.println("  [" + name + "] visit history in the order recorded (" + servedHistory.size() + "):");
        if (servedHistory.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        int number = 1;
        for (Visitor visitor : servedHistory) {
            System.out.println("    " + number + ". " + visitor);
            number++;
        }
    }

    /** Prints the history ordered by visitor age (Visitor.compareTo). */
    public void displayHistoryByAge() {
        List<Visitor> ordered = new ArrayList<>(servedHistory);
        Collections.sort(ordered);   // natural ordering is age, then name, then id
        System.out.println("  [" + name + "] visit history ordered by age:");
        if (ordered.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        for (Visitor visitor : ordered) {
            System.out.println("    " + visitor);
        }
    }

    /**
     * Prints the history ordered by a second, independent key: name first, then
     * ticket type (then ID to keep the order stable). This is a
     * {@link Comparator}, which is separate from the age ordering that
     * {@link Visitor#compareTo(Visitor)} provides.
     */
    public void displayHistoryBySecondKey() {
        List<Visitor> ordered = new ArrayList<>(servedHistory);
        ordered.sort(Comparator.comparing(Visitor::getName)
                .thenComparing(Visitor::getTicketType)
                .thenComparing(Visitor::getId));
        System.out.println("  [" + name + "] visit history ordered by name, then ticket type:");
        if (ordered.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        for (Visitor visitor : ordered) {
            System.out.println("    " + visitor);
        }
    }

    // ------------------------------------------------------------------
    // Part 5 - operating the attraction
    // ------------------------------------------------------------------

    /**
     * Template method: the same cycle sequence for every attraction. It asks
     * the subclass whether a cycle may run, takes up to
     * {@link #getVisitorsPerCycle()} visitors from the front of the line, moves
     * them into the history, increments the cycle counter and logs what
     * happened. It is final so no subclass can break the shared sequence - the
     * only thing a subclass changes is the rule in {@link #canRun()}.
     */
    public final void runCycle() {
        if (!canRun()) {
            System.out.println("  [" + name + "] REFUSED to run a cycle: " + cannotRunReason());
            return;
        }

        int taken = 0;
        while (taken < visitorsPerCycle && !waitingLine.isEmpty()) {
            Visitor visitor = waitingLine.poll();
            servedHistory.add(visitor);
            PARK_WIDE_SERVED.incrementAndGet();
            taken++;
            System.out.println("    taking " + visitor.getName() + " (id " + visitor.getId() + ") from the line");
        }
        cyclesRun++;

        if (taken == 0) {
            System.out.println("  [" + name + "] cycle " + cyclesRun
                    + " completed to an empty house (0 visitors); cycles run today: " + cyclesRun);
        } else {
            System.out.println("  [" + name + "] cycle " + cyclesRun + " completed with " + taken
                    + " visitor(s); history now holds " + servedHistory.size() + " visit(s).");
        }
    }

    /**
     * @return true when this kind of attraction may run a cycle right now
     */
    protected abstract boolean canRun();

    /**
     * @return a short explanation of why the last cycle could not run
     */
    protected abstract String cannotRunReason();

    // ------------------------------------------------------------------
    // Operator management (Part 2)
    // ------------------------------------------------------------------

    /**
     * Assigns the member of staff who operates this attraction.
     *
     * @param operator the staff member; must not be null
     * @throws IllegalArgumentException when the operator is null
     */
    public void assignOperator(Staff operator) {
        Validation.requireNotNull(operator, "Operator");
        this.operator = operator;
        System.out.println("  [" + name + "] operator assigned: " + operator.getName()
                + " (staff id " + operator.getId() + ", " + operator.getRole() + ").");
    }

    /** Removes the operator, so the attraction cannot serve any more cycles. */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("  [" + name + "] no operator to remove.");
            return;
        }
        System.out.println("  [" + name + "] operator removed: " + operator.getName()
                + " (staff id " + operator.getId() + ").");
        operator = null;
    }

    // ------------------------------------------------------------------
    // Restore hooks used by ParkStorage (Part 7)
    // ------------------------------------------------------------------

    /**
     * Puts a visitor back into the waiting line when a saved park is restored.
     * It does not log, because the restore itself is reported once per
     * attraction by {@link ParkStorage#load(java.nio.file.Path)}.
     *
     * @param visitor the visitor that was waiting when the park was saved
     */
    public void restoreWaitingVisitor(Visitor visitor) {
        waitingLine.add(Validation.requireNotNull(visitor, "Visitor"));
    }

    /**
     * Puts a visitor back into the visit history when a saved park is restored.
     *
     * @param visitor the visitor that had already been served when the park was saved
     */
    public void restoreServedVisitor(Visitor visitor) {
        servedHistory.add(Validation.requireNotNull(visitor, "Visitor"));
    }

    /**
     * Restores the number of cycles already run today when a saved park is
     * loaded.
     *
     * @param cyclesSoFar a value of zero or more
     */
    public void restoreCyclesRun(int cyclesSoFar) {
        if (cyclesSoFar < 0) {
            throw new IllegalArgumentException("cyclesRun must not be negative, but was " + cyclesSoFar);
        }
        this.cyclesRun = cyclesSoFar;
    }

    // ------------------------------------------------------------------
    // Park-wide total (Part 8)
    // ------------------------------------------------------------------

    /** @return the number of visitors served by the whole park since the last reset. */
    public static int getParkWideServed() {
        return PARK_WIDE_SERVED.get();
    }

    /** Sets the park-wide served total back to zero, e.g. before a timed run. */
    public static void resetParkWideServed() {
        PARK_WIDE_SERVED.set(0);
        System.out.println("  [park total] the park-wide served counter is reset to 0.");
    }

    // ------------------------------------------------------------------
    // Accessors
    // ------------------------------------------------------------------

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getVisitorsPerCycle() {
        return visitorsPerCycle;
    }

    public int getCyclesRun() {
        return cyclesRun;
    }

    public Staff getOperator() {
        return operator;
    }

    public Queue<Visitor> getWaitingLine() {
        return waitingLine;
    }

    public List<Visitor> getServedHistory() {
        return servedHistory;
    }

    /** @return the kind, identifier and current state, in a readable form. */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id
                + ", name=" + name
                + ", operator=" + (operator == null ? "none" : operator.getName())
                + ", waiting=" + waitingLine.size()
                + ", served=" + servedHistory.size()
                + ", cycles=" + cyclesRun + '}';
    }
}
