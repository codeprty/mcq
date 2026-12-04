package mcq.model;

import java.util.Arrays;
import java.util.List;

// Represents a multiple-choice question with one or more correct answers.
public class Question {
    private String text;
    private List<String> options;
    private String correctAnswer; // Correct letters in order, e.g. "B" or "CD"

    // Constructs a question with text, options, and the correct answer(s), e.g. "C;D".
    public Question(String text, List<String> options, String correctAnswer) {
        this.text = text.trim(); // Remove leading/trailing spaces from the question text
        this.options = options.stream().map(String::trim).toList(); // Trim spaces from each option
        this.correctAnswer = cleanAnswer(correctAnswer); // "C;D" becomes "CD"
    }

    // Returns the question text.
    public String getText() { return text; }

    // Returns the list of answer options.
    public List<String> getOptions() { return options; }

    // Returns the correct answer letters, e.g. "CD".
    public String getCorrectAnswer() { return correctAnswer; }

    // Returns true if the user must select more than one option.
    public boolean isMultipleAnswer() { return correctAnswer.length() > 1; }

    // Checks that the input only uses the letters A to D and separators (comma, semicolon, space).
    public boolean isValidAnswer(String input) {
        boolean hasLetter = false;
        for (char c : input.toUpperCase().toCharArray()) {
            if (c == ',' || c == ';' || c == ' ') continue; // Ignore separators
            if (c < 'A' || c > 'D') return false; // Not A to D
            hasLetter = true;
        }
        return hasLetter; // Blank input is not valid
    }

    // Checks if the user's answer matches ALL the correct answers (e.g. "c, d" matches "CD").
    public boolean isCorrect(String userAnswer) {
        return cleanAnswer(userAnswer).equals(correctAnswer);
    }

    // Formats the correct answers for display, e.g. "C. UTF-8 and D. Unicode".
    public String getFormattedCorrectAnswers() {
        String result = "";
        for (int i = 0; i < correctAnswer.length(); i++) {
            char letter = correctAnswer.charAt(i);
            if (i > 0) result += " and ";
            result += letter + ". " + getOptionText(letter);
        }
        return result;
    }

    // Retrieves the option text for a letter choice (e.g. 'A' is the first option).
    public String getOptionText(char letter) {
        int index = letter - 'A'; // Convert letter to an index (e.g., 'A' -> 0)
        return (index >= 0 && index < options.size()) ? options.get(index) : "Invalid option selected.";
    }

    // Keeps only the letters, in uppercase, in alphabetical order.
    // So "c, d", "D,C" and "cd" all become "CD".
    private static String cleanAnswer(String input) {
        String letters = "";
        for (char c : input.toUpperCase().toCharArray()) {
            if (Character.isLetter(c)) {
                letters += c;
            }
        }
        char[] sorted = letters.toCharArray();
        Arrays.sort(sorted);
        return new String(sorted);
    }
}
