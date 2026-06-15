package ui;

import BasicClasses.*;
import Libraries.CardLibrary;
import Logic.GameLogic;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.*;
import java.util.stream.Collectors;

public class GameController implements GameLogic.GameEventListener {
    private final GameLogic gameLogic;
    private BorderPane root;

    // UI компоненты
    private VBox aiArea, humanArea;
    private HBox humanHandBox, humanReserveBox, humanCombatBox;
    private HBox aiHandBox, aiReserveBox, aiCombatBox;
    private Text humanEnergyText, humanHpText, aiHpText;
    private Label turnLabel, humanLibLabel, humanGraveLabel, aiLibLabel, aiGraveLabel;

    public GameController() {
        // Создание игроков и зон
        Player human = new Player("Гравець");
        Player ai = new Player("Бот");
        PlayerZones humanZones = new PlayerZones();
        PlayerZones aiZones = new PlayerZones();

        // Заполнение колод, руки, резерва
        initializeGameState(human, ai, humanZones, aiZones);

        // Инициализация игровой логики
        gameLogic = new GameLogic(human, ai, humanZones, aiZones);
        gameLogic.setGameEventListener(this);

        // Построение интерфейса
        buildUI();
        refreshUI();

        // Запуск первого хода (человека)
        gameLogic.startTurn();
    }

    /**
     * Клонирует и распределяет стартовые карты: персонажи в резерв,
     * первые 5 карт действий в руку, остальные в библиотеку.
     */
    private void initializeGameState(Player human, Player ai, PlayerZones humanZones, PlayerZones aiZones) {
        CardLibrary lib = CardLibrary.getInstance();

        List<CharacterCard> allCharacters = lib.getDefaultDeckCharacters();
        List<ActionCard> allActions = lib.getDefaultDeckActions();

        // Клонируем персонажей с указанием владельца
        List<CharacterCard> humanChars = cloneCharacters(allCharacters, human);
        List<CharacterCard> aiChars = cloneCharacters(allCharacters, ai);

        // Клонируем карты действий (перемешиваем для каждого игрока)
        List<ActionCard> humanActions = cloneActions(allActions);
        List<ActionCard> aiActions = cloneActions(allActions);
        Collections.shuffle(humanActions);
        Collections.shuffle(aiActions);

        // Резерв: все 4 персонажа
        humanZones.getZones().getField().addAll(humanChars);
        aiZones.getZones().getField().addAll(aiChars);

        // Рука: первые 5 действий (или все, если меньше)
        int handSize = Math.min(5, humanActions.size());
        for (int i = 0; i < handSize; i++) {
            humanZones.getZones().getHand().add(humanActions.remove(0));
        }
        for (int i = 0; i < handSize; i++) {
            aiZones.getZones().getHand().add(aiActions.remove(0));
        }

        // Библиотека: оставшиеся действия
        humanZones.getZones().getLibrary().addAll(humanActions);
        aiZones.getZones().getLibrary().addAll(aiActions);
    }

    private List<CharacterCard> cloneCharacters(List<CharacterCard> origin, Player owner) {
        return origin.stream()
                .map(c -> new CharacterCard(c.getCharacterCard_name(), c.getLevel(),
                        c.getPower(), c.getToughness(), owner))
                .collect(Collectors.toList());
    }

    private List<ActionCard> cloneActions(List<ActionCard> origin) {
        return origin.stream()
                .map(a -> new ActionCard(a.getActionCard_name(), a.getType(),
                        a.getEnergy_cost(), a.getLinkedCharacter(), a.getEffect()))
                .collect(Collectors.toList());
    }

    // ---------- Построение интерфейса ----------
    private void buildUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #2b4f2b;");
        root.setPadding(new Insets(6));
        VBox.setVgrow(root, Priority.ALWAYS);
        HBox.setHgrow(root, Priority.ALWAYS);
        aiArea = createPlayerArea(true);
        humanArea = createPlayerArea(false);

        VBox centerInfo = new VBox(6);
        centerInfo.setAlignment(Pos.CENTER);
        turnLabel = new Label("Дія Гравця");
        turnLabel.setStyle("-fx-font-size: 6px; -fx-text-fill: white; -fx-font-weight: bold;");
        Button endTurnButton = new Button("Завершити дію");
        endTurnButton.setOnAction(e -> gameLogic.endTurn());
        centerInfo.getChildren().addAll(turnLabel, endTurnButton);

        VBox leftPanel = new VBox(10);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPadding(new Insets(5));
        leftPanel.setStyle("-fx-background-color: #3a6b3a; -fx-border-color: gold;");
        humanLibLabel = new Label("Бібліотека: 0");
        humanGraveLabel = new Label("Кладовище: 0");
        aiLibLabel = new Label("Бібліотека: 0");
        aiGraveLabel = new Label("Кладовище: 0");
        leftPanel.getChildren().addAll(
                new Label("Human"), humanLibLabel, humanGraveLabel,
                new Separator(),
                new Label("Bot"), aiLibLabel, aiGraveLabel
        );

        VBox rightPanel = new VBox(10);
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setPadding(new Insets(5));
        rightPanel.setStyle("-fx-background-color: #3a6b3a; -fx-border-color: silver;");
        humanEnergyText = new Text("Енергія: 0");
        humanHpText = new Text("HP: 0");
        aiHpText = new Text("HP: 0");
        rightPanel.getChildren().addAll(
                new Label("Player"), humanEnergyText, humanHpText,
                new Separator(),
                new Label("Bot"), aiHpText
        );

        root.setTop(aiArea);
        root.setBottom(humanArea);
        root.setCenter(centerInfo);
        root.setLeft(leftPanel);
        root.setRight(rightPanel);
    }

    private VBox createPlayerArea(boolean isAi) {
        VBox area = new VBox(7);
        VBox.setVgrow(area, Priority.ALWAYS);
        HBox.setHgrow(area, Priority.ALWAYS);
        area.setAlignment(Pos.CENTER);
        area.setPadding(new Insets(5));
        area.setStyle("-fx-background-color: #1e3a1e; -fx-border-color: #8b7355; -fx-border-width: 2;");

        HBox handBox = new HBox(7);
        handBox.setAlignment(Pos.CENTER);
        VBox.setVgrow(handBox, Priority.ALWAYS);
        HBox.setHgrow(handBox, Priority.ALWAYS);
        handBox.setPadding(new Insets(5));
        handBox.setStyle("-fx-background-color: #2c4f2c; -fx-border-color: lightblue;");
        Label handLabel = new Label("Hand");

        HBox reserveBox = new HBox(7);
        reserveBox.setAlignment(Pos.CENTER);
        VBox.setVgrow(reserveBox, Priority.ALWAYS);
        HBox.setHgrow(reserveBox, Priority.ALWAYS);
        reserveBox.setPadding(new Insets(5));
        reserveBox.setStyle("-fx-background-color: #2c4f2c; -fx-border-color: #c0c0c0;");
        Label reserveLabel = new Label("Field");

        HBox combatBox = new HBox(7);
        combatBox.setAlignment(Pos.CENTER);
        VBox.setVgrow(combatBox, Priority.ALWAYS);
        HBox.setHgrow(combatBox, Priority.ALWAYS);
        combatBox.setPadding(new Insets(5));
        combatBox.setStyle("-fx-background-color: #2c4f2c; -fx-border-color: gold;");
        Label combatLabel = new Label("Battlefield");

        VBox handZone = new VBox(5, handLabel, handBox);
        VBox reserveZone = new VBox(5, reserveLabel, reserveBox);
        VBox combatZone = new VBox(5, combatLabel, combatBox);

        if (isAi) {
            area.getChildren().addAll(handZone, reserveZone, combatZone);
            aiHandBox = handBox;
            aiReserveBox = reserveBox;
            aiCombatBox = combatBox;
        } else {
            area.getChildren().addAll(combatZone, reserveZone, handZone);
            humanHandBox = handBox;
            humanReserveBox = reserveBox;
            humanCombatBox = combatBox;
        }
        return area;
    }

    // ---------- Обновление UI ----------
    private void refreshUI() {
        updateHand(gameLogic.getHumanZones().getZones().getHand(), false);
        updateCharacterContainer(humanReserveBox, gameLogic.getHumanZones().getZones().getField(), false);
        updateCharacterContainer(humanCombatBox, gameLogic.getHumanZones().getZones().getBattlezone(), false);

        updateHand(gameLogic.getAiZones().getZones().getHand(), true);
        updateCharacterContainer(aiReserveBox, gameLogic.getAiZones().getZones().getField(), true);
        updateCharacterContainer(aiCombatBox, gameLogic.getAiZones().getZones().getBattlezone(), true);

        humanEnergyText.setText("Енергія: " + gameLogic.getHuman().getEnergy());
        humanHpText.setText("HP: " + gameLogic.getHuman().getHp());
        aiHpText.setText("HP: " + gameLogic.getAi().getHp());
        updateLibraryCounters();
    }

    private void updateHand(List<ActionCard> hand, boolean isAi) {
        HBox container = isAi ? aiHandBox : humanHandBox;
        container.getChildren().clear();
        for (ActionCard card : hand) {
            Button btn = createCardButton(card.getActionCard_name() + "\n(" + card.getType() + ")",
                    card.getEnergy_cost() + "E", false);
            btn.setStyle("-fx-background-color: #d4b48c;");
            if (!isAi && gameLogic.isHumanTurn() && gameLogic.getHuman().getEnergy() >= card.getEnergy_cost()) {
                btn.setOnAction(e -> gameLogic.playActionCard(gameLogic.getHuman(), card));
            } else {
                btn.setDisable(true);
            }
            container.getChildren().add(btn);
        }
    }

    private void updateCharacterContainer(HBox container, List<CharacterCard> characters, boolean isAi) {
        container.getChildren().clear();
        for (CharacterCard c : characters) {
            if (c.isDeath_status()) continue;
            Button btn = createCardButton(c.getCharacterCard_name(),
                    c.getPower() + "/" + c.getToughness(), true);
            btn.setStyle("-fx-background-color: #c9b6a0;");
            if (!isAi && gameLogic.isHumanTurn() && !c.isDeath_status()) {
                btn.setOnAction(e -> gameLogic.assaultWithCharacter(c));
            } else {
                btn.setOnAction(null);
            }
            container.getChildren().add(btn);
        }
    }

    private Button createCardButton(String title, String sub, boolean isCharacter) {
        VBox content = new VBox(5);
        content.setAlignment(Pos.CENTER);
        Label nameLabel = new Label(title);
        nameLabel.setWrapText(true);
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        Label subLabel = new Label(sub);
        subLabel.setStyle("-fx-font-size: 10px;");
        content.getChildren().addAll(nameLabel, subLabel);
        Button btn = new Button();
        btn.setGraphic(content);
        btn.setPrefSize(80, 50);
        btn.setMinSize(10, 20);
        btn.setMaxSize(100, 70);
        btn.setStyle("-fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: black;");
        return btn;
    }

    private void updateLibraryCounters() {
        humanLibLabel.setText("Бібліотека: " + gameLogic.getHumanZones().getZones().getLibrary().size());
        humanGraveLabel.setText("Кладовище: " + gameLogic.getHumanZones().getZones().getGraveyard().size());
        aiLibLabel.setText("Бібліотека: " + gameLogic.getAiZones().getZones().getLibrary().size());
        aiGraveLabel.setText("Кладовище: " + gameLogic.getAiZones().getZones().getGraveyard().size());
    }

    // ---------- Реализация GameEventListener ----------
    @Override
    public void onTurnStarted(boolean isHumanTurn) {
        Platform.runLater(() -> {
            turnLabel.setText(isHumanTurn ? "Дія Гравця" : "Дія Бота");
            refreshUI();
            if (!isHumanTurn) {
                // Короткая пауза для обновления UI, затем AI делает ход
                new Thread(() -> {
                    try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
                    Platform.runLater(() -> gameLogic.performAITurn());
                }).start();
            }
        });
    }

    @Override
    public void onStateChanged() {
        Platform.runLater(this::refreshUI);
    }

    @Override
    public void onGameEnded(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Кінець Гри");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
            Stage stage = (Stage) root.getScene().getWindow();
            stage.close();
        });
    }

    public Parent getView() {
        return root;
    }
}