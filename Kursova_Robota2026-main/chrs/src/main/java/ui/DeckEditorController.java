package ui;
import BasicClasses.ActionCard;
import BasicClasses.CharacterCard;
import Libraries.CardLibrary;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

public class DeckEditorController {
    private VBox view;

    public DeckEditorController() {
        view = new VBox(10);
        Label title = new Label("Редактор колод");
        title.setStyle("-fx-font-size: 18px;");

        // список колод – только одна
        ListView<String> deckList = new ListView<>();
        deckList.getItems().add("Моя колода");
        deckList.getSelectionModel().selectFirst();

        Button editBtn = new Button("Відредагувати колоду");
        Button createBtn = new Button("Створити нову колоду");
        Button deleteBtn = new Button("Видалити колоду");

        TextArea deckContent = new TextArea();
        deckContent.setEditable(false);
        deckContent.setPrefHeight(300);
        deckContent.setMinHeight(100);
        updateDeckDisplay(deckContent);

        editBtn.setOnAction(e -> {
            // просто показать окно с редактированием (заглушка)
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Редагування");
            alert.setHeaderText("Редагування колоды");
            alert.setContentText("Функція редагування буде додана пізніше.");
            alert.showAndWait();
        });
        createBtn.setOnAction(e -> {
            deckList.getItems().add("Нова колода");
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setContentText("Створена нова колода");
            info.showAndWait();
        });
        deleteBtn.setOnAction(e -> {
            String selected = deckList.getSelectionModel().getSelectedItem();
            if (selected != null && !selected.equals("Моя колода")) {
                deckList.getItems().remove(selected);
            } else {
                Alert warn = new Alert(Alert.AlertType.WARNING);
                warn.setContentText("Неможливо видалити останню колоду");
                warn.showAndWait();
            }
        });

        HBox btnBar = new HBox(10, editBtn, createBtn, deleteBtn);
        view.getChildren().addAll(title, deckList, btnBar, new Label("Карти в колоді:"), deckContent);
        view.setPadding(new javafx.geometry.Insets(8));
    }

    private void updateDeckDisplay(TextArea area) {
        CardLibrary lib = CardLibrary.getInstance();
        StringBuilder sb = new StringBuilder("Персонажі (4):\n");
        for (CharacterCard c : lib.getDefaultDeckCharacters()) {
            sb.append(" - ").append(c.getCharacterCard_name())
                    .append(" (Сила ").append(c.getPower())
                    .append(", Витривалість ").append(c.getToughness())
                    .append(")\n");
        }
        sb.append("\nКартки здібностей (8):\n");
        for (ActionCard a : lib.getDefaultDeckActions()) {
            sb.append(" - ").append(a.getActionCard_name())
                    .append(" (").append(a.getType()).append(", енергія ").append(a.getEnergy_cost())
                    .append(", персонажі: ").append(a.getLinkedCharacter()).append(")\n");
        }
        area.setText(sb.toString());
    }

    public Parent getView() { return view; }
}