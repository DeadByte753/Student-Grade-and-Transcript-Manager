/**
 * Plain-Java checks for GPA calculation, grade range validation and letter grade
 * boundaries. Run with the src folder on the classpath (see README). Exits with
 * status 1 if any check fails.
 */
public class StudentTest {
    private static int failures = 0;
    private static int checks = 0;

    public static void main(String[] args) {
        testGpaWithNoGrades();
        testGpaWeightsByUnits();
        testGpaSingleGrade();
        testCalculateGpaMatchesWeightedAverage();
        testScoreRangeAccepted();
        testScoreRangeRejected();
        testLetterGradeBoundaries();

        System.out.println(checks + " checks, " + failures + " failed.");
        if (failures > 0) System.exit(1);
    }

    // ---- GPA calculation ----

    private static void testGpaWithNoGrades() {
        check("GPA is 0 with no grades", 0.0, new Student("1", "A", Program.BSIT).calculateGPA());
    }

    private static void testGpaWeightsByUnits() {
        // (3 units * 90 + 2 units * 80) / 5 units = 86
        Student s = new Student("1", "A", Program.BSIT);
        s.addGrade(new Grade("Math", 3, 90, Semester.FIRST_SEMESTER));
        s.addGrade(new Grade("History", 2, 80, Semester.FIRST_SEMESTER));
        check("GPA weights each grade by its units", 86.0, s.calculateGPA());
    }

    private static void testGpaSingleGrade() {
        Student s = new Student("1", "A", Program.BSIT);
        s.addGrade(new Grade("Math", 4, 75.5, Semester.FIRST_SEMESTER));
        check("GPA of a single grade is that grade", 75.5, s.calculateGPA());
    }

    private static void testCalculateGpaMatchesWeightedAverage() {
        Student s = new Student("1", "A", Program.BSIT);
        s.addGrade(new Grade("Math", 3, 91, Semester.FIRST_SEMESTER));
        s.addGrade(new Grade("Sci", 1, 64, Semester.SECOND_SEMESTER));
        check("calculateGPA equals getWeightedAverage", s.getWeightedAverage(), s.calculateGPA());
    }

    // ---- Grade range validation ----

    private static void testScoreRangeAccepted() {
        checkTrue("0 is a valid score", Grade.isValidScore(0));
        checkTrue("100 is a valid score", Grade.isValidScore(100));
        checkTrue("50.5 is a valid score", Grade.isValidScore(50.5));
    }

    private static void testScoreRangeRejected() {
        checkTrue("-0.1 is rejected", !Grade.isValidScore(-0.1));
        checkTrue("100.1 is rejected", !Grade.isValidScore(100.1));
        checkTrue("NaN is rejected", !Grade.isValidScore(Double.NaN));
    }

    // ---- Letter grade boundaries ----

    private static void testLetterGradeBoundaries() {
        checkLetter(100, LetterGrade.A);
        checkLetter(90, LetterGrade.A);
        checkLetter(89.99, LetterGrade.B);
        checkLetter(80, LetterGrade.B);
        checkLetter(79.99, LetterGrade.C);
        checkLetter(70, LetterGrade.C);
        checkLetter(69.99, LetterGrade.D);
        checkLetter(60, LetterGrade.D);
        checkLetter(59.99, LetterGrade.F);
        checkLetter(0, LetterGrade.F);
    }

    // ---- Helpers ----

    private static void checkLetter(double score, LetterGrade expected) {
        check("score " + score + " maps to " + expected, expected, LetterGrade.fromScore(score));
    }

    private static void check(String name, Object expected, Object actual) {
        checks++;
        if (expected instanceof Double && actual instanceof Double) {
            if (Math.abs((Double) expected - (Double) actual) < 1e-9) return;
        } else if (expected == null ? actual == null : expected.equals(actual)) {
            return;
        }
        failures++;
        System.out.println("FAIL: " + name + " (expected " + expected + ", got " + actual + ")");
    }

    private static void checkTrue(String name, boolean condition) {
        checks++;
        if (condition) return;
        failures++;
        System.out.println("FAIL: " + name);
    }
}
