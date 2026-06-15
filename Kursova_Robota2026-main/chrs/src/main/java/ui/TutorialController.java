package ui;

import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

public class TutorialController {
    private VBox view;

    public TutorialController() {
        view = new VBox(10);
        Label title = new Label("Навчання");
        TextArea content = new TextArea();
        content.setEditable(false);
        content.setText("""
        Правила гри:
        - У вас є 4 персонажі та 8 карт дій.
        - На початку ходу ви отримуєте дві енергії.
        - Карти дій коштують 1 енергії.
           - Персонажі можуть бути у резерві (Reserve) або у бою (Combat).
           - Щоб атакувати персонажем, використовуйте команду "Assault" (коштує 1 енергії) – персонаж переміщається у бойову зону та атакує обрану мету.
           - Карти типу "Attack" дають бонус до сили/витривалості та переміщують персонажа у бій.
           - Карти типу "Spell" можуть лікувати, посилювати або завдавати шкоди.
           - Якщо витривалість персонажа <= 0, він помирає та повертається через 3 ходи.
           - Мета гри – знизити HP супротивника до 0.
        """);
        content.setPrefHeight(300);
        view.getChildren().addAll(title, content);
        view.setPadding(new javafx.geometry.Insets(15));
    }

    public Parent getView() { return view; }
}