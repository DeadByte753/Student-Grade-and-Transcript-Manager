/** One course grade on a student's transcript. */
public class Grade {
    private final String course;
    private final int units;
    private final double score;

    public Grade(String course, int units, double score) {
        this.course = course;
        this.units = units;
        this.score = score;
    }

    public String getCourse() { return course; }
    public int getUnits() { return units; }
    public double getScore() { return score; }
}
