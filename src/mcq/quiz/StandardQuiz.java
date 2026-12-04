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
        int total = questions.size();

        for (int i = 0; i < total; i++) {
            Question q = questions.get(i);
            System.out.println("\n" + (i + 1) + ". " + q.getText().trim()); // Display numbered question

            char optionLetter = 'A';
            for (String option : q.getOptions()) {
                System.out.println(optionLetter + ". " + option.trim()); // Display each option
                optionLetter++;
            }

            System.out.println(); // Blank line between the options and the prompt
            System.out.print("Your answer: ");
            String userAnswer = scanner.nextLine().trim().toUpperCase(); // Read and format user input

            System.out.println(q.formatAnswer(userAnswer)); // Display formatted answer

            if (q.isCorrect(userAnswer)) {
                System.out.println("Correct!"); // Correct answer feedback
                scoreCalculator.incrementCorrect(); // Increase score
            } else {
                System.out.println("Wrong! Correct answer: " + q.getFormattedCorrectAnswers()); // Show correct answer(s)
            }
        }

        scoreCalculator.displayScore(userName); // Show final score and feedback
    }

}
