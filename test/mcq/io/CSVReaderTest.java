package mcq.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import mcq.model.Question;

class CSVReaderTest {

    @TempDir
    Path tempDir; // JUnit gives each test a temporary folder and deletes it afterwards

    // Builds one line in the same format as the lecturers' CSV files:
    // "Question?, ""A"", ""B"", ""C"", ""D"", ""B"""
    private String csvLine(String question, String correct, String... options) {
        String line = question;
        for (String option : options) {
            line += ", \"\"" + option + "\"\"";
        }
        return "\"" + line + ", \"\"" + correct + "\"\"\"";
    }

    // Saves the lines into a temporary CSV file and returns its path
    private String writeCsv(String... lines) throws IOException {
        Path file = tempDir.resolve("test.csv");
        Files.writeString(file, String.join("\n", lines));
        return file.toString();
    }

    // ---------- Reading a CSV file ----------

    @Test
    void readsEveryQuestionInTheFile() throws IOException {
        String path = writeCsv(
                csvLine("What is 1+1?", "B", "1", "2", "3", "4"),
                csvLine("What is 2+2?", "D", "1", "2", "3", "4"));

        List<Question> questions = CSVReader.loadQuestions(path);

        assertEquals(2, questions.size());
    }

    @Test
    void readsQuestionTextOptionsAndCorrectAnswer() throws IOException {
        String path = writeCsv(csvLine("What is 1+1?", "B", "1", "2", "3", "4"));

        Question q = CSVReader.loadQuestions(path).get(0);

        assertEquals("What is 1+1?", q.getText());
        assertEquals(List.of("1", "2", "3", "4"), q.getOptions());
        assertEquals("B", q.getCorrectAnswer());
    }

    @Test
    void readsQuestionsWithMoreThanOneCorrectAnswer() throws IOException {
        String path = writeCsv(csvLine("Pick the even numbers", "B;D", "1", "2", "3", "4"));

        Question q = CSVReader.loadQuestions(path).get(0);

        assertTrue(q.isMultipleAnswer());
        assertEquals("BD", q.getCorrectAnswer());
    }

    @Test
    void questionsStayInTheSameOrderAsInTheFile() throws IOException {
        String path = writeCsv(
                csvLine("First?", "A", "x", "y"),
                csvLine("Second?", "B", "x", "y"),
                csvLine("Third?", "A", "x", "y"));

        List<Question> questions = CSVReader.loadQuestions(path);

        assertEquals("First?", questions.get(0).getText());
        assertEquals("Second?", questions.get(1).getText());
        assertEquals("Third?", questions.get(2).getText());
    }

    @Test
    void linesWithTooFewPartsAreSkipped() throws IOException {
        String path = writeCsv(
                "this line is not a question",
                csvLine("What is 1+1?", "B", "1", "2", "3", "4"));

        assertEquals(1, CSVReader.loadQuestions(path).size());
    }

    // ---------- Problems with the file ----------

    @Test
    void emptyFileGivesAnEmptyList() throws IOException {
        assertTrue(CSVReader.loadQuestions(writeCsv("")).isEmpty());
    }

    @Test
    void missingFileGivesAnEmptyListInsteadOfCrashing() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output)); // catch the error message instead of showing it in the console
        try {
            List<Question> questions = CSVReader.loadQuestions(tempDir.resolve("missing.csv").toString());

            assertTrue(questions.isEmpty());
            assertTrue(output.toString().contains("Error reading file"));
        } finally {
            System.setOut(originalOut); // always put the normal console back
        }
    }

    // ---------- The real quiz files in the data folder ----------

    // Checks every CSV in "data/". It catches mistakes such as a comma inside an option,
    // which would split one option into two and give a question 5 options.
    @Test
    void everyQuizFileInTheDataFolderIsValid() {
        File[] files = new File("data").listFiles((dir, name) -> name.endsWith(".csv"));
        assertNotNull(files, "The data folder was not found (run the tests from the project folder)");
        assertTrue(files.length > 0, "The data folder has no CSV files");

        for (File file : files) {
            List<Question> questions = CSVReader.loadQuestions(file.getPath());
            assertFalse(questions.isEmpty(), file.getName() + " has no questions");

            for (Question q : questions) {
                String where = file.getName() + " -> " + q.getText();
                int optionCount = q.getOptions().size();

                assertTrue(optionCount >= 2 && optionCount <= 4,
                        "Expected 2 to 4 options but found " + optionCount + " in " + where);
                assertFalse(q.getCorrectAnswer().isEmpty(), "No correct answer in " + where);

                for (char letter : q.getCorrectAnswer().toCharArray()) {
                    assertTrue(letter >= 'A' && letter < 'A' + optionCount,
                            "Correct answer '" + letter + "' is not one of the options in " + where);
                }
            }
        }
    }
}
