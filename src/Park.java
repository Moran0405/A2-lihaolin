import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Holds and manages every attraction in the park (Part 6, used again by Parts 7
 * and 8).
 *
 * <p>Collection choices and why:</p>
 * <ul>
 *   <li>attractions: {@link LinkedHashMap} keyed by attraction ID. A map turns
 *       "find the attraction with this ID" into one lookup instead of a scan,
 *       and the linked variant keeps registration order so reports and the
 *       backup file are written in a predictable order.</li>
 *   <li>distinct visitors: {@link LinkedHashSet}. A set removes duplicates by
 *       {@code equals}/{@code hashCode}, so a visitor admitted by two
 *       attractions is only counted once; the linked variant keeps a stable
 *       order for printing.</li>
 * </ul>
 */
public class Park {

    private final Map<String, Attraction> attractions;

    /** Creates an empty park. */
    public Park() {
        this.attractions = new LinkedHashMap<>();
    }

    /**
     * Registers an attraction under its identifier.
     *
     * @param attraction the attraction to add
     * @throws IllegalArgumentException when the attraction is null or its ID is
     *                                  already registered
     */
    public void register(Attraction attraction) {
        Validation.requireNotNull(attraction, "Attraction");
        if (attractions.containsKey(attraction.getId())) {
            throw new IllegalArgumentException("an attraction with id " + attraction.getId()
                    + " is already registered in this park");
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println("  [park] registered " + attraction.getClass().getSimpleName() + " '"
                + attraction.getName() + "' (id " + attraction.getId() + "); park now holds "
                + attractions.size() + " attraction(s).");
    }

    /**
     * Looks an attraction up directly by its identifier.
     *
     * @param id the identifier to find
     * @return the attraction, or null when no attraction has that ID
     */
    public Attraction findById(String id) {
        Attraction found = (id == null) ? null : attractions.get(id);
        System.out.println("  [park] lookup id=" + id + " -> "
                + (found == null ? "not found" : "found " + found.getName() + " (" + found.getClass().getSimpleName() + ")"));
        return found;
    }

    /**
     * Reports how many seats every attraction has served so far. A visitor who
     * attended the same attraction twice counts as two seats.
     */
    public void reportVisitorCounts() {
        System.out.println("  [park] seats served per attraction:");
        if (attractions.isEmpty()) {
            System.out.println("    (no attractions registered)");
            return;
        }
        for (Attraction attraction : attractions.values()) {
            System.out.println("    - " + attraction.getName() + " (id " + attraction.getId() + "): "
                    + attraction.getServedHistory().size() + " seat(s)");
        }
    }

    /**
     * Collects every visitor served by every attraction into one set, so a
     * visitor who attended several attractions is only counted once.
     *
     * @return the distinct visitors, in the order they were first found
     */
    public Set<Visitor> distinctVisitors() {
        Set<Visitor> distinct = new LinkedHashSet<>();
        for (Attraction attraction : attractions.values()) {
            distinct.addAll(attraction.getServedHistory());
        }
        return distinct;
    }

    /** @return how many cycles every registered attraction has run today */
    public int totalCycles() {
        int total = 0;
        for (Attraction attraction : attractions.values()) {
            total += attraction.getCyclesRun();
        }
        return total;
    }

    /** @return how many attractions are registered */
    public int attractionCount() {
        return attractions.size();
    }

    /** @return the map of every attraction, keyed by ID (used when saving) */
    public Map<String, Attraction> getAttractions() {
        return attractions;
    }
}
