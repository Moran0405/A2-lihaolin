import java.util.Objects;

/**
 * A member of park staff (Part 1).
 *
 * <p>Staff operate the park's attractions and carry out safety inspections.
 * Every attribute is final and validated in the constructor, so an invalid
 * Staff object cannot exist; the accessors only read.</p>
 */
public class Staff {

    /** Role used when the caller does not supply one. */
    public static final String DEFAULT_ROLE = "Attractions Attendant";

    private final String id;      // digits only, positive
    private final String name;
    private final int age;
    private final String role;    // the staff member's job at the park

    /**
     * Full constructor.
     *
     * @param id   digits only and positive
     * @param name non-blank
     * @param age  a sensible age
     * @param role the staff member's job, e.g. "Ride Operator"
     * @throws IllegalArgumentException when any argument would create an
     *                                  invalid staff member
     */
    public Staff(String id, String name, int age, String role) {
        this.id = Validation.requireId(id, "Staff id");
        this.name = Validation.requireText(name, "Staff name");
        this.age = Validation.requireAge(age);
        this.role = Validation.requireText(role, "Staff role");
    }

    /**
     * Convenience constructor: a staff member whose role is not supplied gets
     * the sensible default {@link #DEFAULT_ROLE}.
     *
     * @param id   digits only and positive
     * @param name non-blank
     * @param age  a sensible age
     */
    public Staff(String id, String name, int age) {
        this(id, name, age, DEFAULT_ROLE);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getRole() {
        return role;
    }

    /**
     * Inspects anything that honours the {@link Inspectable} contract - a ride,
     * a toilet, and in future a car park or first-aid station. The item is
     * closed for the length of the inspection, its outcome is recorded, and it
     * is reopened afterwards.
     *
     * @param item the item to inspect
     */
    public void performInspection(Inspectable item) {
        performInspection(item, "passed");
    }

    /**
     * Overload that lets the inspector record a specific outcome.
     *
     * @param item    the item to inspect
     * @param outcome a short description of the result, e.g. "passed - brakes"
     */
    public void performInspection(Inspectable item, String outcome) {
        Validation.requireNotNull(item, "Inspectable item");
        System.out.println("  [inspection] " + name + " (staff id " + id + ", " + role
                + ") starts inspecting a " + item.getClass().getSimpleName() + ".");
        item.closeForInspection();
        System.out.println("  [inspection] during the inspection the item is closed for use: "
                + item.getInspectionStatus() + " (closed = " + item.isClosedForInspection() + ")");
        item.recordInspectionOutcome(outcome);
        item.reopenAfterInspection();
        System.out.println("  [inspection] inspection finished; item state: " + item.getInspectionStatus());
    }

    /** @return every field in a readable form, e.g. for System.out.println. */
    @Override
    public String toString() {
        return "Staff{id=" + id
                + ", name=" + name
                + ", age=" + age
                + ", role=" + role + '}';
    }

    /**
     * Two staff objects are the same person when their IDs match.
     *
     * @param other the object to compare with
     * @return true when both objects describe the same staff ID
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Staff)) {
            return false;
        }
        Staff staff = (Staff) other;
        return id.equals(staff.id);
    }

    /** @return a hash code that agrees with {@link #equals(Object)}. */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
