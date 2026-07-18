
import javafx.application.Application;
import javafx.stage.Stage;
import controller.LoginController;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        new LoginController().show(stage);
        System.out.println("Application started successfully.");
    }

    public static void main(String[] args) {
        launch(args);
    }

}
