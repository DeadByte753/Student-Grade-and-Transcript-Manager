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

/** Saves and loads students as CSV: id,name,program[,course:units:score:semester;...] */
final class StudentFile {
    static final String SEP = ",";
    static final String GRADE_SEP = ";";
    static final String PART_SEP = ":";

    private StudentFile() { }

    static void save(String path, Map<String, Student> students) {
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

    /** Returns the loaded students, or null if the file is missing or cannot be read. */
    static Map<String, Student> load(String path) {
        Path file = Paths.get(path);
        if (!Files.exists(file)) {
            System.out.println("No file found at " + path + "; nothing loaded.");
            return null;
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
                if (!InputReader.isValidId(id) || name.isEmpty() || program == null) {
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
            return null;
        }
        System.out.println("Loaded " + loaded.size() + " student(s) from " + path + ".");
        return loaded;
    }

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

    private static <T extends Enum<T>> T findByName(T[] values, String text) {
        for (T v : values) {
            if (v.name().equals(text)) return v;
        }
        return null;
    }
}
