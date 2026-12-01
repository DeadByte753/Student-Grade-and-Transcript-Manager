/** Base type for everyone in the system: holds the shared ID and name. */
public abstract class Person {
    private final String id;
    private final String name;

    protected Person(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    /** The role this person plays, such as "Student" or "Instructor". */
    public abstract String getRole();

    @Override
    public String toString() {
        return getRole() + ": " + name + " (" + id + ")";
    }
}
