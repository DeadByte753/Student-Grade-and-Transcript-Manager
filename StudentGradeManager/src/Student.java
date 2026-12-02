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

    /** Returns a transcript view of this student's current grades. */
    public Transcript getTranscript() { return new Transcript(); }

    /**
     * A printable transcript for the enclosing student. It is a non-static
     * inner class, so each Transcript belongs to one Student and reads that
     * student's private {@code grades} list directly through {@code Student.this}.
     */
    public class Transcript {
        /** Prints every grade with its letter grade, then the GPA. */
        public void print() {
            System.out.println("Transcript for " + getName() + " (" + getId() + ")");
            if (grades.isEmpty()) {
                System.out.println("No grades recorded yet.");
                return;
            }
            System.out.printf("%-20s %5s %7s %6s%n", "Course", "Units", "Grade", "Letter");
            for (Grade g : Student.this.grades) {
                System.out.printf("%-20s %5d %7.2f %6s%n",
                        g.getCourse(), g.getUnits(), g.getScore(), LetterGrade.fromScore(g.getScore()));
            }
            System.out.printf("GPA: %.2f%n", calculateGPA());
        }
    }
}
