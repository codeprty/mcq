package mcq;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.Scanner;

import mcq.io.CSVReader;
import mcq.model.Question;
import mcq.quiz.Quiz;
import mcq.quiz.StandardQuiz;

public class Main {
    public static void main(String[] args) throws FileNotFoundException {
        Scanner scanner = new Scanner(System.in); // Create a Scanner for user input

        String userName = "";
        while (userName.isEmpty()) {
            System.out.print("Enter your name: ");
            userName = scanner.nextLine().trim(); // Read user's name
            if (userName.isEmpty()) {
                System.out.println("Name cannot be empty.");
            }
        }

        // Retrieve available quiz files from the "data" folder
        File folder = new File("data/");
        File[] files = folder.listFiles(); // List all quiz files

        System.out.println("\nTopic:");
        for (int i = 0; i < files.length; i++) {
            System.out.println((i + 1) + ". " + files[i].getName().replace(".csv", "")); // Display available quizzes
        }

        int choice;
        while (true) {
            System.out.print("\nChoose a quiz: ");
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline
                if (choice >= 1 && choice <= files.length) break; // Validate input range
            } else {
                scanner.nextLine(); // Clear invalid input
            }
            System.out.println("Invalid choice, please enter again.");
        }

        // Load the selected quiz file
        String selectedQuiz = files[choice - 1].getName();
        List<Question> questions = CSVReader.loadQuestions("data/" + selectedQuiz);

        // Create a StandardQuiz instance and start the quiz
        Quiz quiz = new StandardQuiz(questions, userName, scanner);
        quiz.start();

        scanner.close(); // Close scanner after quiz completion
    }
}
