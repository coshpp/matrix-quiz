import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class HomeScreen extends Application {

    private static final int MAX_QUESTIONS = 50;

    @Override
    public void start(Stage primaryStage) {
        Label title = new Label("Welcome to the Matrix");
        title.getStyleClass().add("title");

        Label subtitle = new Label("Customize your quiz");
        subtitle.getStyleClass().add("subtitle");

        ChoiceBox<String> quizTypeChoiceBox = new ChoiceBox<>();
        quizTypeChoiceBox.getItems().addAll("Determinant", "Multiplication", "Systems");
        quizTypeChoiceBox.setValue("Determinant");
        quizTypeChoiceBox.getStyleClass().add("dropdown");

        ChoiceBox<String> difficultyChoiceBox = new ChoiceBox<>();
        difficultyChoiceBox.getItems().addAll("Easy", "Medium", "Hard");
        difficultyChoiceBox.setValue("Medium");
        difficultyChoiceBox.getStyleClass().add("dropdown");

        Spinner<Integer> numQuestionsSpinner = createQuestionSpinner();

        Button startQuizButton = new Button("Start Quiz");
        startQuizButton.getStyleClass().add("start-button");
        startQuizButton.setMaxWidth(Double.MAX_VALUE);
        startQuizButton.setDefaultButton(true); // Enter starts the quiz

        startQuizButton.setOnAction(e -> {
            numQuestionsSpinner.increment(0); // picks up a number that was just typed

            String selectedQuizType = quizTypeChoiceBox.getValue();
            String selectedDifficulty = difficultyChoiceBox.getValue();
            int numQuestions = numQuestionsSpinner.getValue();

            Module selectedModule = new Module(selectedQuizType, numQuestions, selectedDifficulty);
            System.out.println("Starting " + selectedQuizType + " Quiz with " + numQuestions + " questions at " + selectedDifficulty + " difficulty.");
            primaryStage.setMaximized(true);

            switch (selectedQuizType) {
                case "Determinant":
                    primaryStage.setScene(DetQuizScreen.createQuizScene(primaryStage, selectedModule));
                    break;
                case "Multiplication":
                    primaryStage.setScene(MultiplicationQuizScreen.createQuizScene(primaryStage, selectedModule));
                    break;
                case "Systems":
                    primaryStage.setScene(SystemsQuizScreen.getScene(primaryStage, selectedModule));
                    break;
            }
        });

        VBox layout = new VBox(
                title,
                subtitle,
                createField("Topic", quizTypeChoiceBox),
                createField("Difficulty", difficultyChoiceBox),
                createField("Number of questions", numQuestionsSpinner),
                startQuizButton);
        layout.getStyleClass().add("layout");
        layout.setMaxHeight(Region.USE_PREF_SIZE); // the card is only as tall as its contents

        StackPane root = new StackPane(layout);
        root.getStyleClass().add("home-screen");

        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();

        // Ensure the stage is set to the correct size
        primaryStage.setX(screenBounds.getMinX());
        primaryStage.setY(screenBounds.getMinY());
        primaryStage.setWidth(screenWidth);
        primaryStage.setHeight(screenHeight);
        primaryStage.setMaximized(true);

        // Create the scene with correct size
        Scene homeScene = new Scene(root, screenWidth, screenHeight);
        primaryStage.setTitle("The Matrix Quiz");
        homeScene.getStylesheets().add("styles.css");
        primaryStage.setScene(homeScene);
        primaryStage.show();
    }

    /** A label with its control underneath, both the full width of the card. */
    private static VBox createField(String text, Control control) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        label.setLabelFor(control);
        control.setMaxWidth(Double.MAX_VALUE);
        return new VBox(6, label, control);
    }

    /** A number picker that only accepts 1 to MAX_QUESTIONS. */
    private static Spinner<Integer> createQuestionSpinner() {
        SpinnerValueFactory.IntegerSpinnerValueFactory numbers =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, MAX_QUESTIONS, 5);
        numbers.setConverter(new StringConverter<Integer>() {
            @Override
            public String toString(Integer value) {
                return value == null ? "" : value.toString();
            }

            @Override
            public Integer fromString(String text) {
                if (text == null || text.isEmpty()) {
                    return numbers.getValue(); // left blank: keep the last number
                }
                return Math.max(1, Math.min(MAX_QUESTIONS, Integer.parseInt(text)));
            }
        });

        Spinner<Integer> spinner = new Spinner<>(numbers);
        spinner.setEditable(true);
        spinner.getStyleClass().add("number-picker");
        // Only allow digits to be typed
        spinner.getEditor().setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d{0,2}") ? change : null));
        return spinner;
    }

    public static void main(String[] args) {
        launch(args);
    }
}