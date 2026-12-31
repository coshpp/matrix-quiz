import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class DetQuizScreen extends QuizScreen {
    private Matrix currentMatrix;

    private DetQuizScreen(Stage stage, Module module) {
        super(stage, module);
    }

    public static Scene createQuizScene(Stage primaryStage, Module module) {
        return new DetQuizScreen(primaryStage, module).createScene();
    }

    @Override
    protected String getQuestionText() {
        return "What is the determinant of this matrix?";
    }

    @Override
    protected Node createQuestion() {
        currentMatrix = Module.generateMatrix(size, size);
        TextField answerBox = createInput("answer-box");
        answerBox.setPromptText("Enter answer");
        VBox question = new VBox(createMatrixView(currentMatrix.getValues()), answerBox);
        question.getStyleClass().add("question");
        return question;
    }

    @Override
    protected boolean isCorrect() {
        return isClose(parseNumber(inputs.get(0).getText()), currentMatrix.findDet());
    }

    @Override
    protected String getAnswerText() {
        return "The determinant is " + format(currentMatrix.findDet()) + ".";
    }
}