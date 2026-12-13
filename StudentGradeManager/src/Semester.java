public enum Semester {
    FIRST_SEMESTER("1st Semester"),
    SECOND_SEMESTER("2nd Semester"),
    SUMMER("Summer");

    private final String label;

    Semester(String label) {
        this.label = label;
    }

    @Override
    public String toString() { return label; }
}
