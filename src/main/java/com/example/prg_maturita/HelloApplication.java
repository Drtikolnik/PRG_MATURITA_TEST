package com.example.prg_maturita;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {

        stage.setTitle("Dáma s AI");
        stage.setScene(createMenuScene(stage)); // nejdriv se ukaze menu
        stage.show();

    }

        //FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        //Scene scene = new Scene(fxmlLoader.load(), 1920, 1000);
        //stage.setTitle("Hello!");
        //stage.setScene(scene);
        //stage.show();

    private Scene createMenuScene(Stage stage) {
        Label title = new Label("DÁMA S AI");
        title.setStyle("-fx-font-size: 56px; -fx-font-weight: bold;");

        Label subtitle = new Label("Vyber si protivníka (hraješ za tmavého a začínáš)");
        subtitle.setStyle("-fx-font-size: 22px;");

        Button noAiButton = menuButton("Dva hráči (bez AI)", () -> startGame(stage, HelloController.AI_NONE));
        Button defenceButton = menuButton("Defence AI (obranná)", () -> startGame(stage, HelloController.AI_DEFENCE));
        Button attackButton = menuButton("Attack AI (útočná)", () -> startGame(stage, HelloController.AI_ATTACK));

        //Button advancedButton = menuButton("Advanced AI (připravuje se)", () -> {});
        //advancedButton.setDisable(true); // zatim nejde vybrat

        VBox root = new VBox(20, title, subtitle, noAiButton, defenceButton, attackButton /* ,advancedButton*/);
        root.setAlignment(Pos.CENTER);

        return new Scene(root, 1920, 1000);
    }

    // vytvori tlacitko menu: text + co se stane po kliknuti
    private Button menuButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setMinWidth(420);
        button.setStyle("-fx-font-size: 24px;");
        button.setOnAction(e -> action.run());
        return button;
    }

    // nacte hraci desku a spusti hru s vybranou AI
    private void startGame(Stage stage, int aiTyp) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 1920, 1000); // tady se zavola initialize() controlleru
            HelloController c = fxmlLoader.getController();

            stage.setScene(scene);       // zobrazi se hraci deska
            c.startGame(aiTyp); // az ted hra zacne
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
