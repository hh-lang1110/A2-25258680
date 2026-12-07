import java.util.Comparator;
import java.util.Objects;

/**
 * A visitor who queues for and takes part in park attractions.
 * <p>
 * A visitor has a ticket type and height in addition to the shared identity
 * details. Visitors are naturally ordered by age (see {@link Comparable}),
 * and a second comparator orders by name then age. Two visitor objects refer
 * to the same person when their IDs match, which is reflected in
 * {@link #equals(Object)} and {@link #hashCode()}.
 *
 * @author Hao han
 * @studentId 25258680
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Ticket category: Adult, Child or Senior. */
    private final String ticketType;

    /** Height in centimetres, used for ride restrictions. */
    private final int heightCm;

    /**
     * Full constructor.
     *
     * @param id         numeric-only visitor ID
     * @param name       visitor name
     * @param age        visitor age (0-120)
     * @param ticketType Adult / Child / Senior
     * @param heightCm   height in centimetres (50-230)
     */
    public Visitor(String id, String name, int age, String ticketType, int heightCm) {
        super(id, name, age);
        if (ticketType == null || ticketType.isBlank()) {
            throw new IllegalArgumentException("Ticket type cannot be blank.");
        }
        if (heightCm < 50 || heightCm > 230) {
            throw new IllegalArgumentException("Height must be between 50 and 230 cm: " + heightCm);
        }
        this.ticketType = ticketType.trim();
        this.heightCm = heightCm;
    }

    /**
     * Convenience constructor defaulting to an Adult ticket and 170 cm height.
     *
     * @param id   numeric-only visitor ID
     * @param name visitor name
     * @param age  visitor age (0-120)
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, "Adult", 170);
    }

    /** @return the ticket category */
    public String getTicketType() {
        return ticketType;
    }

    /** @return height in centimetres */
    public int getHeightCm() {
        return heightCm;
    }

    /**
     * Two visitors are the same person when their numeric IDs are equal.
     *
     * @param o object to compare
     * @return true if both visitors share the same ID
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Visitor other = (Visitor) o;
        return getId().equals(other.getId());
    }

    /** @return hash code based on the visitor's ID */
    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    /**
     * Natural ordering: younger visitors first.
     *
     * @param other visitor to compare against
     * @return negative/zero/positive as in {@link Comparator}
     */
    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(getAge(), other.getAge());
    }

    /**
     * Secondary ordering: by name first, then by age when names tie.
     * This is independent of the age-based natural ordering.
     */
    public static final Comparator<Visitor> NAME_AGE_COMPARATOR =
            Comparator.comparing(Visitor::getName)
                    .thenComparingInt(Visitor::getAge);

    @Override
    public String toString() {
        return String.format("[Visitor %s | Name: %s | Age: %d | Ticket: %s | Height: %dcm]",
                getId(), getName(), getAge(), ticketType, heightCm);
    }
}
