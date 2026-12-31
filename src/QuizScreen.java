import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * Everything the three quizzes share: the header, buttons, scoring, and results.
 * Each quiz only has to say what its question looks like and how to check it.
 * A new object is made for every quiz, so the score always starts at zero.
 */
public abstract class QuizScreen {

    private static final double TOLERANCE = 0.001; // so 0.333 counts for 1/3

    protected final int size;
    /** The text boxes for the current question, in order. */
    protected final List<TextField> inputs = new ArrayList<>();

    private final Stage stage;
    private final int numQuestions;
    private int questionNum = 1;
    private int numCorrect = 0;
    private boolean answered;

    private final Label progressLabel = new Label();
    private final Label scoreLabel = new Label();
    private final ProgressBar progressBar = new ProgressBar(0);
    private final Label questionLabel = new Label();
    private final StackPane questionArea = new StackPane();
    private final Label feedbackLabel = new Label();
    private final StackPane answerArea = new StackPane();
    private final Button submitButton = createButton("Submit", "submit-button");
    private final Button nextButton = createButton("Next", "next-button");
    private final Button exitButton = createButton("Exit quiz", "exit-button");
    private final HBox buttonBox = new HBox();
    private final VBox content = new VBox();

    protected QuizScreen(Stage stage, Module module) {
        this.stage = stage;
        this.numQuestions = module.getNumQuestions();
        this.size = switch (module.getDifficulty()) {
            case "Easy" -> 2;
            case "Medium" -> 3;
            case "Hard" -> 4;
            default -> throw new IllegalArgumentException("Invalid difficulty");
        };
    }

    // ----- What each quiz fills in -----

    protected abstract String getQuestionText();

    /** Makes a new question and returns what to show for it. */
    protected abstract Node createQuestion();

    /** Checks the text boxes. Throws NumberFormatException if one isn't a number. */
    protected abstract boolean isCorrect();

    /** Shown after a wrong answer, such as "The determinant is 12." */
    protected abstract String getAnswerText();

    /** Optional extra picture shown after a wrong answer. */
    protected Node createAnswerView() {
        return null;
    }

    /** Optional extra button that goes before Submit. */
    protected Button createExtraButton() {
        return null;
    }

    // ----- Building the screen -----

    protected Scene createScene() {
        progressLabel.getStyleClass().add("progress-label");
        scoreLabel.getStyleClass().add("score-label");
        questionLabel.getStyleClass().add("question-label");
        feedbackLabel.getStyleClass().add("feedback-label");
        buttonBox.getStyleClass().add("button-box");
        content.getStyleClass().add("quiz-content");

        submitButton.setOnAction(e -> handleSubmit());
        nextButton.setOnAction(e -> handleNext());
        exitButton.setOnAction(e -> handleExit());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(progressLabel, scoreLabel, spacer, exitButton);
        header.getStyleClass().add("quiz-header");
        progressBar.setMaxWidth(Double.MAX_VALUE);

        Button extraButton = createExtraButton();
        if (extraButton != null) {
            buttonBox.getChildren().add(extraButton);
        }
        buttonBox.getChildren().addAll(submitButton, nextButton);
        content.getChildren().addAll(questionLabel, questionArea, feedbackLabel, answerArea, buttonBox);

        BorderPane root = new BorderPane(content);
        root.setTop(new VBox(16, header, progressBar));
        root.getStyleClass().add("quiz-layout");

        Scene current = stage.getScene();
        Scene scene = new Scene(root, current.getWidth(), current.getHeight());
        scene.getStylesheets().add("styles.css");
        showQuestion();
        return scene;
    }

    private void showQuestion() {
        answered = false;
        inputs.clear();
        questionLabel.setText(getQuestionText());
        questionArea.getChildren().setAll(createQuestion());
        feedbackLabel.setText("");
        answerArea.getChildren().clear();
        updateHeader();
        updateButtons();
        inputs.get(0).requestFocus();
    }

    private void updateHeader() {
        progressLabel.setText("Question " + questionNum + " of " + numQuestions);
        scoreLabel.setText(numCorrect + " correct");
        progressBar.setProgress((questionNum - (answered ? 0 : 1)) / (double) numQuestions);
    }

    private void updateButtons() {
        for (Node button : buttonBox.getChildren()) {
            button.setDisable(answered);
        }
        nextButton.setDisable(!answered);
        nextButton.setText(questionNum == numQuestions ? "See results" : "Next");
        // Enter presses whichever button makes sense right now
        submitButton.setDefaultButton(!answered);
        nextButton.setDefaultButton(answered);
    }

    // ----- Answering -----

    private void handleSubmit() {
        try {
            grade(isCorrect());
        } catch (NumberFormatException ex) {
            showFeedback("Enter a number in every box. Fractions like 1/3 work too.", "");
        }
    }

    /** Scores the current question. Only the first answer counts. */
    protected void grade(boolean correct) {
        if (answered) {
            return;
        }
        answered = true;
        for (TextField input : inputs) {
            input.setEditable(false);
        }
        if (correct) {
            numCorrect++;
            showFeedback("Correct!", "correct");
        } else {
            showFeedback("Not quite. " + getAnswerText(), "incorrect");
            Node answerView = createAnswerView();
            if (answerView != null) {
                answerArea.getChildren().setAll(answerView);
            }
        }
        updateHeader();
        updateButtons();
        nextButton.requestFocus();
    }

    private void showFeedback(String text, String style) {
        feedbackLabel.setText(text);
        feedbackLabel.getStyleClass().removeAll("correct", "incorrect");
        if (!style.isEmpty()) {
            feedbackLabel.getStyleClass().add(style);
        }
    }

    private void handleNext() {
        if (questionNum == numQuestions) {
            showResults();
        } else {
            questionNum++;
            showQuestion();
        }
    }

    private void showResults() {
        Label percent = new Label(Math.round(100.0 * numCorrect / numQuestions) + "%");
        percent.getStyleClass().add("result-percent");
        questionLabel.setText("Quiz complete!");
        showFeedback("You got " + numCorrect + " of " + numQuestions + " right.", "");

        Button homeButton = createButton("New quiz", "submit-button");
        homeButton.setDefaultButton(true);
        homeButton.setOnAction(e -> new HomeScreen().start(stage));
        exitButton.setVisible(false);
        content.getChildren().setAll(questionLabel, percent, feedbackLabel, homeButton);
        homeButton.requestFocus();
    }

    private void handleExit() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.initOwner(stage);
        confirm.setTitle("Exit quiz");
        confirm.setHeaderText(null);
        confirm.setGraphic(null);
        confirm.setContentText("Are you sure you want to quit? Your progress will not be saved.");
        confirm.getDialogPane().getStylesheets().add("styles.css");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            new HomeScreen().start(stage);
        }
    }

    // ----- Helpers for the quizzes -----

    protected static Button createButton(String text, String style) {
        Button button = new Button(text);
        button.getStyleClass().add(style);
        return button;
    }

    protected TextField createInput(String style) {
        TextField input = new TextField();
        input.getStyleClass().add(style);
        inputs.add(input);
        return input;
    }

    /** Draws a matrix with brackets. */
    protected static Node createMatrixView(double[][] values) {
        return createMatrixView(values, false);
    }

    /** Draws a matrix with brackets, and a dashed line before the last column if asked. */
    protected static Node createMatrixView(double[][] values, boolean augmented) {
        GridPane grid = new GridPane();
        grid.getStyleClass().add("matrix-grid");
        int lastCol = values[0].length - 1;
        for (int row = 0; row < values.length; row++) {
            for (int col = 0; col <= lastCol; col++) {
                Label cell = new Label(format(values[row][col]));
                cell.getStyleClass().add("matrix-cell");
                cell.setMaxWidth(Double.MAX_VALUE);
                grid.add(cell, augmented && col == lastCol ? col + 1 : col, row);
            }
        }
        if (augmented) {
            Region divider = new Region();
            divider.getStyleClass().add("matrix-divider");
            grid.add(divider, lastCol, 0, 1, values.length);
        }
        return addBrackets(grid);
    }

    /** Puts brackets around anything. They stretch to fit its height. */
    protected static Node addBrackets(Node inside) {
        Region left = new Region();
        left.getStyleClass().addAll("bracket", "bracket-left");
        Region right = new Region();
        right.getStyleClass().addAll("bracket", "bracket-right");
        HBox box = new HBox(left, inside, right);
        box.setAlignment(Pos.CENTER);
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return box;
    }

    /** Reads a whole number, decimal, or fraction like 1/3. */
    protected static double parseNumber(String text) {
        String[] parts = text.trim().split("/", -1);
        if (parts.length > 2) {
            throw new NumberFormatException(text);
        }
        double value = Double.parseDouble(parts[0]);
        if (parts.length == 2) {
            value /= Double.parseDouble(parts[1]);
        }
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new NumberFormatException(text);
        }
        return value;
    }

    protected static boolean isClose(double a, double b) {
        return Math.abs(a - b) < TOLERANCE;
    }

    /** Shows 3.0 as 3, and rounds long decimals to three places. */
    protected static String format(double value) {
        double rounded = Math.round(value * 1000) / 1000.0;
        if (rounded == Math.rint(rounded)) {
            return String.valueOf((long) rounded);
        }
        return String.valueOf(rounded);
    }
}