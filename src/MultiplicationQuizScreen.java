import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class MultiplicationQuizScreen extends QuizScreen {
    private double[][] answer;

    private MultiplicationQuizScreen(Stage stage, Module module) {
        super(stage, module);
    }

    public static Scene createQuizScene(Stage primaryStage, Module module) {
        return new MultiplicationQuizScreen(primaryStage, module).createScene();
    }

    @Override
    protected String getQuestionText() {
        return "What is the product of these two matrices?";
    }

    @Override
    protected Node createQuestion() {
        Matrix first = Module.generateMatrix(size, size);
        Matrix second = Module.generateMatrix(size, size);
        answer = first.multiply(second).getValues();

        GridPane inputGrid = new GridPane();
        inputGrid.getStyleClass().add("input-matrix-grid");
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                inputGrid.add(createInput("input-matrix-cell"), col, row);
            }
        }

        HBox question = new HBox(
                createMatrixView(first.getValues()),
                createSymbol("×"),
                createMatrixView(second.getValues()),
                createSymbol("="),
                addBrackets(inputGrid));
        question.getStyleClass().add("equation");
        return question;
    }

    private static Label createSymbol(String text) {
        Label symbol = new Label(text);
        symbol.getStyleClass().add("symbol");
        return symbol;
    }

    @Override
    protected boolean isCorrect() {
        // Read every box first, so nothing is marked if one is blank
        double[] values = new double[inputs.size()];
        for (int i = 0; i < values.length; i++) {
            values[i] = parseNumber(inputs.get(i).getText());
        }

        boolean allCorrect = true;
        for (int i = 0; i < values.length; i++) {
            boolean correct = isClose(values[i], answer[i / size][i % size]);
            inputs.get(i).getStyleClass().add(correct ? "correct" : "incorrect");
            allCorrect = allCorrect && correct;
        }
        return allCorrect;
    }

    @Override
    protected String getAnswerText() {
        return "The correct product is:";
    }

    @Override
    protected Node createAnswerView() {
        return createMatrixView(answer);
    }
}