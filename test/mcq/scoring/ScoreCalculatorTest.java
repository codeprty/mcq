package mcq.scoring;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ScoreCalculatorTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;

    // The score is printed with System.out, so we catch it in a variable to check it
    @BeforeEach
    void captureOutput() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    // Records 'correct' right answers on the given calculator and returns it
    private ScoreCalculator scoreOf(ScoreCalculator calculator, int correct) {
        for (int i = 0; i < correct; i++) {
            calculator.incrementCorrect();
        }
        return calculator;
    }

    // ---------- Percentage ----------

    @Test
    void percentageWhenNoneAreCorrectIsZero() {
        assertEquals(0, scoreOf(new ScoreCalculator(10), 0).getPercentage());
    }

    @Test
    void percentageWhenAllAreCorrectIs100() {
        assertEquals(100, scoreOf(new ScoreCalculator(10), 10).getPercentage());
    }

    @Test
    void nineOutOfTenIsNinetyPercent() { // the example in the project brief
        assertEquals(90, scoreOf(new ScoreCalculator(10), 9).getPercentage());
    }

    @Test
    void percentageIsRoundedToTheNearestWholeNumber() {
        assertEquals(67, scoreOf(new ScoreCalculator(3), 2).getPercentage()); // 66.67
        assertEquals(33, scoreOf(new ScoreCalculator(3), 1).getPercentage()); // 33.33
    }

    // ---------- Score message ----------

    @Test
    void displayScoreShowsNameRightWrongTotalAndPercentage() {
        scoreOf(new ScoreCalculator(10), 8).displayScore("John");

        assertEquals("John, you got 8 right and 2 wrong out of 10 questions. You scored 80%.",
                output.toString().trim());
    }

    // ---------- Feedback from AdvancedScoreCalculator ----------

    @Test
    void advancedCalculatorStillShowsTheScoreLine() {
        scoreOf(new AdvancedScoreCalculator(10), 8).displayScore("John");

        assertTrue(output.toString().contains(
                "John, you got 8 right and 2 wrong out of 10 questions. You scored 80%."));
    }

    @Test
    void feedbackForNinetyPercentOrMoreIsExcellent() {
        scoreOf(new AdvancedScoreCalculator(10), 9).displayScore("John");
        assertTrue(output.toString().contains("Excellent performance!"));
    }

    @Test
    void feedbackForSeventyToEightyNinePercentIsGreatJob() {
        scoreOf(new AdvancedScoreCalculator(10), 7).displayScore("John");
        assertTrue(output.toString().contains("Great job!"));
    }

    @Test
    void feedbackForFiftyToSixtyNinePercentIsGoodEffort() {
        scoreOf(new AdvancedScoreCalculator(10), 5).displayScore("John");
        assertTrue(output.toString().contains("Good effort!"));
    }

    @Test
    void feedbackForBelowFiftyPercentIsKeepPracticing() {
        scoreOf(new AdvancedScoreCalculator(10), 4).displayScore("John");
        assertTrue(output.toString().contains("Keep practicing to improve your score."));
    }
}
