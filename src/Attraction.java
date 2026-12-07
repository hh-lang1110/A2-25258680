import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Shared backbone for every park attraction (rides and shows).
 * <p>
 * Holds the common state: identifier, name, operator, visitors per cycle,
 * number of cycles run, the FIFO waiting line and the served-visit history.
 * The shared machinery lives here once; each concrete subclass supplies its
 * own rule for whether a cycle is allowed to run through
 * {@link #refusalReason()}.
 * <p>
 * The class is abstract so a generic "attraction" that is neither a ride nor
 * a show cannot be instantiated.
 *
 * @author Hao han
 * @studentId 25258680
 */
public abstract class Attraction {

    /**
     * When true, status messages are suppressed. Used while seeding the demo
     * park at startup so the main menu appears without setup log noise.
     */
    public static boolean silent = false;

    /** Unique attraction identifier (numeric only). */
    private final String attractionId;

    /** Attraction display name. */
    private final String name;

    /** Maximum visitors admitted in one cycle. */
    private final int maxPerCycle;

    /** How many cycles have run today. */
    private int cyclesRun;

    /** Staff member currently operating this attraction (null if unassigned). */
    private Staff operator;

    /**
     * Waiting line, kept in arrival order. A {@link LinkedList}-backed
     * {@link Queue} fits FIFO serving with no fixed capacity.
     */
    private final Queue<Visitor> waitingLine = new LinkedList<>();

    /** Everyone served so far, in the order they were served. */
    private final List<Visitor> history = new ArrayList<>();

    /**
     * Common constructor for all attractions.
     *
     * @param attractionId unique numeric ID
     * @param name          attraction name
     * @param maxPerCycle   maximum visitors admitted per cycle (> 0)
     */
    protected Attraction(String attractionId, String name, int maxPerCycle) {
        if (attractionId == null || !attractionId.matches("\\d+")) {
            throw new IllegalArgumentException("Attraction ID must contain digits only: '" + attractionId + "'");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Attraction name cannot be blank.");
        }
        if (maxPerCycle <= 0) {
            throw new IllegalArgumentException("Visitors per cycle must be greater than 0: " + maxPerCycle);
        }
        this.attractionId = attractionId;
        this.name = name.trim();
        this.maxPerCycle = maxPerCycle;
    }

    /** @return the attraction's unique ID */
    public String getAttractionId() {
        return attractionId;
    }

    /** @return the attraction name */
    public String getName() {
        return name;
    }

    /** @return maximum visitors admitted per cycle */
    public int getMaxPerCycle() {
        return maxPerCycle;
    }

    /** @return number of cycles run today */
    public int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Restores the cycle counter from a backup file.
     *
     * @param cycles number of cycles recorded in the backup
     */
    protected void restoreCyclesRun(int cycles) {
        this.cyclesRun = Math.max(0, cycles);
    }

    /** @return the current operator, or null if none is assigned */
    public Staff getOperator() {
        return operator;
    }

    /** @return the waiting line (live queue) */
    public Queue<Visitor> getWaitingLine() {
        return waitingLine;
    }

    /** @return the served-visit history (live list) */
    public List<Visitor> getHistory() {
        return history;
    }

    /** @return short category label, e.g. "Ride" or "Show" */
    public abstract String getType();

    /**
     * Assigns (or replaces) the operator.
     *
     * @param staff the staff member to operate this attraction
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            if (!silent) {
                System.out.printf("[%s] Cannot assign: no staff member supplied.%n", name);
            }
            return;
        }
        this.operator = staff;
        if (!silent) {
            System.out.printf("[%s] Operator assigned: %s (%s).%n", name, staff.getName(), staff.getRole());
        }
    }

    /** Removes the current operator, if any. */
    public void removeOperator() {
        if (operator == null) {
            System.out.printf("[%s] No operator assigned; nothing to remove.%n", name);
            return;
        }
        System.out.printf("[%s] Operator removed: %s.%n", name, operator.getName());
        this.operator = null;
    }

    // ------------------------------------------------------------------
    // Part 3 - Waiting line
    // ------------------------------------------------------------------

    /**
     * Adds a visitor to the back of the waiting line.
     *
     * @param visitor visitor joining the line
     */
    public void addToLine(Visitor visitor) {
        if (visitor == null) {
            if (!silent) {
                System.out.println("[Line] Cannot add: visitor is null.");
            }
            return;
        }
        if (waitingLine.contains(visitor)) {
            if (!silent) {
                System.out.printf("[Line] %s is already waiting for %s; not added twice.%n",
                        visitor.getName(), name);
            }
            return;
        }
        waitingLine.offer(visitor);
        if (!silent) {
            System.out.printf("[Line] %s joined the waiting line for %s (%d waiting).%n",
                    visitor.getName(), name, waitingLine.size());
        }
    }

    /**
     * Removes and returns the visitor at the front of the line.
     *
     * @return the next visitor to serve, or null if the line is empty
     */
    public Visitor serveNext() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.printf("[Line] %s has an empty waiting line; nobody to serve.%n", name);
            return null;
        }
        System.out.printf("[Line] %s is next in line for %s and is called forward.%n",
                next.getName(), name);
        return next;
    }

    /** Prints every waiting visitor in arrival order. */
    public void displayWaitingLine() {
        System.out.printf("--- Waiting line for %s [%s] (%d waiting) ---", name, attractionId, waitingLine.size());
        if (waitingLine.isEmpty()) {
            System.out.println(" (empty)");
            return;
        }
        System.out.println();
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.printf("  %d. %s%n", position++, visitor);
        }
    }

    // ------------------------------------------------------------------
    // Part 4 - Visit history
    // ------------------------------------------------------------------

    /**
     * Records that a visitor has been served by this attraction.
     *
     * @param visitor served visitor
     */
    public void recordServed(Visitor visitor) {
        if (visitor == null) {
            if (!silent) {
                System.out.println("[History] Cannot record: visitor is null.");
            }
            return;
        }
        history.add(visitor);
        if (!silent) {
            System.out.printf("[History] %s recorded as served by %s (total served: %d).%n",
                    visitor.getName(), name, history.size());
        }
    }

    /**
     * Checks whether a visitor already appears in the history.
     *
     * @param visitor visitor to look for
     * @return true if the visitor has been served before
     */
    public boolean hasServed(Visitor visitor) {
        return visitor != null && history.contains(visitor);
    }

    /** @return how many visitors appear in the history */
    public int servedCount() {
        return history.size();
    }

    /** Prints the full history in original service order. */
    public void displayHistory() {
        System.out.printf("--- Visit history for %s [%s] (%d served) ---", name, attractionId, history.size());
        if (history.isEmpty()) {
            System.out.println(" (empty)");
            return;
        }
        System.out.println();
        int index = 1;
        for (Visitor visitor : history) {
            System.out.printf("  %d. %s%n", index++, visitor);
        }
    }

    /** Prints the history ordered by visitor age (natural ordering). */
    public void displayHistoryByAge() {
        List<Visitor> ordered = new ArrayList<>(history);
        ordered.sort(null); // natural ordering defined by Comparable<Visitor>
        System.out.printf("--- History for %s ordered by AGE (%d) ---", name, ordered.size());
        if (ordered.isEmpty()) {
            System.out.println(" (empty)");
            return;
        }
        System.out.println();
        int index = 1;
        for (Visitor visitor : ordered) {
            System.out.printf("  %d. %s (age %d)%n", index++, visitor, visitor.getAge());
        }
    }

    /** Prints the history ordered by name, then age for ties. */
    public void displayHistoryByNameThenAge() {
        List<Visitor> ordered = new ArrayList<>(history);
        ordered.sort(Visitor.NAME_AGE_COMPARATOR);
        System.out.printf("--- History for %s ordered by NAME then AGE (%d) ---", name, ordered.size());
        if (ordered.isEmpty()) {
            System.out.println(" (empty)");
            return;
        }
        System.out.println();
        int index = 1;
        for (Visitor visitor : ordered) {
            System.out.printf("  %d. %s%n", index++, visitor);
        }
    }

    // ------------------------------------------------------------------
    // Part 5 - Operating a cycle
    // ------------------------------------------------------------------

    /**
     * Subclass rule: why a cycle may refuse to run.
     *
     * @return null if the cycle is allowed to run, otherwise a reason string
     */
    protected abstract String refusalReason();

    /**
     * Runs one cycle using the shared machinery. Up to maxPerCycle visitors
     * are taken from the front of the line and moved into the history; the
     * cycle counter is incremented. Refusal cases are reported instead.
     *
     * @return the visitors served in this cycle (empty if the cycle refused)
     */
    public final List<Visitor> runCycle() {
        String reason = refusalReason();
        if (reason != null) {
            System.out.printf("[%s] Cycle refused: %s.%n", name, reason);
            return new ArrayList<>();
        }

        int batch = Math.min(maxPerCycle, waitingLine.size());
        List<Visitor> servedThisCycle = new ArrayList<>();
        for (int i = 0; i < batch; i++) {
            Visitor visitor = waitingLine.poll();
            if (visitor != null) {
                history.add(visitor);
                servedThisCycle.add(visitor);
            }
        }
        cyclesRun++;

        if (servedThisCycle.isEmpty()) {
            System.out.printf("[%s] Cycle #%d ran to an empty house (performance proceeds with no audience).%n",
                    name, cyclesRun);
        } else {
            StringBuilder names = new StringBuilder();
            for (Visitor visitor : servedThisCycle) {
                if (names.length() > 0) {
                    names.append(", ");
                }
                names.append(visitor.getName());
            }
            System.out.printf("[%s] Cycle #%d completed: %d visitor(s) served -> %s%n",
                    name, cyclesRun, servedThisCycle.size(), names);
        }
        return servedThisCycle;
    }

    @Override
    public String toString() {
        String op = operator == null ? "none" : operator.getName();
        return String.format("[%s %s | Name: %s | Operator: %s | Per cycle: %d | Cycles: %d | Waiting: %d | Served: %d]",
                getType(), attractionId, name, op, maxPerCycle, cyclesRun,
                waitingLine.size(), history.size());
    }
}
