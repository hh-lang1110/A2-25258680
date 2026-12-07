/**
 * A toilet facility in the park. It is not an attraction, but it must still
 * be inspected for safety, so it implements {@link Inspectable} independently
 * of the attraction family.
 *
 * @author Hao han
 * @studentId 25258680
 */
public class Toilet implements Inspectable {

    /** Location label, e.g. "Main Plaza". */
    private final String location;

    /** Whether the facility is currently shut for inspection. */
    private boolean closed;

    /** Most recent inspection report. */
    private String inspectionReport = "No inspection recorded yet.";

    /**
     * Constructs a toilet facility.
     *
     * @param location where the toilet is located
     */
    public Toilet(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Toilet location cannot be blank.");
        }
        this.location = location.trim();
    }

    /** @return the facility location */
    public String getLocation() {
        return location;
    }

    @Override
    public void closeForInspection() {
        closed = true;
        System.out.printf("[Toilet @ %s] Closed for inspection.%n", location);
    }

    @Override
    public void reopen() {
        closed = false;
        System.out.printf("[Toilet @ %s] Reopened after inspection.%n", location);
    }

    @Override
    public void recordInspectionResult(String inspectorId, String result) {
        this.inspectionReport = "Inspector " + inspectorId + ": " + result;
        System.out.printf("[Toilet @ %s] Inspection recorded -> %s%n", location, inspectionReport);
    }

    @Override
    public boolean isClosed() {
        return closed;
    }

    @Override
    public String getInspectionReport() {
        return inspectionReport;
    }

    @Override
    public String toString() {
        return String.format("[Toilet @ %s | Closed: %b | Report: %s]", location, closed, inspectionReport);
    }
}
