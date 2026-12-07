/**
 * A ride attraction (e.g. roller coaster, carousel).
 * <p>
 * A ride only runs when it has an operator, at least one visitor waiting, and
 * it is not closed for inspection. Rides can be inspected, so this class
 * honours the {@link Inspectable} contract.
 *
 * @author Hao han
 * @studentId 25258680
 */
public class Ride extends Attraction implements Inspectable {

    /** Whether the ride is currently shut for inspection. */
    private boolean closed;

    /** Inspection report recorded by the most recent inspection. */
    private String inspectionReport = "No inspection recorded yet.";

    /**
     * Constructs a ride.
     *
     * @param rideId      unique numeric ride ID
     * @param name        ride name
     * @param maxPerCycle maximum visitors admitted per cycle
     */
    public Ride(String rideId, String name, int maxPerCycle) {
        super(rideId, name, maxPerCycle);
    }

    @Override
    public String getType() {
        return "Ride";
    }

    /**
     * Ride rule: refuses to run without an operator, with an empty queue, or
     * while closed for inspection.
     *
     * @return null if allowed, otherwise the refusal reason
     */
    @Override
    protected String refusalReason() {
        if (getOperator() == null) {
            return "no operator assigned";
        }
        if (closed) {
            return "closed for inspection";
        }
        if (getWaitingLine().isEmpty()) {
            return "waiting line is empty";
        }
        return null;
    }

    // ------------------------------------------------------------------
    // Inspectable contract
    // ------------------------------------------------------------------

    @Override
    public void closeForInspection() {
        closed = true;
        System.out.printf("[%s] Closed for inspection; cannot take visitors until reopened.%n", getName());
    }

    @Override
    public void reopen() {
        closed = false;
        System.out.printf("[%s] Inspection finished; reopened to visitors.%n", getName());
    }

    @Override
    public void recordInspectionResult(String inspectorId, String result) {
        this.inspectionReport = "Inspector " + inspectorId + ": " + result;
        System.out.printf("[%s] Inspection recorded -> %s%n", getName(), inspectionReport);
    }

    @Override
    public boolean isClosed() {
        return closed;
    }

    @Override
    public String getInspectionReport() {
        return inspectionReport;
    }
}
