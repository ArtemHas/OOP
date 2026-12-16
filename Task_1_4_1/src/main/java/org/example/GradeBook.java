package org.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Stores assessments and calculates the student's current academic results.
 */
public final class GradeBook {
    private static final int SEMESTER_COUNT = 8;
    private final List<Assessment> assessments = new ArrayList<>();
    private final boolean paid;
    private int currentSemester;

    /**
     * Creates a grade book for the given form and semester of study.
     *
     * @param paid whether the student pays tuition
     * @param currentSemester current semester, from 1 to 8
     */
    public GradeBook(boolean paid, int currentSemester) {
        this.paid = paid;
        setCurrentSemester(currentSemester);
    }

    /**
     * Sets the semester used for current results.
     *
     * @param semester current semester, from 1 to 8
     */
    public void setCurrentSemester(int semester) {
        checkSemester(semester);
        currentSemester = semester;
    }

    /**
     * Adds an assessment to the plan. It's implied that the name is the same across semesters.
     *
     * @param subject subject name
     * @param semester assessment semester, from 1 to 8
     * @param type assessment type
     * @return the assessment, whose result can be recorded when available
     */
    public Assessment addAssessment(String subject, int semester, ControlType type) {
        checkSemester(semester);
        Assessment assessment = new Assessment(subject, semester, type);
        assessments.add(assessment);
        return assessment;
    }

    /**
     * Calculates the mean of all recorded numeric grades up to the current semester.
     *
     * @return mean grade, or zero if there are no numeric grades
     */
    public double getAverageGrade() {
        return assessments.stream()
                .filter(assessment -> assessment.getSemester() <= currentSemester)
                .map(Assessment::getGrade)
                .filter(grade -> grade != null && grade.isNumeric())
                .mapToInt(Grade::getScore)
                .average()
                .orElse(0.0);
    }

    /**
     * Checks exam grades from the two latest completed exam sessions.
     *
     * @return whether the tuition-paying student can transfer to a budget-funded place
     */
    public boolean canTransferToBudget() {
        if (!paid) {
            return false;
        }

        TreeMap<Integer, List<Assessment>> sessions = new TreeMap<>();
        for (Assessment assessment : assessments) {
            if (assessment.getType() == ControlType.EXAM
                    && assessment.getSemester() <= currentSemester) {
                sessions.computeIfAbsent(assessment.getSemester(), key -> new ArrayList<>())
                        .add(assessment);
            }
        }

        int completedSessions = 0;
        for (List<Assessment> exams : sessions.descendingMap().values()) {
            if (exams.stream().anyMatch(exam -> exam.getGrade() == null)) {
                continue;
            }
            if (exams.stream().anyMatch(exam -> exam.getGrade().getScore()
                    < Grade.GOOD.getScore())) {
                return false;
            }
            completedSessions++;
            if (completedSessions == 2) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether honors are possible if ungraded assessments receive excellent grades.
     * The last diploma assessment is used for each subject. Within a semester, assessments
     * for the same subject should be added in chronological order.
     *
     * @return whether the known grades and plan allow graduation with honors
     */
    public boolean canGraduateWithHonors() {
        Map<String, Assessment> finalAssessments = new HashMap<>();
        for (Assessment assessment : assessments) {
            if (assessment.getType() == ControlType.THESIS_DEFENSE
                    && getProjectedGrade(assessment) != Grade.EXCELLENT) {
                return false;
            }
            if (assessment.getType().isDiplomaGrade()) {
                finalAssessments.merge(assessment.getSubject(), assessment,
                        (previous, next) -> next.getSemester() >= previous.getSemester()
                                ? next : previous);
            }
        }

        int excellentCount = 0;
        for (Assessment assessment : finalAssessments.values()) {
            Grade grade = getProjectedGrade(assessment);
            if (grade == Grade.EXCELLENT) {
                excellentCount++;
            } else if (grade != Grade.GOOD) {
                return false;
            }
        }
        return excellentCount * 4L >= finalAssessments.size() * 3L;
    }

    /**
     * Checks the final assessments of the current semester for an increased scholarship.
     *
     * @return whether a budget-funded student has at least one numeric grade, all numeric
     *         grades are excellent, and all ordinary credits are passed
     */
    public boolean canGetIncreasedScholarship() {
        if (paid) {
            return false;
        }

        boolean hasExcellentGrade = false;
        for (Assessment assessment : assessments) {
            if (assessment.getSemester() != currentSemester
                    || !assessment.getType().isFinalAssessment()) {
                continue;
            }
            Grade grade = assessment.getGrade();
            if (grade == Grade.EXCELLENT) {
                hasExcellentGrade = true;
            } else if (grade != Grade.PASSED) {
                return false;
            }
        }
        return hasExcellentGrade;
    }

    private Grade getProjectedGrade(Assessment assessment) {
        if (assessment.getSemester() > currentSemester || assessment.getGrade() == null) {
            return Grade.EXCELLENT;
        }
        return assessment.getGrade();
    }

    private static void checkSemester(int semester) {
        if (semester < 1 || semester > SEMESTER_COUNT) {
            throw new IllegalArgumentException("Semester must be between 1 and 8");
        }
    }
}
