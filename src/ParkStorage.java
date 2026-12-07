import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Saves the whole park to storage and reads it back (Part 7).
 *
 * <p>Storage format - one record per line, comma separated, first field is the
 * record type:</p>
 *
 * <pre>
 * # comment line
 * STAFF,id,name,age,role
 * VISITOR,id,name,age,ticketType
 * ATTRACTION,RIDE|SHOW,id,name,visitorsPerCycle,cyclesRun,operatorId-or-
 * QUEUE,attractionId,visitorId
 * HISTORY,attractionId,visitorId
 * </pre>
 *
 * <p>Staff and visitors are written first, then attractions, then the queue and
 * history references, so the file can be read in one pass. A single file was
 * chosen over one file per attraction because the whole park is restored as one
 * unit: either you get the park or you get a clear error, with no half-loaded
 * folder. Free text is validated to contain no comma (see {@link Validation}),
 * so the format needs no escape characters.</p>
 *
 * <p>Failure policy: a missing file is reported and produces an empty park; a
 * malformed line is reported with its line number and skipped, so one bad line
 * never costs the rest of the data; an unreadable file throws
 * {@link IOException} for the caller to report.</p>
 */
public class ParkStorage {

    private static final String HEADER = "# PROG2004 A2 park backup v1";
    private static final String NO_OPERATOR = "-";

    /**
     * Writes every staff member, visitor, attraction, waiting line and visit
     * history to the file.
     *
     * @param park the park to save
     * @param file the file to write; missing parent directories are created
     * @throws IOException when the file cannot be written
     */
    public void save(Park park, Path file) throws IOException {
        Validation.requireNotNull(park, "Park");
        Validation.requireNotNull(file, "File");

        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);   // e.g. the data/ folder on first run
        }

        Map<String, Staff> staffById = new LinkedHashMap<>();
        Map<String, Visitor> visitorById = new LinkedHashMap<>();
        for (Attraction attraction : park.getAttractions().values()) {
            if (attraction.getOperator() != null) {
                staffById.putIfAbsent(attraction.getOperator().getId(), attraction.getOperator());
            }
            for (Visitor visitor : attraction.getWaitingLine()) {
                visitorById.putIfAbsent(visitor.getId(), visitor);
            }
            for (Visitor visitor : attraction.getServedHistory()) {
                visitorById.putIfAbsent(visitor.getId(), visitor);
            }
        }

        int records = 0;
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write(HEADER);
            writer.newLine();
            records++;

            for (Staff staff : staffById.values()) {
                writer.write(String.join(",", "STAFF", staff.getId(), staff.getName(),
                        String.valueOf(staff.getAge()), staff.getRole()));
                writer.newLine();
                records++;
            }
            for (Visitor visitor : visitorById.values()) {
                writer.write(String.join(",", "VISITOR", visitor.getId(), visitor.getName(),
                        String.valueOf(visitor.getAge()), visitor.getTicketType()));
                writer.newLine();
                records++;
            }
            for (Attraction attraction : park.getAttractions().values()) {
                writer.write(String.join(",", "ATTRACTION", kindOf(attraction), attraction.getId(),
                        attraction.getName(), String.valueOf(attraction.getVisitorsPerCycle()),
                        String.valueOf(attraction.getCyclesRun()),
                        attraction.getOperator() == null ? NO_OPERATOR : attraction.getOperator().getId()));
                writer.newLine();
                records++;

                for (Visitor visitor : attraction.getWaitingLine()) {
                    writer.write(String.join(",", "QUEUE", attraction.getId(), visitor.getId()));
                    writer.newLine();
                    records++;
                }
                for (Visitor visitor : attraction.getServedHistory()) {
                    writer.write(String.join(",", "HISTORY", attraction.getId(), visitor.getId()));
                    writer.newLine();
                    records++;
                }
            }
        }
        System.out.println("[ParkStorage] saved " + park.getAttractions().size() + " attraction(s), "
                + visitorById.size() + " visitor(s) and " + records + " record(s) to " + file.toAbsolutePath());
    }

    /**
     * Rebuilds a park from the file.
     *
     * @param file the file to read
     * @return the restored park; an empty park when the file does not exist
     * @throws IOException when the file exists but cannot be read
     */
    public Park load(Path file) throws IOException {
        Validation.requireNotNull(file, "File");
        Park park = new Park();

        if (!Files.exists(file)) {
            System.out.println("[ParkStorage] WARNING: '" + file + "' does not exist - "
                    + "starting with an empty park.");
            return park;
        }

        Map<String, Staff> staffById = new LinkedHashMap<>();
        Map<String, Visitor> visitorById = new LinkedHashMap<>();
        List<String[]> pendingQueue = new ArrayList<>();
        List<String[]> pendingHistory = new ArrayList<>();
        int skipped = 0;
        int attractionsRestored = 0;

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank() || line.trim().startsWith("#")) {
                    continue;
                }
                try {
                    String[] parts = line.split(",", -1);
                    String type = parts[0].trim().toUpperCase(Locale.ROOT);
                    switch (type) {
                        case "STAFF": {
                            requireFieldCount(parts, 5);
                            Staff staff = new Staff(parts[1], parts[2],
                                    Integer.parseInt(parts[3]), parts[4]);
                            staffById.put(staff.getId(), staff);
                            break;
                        }
                        case "VISITOR": {
                            requireFieldCount(parts, 5);
                            Visitor visitor = new Visitor(parts[1], parts[2],
                                    Integer.parseInt(parts[3]), parts[4]);
                            visitorById.put(visitor.getId(), visitor);
                            break;
                        }
                        case "ATTRACTION": {
                            requireFieldCount(parts, 7);
                            Attraction attraction = createAttraction(parts[1].trim(), parts[2],
                                    parts[3], Integer.parseInt(parts[4]));
                            attraction.restoreCyclesRun(Integer.parseInt(parts[5]));
                            String operatorId = parts[6].trim();
                            if (!NO_OPERATOR.equals(operatorId)) {
                                Staff operator = staffById.get(operatorId);
                                if (operator == null) {
                                    System.out.println("[ParkStorage] WARNING: line " + lineNumber
                                            + " refers to unknown operator id '" + operatorId
                                            + "' - restoring the attraction without an operator.");
                                } else {
                                    attraction.assignOperator(operator);
                                }
                            }
                            park.register(attraction);   // rejects duplicate IDs
                            attractionsRestored++;
                            break;
                        }
                        case "QUEUE": {
                            requireFieldCount(parts, 3);
                            pendingQueue.add(new String[]{parts[1].trim(), parts[2].trim()});
                            break;
                        }
                        case "HISTORY": {
                            requireFieldCount(parts, 3);
                            pendingHistory.add(new String[]{parts[1].trim(), parts[2].trim()});
                            break;
                        }
                        default:
                            throw new IllegalArgumentException("unknown record type '" + parts[0] + "'");
                    }
                } catch (RuntimeException ex) {
                    skipped++;
                    System.out.println("[ParkStorage] WARNING: skipped malformed line " + lineNumber
                            + " (" + ex.getMessage() + ").");
                }
            }
        } catch (NoSuchFileException ex) {
            System.out.println("[ParkStorage] WARNING: '" + file + "' disappeared while reading - "
                    + "starting with an empty park.");
            return park;
        }

        // Queue and history records can only be applied once every attraction
        // and visitor has been read, whatever order the file happens to be in.
        for (String[] reference : pendingQueue) {
            Attraction attraction = park.getAttractions().get(reference[0]);
            Visitor visitor = visitorById.get(reference[1]);
            if (attraction == null || visitor == null) {
                System.out.println("[ParkStorage] WARNING: queue reference " + reference[0]
                        + "/" + reference[1] + " cannot be restored.");
                continue;
            }
            attraction.restoreWaitingVisitor(visitor);
        }
        for (String[] reference : pendingHistory) {
            Attraction attraction = park.getAttractions().get(reference[0]);
            Visitor visitor = visitorById.get(reference[1]);
            if (attraction == null || visitor == null) {
                System.out.println("[ParkStorage] WARNING: history reference " + reference[0]
                        + "/" + reference[1] + " cannot be restored.");
                continue;
            }
            attraction.restoreServedVisitor(visitor);
        }

        System.out.println("[ParkStorage] loaded " + attractionsRestored + " attraction(s) from "
                + file.toAbsolutePath() + (skipped == 0 ? " with no errors."
                : " and skipped " + skipped + " malformed line(s)."));
        return park;
    }

    /**
     * @return the record kind used for this attraction in the file
     */
    private static String kindOf(Attraction attraction) {
        // Add a branch here when a new kind of attraction is introduced.
        if (attraction instanceof Ride) {
            return "RIDE";
        }
        if (attraction instanceof Show) {
            return "SHOW";
        }
        throw new IllegalArgumentException("unsupported attraction kind: " + attraction.getClass().getName());
    }

    /**
     * @return a new attraction of the requested kind
     */
    private static Attraction createAttraction(String kind, String id, String name, int visitorsPerCycle) {
        if ("RIDE".equalsIgnoreCase(kind)) {
            return new Ride(id, name, visitorsPerCycle);
        }
        if ("SHOW".equalsIgnoreCase(kind)) {
            return new Show(id, name, visitorsPerCycle);
        }
        throw new IllegalArgumentException("unknown attraction kind '" + kind + "'");
    }

    /**
     * @throws IllegalArgumentException when the record does not have the
     *                                  expected number of fields
     */
    private static void requireFieldCount(String[] parts, int expected) {
        if (parts.length != expected) {
            throw new IllegalArgumentException("expected " + expected + " fields but found " + parts.length);
        }
    }
}
