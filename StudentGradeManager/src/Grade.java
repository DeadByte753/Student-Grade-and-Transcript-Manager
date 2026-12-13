public class Grade {
    public static final double MIN_SCORE = 0;
    public static final double MAX_SCORE = 100;

    private final String course;
    private final int units;
    private final double score;
    private final Semester semester;

    public Grade(String course, int units, double score, Semester semester) {
        this.course = course;
        this.units = units;
        this.score = score;
        this.semester = semester;
    }

    public static boolean isValidScore(double score) {
        return score >= MIN_SCORE && score <= MAX_SCORE;
    }

    public String getCourse() {
         return course;
         }
    public int getUnits(){
         return units; 
        }
    public double getScore(){
         return score;
         }
    public Semester getSemester(){
         return semester;
         }
}
