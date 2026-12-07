/**
 * Contract for anything in the park that staff can inspect for safety.
 * <p>
 * The contract deliberately contains only inspection-related behaviour:
 * closing the item while it is inspected, recording the inspection result,
 * reporting the current status and returning the inspection report. It does
 * not contain anything specific to running an attraction, so unrelated items
 * such as toilets can honour the same contract.
 *
 * @author Hao han
 * @studentId 25258680
 */
public interface Inspectable {

    /** Closes the item so it cannot be used while an inspection is underway. */
    void closeForInspection();

    /** Reopens the item after the inspection has finished. */
    void reopen();

    /**
     * Records the outcome of the inspection.
     *
     * @param inspectorId staff ID of the inspector
     * @param result     inspection outcome, e.g. "Passed"
     */
    void recordInspectionResult(String inspectorId, String result);

    /** @return true if the item is currently closed for inspection */
    boolean isClosed();

    /** @return the recorded inspection report, or a default message if none */
    String getInspectionReport();
}
