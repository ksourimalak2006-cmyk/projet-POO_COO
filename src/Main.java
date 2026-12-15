import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Parent racine = FXMLLoader.load(getClass().getResource("/view/connexion.fxml"));
        stage.setTitle("EcoCity — Connexion");
        stage.setScene(new Scene(racine));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}