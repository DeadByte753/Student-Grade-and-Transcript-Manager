public enum LetterGrade {
    A, B, C, D, F;

    public static LetterGrade fromScore(double score) {
        if (score >= 90) return A;
        if (score >= 80) return B;
        if (score >= 70) return C;
        if (score >= 60) return D;
        return F;
    }
}
