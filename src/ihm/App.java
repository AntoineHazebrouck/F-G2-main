package ihm;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application

{
    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("main.fxml"));
        if (root == null) {
            System.out.println("Can't be loaded");
            System.exit(-1);
        }

        Scene scene = new Scene(root);
        // scene.getStylesheets().add("style.css");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.setTitle("Tutorat - IUT A de Lille");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
