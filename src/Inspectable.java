/**
 * The contract shared by everything park staff can inspect (Part 2).
 *
 * <p>Declares the operations every inspectable item must support: reporting
 * its state, being closed while an inspection is underway, reopened afterwards,
 * and recording the outcome. It deliberately contains nothing specific to
 * attractions - a Toilet (and in future a car park or first-aid station) must
 * be able to honour it too.</p>
 */
public interface Inspectable {

    /** @return true while the item is closed because of an inspection. */
    boolean isClosedForInspection();

    /** Close the item so it cannot be used while the inspection runs. */
    void closeForInspection();

    /** Reopen the item after the inspection has finished. */
    void reopenAfterInspection();

    /** Store the outcome of the inspection (e.g. "passed", "failed: brakes"). */
    void recordInspectionOutcome(String outcome);

    /** @return a short human-readable description of the current state. */
    String getInspectionStatus();
}
