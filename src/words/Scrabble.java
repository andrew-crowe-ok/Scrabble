package words;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Scrabble extends Application{

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {

        Label message = new Label("No functioning Scrabble game.");
        StackPane root = new StackPane();
        root.getChildren().add(message);

        Scene scene = new Scene(root, 300, 150);

        primaryStage.setTitle("Scrabble");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

}
