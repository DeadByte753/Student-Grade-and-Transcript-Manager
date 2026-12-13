import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final String SEP = ",";        // separates id, name, program and grades in a line
    private static final String GRADE_SEP = ";";  // separates grades in the grades field
    private static final String PART_SEP = ":";   // separates course, units, score and semester in one grade

    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Choose an option: ");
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
        String id = promptId("Student ID: ");
        if (id == null) return;
        if (students.containsKey(id)) {
            System.out.println("A student with ID " + id + " already exists.");
            return;
        }
        String name = promptText("Student name: ");
        if (name == null) return;
        Program program = promptChoice("Program", Program.values());
        if (program == null) return;
        students.put(id, new Student(id, name, program));
        System.out.println("Added " + name + " (" + id + ", " + program + ").");
    }

    private void addGrade() {
        Student s = findStudent();
        if (s == null) return;
        String course = promptText("Course: ");
        if (course == null) return;
        Integer units = promptInt("Units: ", 1, 30);
        if (units == null) return;
        Double score = promptDouble("Grade (0-100): ", Grade.MIN_SCORE, Grade.MAX_SCORE);
        if (score == null) return;
        Semester semester = promptChoice("Semester", Semester.values());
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
        String path = promptPath("students-" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HHmmss")) + ".csv");
        if (path == null) return;
        saveToFile(path);
    }

    private void loadFromChosenFile() {
        String path = promptPath(null);
        if (path == null) return;
        loadFromFile(path);
    }

    /** Parses course:units:score:SEMESTER entries. Returns null if any entry is invalid. */
    private static List<Grade> parseGrades(String field) {
        List<Grade> grades = new ArrayList<>();
        for (String entry : field.split(GRADE_SEP, -1)) {
            String[] parts = entry.split(PART_SEP, -1);
            if (parts.length != 4 || parts[0].trim().isEmpty()) return null;
            try {
                int units = Integer.parseInt(parts[1].trim());
                double score = Double.parseDouble(parts[2].trim());
                Semester semester = findByName(Semester.values(), parts[3].trim());
                if (units < 1 || !Grade.isValidScore(score) || semester == null) return null;
                grades.add(new Grade(parts[0].trim(), units, score, semester));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return grades;
    }

    public void saveToFile(String path) {
        try (BufferedWriter w = Files.newBufferedWriter(Paths.get(path), StandardCharsets.UTF_8)) {

            for (Student s : students.values()) {

                StringBuilder line = new StringBuilder(s.getId())
                        .append(SEP).append(s.getName())
                        .append(SEP).append(s.getProgram().name());
                if (!s.getGrades().isEmpty()) {

                    List<String> entries = new ArrayList<>();
                    for (Grade g : s.getGrades()) {
                        entries.add(g.getCourse() + PART_SEP + g.getUnits() + PART_SEP
                                + g.getScore() + PART_SEP + g.getSemester().name());
                    }
                    line.append(SEP).append(String.join(GRADE_SEP, entries));
                }
                w.write(line.toString());
                w.newLine();
            }
            System.out.println("Saved " + students.size() + " student(s) to " + path);
        } catch (IOException e) {
            System.out.println("Could not save to " + path + ": " + e.getMessage());
        }
    }

    public void loadFromFile(String path) {
        Path file = Paths.get(path);
        if (!Files.exists(file)) {
            System.out.println("No file found at " + path + "; nothing loaded.");
            return;
        }
        Map<String, Student> loaded = new LinkedHashMap<>();
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNo = 0;
            while ((line = r.readLine()) != null) {
                lineNo++;
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(SEP, -1);
                if (p.length < 3 || p.length > 4) {
                    System.out.println("Skipping malformed line " + lineNo + ": " + line);
                    continue;
                }
                String id = p[0].trim();
                String name = p[1].trim();
                Program program = findByName(Program.values(), p[2].trim());
                if (!isValidId(id) || name.isEmpty() || program == null) {
                    System.out.println("Skipping malformed line " + lineNo + ": " + line);
                    continue;
                }
                if (loaded.containsKey(id)) {
                    System.out.println("Skipping line " + lineNo + ": duplicate ID " + id + ".");
                    continue;
                }
                List<Grade> grades = p.length == 4 ? parseGrades(p[3]) : new ArrayList<>();
                if (grades == null) {
                    System.out.println("Skipping malformed line " + lineNo + ": " + line);
                    continue;
                }
                Student s = new Student(id, name, program);
                for (Grade g : grades) {
                    s.addGrade(g);
                }
                loaded.put(id, s);
            }
        } catch (IOException e) {
            System.out.println("Could not load from " + path + ": " + e.getMessage());
            return;
        }
        students.clear();
        students.putAll(loaded);
        System.out.println("Loaded " + students.size() + " student(s) from " + path + ".");
    }

    /** Asks for a file path. Enter uses defaultName; with no default, an empty answer is asked again. */
    private String promptPath(String defaultName) {
        while (true) {
            String label = defaultName == null
                    ? "File path to load: "
                    : "File path (Enter for " + defaultName + "): ";
            String v = prompt(label);
            if (v == null) return null;
            if (!v.isEmpty()) return v;
            if (defaultName != null) return defaultName;
            System.out.println("Enter the file path to load.");
        }
    }

    private Student findStudent() {
        if (students.isEmpty()) {
            System.out.println("No students yet. Add a student first.");
            return null;
        }
        String id = promptId("Student ID: ");
        if (id == null) return null;
        Student s = students.get(id);
        if (s == null) System.out.println("No student with ID " + id + ".");
        return s;
    }

    private String prompt(String label) {
        System.out.print(label);
        return in.hasNextLine() ? in.nextLine().trim() : null;
    }

    private String promptText(String label) {
        while (true) {
            String v = prompt(label);
            if (v == null) return null;
            if (v.isEmpty()) System.out.println("Value cannot be empty.");
            else if (v.matches(".*[" + SEP + GRADE_SEP + PART_SEP + "].*"))
                System.out.println("Value cannot contain ',', ';' or ':'.");
            else return v;
        }
    }

    /** Asks until the answer is a valid ID (digits only). */
    private String promptId(String label) {
        while (true) {
            String v = promptText(label);
            if (v == null) return null;
            if (isValidId(v)) return v;
            System.out.println("Student ID must contain numbers only (e.g. 2024001).");
        }
    }

    private static boolean isValidId(String id) {
        return id.matches("[0-9]+");
    }

    /** Shows the numbered options and asks until one is picked. Returns null if input ends. */
    private <T> T promptChoice(String title, T[] options) {
        System.out.println(title + ":");
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }
        Integer n = promptInt("Choose 1-" + options.length + ": ", 1, options.length);
        return n == null ? null : options[n - 1];
    }

    /** Returns the enum constant whose name matches text, or null if none does. */
    private static <T extends Enum<T>> T findByName(T[] values, String text) {
        for (T v : values) {
            if (v.name().equals(text)) return v;
        }
        return null;
    }

    private Integer promptInt(String label, int min, int max) {
        while (true) {
            String v = prompt(label);
            if (v == null) return null;
            try {
                int n = Integer.parseInt(v);
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a whole number from " + min + " to " + max + ".");
        }
    }

    private Double promptDouble(String label, double min, double max) {
        while (true) {
            String v = prompt(label);
            if (v == null) return null;
            try {
                double d = Double.parseDouble(v);
                if (d >= min && d <= max) return d;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }
}
