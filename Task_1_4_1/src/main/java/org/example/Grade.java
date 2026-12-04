package org.example;

/**
 * Possible results of an assessment.
 */
public enum Grade {
    /** Grade 2. */
    UNSATISFACTORY(2),
    /** Grade 3. */
    SATISFACTORY(3),
    /** Grade 4. */
    GOOD(4),
    /** Grade 5. */
    EXCELLENT(5),
    /** A passing result for an ordinary credit. */
    PASSED(0),
    /** A failing result for an ordinary credit. */
    NOT_PASSED(0);

    private final int score;

    Grade(int score) {
        this.score = score;
    }

    /**
     * @return the numeric score, or zero for a pass or fail result
     */
    public int getScore() {
        return score;
    }

    /**
     * @return whether the result has a numeric score
     */
    public boolean isNumeric() {
        return score != 0;
    }
}
