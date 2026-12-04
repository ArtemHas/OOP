package org.example;

/**
 * Forms of assessment in the curriculum.
 */
public enum ControlType {
    /** A graded assignment. */
    ASSIGNMENT(false, false),
    /** A written test during the semester. */
    TEST(false, false),
    /** A colloquium during the semester. */
    COLLOQUIUM(false, false),
    /** A final examination. */
    EXAM(true, true),
    /** A credit with a numeric grade. */
    GRADED_CREDIT(true, true),
    /** A pass or fail credit. */
    CREDIT(true, false),
    /** A defense of a practical training report. */
    PRACTICE_DEFENSE(true, true),
    /** A defense of the final qualifying work. */
    THESIS_DEFENSE(true, false);

    private final boolean finalAssessment;
    private final boolean diplomaGrade;

    ControlType(boolean finalAssessment, boolean diplomaGrade) {
        this.finalAssessment = finalAssessment;
        this.diplomaGrade = diplomaGrade;
    }

    /**
     * @return whether the type counts as a final assessment for scholarships
     */
    public boolean isFinalAssessment() {
        return finalAssessment;
    }

    /**
     * @return whether the grade counts toward the diploma percentage
     */
    public boolean isDiplomaGrade() {
        return diplomaGrade;
    }
}
