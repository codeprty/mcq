# MCQ System - Technical Documentation

> **Course project:** This application was built as part of the *Programming Foundation* course. It is a prototype for learning purposes and is not intended for commercial use or production deployment.

A command-line Multiple Choice Question (MCQ) system written in Java. Quiz content is stored in CSV files, so new topics can be added without changing any code. For a quick summary and setup steps, see [README](../README.md).

**Java 17 · Eclipse IDE · JUnit 5**

---

## 1. Overview

The program asks for the user's name, lists the available quiz topics, then asks the questions one by one and shows the final score.

**Requirements covered**

| Requirement | How it is met |
| --- | --- |
| Multiple questions sets | Each CSV file in `data/` is one topic (5 topics, 10 questions each) |
| Select and display questions | Topics are listed from the file names; the chosen set is loaded and displayed |
| Score the answers | Correct and wrong answers are counted and shown with a percentage |
| 2-4 options, one or more correct answers | Supported, including questions that need several answers |

**Sample session**

```
Enter your name : John

Topic:
1. HTML Basics
2. Java Basics
3. JUnit 5 (Unit Testing)
4. Java Control Structures & Data Flow
5. Object-Oriented Programming

Choose a quiz: 1

1. What does HTML stand for?
A. HyperText Markup Language
B. Hyper Transfer Markup Language
C. HighText Machine Language
D. None of the above

Your answer: b
Result: Wrong! The correct answer is A. HyperText Markup Language.

...

10. What is the default character encoding in HTML5?
(Select 2 answers, separated by commas)
A. ASCII
B. ISO-8859-1
C. UTF-8
D. Unicode

Your answer: c,d
Result: Correct!

John, you got 9 right and 1 wrong out of 10 questions. You scored 90%.
Excellent performance!
```

## 2. Getting Started

**In Eclipse:** import the project (*File → Import → Existing Projects into Workspace*), then right-click `Main.java` and choose *Run As → Java Application*.

**From the command line** (Java 17 or later, run from the project folder so that `data/` can be found):

```
javac -d bin -sourcepath src src/mcq/Main.java
java -cp bin mcq.Main
```

## 3. Project Structure

```
mcq/
├── src/mcq/
│   ├── Main.java                              Entry point
│   ├── io/CSVReader.java                      Reads CSV files
│   ├── model/Question.java                    One question and its answer checking
│   ├── quiz/Quiz.java                         Abstract base class
│   ├── quiz/StandardQuiz.java                 Runs the quiz
│   ├── scoring/ScoreCalculator.java           Counts and displays the score
│   └── scoring/AdvancedScoreCalculator.java   Adds feedback messages
├── test/mcq/                                  JUnit 5 tests (same packages as src)
├── data/                                      Quiz files (one CSV per topic)
└── docs/                                      Documentation
    └── class-diagram.svg                      Class diagram used in this document
```

## 4. Design

### Class overview

![MCQ System class diagram](class-diagram.svg)

| Class | Responsibility |
| --- | --- |
| `Main` | Asks for the name, shows the topic menu, loads the chosen file and starts the quiz |
| `CSVReader` | turns a CSV file into a list of `Question` objects |
| `Question` | Stores the text, options, and correct answers; checks, validates and formats answers |
| `Quiz` | Abstract base class: holds the questions, user name, input and score calculator |
| `StandardQuiz` | Displays each question, reads the answer, marks it and shows the final score |
| `ScoreCalculator` | Counts correct answers, works out the percentage and prints the result |
| `AdvancedScoreCalculator` | Extends `ScoreCalculator` with a performance message |

### Object-oriented principles

- **Abstraction:** `Quiz` defines *what* a quiz does (`start()`); subclasses decide *how*.
- **Inheritance:** `StandardQuiz` extends `Quiz`; `AdvancedScoreCalculator` extends `ScoreCalculator`.
- **Polymorphism:** `Quiz` holds a `ScoreCalculator` reference, but it actually uses an `AdvancedScoreCalculator`, so the overridden `displayScore()` runs.
- **Encapsulation:** `Question` keeps its data private and exposes only the methods the quiz needs.

### Key design decisions

| Decision | Reason |
| --- | --- |
| Questions stored in CSV files | Lecturers can write them in a spreadsheet; adding a topic needs no code change |
| Code split into packages by job (`io`, `model`, `quiz`, `scoring`) | Each class has one clear purpose, which keeps the code easy to read and test |
| `Question` checks its own answers | The rules live in one place instead of being spread through the quiz code |
| Answers are cleaned into sorted letters (`"c,d"`, `"CD"`) | Grading becomes a single comparison and is not affected by case, order or separators |

### How answers are handled

For a question whose correct answers are **C and D**:

| User types | Result |
| --- | --- |
| `c,d` &nbsp; `C D` &nbsp; `cd` &nbsp; `d,c` | Correct |
| `c` or `a,b` | Wrong (all correct options are required) |
| blank, `e`, `1` | Rejected, the user is asked again |

A valid answer is graded straight away, so every question gets one attempt.

## 5. Quiz Files (CSV Format)

Each line of a CSV file is one question:

```
"Question text, ""Option A"", ""Option B"", ""Option C"", ""Option D"", ""B"""
```

- The **file name** (without, `.csv`) is the topic name shown in the menu.
- The **last value** is the correct answer. For several correct answers separate the letters with `;`, for example `C;D`.
- Use **2 to 4 options**.
- Do **not** use commas inside the question or the options, because commas separate the values.

**To add a new topic:** save a new `.csv` file in `data/` and restart the program.

## 6. Testing

The project has **48 unit tests** written with JUnit 5. To run them in Eclipse, right-click the `test` folder and choose *Run As → JUnit Test*.

| Test class | Tests | What it checks |
| --- | --- | --- |
| `QuestionTest` | 21 | Single and multiple answer grading, accepted formats, input validation, answer display |
| `ScoreCalculatorTest` | 10 | Percentage and rounding, the score message, the four feedback levels |
| `CSVReaderTest` | 8 | Reading the CSV format, skipping bad lines, empty and missing files, validity of every file in `data/` |
| `StandardQuizTest` | 9 | Numbering, hint, marking, one attempt per question, invalid input, empty quiz |

The test that checks every file in `data/` protects the quiz content itself; it fails if a question has too many options or a correct answer that does not exist.

`Main` is not a unit tested because it reads the keyboard and the file system directly; it was checked by running the program.

## 7. Debugging Log

| Problem | Cause | Fix |
| --- | --- | --- |
| Program crashed when the user pressed Enter without an answer | An empty answer was used to loop up an option letter, causing a `StringIndexOutOfBoundsException` | Answers are validated; invalid input is rejected and asked again |
| A question showed a fifth option and the wrong correct answers | An option contained a comma, and the CSV reader splits on commas | The option was reworded; the data-file test now detects this mistake |
| Choosing only one of two correct answers scored as correct | Grading accepted any one correct letter | Grading now requires all correct letters |
| A blank name was accepted | No check on the name input | The program asks again until a name is entered |
| Possible division by zero when a quiz file has no questions | The percentage was calculated without checking the total | The quiz stops with a message when there are not questions |

**Approach:** reproduce the problem, find the cause, fix it, and add a test so it cannot return unnoticed.

**Coding standards followed:** standard java naming (`PascalCase` classes, `camelCase` methods), one class per file, packages named after their job, and a comment on every method.

## 8. Sustainable Design Approach

- **Efficient:** only the chosen topic is loaded, and no external libraries are used.
- **Adaptable:** content lives in CSV files, so topics can be added or changed without touching the code.
- **Long-lasting:** a simple structure, automated tests and documentation make the project easy to maintain and reuse.

## 9. Known Limitations

- Option letters are fixed to A-D.
- Commas cannot be used inside questions or options.
- Topics are listed in the order the operating system returns the files.
- Results are not saved after the quiz ends.

# 10. Future Improvements

- Add new quiz types by extending `Quiz` (for example a timed quiz or one with shuffled questions).
- Move to a CSV layout with one column per value (question, A, B, C, D, answer), read with a quote-aware parser, so commas become allowed.
- Save results so that progress can be tracked over time.
- Add a graphical interface on top of the existing classes.
- Add partial marking for multiple-answer questions: one right and one wrong answer earns half a mark.

---

## Author

**Voon**
[Github](https://github.com/codeprty)