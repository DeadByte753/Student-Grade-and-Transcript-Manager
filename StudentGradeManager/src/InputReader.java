import java.util.Scanner;

/** Reads and validates typed input from the console. */
final class InputReader {
    private final Scanner in = new Scanner(System.in);

    String prompt(String label) {
        System.out.print(label);
        return in.hasNextLine() ? in.nextLine().trim() : null;
    }

    /** Asks for a file path. Enter uses defaultName; with no default, an empty answer is asked again. */
    String promptPath(String defaultName) {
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

    String promptText(String label) {
        while (true) {
            String v = prompt(label);
            if (v == null) return null;
            if (v.isEmpty()) System.out.println("Value cannot be empty.");
            else if (v.matches(".*[" + StudentFile.SEP + StudentFile.GRADE_SEP + StudentFile.PART_SEP + "].*"))
                System.out.println("Value cannot contain ',', ';' or ':'.");
            else return v;
        }
    }

    String promptId(String label) {
        while (true) {
            String v = promptText(label);
            if (v == null) return null;
            if (isValidId(v)) return v;
            System.out.println("Student ID must contain numbers only (e.g. 2024001).");
        }
    }

    Integer promptInt(String label, int min, int max) {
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

    Double promptDouble(String label, double min, double max) {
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

    <T> T promptChoice(String title, T[] options) {
        System.out.println(title + ":");
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }
        Integer n = promptInt("Choose 1-" + options.length + ": ", 1, options.length);
        return n == null ? null : options[n - 1];
    }

    static boolean isValidId(String id) {
        return id.matches("[0-9]+");
    }
}
