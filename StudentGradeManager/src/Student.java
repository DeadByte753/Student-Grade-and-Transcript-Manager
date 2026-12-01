import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A student and the grades recorded for them. */
public class Student {
    private final String id;
    private final String name;
    private final List<Grade> grades = new ArrayList<>();

    public Student(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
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
}
