import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/** Console menu for managing students, grades and transcripts. */
public class Main {
    private static final String DEFAULT_FILE = "students.csv";
    private static final String SEP = ",";
    private static final String UNNAMED_COURSE = "Unnamed course";
    private static final int DEFAULT_UNITS = 1;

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
                break; // input closed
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
        String id = promptText("Student ID: ");
        if (id == null) return;
        if (students.containsKey(id)) {
            System.out.println("A student with ID " + id + " already exists.");
            return;
        }
        String name = promptText("Student name: ");
        if (name == null) return;
        students.put(id, new Student(id, name));
        System.out.println("Added " + name + " (" + id + ").");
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
        s.addGrade(new Grade(course, units, score));
        System.out.println("Added " + course + " for " + s.getName() + ".");
    }

    private void showTranscript() {
        Student s = findStudent();
        if (s == null) return;
        System.out.println();
        s.getTranscript().print();
    }

    private void saveToChosenFile() {
        String path = promptPath();
        if (path == null) return;
        saveToFile(path);
    }

    private void loadFromChosenFile() {
        String path = promptPath();
        if (path == null) return;
        loadFromFile(path);
    }

    /** Parses the score fields (index 2 onward). Returns null if any is not a number from 0 to 100. */
    private static List<Double> parseScores(String[] fields) {
        List<Double> scores = new ArrayList<>();
        for (int i = 2; i < fields.length; i++) {
            try {
                double score = Double.parseDouble(fields[i].trim());
                if (!Grade.isValidScore(score)) return null;
                scores.add(score);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return scores;
    }

    /** Writes one comma-separated line per student: id,name,score,score,... */
    public void saveToFile(String path) {
        try (BufferedWriter w = Files.newBufferedWriter(Paths.get(path), StandardCharsets.UTF_8)) {
            for (Student s : students.values()) {
                StringBuilder line = new StringBuilder(s.getId()).append(',').append(s.getName());
                for (Grade g : s.getGrades()) {
                    line.append(',').append(g.getScore());
                }
                w.write(line.toString());
                w.newLine();
            }
            System.out.println("Saved " + students.size() + " student(s) to " + path);
        } catch (IOException e) {
            System.out.println("Could not save to " + path + ": " + e.getMessage());
        }
    }

    /**
     * Rebuilds the student list from a file written by saveToFile: id,name,score,score,...
     * Malformed lines are skipped with a message. A missing file leaves the list unchanged.
     * The format stores only scores, so each loaded grade gets a placeholder course name
     * and 1 unit.
     */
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
                String[] p = line.split(",", -1);
                String id = p[0].trim();
                String name = p.length >= 2 ? p[1].trim() : "";
                if (id.isEmpty() || name.isEmpty()) {
                    System.out.println("Skipping malformed line " + lineNo + ": " + line);
                    continue;
                }
                if (loaded.containsKey(id)) {
                    System.out.println("Skipping line " + lineNo + ": duplicate ID " + id + ".");
                    continue;
                }
                List<Double> scores = parseScores(p);
                if (scores == null) {
                    System.out.println("Skipping malformed line " + lineNo + ": " + line);
                    continue;
                }
                Student s = new Student(id, name);
                for (double score : scores) {
                    s.addGrade(new Grade(UNNAMED_COURSE, DEFAULT_UNITS, score));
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

    // ---- input helpers ----

    /** Asks for a file path, defaulting to students.csv when left blank. */
    private String promptPath() {
        String v = prompt("File path (Enter for " + DEFAULT_FILE + "): ");
        if (v == null) return null;
        return v.isEmpty() ? DEFAULT_FILE : v;
    }

    private Student findStudent() {
        if (students.isEmpty()) {
            System.out.println("No students yet. Add a student first.");
            return null;
        }
        String id = promptText("Student ID: ");
        if (id == null) return null;
        Student s = students.get(id);
        if (s == null) System.out.println("No student with ID " + id + ".");
        return s;
    }

    /** Reads a trimmed line, or null if input has ended. */
    private String prompt(String label) {
        System.out.print(label);
        return in.hasNextLine() ? in.nextLine().trim() : null;
    }

    /** Reads non-empty text without the save-file separator. */
    private String promptText(String label) {
        while (true) {
            String v = prompt(label);
            if (v == null) return null;
            if (v.isEmpty()) System.out.println("Value cannot be empty.");
            else if (v.contains(SEP)) System.out.println("Value cannot contain '" + SEP + "'.");
            else return v;
        }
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
