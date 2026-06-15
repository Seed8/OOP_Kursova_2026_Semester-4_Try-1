package ui;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainMenuController {
    private final VBox view;

    public MainMenuController() {
        view = new VBox(20);
        Button btnDeckEditor = new Button("Редактор колод");
        Button btnPlay = new Button("Грати");
        Button btnTutorial = new Button("Навчання");

        btnDeckEditor.setOnAction(e -> openDeckEditor());
        btnPlay.setOnAction(e -> openPlayOptions());
        btnTutorial.setOnAction(e -> openTutorial());

        view.getChildren().addAll(btnDeckEditor, btnPlay, btnTutorial);
        view.setStyle("-fx-alignment: center; -fx-padding: 20;");
    }

    private void openDeckEditor() {
        DeckEditorController deckEditor = new DeckEditorController();
        Stage stage = new Stage();
        stage.setTitle("Редактор колод");
        stage.setScene(new javafx.scene.Scene(deckEditor.getView(), 600, 400));
        stage.show();
    }

    private void openPlayOptions() {
        Stage playStage = new Stage();
        VBox options = new VBox(10);
        Button continueBtn = new Button("Продовжити гру");
        Button newGameBtn = new Button("Почати нову гру");
        continueBtn.setOnAction(e -> {
            System.out.println("Продовжити");
        });
        newGameBtn.setOnAction(e -> {
            playStage.close();
            startNewGame();
        });
        options.getChildren().addAll(continueBtn, newGameBtn);
        playStage.setScene(new javafx.scene.Scene(options, 300, 150));
        playStage.show();
    }

    private void startNewGame() {
        GameController game;
        game = new GameController();
        Stage gameStage = new Stage();
        gameStage.setTitle("Гра");
        gameStage.setScene(new javafx.scene.Scene(game.getView(), 1000, 700));
        gameStage.show();
    }

    private void openTutorial() {
        TutorialController tutorial = new TutorialController();
        Stage stage = new Stage();
        stage.setTitle("Навчання");
        stage.setScene(new javafx.scene.Scene(tutorial.getView(), 500, 400));
        stage.show();
    }

    public Parent getView() { return view; }
}