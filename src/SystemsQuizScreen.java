import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SystemsQuizScreen extends QuizScreen {
    private static final String[] VARIABLES = {"x", "y", "z", "w"};

    private Matrix currentMatrix;

    private SystemsQuizScreen(Stage stage, Module module) {
        super(stage, module);
    }

    public static Scene getScene(Stage primaryStage, Module module) {
        return new SystemsQuizScreen(primaryStage, module).createScene();
    }

    @Override
    protected String getQuestionText() {
        return "What is the solution to this system?";
    }

    @Override
    protected Node createQuestion() {
        currentMatrix = Module.generateMatrix(size, size + 1);

        HBox inputRow = new HBox();
        inputRow.getStyleClass().add("input-row");
        for (int i = 0; i < size; i++) {
            Label name = new Label(VARIABLES[i] + " =");
            name.getStyleClass().add("variable-label");
            HBox pair = new HBox(8, name, createInput("variable-box"));
            pair.getStyleClass().add("variable");
            inputRow.getChildren().add(pair);
        }

        VBox question = new VBox(createMatrixView(currentMatrix.getValues(), true), inputRow);
        question.getStyleClass().add("question");
        return question;
    }

    @Override
    protected Button createExtraButton() {
        Button noSolutionButton = createButton("No solution", "no-solution-button");
        noSolutionButton.setOnAction(e -> grade(currentMatrix.solve() == null));
        return noSolutionButton;
    }

    @Override
    protected boolean isCorrect() {
        double[] values = new double[size];
        for (int i = 0; i < size; i++) {
            values[i] = parseNumber(inputs.get(i).getText());
        }

        double[] solution = currentMatrix.solve();
        if (solution == null) {
            return false;
        }
        for (int i = 0; i < size; i++) {
            if (!isClose(values[i], solution[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected String getAnswerText() {
        double[] solution = currentMatrix.solve();
        if (solution == null) {
            return "This system has no solution.";
        }
        StringBuilder text = new StringBuilder("The solution is ");
        for (int i = 0; i < size; i++) {
            text.append(i == 0 ? "" : ", ").append(VARIABLES[i]).append(" = ").append(format(solution[i]));
        }
        return text.append(".").toString();
    }
}