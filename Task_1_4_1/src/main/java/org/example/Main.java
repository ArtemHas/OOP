package org.example;

/**
 * Demonstrates grade book calculations.
 */
public class Main {

    /**
     * Runs the example.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        GradeBook book = new GradeBook(true, 2);
        book.addAssessment("Математический анализ", 1, ControlType.EXAM)
                .setGrade(Grade.EXCELLENT);
        book.addAssessment("Программирование", 1, ControlType.GRADED_CREDIT)
                .setGrade(Grade.GOOD);
        book.addAssessment("Дискретная математика", 2, ControlType.EXAM)
                .setGrade(Grade.EXCELLENT);
        book.addAssessment("Английский язык", 2, ControlType.GRADED_CREDIT)
                .setGrade(Grade.EXCELLENT);
        book.addAssessment("ВКР", 8, ControlType.THESIS_DEFENSE);

        System.out.println("Средний балл: " + book.getAverageGrade());
        System.out.println("Возможен перевод на бюджет: "
                + yesOrNo(book.canTransferToBudget()));
        System.out.println("Возможен диплом с отличием: "
                + yesOrNo(book.canGraduateWithHonors()));
        System.out.println("Положена повышенная стипендия: "
                + yesOrNo(book.canGetIncreasedScholarship()));
    }

    private static String yesOrNo(boolean value) {
        return value ? "да" : "нет";
    }
}
