/**
 * Abstract base class for every person recorded in the park system.
 * <p>
 * Holds the shared identity details (numeric ID, name, age) and enforces
 * valid state through the constructor and controlled setters. External code
 * can read the information through getters but cannot put an object into an
 * invalid state.
 *
 * @author Hao han
 * @studentId 25258680
 */
public abstract class Person {

    /** Numeric-only identifier, immutable once created. */
    private final String id;
    private String name;
    private int age;

    /**
     * Constructs a Person with validation.
     *
     * @param id   numeric-only identifier
     * @param name person's full name
     * @param age  person's age (0-120)
     * @throws IllegalArgumentException if any field fails validation
     */
    protected Person(String id, String name, int age) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("ID must contain digits only: '" + id + "'");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank.");
        }
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Age must be between 0 and 120: " + age);
        }
        this.id = id;
        this.name = name.trim();
        this.age = age;
    }

    /** @return the numeric-only ID of this person */
    public String getId() {
        return id;
    }

    /** @return the person's name */
    public String getName() {
        return name;
    }

    /** @return the person's age */
    public int getAge() {
        return age;
    }

    /**
     * Updates the name, rejecting blank values so the object stays valid.
     *
     * @param name new name
     */
    protected void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank.");
        }
        this.name = name.trim();
    }

    /**
     * Updates the age, rejecting out-of-range values.
     *
     * @param age new age (0-120)
     */
    protected void setAge(int age) {
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Age must be between 0 and 120: " + age);
        }
        this.age = age;
    }

    /**
     * Returns a readable one-line summary used by System.out.println.
     *
     * @return human-readable details
     */
    @Override
    public String toString() {
        return String.format("[ID: %s | Name: %s | Age: %d]", id, name, age);
    }
}
