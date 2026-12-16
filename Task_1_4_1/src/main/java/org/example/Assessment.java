package org.example;

import java.util.Objects;

/**
 * A planned or graded assessment for a subject in a particular semester.
 */
public final class Assessment {
    private final String subject;
    private final int semester;
    private final ControlType type;
    private Grade grade;

    Assessment(String subject, int semester, ControlType type) {
        this.subject = Objects.requireNonNull(subject);
        this.semester = semester;
        this.type = Objects.requireNonNull(type);
    }

    /**
     * @return the subject name
     */
    public String getSubject() {
        return subject;
    }

    /**
     * @return the assessment semester
     */
    public int getSemester() {
        return semester;
    }

    /**
     * @return the assessment type
     */
    public ControlType getType() {
        return type;
    }

    /**
     * @return the grade, or {@code null} if the assessment has not been graded
     */
    public Grade getGrade() {
        return grade;
    }

    /**
     * Records or updates the result of this assessment.
     *
     * @param grade assessment result
     * @throws IllegalArgumentException if the result does not match the assessment type
     */
    public void setGrade(Grade grade) {
        boolean numeric = Objects.requireNonNull(grade).isNumeric();
        boolean expectsNumeric = type != ControlType.CREDIT;
        if (numeric != expectsNumeric) {
            throw new IllegalArgumentException("Grade does not match the assessment type");
        }
        this.grade = grade;
    }
}
