package cl.ironmuscle.ironmusclebase;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("view/Principal.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Iron Muscle — Gestión de Planes Contratados");
        stage.setScene(scene);
        stage.show();
    }
}