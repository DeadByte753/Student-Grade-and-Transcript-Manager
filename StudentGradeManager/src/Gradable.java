/** Something that can report a grade point average. */
public interface Gradable {
    /** Returns the GPA, or 0.0 if there are no grades. */
    double calculateGPA();
}
