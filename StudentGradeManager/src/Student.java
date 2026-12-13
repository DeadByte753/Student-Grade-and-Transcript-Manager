import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Student extends Person implements Gradable {
    private final Program program;
    private final List<Grade> grades = new ArrayList<>();

    public Student(String id, String name, Program program) {
        super(id, name);
        this.program = program;
    }

    @Override
    public String getRole() { return "Student"; }

    public Program getProgram() { return program; }

    public List<Grade> getGrades() { return Collections.unmodifiableList(grades); }

    public void addGrade(Grade grade) { grades.add(grade); }

    public double getWeightedAverage() {
        int totalUnits = 0;
        double total = 0;
        for (Grade g : grades) {
            totalUnits += g.getUnits();
            total += g.getScore() * g.getUnits();
        }
        return totalUnits == 0 ? 0 : total / totalUnits;
    }

    @Override
    public double calculateGPA() { return getWeightedAverage(); }

    public Transcript getTranscript() { return new Transcript(); }

    public class Transcript {
        public void print() {
            System.out.println("Transcript for " + getName() + " (" + getId() + ") - " + program);
            if (grades.isEmpty()) {
                System.out.println("No grades recorded yet.");
                return;
            }
            System.out.printf("%-20s %5s %7s %6s %-15s%n", "Course", "Units", "Grade", "Letter", "Semester");
            for (Grade g : Student.this.grades) {
                System.out.printf("%-20s %5d %7.2f %6s %-15s%n",
                        g.getCourse(), g.getUnits(), g.getScore(),
                        LetterGrade.fromScore(g.getScore()), g.getSemester());
            }
            System.out.printf("GPA: %.2f%n", calculateGPA());
        }
    }
}
