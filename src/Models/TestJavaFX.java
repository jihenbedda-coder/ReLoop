package Models;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class TestJavaFX extends Application {

    @Override
    public void start(Stage stage) {

        Label message = new Label("JavaFX fonctionne !");

        Button bouton = new Button("Clique ici");

        bouton.setOnAction(e ->
                message.setText("Bravo ! JavaFX fonctionne.")
        );

        VBox root = new VBox(15);
        root.getChildren().addAll(message, bouton);

        Scene scene = new Scene(root, 400, 250);

        stage.setTitle("Test JavaFX");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
