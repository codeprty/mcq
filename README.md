# MCQ System

> **Course project:** This application was built as an assignment for a *Programming Foundation* course. It is a prototype for learning purposes and is not intended for commercial use or production deployment.

A command-line Multiple Choice Question (MCQ) system that loads quiz topics from CSV files, marks answers instantly and shows a final score. Built with Java and tested with JUnit 5.

## About the Project

The MCQ System was built for the education sector as a way to assess subject knowledge. Lecturers write questions in a spreadsheet and export them as CSV files; each file becomes a quiz topic such as *HTML Basics* or *Java Basics*. The brief was to design, implement and test a simple, efficient application using classes and methods in Java.

```
Enter your name: John

Topic:
1. HTML Basics
2. Java Basics

...

Choose a quiz: 1

1. What does HTML stand for?
A. HyperText Markup Language
B. Hyper Transfer Markup Language
C. HighText Machine Language
D. None of the above

Your answer: b
Result: Wrong! The correct answer is A. HyperText Markup Language.

...

John, you got 9 right and 1 wrong out of 10 questions. You scored 90%.
Excellent performance!
```

## Features

- **Multiple quiz topics:** every CSV file in `data/` becomes a topic automatically, named after the file
- **Flexible questions:** 2 to 4 options, with one or more correct answers (a hint shows how many to select)
- **Instant feedback:** each answer is marked straight away, and the correct answer is shown when it is wrong
- **Input validation:** blank or invalid answers are rejected and asked again; answers can be typed as `c,d`, `C D` or `cd`
- **Score summary:** correct and wrong counts, a percentage and a performance message
- **Unit tests:** 48 JUnit 5 tests covering answer checking, scoring, CSV reading and the quiz flow

## Tech Stack

- Java 17
- JUnit 5 (testing only)
- CSV files for quiz content
- Tools: Eclipse IDE, Git and GitHub

## Sustainable Design Approach

- No frameworks or external libraries; only the Java standard library is used (JUnit is for testing only)
- only the chosen quiz file is loaded into memory
- Quiz content lives in CSV files, so topics can be added or changed without touching the code
- Small, single-purpose classes and automated tests keep the project easy to maintain and reuse

## Project Structure

```
mcq/
├── src/mcq/
│   ├── Main.java
│   ├── io/
│   │   └── CSVReader.java
│   ├── model/
│   │   └── Question.java
│   ├── quiz/
│   │   ├── Quiz.java
│   │   └── StandardQuiz.java
│   └── scoring/
│       ├── ScoreCalculator.java
│       └── AdvancedScoreCalculator.java
├── test/mcq/
│   ├── io/CSVReaderTest.java
│   ├── model/QuestionTest.java
│   ├── quiz/StandardQuizTest.java
│   └── scoring/ScoreCalculatorTest.java
├── data/
│   ├── HTML Basics.csv
│   ├── Java Basics.csv
│   ├── Java Control Structures & Data Flow.csv
│   ├── JUnit 5 (Unit Testing).csv
│   └── Object-Oriented Programming.csv
└── docs/
    ├── class-diagram.svg
    └── technical-documentation.md
```

## Getting Started

You need Java 17 or later.

1. Clone the repository:
   ```
   git clone https://github.com/codeprty/mcq.git
   ```
2. In Eclipse, choose **File → Import → Existing Projects into Workspace** and select the `mcq` folder.
3. Right-click `Main.java` and choose **Run As → Java Application**.

To run it from the command line instead, use the project folder so that `data/` can be found:

```
javac -d bin -sourcepath src src/mcq/Main.java
java -cp bin mcq.Main
```

## Adding a Quiz Topic

Each line of a CSV file in `data/` is one question, in this format:

```
"What does HTML stand for?, ""HyperText Markup Language"", ""Hyper Transfer Markup Language"", ""HighText Machine Language"", ""None of the above"", ""A"""
```

1. Create a new `.csv` file in `data/`. The file name (without `.csv`) becomes the topic name.
2. Add one question per line. The last value is the correct answer; for several correct answers separate the letters with `;`, for example `C;D`.
3. Restart the program. The new topic appears in the menu.

Do not use commas inside a question or an option, because commas separate the values.

## Running the Tests

In Eclipse, right-click the `test` folder and choose **Run As → JUnit Test**. All 48 tests should pass. The tests also check every quiz file in `data/`, so a badly formatted question is caught automatically.

## Documentation

See the [technical documentation](docs/technical-documentation.md) for the class design, the CSV format, the testing approach and the debugging log.

## Known Limitations

- Answer options are fixed to the letters A to D.
- Commas cannot be used inside questions or options.
- Topics are listed in the order the operating system returns the files.
- Results are not saved after the quiz ends.

## Author

**Voon**
[GitHub](https://github.com/codeprty)