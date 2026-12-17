package cl.duoc.autofix;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        Parent vista = FXMLLoader.load(getClass().getResource("/view/main-view.fxml"));
        stage.setTitle("AutoFix Manager");
        stage.setScene(new Scene(vista));
        stage.show();
    }
}