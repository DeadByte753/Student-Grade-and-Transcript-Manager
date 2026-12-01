import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A student and the grades recorded for them. */
public class Student extends Person implements Gradable {
    private final List<Grade> grades = new ArrayList<>();

    public Student(String id, String name) {
        super(id, name);
    }

    @Override
    public String getRole() { return "Student"; }

    public List<Grade> getGrades() { return Collections.unmodifiableList(grades); }

    public void addGrade(Grade grade) { grades.add(grade); }

    /** Unit-weighted average of all grades, or 0 if there are none. */
    public double getWeightedAverage() {
        int totalUnits = 0;
        double total = 0;
        for (Grade g : grades) {
            totalUnits += g.getUnits();
            total += g.getScore() * g.getUnits();
        }
        return totalUnits == 0 ? 0 : total / totalUnits;
    }

    /** Same unit-weighted average the transcript shows, or 0.0 if there are no grades. */
    @Override
    public double calculateGPA() { return getWeightedAverage(); }
}
