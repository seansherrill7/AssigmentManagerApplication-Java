package com.example.asstapptemp;

import javafx.application.Application;
import javafx.stage.Stage;

public class JavaFXApplication extends Application {

    //SET INITIAL DIMENSIONS
    double width = 800;
    double height = 500;

    @Override
    public void start(Stage stage) throws Exception  {
        GUI gui = new GUI(width, height, stage);
    }

    public static void main(String[] args) {
        launch();
    }
}