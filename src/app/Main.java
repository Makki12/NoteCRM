package app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ui.MainView;
import util.ReminderChecker;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("CRM Uygulaması");

        ReminderChecker checker = new ReminderChecker();
        checker.start();

        MainView mainView = new MainView();
        Scene scene = new Scene(mainView.getRoot(), 800, 600);
        scene.getStylesheets().add("file:styles.css");

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
