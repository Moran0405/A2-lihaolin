import java.util.Objects;

/**
 * A park visitor (Part 1).
 *
 * <p>Every attribute is final and checked in the constructor, so a Visitor can
 * never be put into an invalid state; callers can read the fields but cannot
 * change them (encapsulation).</p>
 *
 * <p>Two Visitor objects are the same person when they carry the same ID - that
 * is what lets the park count a visitor who attends several attractions only
 * once (Part 6), and it is why {@link #equals(Object)} and {@link #hashCode()}
 * are based on the ID alone.</p>
 *
 * <p>Visitors implement {@link Comparable} so they can be ordered by age in
 * Part 1 and displayed by age in Part 4.</p>
 */
public class Visitor implements Comparable<Visitor> {

    /** Ticket type used when the caller does not supply one. */
    public static final String DEFAULT_TICKET_TYPE = "Standard";

    private final String id;           // digits only, positive
    private final String name;
    private final int age;
    private final String ticketType;   // the visitor-specific extra information

    /**
     * Full constructor.
     *
     * @param id         digits only and positive
     * @param name       non-blank
     * @param age        a sensible age
     * @param ticketType the visitor's ticket type; null or blank means "Standard"
     * @throws IllegalArgumentException when any argument would create an
     *                                  invalid visitor
     */
    public Visitor(String id, String name, int age, String ticketType) {
        this.id = Validation.requireId(id, "Visitor id");
        this.name = Validation.requireText(name, "Visitor name");
        this.age = Validation.requireAge(age);
        String type = (ticketType == null || ticketType.isBlank()) ? DEFAULT_TICKET_TYPE : ticketType;
        this.ticketType = Validation.requireText(type, "Ticket type");
    }

    /**
     * Convenience constructor: a visitor whose ticket type is not supplied gets
     * the sensible default {@link #DEFAULT_TICKET_TYPE}.
     *
     * @param id   digits only and positive
     * @param name non-blank
     * @param age  a sensible age
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET_TYPE);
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

    public String getTicketType() {
        return ticketType;
    }

    /**
     * Orders visitors by age, which is what "ordered by age" means in Part 1
     * and what {@link Attraction#displayHistoryByAge()} relies on in Part 4.
     * Visitors of the same age fall back to name and then ID so the order is
     * always stable and repeatable.
     *
     * @param other the visitor to compare with
     * @return a negative number, zero or a positive number
     */
    @Override
    public int compareTo(Visitor other) {
        if (other == null) {
            throw new NullPointerException("Cannot compare a Visitor with null");
        }
        int byAge = Integer.compare(this.age, other.age);
        if (byAge != 0) {
            return byAge;
        }
        int byName = this.name.compareTo(other.name);
        if (byName != 0) {
            return byName;
        }
        return this.id.compareTo(other.id);
    }

    /** @return every field in a readable form, e.g. for System.out.println. */
    @Override
    public String toString() {
        return "Visitor{id=" + id
                + ", name=" + name
                + ", age=" + age
                + ", ticketType=" + ticketType + '}';
    }

    /**
     * Two visitors are the same person when their IDs match; nothing else is
     * needed, because the park issues one ID per person.
     *
     * @param other the object to compare with
     * @return true when both objects describe the same visitor ID
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Visitor)) {
            return false;
        }
        Visitor visitor = (Visitor) other;
        return id.equals(visitor.id);
    }

    /**
     * Must agree with {@link #equals(Object)}: equal visitors produce equal hash
     * codes, which is required before a Visitor can be used in the Part 6 set.
     *
     * @return a hash code based on the visitor ID
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
