/**
 * A show attraction (e.g. live stage performance).
 * <p>
 * A show runs whenever it has an operator, regardless of whether anyone is
 * waiting: a performance goes ahead even to an empty house, and an empty
 * performance still counts as one cycle. Shows cannot be inspected.
 *
 * @author Hao han
 * @studentId 25258680
 */
public class Show extends Attraction {

    /**
     * Constructs a show.
     *
     * @param showId      unique numeric show ID
     * @param name        show name
     * @param maxPerCycle maximum visitors admitted per cycle
     */
    public Show(String showId, String name, int maxPerCycle) {
        super(showId, name, maxPerCycle);
    }

    @Override
    public String getType() {
        return "Show";
    }

    /**
     * Show rule: refuses only when there is no operator. An empty queue does
     * not stop a performance.
     *
     * @return null if allowed, otherwise the refusal reason
     */
    @Override
    protected String refusalReason() {
        if (getOperator() == null) {
            return "no operator assigned";
        }
        return null;
    }
}
