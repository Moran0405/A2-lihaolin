import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * PROG2004 Assessment 2 - Theme Park Attraction and Visitor Management System.
 *
 * <p>Entry point. The main method is split into eight labelled sections, one per
 * part of the assessment brief. Each section builds its own objects and
 * demonstrates its own part, so the console output can be followed from top to
 * bottom. Every method that changes state logs what it did: the console is the
 * only window into the running system.</p>
 *
 * @author lihaolin
 */
public class AssignmentTwo {

    public static void main(String[] args) {

        System.out.println("==================================================");
        System.out.println("  PROG2004 A2 - Theme Park Backbone");
        System.out.println("==================================================");

        // ================================================================
        // Part 1 - People: Staff and Visitor
        // ================================================================
        System.out.println("\n--- Part 1: Staff and Visitors ---");

        // Two staff with a role, one relying on the default role.
        Staff ava = new Staff("9001", "Ava Thompson", 34, "Ride Operator");
        Staff ben = new Staff("9002", "Ben Carter", 28);
        Staff chloe = new Staff("9003", "Chloe Nguyen", 41, "Safety Inspector");
        System.out.println("  staff created:");
        System.out.println("    " + ava);
        System.out.println("    " + ben);
        System.out.println("    " + chloe);

        // Visitors, including one that uses the default ticket type.
        Visitor mia = new Visitor("1001", "Mia Patel", 12, "Child");
        Visitor noah = new Visitor("1002", "Noah Kim", 27);
        Visitor lily = new Visitor("1003", "Lily Chen", 8, "Child");
        Visitor ethan = new Visitor("1004", "Ethan Brown", 45, "Adult");
        System.out.println("  visitors created:");
        System.out.println("    " + mia);
        System.out.println("    " + noah);
        System.out.println("    " + lily);
        System.out.println("    " + ethan);

        // Visitors are Comparable, so sorting a plain List orders them by age.
        List<Visitor> byAge = new ArrayList<>(List.of(mia, noah, lily, ethan));
        Collections.sort(byAge);
        System.out.println("  the same visitors ordered by age:");
        for (Visitor visitor : byAge) {
            System.out.println("    " + visitor);
        }

        // Identity is the ID: a second object for the same person is "equal".
        Visitor miaAgain = new Visitor("1001", "Mia Patel", 12, "Child");
        System.out.println("  mia.equals(miaAgain) = " + mia.equals(miaAgain)
                + ", hashCode match = " + (mia.hashCode() == miaAgain.hashCode()));

        // Validation in the constructor keeps an invalid object from existing.
        try {
            new Visitor("10A1", "Bad Id", 20);
        } catch (IllegalArgumentException ex) {
            System.out.println("  rejected invalid visitor id: " + ex.getMessage());
        }
        try {
            new Visitor("1009", "   ", 20);
        } catch (IllegalArgumentException ex) {
            System.out.println("  rejected blank visitor name: " + ex.getMessage());
        }
        try {
            new Visitor("1009", "Too Old", 200);
        } catch (IllegalArgumentException ex) {
            System.out.println("  rejected silly visitor age: " + ex.getMessage());
        }

        // ================================================================
        // Part 2 - Attractions: Ride, Show and Toilet (+ inspection)
        // ================================================================
        System.out.println("\n--- Part 2: Attractions and Inspections ---");

        Ride thunderLoop = new Ride("R-01", "Thunder Loop", 2);
        Show dolphinShow = new Show("S-01", "Dolphin Arena Show", 5);
        Toilet northToilet = new Toilet("T-01", "North Gate Toilet");
        System.out.println("  created: " + thunderLoop);
        System.out.println("  created: " + dolphinShow);
        System.out.println("  created: " + northToilet);

        // Assign, remove and re-assign an operator.
        thunderLoop.assignOperator(ava);
        dolphinShow.assignOperator(ben);
        System.out.println("  with operator: " + thunderLoop);
        System.out.println("  with operator: " + dolphinShow);
        dolphinShow.removeOperator();
        System.out.println("  after removal: " + dolphinShow);
        dolphinShow.assignOperator(ben);

        // Show the closed state explicitly, then let a staff member run the
        // whole inspection through the shared Inspectable contract.
        thunderLoop.closeForInspection();
        System.out.println("  ride closed for inspection? " + thunderLoop.isClosedForInspection());
        System.out.println("  ride status: " + thunderLoop.getInspectionStatus());
        thunderLoop.reopenAfterInspection();

        chloe.performInspection(thunderLoop, "passed - brakes and restraints checked");
        chloe.performInspection(northToilet, "passed - cleaned and restocked");

        // A ride and a toilet share no ancestor, yet one contract inspects both.
        // A show is deliberately not inspectable (see the brief's table).
        System.out.println("  a Show is Inspectable? " + (dolphinShow instanceof Inspectable)
                + " (the brief's table says a show need not be inspected)");

        // ================================================================
        // Part 3 - The waiting line
        // ================================================================
        System.out.println("\n--- Part 3: The Waiting Line ---");

        Ride riverRapids = new Ride("R-02", "River Rapids", 3);
        riverRapids.assignOperator(ava);
        riverRapids.joinQueue(mia);
        riverRapids.joinQueue(noah);
        riverRapids.joinQueue(lily);
        riverRapids.joinQueue(ethan);
        riverRapids.displayWaitingLine();

        Visitor nextInLine = riverRapids.serveNextVisitor();
        System.out.println("  removed from the front of the line: "
                + (nextInLine == null ? "nobody" : nextInLine.getName()));
        riverRapids.displayWaitingLine();

        // An empty line must be handled, not crash.
        Ride quietRide = new Ride("R-05", "Quiet Ride", 2);
        quietRide.serveNextVisitor();

        // ================================================================
        // Part 4 - The visit history
        // ================================================================
        System.out.println("\n--- Part 4: The Visit History ---");

        Show historyStage = new Show("S-02", "History Demo Stage", 3);
        // Two more visitors so the age order and the name order clearly differ.
        Visitor zoeAdams = new Visitor("1005", "Zoe Adams", 19, "Student");
        Visitor aaronZhang = new Visitor("1006", "Aaron Zhang", 33, "Adult");
        historyStage.recordServed(mia);
        historyStage.recordServed(noah);
        historyStage.recordServed(lily);
        historyStage.recordServed(zoeAdams);
        historyStage.recordServed(aaronZhang);
        historyStage.recordServed(mia);   // the same visitor twice: allowed in a history
        historyStage.displayHistory();
        System.out.println("  hasServed(noah) = " + historyStage.hasServed(noah));
        System.out.println("  hasServed(ethan) = " + historyStage.hasServed(ethan));
        System.out.println("  servedCount() = " + historyStage.servedCount());
        historyStage.displayHistoryByAge();
        historyStage.displayHistoryBySecondKey();

        // ================================================================
        // Part 5 - Operating an attraction
        // ================================================================
        System.out.println("\n--- Part 5: Operating Attractions ---");

        Ride cometCoaster = new Ride("R-03", "Comet Coaster", 2);
        Show acrobatShow = new Show("S-03", "Acrobat Show", 4);
        cometCoaster.assignOperator(ava);
        acrobatShow.assignOperator(ben);
        cometCoaster.joinQueue(mia);
        cometCoaster.joinQueue(noah);
        cometCoaster.joinQueue(lily);
        acrobatShow.joinQueue(ethan);
        acrobatShow.joinQueue(lily);

        System.out.println("  before any cycle:");
        System.out.println("    " + cometCoaster);
        System.out.println("    " + acrobatShow);
        cometCoaster.runCycle();
        acrobatShow.runCycle();
        System.out.println("  after one cycle each:");
        System.out.println("    " + cometCoaster);
        System.out.println("    " + acrobatShow);
        cometCoaster.runCycle();   // serves the last visitor still waiting

        // A ride refuses when nobody is waiting...
        Ride ghostTrain = new Ride("R-04", "Ghost Train", 3);
        ghostTrain.assignOperator(ava);
        ghostTrain.runCycle();

        // ...and refuses while it is closed for inspection.
        cometCoaster.closeForInspection();
        cometCoaster.joinQueue(ethan);
        cometCoaster.runCycle();
        cometCoaster.reopenAfterInspection();
        cometCoaster.runCycle();   // now it runs again

        // A show goes ahead to an empty house and still counts the cycle...
        acrobatShow.runCycle();
        // ...but it still needs an operator.
        acrobatShow.removeOperator();
        acrobatShow.runCycle();

        // ================================================================
        // Part 6 - Managing the park
        // ================================================================
        System.out.println("\n--- Part 6: Managing the Park ---");

        Park park = new Park();
        park.register(cometCoaster);
        park.register(acrobatShow);
        park.register(riverRapids);
        System.out.println("  attractions registered: " + park.attractionCount());

        park.findById("S-03");
        park.findById("R-99");
        try {
            park.register(new Ride("R-03", "Comet Coaster Copy", 2));
        } catch (IllegalArgumentException ex) {
            System.out.println("  duplicate registration rejected: " + ex.getMessage());
        }

        park.reportVisitorCounts();
        System.out.println("  total cycles run in the park: " + park.totalCycles());

        int seats = 0;
        for (Attraction attraction : park.getAttractions().values()) {
            seats += attraction.getServedHistory().size();
        }
        Set<Visitor> distinct = park.distinctVisitors();
        System.out.println("  seats served in total: " + seats);
        System.out.println("  distinct visitors admitted: " + distinct.size() + " -> " + namesOf(distinct));
        System.out.println("  (a visitor who attended two attractions counts twice in the seats, once here)");

        // ================================================================
        // Part 7 - Backing up and restoring the park
        // ================================================================
        System.out.println("\n--- Part 7: Backup and Restore ---");

        Path dataDirectory = Path.of("data");
        Path parkFile = dataDirectory.resolve("park.txt");

        // Build a park with operators, some visitors still waiting and some
        // already served.
        Park sourcePark = new Park();
        Ride backupCoaster = new Ride("R-10", "Backup Coaster", 2);
        Show backupTheatre = new Show("S-10", "Backup Theatre", 4);
        backupCoaster.assignOperator(ava);
        backupTheatre.assignOperator(ben);
        backupCoaster.joinQueue(mia);
        backupCoaster.joinQueue(noah);
        backupCoaster.joinQueue(lily);
        backupCoaster.runCycle();      // Mia and Noah are served, Lily still waits
        backupTheatre.joinQueue(ethan);
        backupTheatre.joinQueue(lily);
        backupTheatre.runCycle();      // both are served
        sourcePark.register(backupCoaster);
        sourcePark.register(backupTheatre);

        try {
            ParkStorage storage = new ParkStorage();
            storage.save(sourcePark, parkFile);

            // Load into a fresh park and compare the state, attraction by
            // attraction, including the operator and the order of each queue
            // and history.
            Park restoredPark = storage.load(parkFile);
            Attraction restoredCoaster = restoredPark.findById("R-10");
            Attraction restoredTheatre = restoredPark.findById("S-10");
            System.out.println("  source  : " + backupCoaster);
            System.out.println("  restored: " + restoredCoaster);
            System.out.println("  source  : " + backupTheatre);
            System.out.println("  restored: " + restoredTheatre);
            boolean statesMatch = sameAttractionState(backupCoaster, restoredCoaster)
                    && sameAttractionState(backupTheatre, restoredTheatre);
            System.out.println("  restored state matches the saved state: " + (statesMatch ? "YES" : "NO"));

            // A missing file is reported and produces an empty park.
            Path missingFile = dataDirectory.resolve("missing-park.txt");
            Files.deleteIfExists(missingFile);
            Park emptyPark = storage.load(missingFile);
            System.out.println("  park loaded from a missing file holds "
                    + emptyPark.attractionCount() + " attraction(s) (expected 0)");

            // A corrupted file keeps every good record and only skips the bad
            // lines.
            List<String> damagedLines = new ArrayList<>(Files.readAllLines(parkFile));
            damagedLines.add("ATTRACTION,RIDE");
            damagedLines.add("THIS IS NOT A RECORD");
            damagedLines.add("QUEUE,R-10,9999");
            Path corruptFile = dataDirectory.resolve("park-corrupt.txt");
            Files.write(corruptFile, damagedLines);
            Park recoveredPark = storage.load(corruptFile);
            Attraction recoveredCoaster = recoveredPark.findById("R-10");
            System.out.println("  park recovered from the corrupted file holds "
                    + recoveredPark.attractionCount() + " attraction(s) (expected 2)");
            System.out.println("  the coaster's waiting line survived: "
                    + (recoveredCoaster != null && !recoveredCoaster.getWaitingLine().isEmpty()));

            // An unreadable path (here a directory) is reported, not fatal.
            try {
                storage.load(dataDirectory);
            } catch (IOException ex) {
                System.out.println("  unreadable path handled gracefully: "
                        + ex.getClass().getSimpleName() + " - the program carries on");
            }
        } catch (IOException ex) {
            System.out.println("  backup/restore failed: " + ex.getMessage() + " - the program carries on");
        }

        // ================================================================
        // Part 8 - Running the park concurrently
        // ================================================================
        System.out.println("\n--- Part 8: Concurrency ---");

        // The counter is park-wide, so reset it to show only this run.
        Attraction.resetParkWideServed();

        Ride speedway = new Ride("R-20", "Speedway", 2);
        Show stuntShow = new Show("S-20", "Stunt Show", 3);
        Ride ferrisWheel = new Ride("R-21", "Ferris Wheel", 4);
        speedway.assignOperator(ava);
        stuntShow.assignOperator(ben);
        ferrisWheel.assignOperator(chloe);
        for (Visitor visitor : List.of(mia, noah, lily, ethan)) {
            speedway.joinQueue(visitor);
            stuntShow.joinQueue(visitor);
            ferrisWheel.joinQueue(visitor);
        }

        Park busyPark = new Park();
        busyPark.register(speedway);
        busyPark.register(stuntShow);
        busyPark.register(ferrisWheel);
        System.out.println("  running " + busyPark.attractionCount()
                + " attractions at the same time, 4 cycles each");

        ExecutorService pool = Executors.newFixedThreadPool(3);   // one worker per attraction
        try {
            Future<?> speedwayJob = pool.submit(() -> runCycles(speedway, 4));
            Future<?> stuntShowJob = pool.submit(() -> runCycles(stuntShow, 4));
            Future<?> ferrisWheelJob = pool.submit(() -> runCycles(ferrisWheel, 4));

            pool.shutdown();   // no more jobs can be submitted
            if (!pool.awaitTermination(10, TimeUnit.SECONDS)) {
                System.out.println("  [Part 8] the workers did not finish in time - stopping them");
                pool.shutdownNow();
            }
            // get() re-throws any failure inside a worker, so the main thread
            // only reports the total once every job has really finished.
            speedwayJob.get();
            stuntShowJob.get();
            ferrisWheelJob.get();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            System.out.println("  [Part 8] interrupted while waiting for the workers: " + ex.getMessage());
        } catch (ExecutionException ex) {
            System.out.println("  [Part 8] a worker failed: " + ex.getCause());
        } finally {
            pool.shutdownNow();
        }

        int seatsThisRun = speedway.getServedHistory().size()
                + stuntShow.getServedHistory().size()
                + ferrisWheel.getServedHistory().size();
        System.out.println("  all workers finished; every attraction stopped.");
        System.out.println("  final park-wide served total = " + Attraction.getParkWideServed());
        System.out.println("  cross-check, seats in the three histories = " + seatsThisRun);
        System.out.println("  cycles run by each: " + speedway.getName() + "=" + speedway.getCyclesRun()
                + ", " + stuntShow.getName() + "=" + stuntShow.getCyclesRun()
                + ", " + ferrisWheel.getName() + "=" + ferrisWheel.getCyclesRun());

        System.out.println("\n=== Demonstration complete ===");
    }

    // ------------------------------------------------------------------
    // Small helpers that keep main readable
    // ------------------------------------------------------------------

    /**
     * Runs a fixed number of cycles for one attraction. Each worker thread calls
     * this for its own attraction, so the shared counter is the only state that
     * needs protecting.
     *
     * @param attraction the attraction to run
     * @param cycles     how many cycles to attempt
     */
    private static void runCycles(Attraction attraction, int cycles) {
        System.out.println("  [thread " + Thread.currentThread().getName() + "] "
                + attraction.getName() + " starts " + cycles + " cycles");
        for (int cycle = 0; cycle < cycles; cycle++) {
            attraction.runCycle();
        }
    }

    /**
     * @return every visitor's full details in iteration order, so two queues or
     *         histories can be compared field by field
     */
    private static String visitorDetails(Collection<Visitor> visitors) {
        List<String> details = new ArrayList<>();
        for (Visitor visitor : visitors) {
            details.add(visitor.toString());
        }
        return String.join("|", details);
    }

    /** @return the operator's ID, or "-" when no operator is assigned */
    private static String operatorId(Attraction attraction) {
        return attraction.getOperator() == null ? "-" : attraction.getOperator().getId();
    }

    /**
     * @return true when two attractions have the same identity, operator and
     *         exactly the same waiting line and history in the same order
     */
    private static boolean sameAttractionState(Attraction expected, Attraction actual) {
        if (expected == null || actual == null) {
            return false;
        }
        return expected.getId().equals(actual.getId())
                && expected.getName().equals(actual.getName())
                && expected.getVisitorsPerCycle() == actual.getVisitorsPerCycle()
                && expected.getCyclesRun() == actual.getCyclesRun()
                && operatorId(expected).equals(operatorId(actual))
                && visitorDetails(expected.getWaitingLine()).equals(visitorDetails(actual.getWaitingLine()))
                && visitorDetails(expected.getServedHistory()).equals(visitorDetails(actual.getServedHistory()));
    }

    /** @return "Name(id), Name(id), ..." for a readable report */
    private static String namesOf(Collection<Visitor> visitors) {
        List<String> names = new ArrayList<>();
        for (Visitor visitor : visitors) {
            names.add(visitor.getName() + "(" + visitor.getId() + ")");
        }
        return String.join(", ", names);
    }
}
