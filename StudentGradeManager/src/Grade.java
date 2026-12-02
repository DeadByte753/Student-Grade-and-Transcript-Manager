/** One course grade on a student's transcript. */
public class Grade {
    public static final double MIN_SCORE = 0;
    public static final double MAX_SCORE = 100;

    private final String course;
    private final int units;
    private final double score;

    public Grade(String course, int units, double score) {
        this.course = course;
        this.units = units;
        this.score = score;
    }

    /** True if the score is a number from MIN_SCORE to MAX_SCORE inclusive. NaN is rejected. */
    public static boolean isValidScore(double score) {
        return score >= MIN_SCORE && score <= MAX_SCORE;
    }

    public String getCourse() { return course; }
    public int getUnits() { return units; }
    public double getScore() { return score; }
}
