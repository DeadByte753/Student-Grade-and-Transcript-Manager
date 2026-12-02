/** Letter grade equivalents for numeric scores. */
public enum LetterGrade {
    A, B, C, D, F;

    /** Maps a numeric score (0-100) to a letter grade using the standard 90/80/70/60 cutoffs. */
    public static LetterGrade fromScore(double score) {
        if (score >= 90) return A;
        if (score >= 80) return B;
        if (score >= 70) return C;
        if (score >= 60) return D;
        return F;
    }
}
