package mcq.scoring;

// Manages score calculation and displays the final result
public class ScoreCalculator {
    protected int correctAnswers, totalQuestions; // Tracks correct answers and total questions

    // Initializes score calculator with total number of questions
    public ScoreCalculator(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    // Increments the count of correct answers
    public void incrementCorrect() {
        correctAnswers++;
    }

    // Returns the score as a whole-number percentage (0 if there are no questions)
    public int getPercentage() {
        if (totalQuestions == 0) return 0;
        return (int) Math.round(correctAnswers * 100.0 / totalQuestions);
    }

    // Displays the user's final score, e.g.
    // "John, you got 8 right and 2 wrong out of 10. You scored 80%."
    public void displayScore(String userName) {
        int wrongAnswers = totalQuestions - correctAnswers;
        System.out.println("\n" + userName + ", you got " + correctAnswers + " right and "
                + wrongAnswers + " wrong out of " + totalQuestions + " questions. You scored " + getPercentage() + "%.");
    }
}
