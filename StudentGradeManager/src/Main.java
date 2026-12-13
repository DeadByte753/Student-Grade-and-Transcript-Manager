import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/** Console menu. Keeps the students and calls InputReader and StudentFile. */
public class Main {
    private final Map<String, Student> students = new LinkedHashMap<>();
    private final InputReader in = new InputReader();

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.prompt("Choose an option: ");
            if (choice == null) {
                break;
            }
            switch (choice) {
                case "1": addStudent(); break;
                case "2": addGrade(); break;
                case "3": showTranscript(); break;
                case "4": saveToChosenFile(); break;
                case "5": loadFromChosenFile(); break;
                case "6": running = false; break;
                default: System.out.println("Invalid option. Enter a number from 1 to 6.");
            }
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("=== Student Grade Manager ===");
        System.out.println("1. Add Student");
        System.out.println("2. Add Grade");
        System.out.println("3. Show Transcript");
        System.out.println("4. Save");
        System.out.println("5. Load");
        System.out.println("6. Exit");
    }

    private void addStudent() {
        String id = in.promptId("Student ID: ");
        if (id == null) return;
        if (students.containsKey(id)) {
            System.out.println("A student with ID " + id + " already exists.");
            return;
        }
        String name = in.promptText("Student name: ");
        if (name == null) return;
        Program program = in.promptChoice("Program", Program.values());
        if (program == null) return;
        students.put(id, new Student(id, name, program));
        System.out.println("Added " + name + " (" + id + ", " + program + ").");
    }

    private void addGrade() {
        Student s = findStudent();
        if (s == null) return;
        String course = in.promptText("Course: ");
        if (course == null) return;
        Integer units = in.promptInt("Units: ", 1, 30);
        if (units == null) return;
        Double score = in.promptDouble("Grade (0-100): ", Grade.MIN_SCORE, Grade.MAX_SCORE);
        if (score == null) return;
        Semester semester = in.promptChoice("Semester", Semester.values());
        if (semester == null) return;
        s.addGrade(new Grade(course, units, score, semester));
        System.out.println("Added " + course + " (" + semester + ") for " + s.getName() + ".");
    }

    private void showTranscript() {
        Student s = findStudent();
        if (s == null) return;
        System.out.println();
        s.getTranscript().print();
    }

    private void saveToChosenFile() {
        String path = in.promptPath("students-" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HHmmss")) + ".csv");
        if (path == null) return;
        StudentFile.save(path, students);
    }

    private void loadFromChosenFile() {
        String path = in.promptPath(null);
        if (path == null) return;
        Map<String, Student> loaded = StudentFile.load(path);
        if (loaded == null) return;
        students.clear();
        students.putAll(loaded);
    }

    private Student findStudent() {
        if (students.isEmpty()) {
            System.out.println("No students yet. Add a student first.");
            return null;
        }
        String id = in.promptId("Student ID: ");
        if (id == null) return null;
        Student s = students.get(id);
        if (s == null) System.out.println("No student with ID " + id + ".");
        return s;
    }
}
