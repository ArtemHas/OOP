package org.example;

import static org.example.ControlType.ASSIGNMENT;
import static org.example.ControlType.CREDIT;
import static org.example.ControlType.EXAM;
import static org.example.ControlType.GRADED_CREDIT;
import static org.example.ControlType.PRACTICE_DEFENSE;
import static org.example.ControlType.THESIS_DEFENSE;
import static org.example.Grade.EXCELLENT;
import static org.example.Grade.GOOD;
import static org.example.Grade.NOT_PASSED;
import static org.example.Grade.PASSED;
import static org.example.Grade.SATISFACTORY;
import static org.example.Grade.UNSATISFACTORY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests grade book calculations and assessment results.
 */
public class GradeBookTest {

    @Test
    public void emptyGradeBookTest() {
        GradeBook book = new GradeBook(false, 1);

        assertEquals(0.0, book.getAverageGrade());
        assertFalse(book.canTransferToBudget());
        assertFalse(book.canGetIncreasedScholarship());
        assertTrue(book.canGraduateWithHonors());
    }

    @Test
    public void averageGradeTest() {
        GradeBook book = new GradeBook(false, 2);
        book.addAssessment("Programming", 1, ASSIGNMENT).setGrade(EXCELLENT);
        book.addAssessment("Programming", 1, EXAM).setGrade(SATISFACTORY);
        book.addAssessment("Programming", 2, EXAM).setGrade(GOOD);
        book.addAssessment("Math", 2, GRADED_CREDIT).setGrade(SATISFACTORY);
        book.addAssessment("English", 2, CREDIT).setGrade(PASSED);
        book.addAssessment("Practice", 2, PRACTICE_DEFENSE);
        book.addAssessment("Physics", 3, EXAM).setGrade(EXCELLENT);

        assertEquals(3.75, book.getAverageGrade());

        book.setCurrentSemester(3);
        assertEquals(4.0, book.getAverageGrade());
    }

    @Test
    public void transferUsesLastTwoExamSessionsTest() {
        GradeBook book = new GradeBook(true, 4);
        book.addAssessment("Math", 1, EXAM).setGrade(SATISFACTORY);
        book.addAssessment("Math", 2, EXAM).setGrade(GOOD);
        book.addAssessment("Programming", 3, EXAM).setGrade(EXCELLENT);
        book.addAssessment("English", 3, GRADED_CREDIT).setGrade(SATISFACTORY);
        book.addAssessment("Physics", 4, EXAM);

        assertTrue(book.canTransferToBudget());
    }

    @Test
    public void transferRequiresTwoCompletedSessionsTest() {
        GradeBook book = new GradeBook(true, 2);
        book.addAssessment("Math", 1, EXAM).setGrade(GOOD);
        book.addAssessment("Math", 2, EXAM).setGrade(EXCELLENT);
        Assessment physics = book.addAssessment("Physics", 2, EXAM);

        assertFalse(book.canTransferToBudget());

        physics.setGrade(GOOD);
        assertTrue(book.canTransferToBudget());
    }

    @Test
    public void transferRejectsLowExamGradeTest() {
        GradeBook book = new GradeBook(true, 3);
        Assessment math = book.addAssessment("Math", 2, EXAM);
        math.setGrade(SATISFACTORY);
        Assessment physics = book.addAssessment("Physics", 3, EXAM);
        physics.setGrade(EXCELLENT);

        assertFalse(book.canTransferToBudget());

        math.setGrade(GOOD);
        physics.setGrade(UNSATISFACTORY);
        assertFalse(book.canTransferToBudget());
    }

    @Test
    public void honorsGradeThresholdTest() {
        GradeBook book = new GradeBook(false, 2);
        book.addAssessment("Math", 1, EXAM).setGrade(GOOD);
        book.addAssessment("Physics", 1, EXAM).setGrade(EXCELLENT);
        book.addAssessment("Programming", 2, GRADED_CREDIT).setGrade(EXCELLENT);
        book.addAssessment("Practice", 2, PRACTICE_DEFENSE).setGrade(EXCELLENT);

        assertTrue(book.canGraduateWithHonors());

        book.addAssessment("History", 2, GRADED_CREDIT).setGrade(GOOD);
        assertFalse(book.canGraduateWithHonors());
    }

    @Test
    public void honorsRequiresAllThreeConditionsTest() {
        GradeBook book = new GradeBook(false, 8);
        Assessment math = book.addAssessment("Math", 1, EXAM);
        math.setGrade(EXCELLENT);
        Assessment physics = book.addAssessment("Physics", 2, EXAM);
        physics.setGrade(EXCELLENT);
        Assessment programming = book.addAssessment("Programming", 3, GRADED_CREDIT);
        programming.setGrade(EXCELLENT);
        Assessment history = book.addAssessment("History", 4, GRADED_CREDIT);
        history.setGrade(GOOD);
        Assessment thesis = book.addAssessment("Thesis", 8, THESIS_DEFENSE);
        thesis.setGrade(EXCELLENT);

        assertTrue(book.canGraduateWithHonors());

        math.setGrade(GOOD);
        assertFalse(book.canGraduateWithHonors());
        math.setGrade(EXCELLENT);
        assertTrue(book.canGraduateWithHonors());

        math.setGrade(SATISFACTORY);
        assertFalse(book.canGraduateWithHonors());
        math.setGrade(EXCELLENT);
        assertTrue(book.canGraduateWithHonors());

        history.setGrade(SATISFACTORY);
        assertFalse(book.canGraduateWithHonors());
        history.setGrade(GOOD);
        assertTrue(book.canGraduateWithHonors());

        thesis.setGrade(GOOD);
        assertFalse(book.canGraduateWithHonors());
        thesis.setGrade(EXCELLENT);
        assertTrue(book.canGraduateWithHonors());
    }

    @Test
    public void honorsUsesLatestGradeInEachSubjectTest() {
        GradeBook book = new GradeBook(false, 3);
        Assessment math = book.addAssessment("Math", 3, EXAM);
        math.setGrade(EXCELLENT);
        book.addAssessment("Math", 2, GRADED_CREDIT).setGrade(SATISFACTORY);
        book.addAssessment("Programming", 3, GRADED_CREDIT).setGrade(SATISFACTORY);
        book.addAssessment("Programming", 3, EXAM).setGrade(EXCELLENT);
        book.addAssessment("Physics", 3, ASSIGNMENT).setGrade(SATISFACTORY);
        book.addAssessment("English", 3, CREDIT).setGrade(PASSED);

        assertTrue(book.canGraduateWithHonors());

        math.setGrade(SATISFACTORY);
        assertFalse(book.canGraduateWithHonors());
    }

    @Test
    public void honorsRejectsSatisfactoryGradedCreditTest() {
        GradeBook book = new GradeBook(false, 2);
        book.addAssessment("Math", 1, EXAM).setGrade(EXCELLENT);
        book.addAssessment("Physics", 1, EXAM).setGrade(EXCELLENT);
        book.addAssessment("Practice", 2, PRACTICE_DEFENSE).setGrade(EXCELLENT);
        book.addAssessment("English", 2, GRADED_CREDIT).setGrade(SATISFACTORY);

        assertFalse(book.canGraduateWithHonors());
    }

    @Test
    public void honorsForecastWithPlannedGradesTest() {
        GradeBook book = new GradeBook(false, 2);
        book.addAssessment("Math", 2, EXAM).setGrade(GOOD);
        book.addAssessment("Programming", 2, EXAM).setGrade(EXCELLENT);
        book.addAssessment("Physics", 3, EXAM);
        Assessment practice = book.addAssessment("Practice", 3, PRACTICE_DEFENSE);
        practice.setGrade(GOOD);

        assertTrue(book.canGraduateWithHonors());

        book.setCurrentSemester(3);
        assertFalse(book.canGraduateWithHonors());
    }

    @Test
    public void honorsThesisDefenseTest() {
        GradeBook book = new GradeBook(false, 8);
        book.addAssessment("Practice", 8, PRACTICE_DEFENSE).setGrade(EXCELLENT);
        Assessment thesis = book.addAssessment("Thesis", 8, THESIS_DEFENSE);

        assertTrue(book.canGraduateWithHonors());

        thesis.setGrade(GOOD);
        assertFalse(book.canGraduateWithHonors());

        thesis.setGrade(EXCELLENT);
        assertTrue(book.canGraduateWithHonors());
    }

    @Test
    public void scholarshipUsesCurrentSemesterFinalGradesTest() {
        GradeBook book = new GradeBook(false, 2);
        book.addAssessment("Math", 1, EXAM).setGrade(SATISFACTORY);
        book.addAssessment("Math", 2, ASSIGNMENT).setGrade(GOOD);
        book.addAssessment("Physics", 2, EXAM).setGrade(EXCELLENT);
        book.addAssessment("English", 2, CREDIT).setGrade(PASSED);
        Assessment programming = book.addAssessment("Programming", 2, GRADED_CREDIT);
        programming.setGrade(EXCELLENT);

        assertTrue(book.canGetIncreasedScholarship());

        programming.setGrade(GOOD);
        assertFalse(book.canGetIncreasedScholarship());

        book.setCurrentSemester(3);
        assertFalse(book.canGetIncreasedScholarship());
    }

    @Test
    public void scholarshipRequiresAllAssessmentsToBePassedTest() {
        GradeBook book = new GradeBook(false, 2);
        book.addAssessment("Math", 2, EXAM).setGrade(EXCELLENT);
        Assessment english = book.addAssessment("English", 2, CREDIT);

        assertFalse(book.canGetIncreasedScholarship());

        english.setGrade(NOT_PASSED);
        assertFalse(book.canGetIncreasedScholarship());

        english.setGrade(PASSED);
        assertTrue(book.canGetIncreasedScholarship());
    }

    @Test
    public void scholarshipRequiresBudgetFundingTest() {
        GradeBook book = new GradeBook(true, 2);
        book.addAssessment("Math", 2, EXAM).setGrade(EXCELLENT);

        assertFalse(book.canGetIncreasedScholarship());
    }

    @Test
    public void assessmentValidationTest() {
        GradeBook book = new GradeBook(false, 1);
        Assessment exam = book.addAssessment("Math", 1, EXAM);
        Assessment credit = book.addAssessment("English", 1, CREDIT);
        exam.setGrade(EXCELLENT);

        assertThrows(IllegalArgumentException.class, () -> book.setCurrentSemester(0));
        assertThrows(IllegalArgumentException.class, () -> book.addAssessment("Math", 9, EXAM));
        assertThrows(IllegalArgumentException.class, () -> exam.setGrade(PASSED));
        assertThrows(IllegalArgumentException.class, () -> credit.setGrade(EXCELLENT));
        assertEquals(5.0, book.getAverageGrade());
    }
}
