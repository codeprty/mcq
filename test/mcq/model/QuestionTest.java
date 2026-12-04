package mcq.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class QuestionTest {

    private Question single;   // one correct answer: B
    private Question multiple; // two correct answers: C and D

    // Runs before every test, so each test starts with fresh questions
    @BeforeEach
    void setUp() {
        single = new Question("Which company originally invented Java?",
                List.of("Microsoft", "Sun Microsystems", "Google", "Facebook"), "B");
        multiple = new Question("What is the default character encoding in HTML5?",
                List.of("ASCII", "ISO-8859-1", "UTF-8", "Unicode"), "C;D");
    }

    // ---------- Creating a question ----------

    @Test
    void constructorTrimsTextAndOptions() {
        Question q = new Question("  What is 1+1?  ", List.of(" 1 ", " 2 "), "b");

        assertEquals("What is 1+1?", q.getText());
        assertEquals(List.of("1", "2"), q.getOptions());
    }

    @Test
    void correctAnswerIsStoredAsUppercaseLetters() {
        assertEquals("B", single.getCorrectAnswer());
        assertEquals("CD", multiple.getCorrectAnswer()); // "C;D" becomes "CD"
        assertEquals("A", new Question("Q?", List.of("x", "y"), "a").getCorrectAnswer());
    }

    @Test
    void isMultipleAnswerIsTrueOnlyForMoreThanOneCorrectAnswer() {
        assertFalse(single.isMultipleAnswer());
        assertTrue(multiple.isMultipleAnswer());
    }

    // ---------- Checking answers: single answer ----------

    @Test
    void correctSingleAnswerIsAccepted() {
        assertTrue(single.isCorrect("B"));
    }

    @Test
    void singleAnswerIgnoresCaseAndSpaces() {
        assertTrue(single.isCorrect("b"));
        assertTrue(single.isCorrect("  b  "));
    }

    @Test
    void wrongSingleAnswerIsRejected() {
        assertFalse(single.isCorrect("A"));
        assertFalse(single.isCorrect("D"));
    }

    @Test
    void blankAnswerIsWrong() {
        assertFalse(single.isCorrect(""));
    }

    @Test
    void repeatedLettersAreWrong() {
        assertFalse(single.isCorrect("BB"));
    }

    // ---------- Checking answers: multiple answers ----------

    @Test
    void multipleAnswersAcceptedInAnyCommonFormat() {
        assertTrue(multiple.isCorrect("C,D"));
        assertTrue(multiple.isCorrect("c;d"));
        assertTrue(multiple.isCorrect("C D"));
        assertTrue(multiple.isCorrect("cd"));
        assertTrue(multiple.isCorrect("  c , d  "));
    }

    @Test
    void multipleAnswersAcceptedInAnyOrder() {
        assertTrue(multiple.isCorrect("D,C"));
    }

    @Test
    void multipleAnswersWithOnlyOneCorrectLetterIsWrong() {
        assertFalse(multiple.isCorrect("C"));
        assertFalse(multiple.isCorrect("D"));
    }

    @Test
    void multipleAnswersWithAWrongLetterIsWrong() {
        assertFalse(multiple.isCorrect("A,B"));
        assertFalse(multiple.isCorrect("C,A"));
    }

    @Test
    void multipleAnswersWithTooManyLettersIsWrong() {
        assertFalse(multiple.isCorrect("B,C,D"));
    }

    // ---------- Validating input ----------

    @Test
    void validInputUsesLettersAToDAndSeparators() {
        assertTrue(single.isValidAnswer("A"));
        assertTrue(single.isValidAnswer("d"));
        assertTrue(multiple.isValidAnswer("a,b"));
        assertTrue(multiple.isValidAnswer("C D"));
        assertTrue(multiple.isValidAnswer("c;d"));
    }

    @Test
    void blankInputIsNotValid() {
        assertFalse(single.isValidAnswer(""));
        assertFalse(single.isValidAnswer("   "));
        assertFalse(single.isValidAnswer(",,"));
    }

    @Test
    void lettersOutsideAToDAreNotValid() {
        assertFalse(single.isValidAnswer("E"));
        assertFalse(single.isValidAnswer("z"));
        assertFalse(multiple.isValidAnswer("a,z"));
    }

    @Test
    void digitsAndSymbolsAreNotValid() {
        assertFalse(single.isValidAnswer("1"));
        assertFalse(single.isValidAnswer("!"));
        assertFalse(single.isValidAnswer("a."));
    }

    // ---------- Showing the correct answers ----------

    @Test
    void formattedCorrectAnswerForSingleAnswer() {
        assertEquals("B. Sun Microsystems", single.getFormattedCorrectAnswers());
    }

    @Test
    void formattedCorrectAnswersForMultipleAnswersUseAnd() {
        assertEquals("C. UTF-8 and D. Unicode", multiple.getFormattedCorrectAnswers());
    }

    @Test
    void optionTextIsFoundFromTheLetter() {
        assertEquals("Microsoft", single.getOptionText('A'));
        assertEquals("Facebook", single.getOptionText('D'));
    }

    @Test
    void optionTextForLetterOutsideTheOptionsIsInvalid() {
        assertEquals("Invalid option selected.", single.getOptionText('E'));
    }
}