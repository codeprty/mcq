package mcq.quiz;

import java.util.List;
import java.util.Scanner;

import mcq.model.Question;

// Standard multiple-choice quiz
public class StandardQuiz extends Quiz {

    // Initializes the quiz with questions, user name, and input scanner
    public StandardQuiz(List<Question> questions, String userName, Scanner scanner) {
        super(questions, userName, scanner);
    }

    @Override
    public void start() {
        if (questions.isEmpty()) {
            System.out.println("\nNo questions were found in this set.");
            return;
        }

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            displayQuestion(q, i + 1);

            String userAnswer = readAnswer(q);

            if (q.isCorrect(userAnswer)) {
                System.out.println("Result: Correct!");
                scoreCalculator.incrementCorrect(); // Increase score
            } else {
                String verb = q.isMultipleAnswer() ? "answers are " : "answer is ";
                System.out.println("Result: Wrong! The correct " + verb + q.getFormattedCorrectAnswers() + ".");
            }
        }

        scoreCalculator.displayScore(userName); // Show final score and feedback
    }

    // Prints the numbered question and its options
    private void displayQuestion(Question q, int number) {
        // Add a hint in brackets when more than one option is correct
        String hint = "";
        if (q.isMultipleAnswer()) {
            hint = "\n(Select " + q.getCorrectAnswer().length() + " answers, separated by commas)";
        }
        System.out.println("\n" + number + ". " + q.getText() + hint);

        char optionLetter = 'A';
        for (String option : q.getOptions()) {
            System.out.println(optionLetter + ". " + option);
            optionLetter++;
        }

        System.out.println(); // Blank line between the options and the prompt
    }

    // Keeps asking until the input uses only the letters A to D.
    // A valid answer is accepted and graded straight away, even if it is wrong.
    private String readAnswer(Question q) {
        while (true) {
            System.out.print("Your answer: ");
            String input = scanner.nextLine();
            if (q.isValidAnswer(input)) return input;
            System.out.println("Invalid input. Please answer using letters A to D.");
        }
    }
}
