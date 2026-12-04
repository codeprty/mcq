package mcq.quiz;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import mcq.model.Question;

class StandardQuizTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;

    // Catch everything the quiz prints, so we can check it
    @BeforeEach
    void captureOutput() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    // A quiz with one single-answer question (B) and one two-answer question (A and B)
    private List<Question> twoQuestions() {
        Question q1 = new Question("Which company originally invented Java?",
                List.of("Microsoft", "Sun Microsystems", "Google", "Facebook"), "B");
        Question q2 = new Question("Which tags define metadata?",
                List.of("[meta]", "[head]", "[title]", "[style]"), "A;B");
        return List.of(q1, q2);
    }

    // Runs the quiz as "John", typing the given text (one answer per line), and returns what was printed
    private String runQuiz(List<Question> questions, String typedAnswers) {
        new StandardQuiz(questions, "John", new Scanner(typedAnswers)).start();
        return output.toString();
    }

    // ---------- Showing the questions ----------

    @Test
    void questionsAreNumberedAndOptionsAreLettered() {
        String result = runQuiz(twoQuestions(), "b\na,b\n");

        assertTrue(result.contains("1. Which company originally invented Java?"));
        assertTrue(result.contains("2. Which tags define metadata?"));
        assertTrue(result.contains("A. Microsoft"));
        assertTrue(result.contains("B. Sun Microsystems"));
    }

    @Test
    void multipleAnswerQuestionShowsAHint() {
        String result = runQuiz(twoQuestions(), "b\na,b\n");

        assertTrue(result.contains("(Select 2 answers, separated by commas)"));
    }

    @Test
    void singleAnswerQuestionShowsNoHint() {
        Question single = twoQuestions().get(0);

        String result = runQuiz(List.of(single), "b\n");

        assertFalse(result.contains("Select"));
    }

    // ---------- Marking answers ----------

    @Test
    void correctAnswersAreMarkedCorrectAndScoreIs100Percent() {
        String result = runQuiz(twoQuestions(), "b\na,b\n");

        assertTrue(result.contains("Result: Correct!"));
        assertTrue(result.contains("John, you got 2 right and 0 wrong out of 2 questions. You scored 100%."));
    }

    @Test
    void wrongSingleAnswerShowsTheCorrectAnswer() {
        String result = runQuiz(twoQuestions(), "a\na,b\n");

        assertTrue(result.contains("Result: Wrong! The correct answer is B. Sun Microsystems."));
        assertTrue(result.contains("John, you got 1 right and 1 wrong out of 2 questions. You scored 50%."));
    }

    @Test
    void givingOnlyOneAnswerToAMultipleAnswerQuestionIsWrong() {
        String result = runQuiz(twoQuestions(), "b\na\n");

        assertTrue(result.contains("Result: Wrong! The correct answers are A. [meta] and B. [head]."));
    }

    @Test
    void quizMovesOnAfterAWrongAnswerWithoutAskingAgain() {
        String result = runQuiz(twoQuestions(), "a\nc\n"); // both answers wrong, one try each

        assertTrue(result.contains("John, you got 0 right and 2 wrong out of 2 questions. You scored 0%."));
    }

    // ---------- Invalid input ----------

    @Test
    void invalidInputIsRejectedAndTheQuestionIsAskedAgain() {
        // blank line, "x" and "e" are all invalid, then "b" and "a,b" are the real answers
        String result = runQuiz(twoQuestions(), "\nx\ne\nb\na,b\n");

        assertTrue(result.contains("Invalid input. Please answer using letters A to D."));
        assertTrue(result.contains("You scored 100%."));
    }

    // ---------- Empty quiz ----------

    @Test
    void emptyQuizShowsAMessageInsteadOfAScore() {
        String result = runQuiz(List.of(), "");

        assertTrue(result.contains("No questions were found in this set."));
        assertFalse(result.contains("You scored"));
    }
}
