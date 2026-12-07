/**
 * A member of park staff who operates attractions and can perform safety
 * inspections on anything that is {@link Inspectable}.
 *
 * @author Hao han
 * @studentId 25258680
 */
public class Staff extends Person {

    /** Job role, e.g. "Senior Operator" or "Inspector". */
    private String role;

    /** Number of years the staff member has worked at the park. */
    private int yearsOfService;

    /**
     * Full constructor with all role details.
     *
     * @param id             numeric-only staff ID
     * @param name           staff name
     * @param age            staff age (0-120)
     * @param role           job role
     * @param yearsOfService years employed at the park (>= 0)
     */
    public Staff(String id, String name, int age, String role, int yearsOfService) {
        super(id, name, age);
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Role cannot be blank.");
        }
        if (yearsOfService < 0) {
            throw new IllegalArgumentException("Years of service cannot be negative: " + yearsOfService);
        }
        this.role = role.trim();
        this.yearsOfService = yearsOfService;
    }

    /**
     * Convenience constructor with a default role and zero years of service.
     *
     * @param id   numeric-only staff ID
     * @param name staff name
     * @param age  staff age (0-120)
     */
    public Staff(String id, String name, int age) {
        this(id, name, age, "Operator", 0);
    }

    /** @return the staff member's job role */
    public String getRole() {
        return role;
    }

    /** @return years of service at the park */
    public int getYearsOfService() {
        return yearsOfService;
    }

    /**
     * Performs a safety inspection on an inspectable item. The item is closed
     * while the inspection is underway, the result is recorded, and the item
     * is reopened afterwards.
     *
     * @param item   the attraction or facility to inspect
     * @param result outcome of the inspection, e.g. "Passed - safe to operate"
     */
    public void performInspection(Inspectable item, String result) {
        if (item == null) {
            System.out.println("[Staff] Inspection failed: no inspectable item was supplied.");
            return;
        }
        System.out.printf("[Staff %s (%s)] begins inspection of %s.%n",
                getName(), role, item.getClass().getSimpleName());
        item.closeForInspection();
        item.recordInspectionResult(getId(), result);
        item.reopen();
        System.out.printf("[Staff %s] inspection completed and item is back in service.%n", getName());
    }

    @Override
    public String toString() {
        return String.format("[Staff %s | Name: %s | Age: %d | Role: %s | Years: %d]",
                getId(), getName(), getAge(), role, yearsOfService);
    }
}
