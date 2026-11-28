package com.kenzy.currencyconverter;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class CurrencyConverterApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Memuat file ConverterView.fxml dari folder resources
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/kenzy/currencyconverter/view/ConverterView.fxml"));
        Parent root = loader.load();

        // Menyiapkan Scene dan Stage (Window)
        Scene scene = new Scene(root);
        primaryStage.setTitle("Currency Converter - Akbar Faitu Rahman 2503040098");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}