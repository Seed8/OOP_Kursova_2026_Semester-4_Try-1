package Logic;

import BasicClasses.*;
import Interfaces.CardEffect;
import Interfaces.TargetSelector;

import java.util.*;

public class GameLogic {
    private final Player human;
    private final Player ai;
    private final PlayerZones humanZones;
    private final PlayerZones aiZones;
    private final ZoneManager zoneManager;
    private final Mechanics mechanics;
    private final DeathRevive deathRevive;
    private final TargetSelector humanSelector; //error cannot resolve symbol TargetSelector
    private final TargetSelector aiSelector;
    private boolean isHumanTurn;

    public GameLogic(Player human, Player ai, PlayerZones humanZones, PlayerZones aiZones) {
        this.human = human;
        this.ai = ai;
        this.humanZones = humanZones;
        this.aiZones = aiZones;
        this.zoneManager = new ZoneManager(humanZones, aiZones);
        this.mechanics = new Mechanics();
        this.deathRevive = new DeathRevive();
        deathRevive.registerPlayer(human);
        deathRevive.registerPlayer(ai);
        this.humanSelector = new HumanTargetSelector();
        this.aiSelector = new AITargetSelector();
        this.isHumanTurn = true;
    }

    private ZoneList getZones(Player player) {
        return player == human ? humanZones.getZones() : aiZones.getZones();
    }

    // Начало хода
    public void startTurn() {
        Player current = isHumanTurn ? human : ai;
        ZoneList zones = getZones(current);

        // 1. Сброс энергии до 2
        current.setEnergy(2);

        // 2. Возврат всех персонажей из боя в резерв
        List<CharacterCard> combatCopy = new ArrayList<>(zones.getBattlezone());
        for (CharacterCard c : combatCopy) {
            zoneManager.moveToReserve(current, c);
        }

        // 3. Взять карту
        zoneManager.drawCard(current);

        // 4. Обновить таймеры смерти
        deathRevive.updateTimers(current, zoneManager);

        // 5. Обновить UI через слушателя
        notifyTurnStarted();
    }

    public void endTurn() {
        if (isHumanTurn) {
            isHumanTurn = false;
            startTurn();
        } else {
            isHumanTurn = true;
            startTurn();
        }
        notifyTurnEnded();
    }

    // Розыгрыш карты действия
    public boolean playActionCard(Player player, ActionCard card) {
        if (player != (isHumanTurn ? human : ai)) return false;
        ZoneList zones = getZones(player);
        if (!zones.getHand().contains(card)) return false;
        if (player.getEnergy() < card.getEnergy_cost()) return false;
        CharacterCard linked = findLinkedCharacter(player, card.getLinkedCharacter());
        // Снимаем энергию
        if (linked == null || linked.isDeath_status()) {
            player.setEnergy(player.getEnergy() + card.getEnergy_cost()); // возврат энергии
            return false;
        }else {
            player.setEnergy(player.getEnergy() - card.getEnergy_cost());
        }
        // Применяем эффект
        CardEffect effect = card.getEffect();
        if (effect != null) {
            // Для Attack эффекта нужен связанный персонаж и последующая атака
            if (card.getType().equals("Attack")) {
                // Применяем эффект усиления
                effect.apply(player, linked, new GameContext(this, zoneManager, mechanics));
                // Перемещаем в бой, если не там
                if (!linked.isCombat_status()) {
                    zoneManager.moveToCombat(player, linked);
                }
                // Атака после усиления
                CharacterCard attacker = linked;
                ZoneList enemyZones = getZones(ai);
                List<CharacterCard> enemyCombat = new ArrayList<>(enemyZones.getBattlezone());
                enemyCombat.removeIf(CharacterCard::isDeath_status);
                CharacterCard defender;
                if (enemyCombat.isEmpty()) {
                    defender = null;
                }else {
                defender = enemyCombat.get(0);

                }
                if(defender != null){
                mechanics.fight(attacker,defender);
                    checkDeathsAfterFight(attacker, defender);
                }else {
                    ai.setHp(ai.getHp() - attacker.getPower());
                }
                checkWinCondition();
                notifyStateChanged();
            } else if (card.getType().equals("Spell")) {
                // Выбор цели
                List<CharacterCard> allTargets = getAllLivingCharacters();
                CharacterCard target = (player == human ? humanSelector : aiSelector)
                        .selectTarget(allTargets, "Выберите цель заклинания");
                if (target == null) {
                    player.setEnergy(player.getEnergy() + card.getEnergy_cost());
                    return false;
                }
                effect.apply(player, target, new GameContext(this, zoneManager, mechanics));
            }
        }

        // Сбросить карту
        zoneManager.discardCard(player, card);
        // Проверка смерти после эффекта
        checkAllDeaths();
        notifyStateChanged();
        return true;
    }

    // Атака персонажем
    public void assaultWithCharacter(CharacterCard attacker) {
        Player owner = attacker.getOwner();
        if (owner != (isHumanTurn ? human : ai)) return;
        if (owner.getEnergy() < 1) return;

        owner.setEnergy(owner.getEnergy() - 1);
        if (!attacker.isCombat_status()) {
            zoneManager.moveToCombat(owner, attacker);
        }

        // Выбор цели
        Player enemy = (owner == human) ? ai : human;
        ZoneList enemyZones = getZones(enemy);
        List<CharacterCard> enemyCombat = new ArrayList<>(enemyZones.getBattlezone());
        enemyCombat.removeIf(CharacterCard::isDeath_status);
        CharacterCard defender;
        if (enemyCombat.isEmpty()) {
            defender = null;
        }else {
            defender = enemyCombat.get(0);
        }
        if (defender != null) {
            mechanics.fight(attacker, defender);
            checkDeathsAfterFight(attacker, defender);
        } else {
            // атака по игроку
            enemy.setHp(enemy.getHp() - attacker.getPower());
        }
        checkWinCondition();
        notifyStateChanged();
    }

    // Вспомогательные методы
    private CharacterCard findLinkedCharacter(Player player, String name) {
        ZoneList zones = getZones(player);
        for (CharacterCard c : zones.getField()) {
            if (c.getCharacterCard_name().equals(name) && !c.isDeath_status()) return c;
        }
        for (CharacterCard c : zones.getBattlezone()) {
            if (c.getCharacterCard_name().equals(name) && !c.isDeath_status()) return c;
        }
        return null;
    }

    private List<CharacterCard> getAllLivingCharacters() {
        List<CharacterCard> all = new ArrayList<>();
        all.addAll(getZones(human).getField());
        all.addAll(getZones(human).getBattlezone());
        all.addAll(getZones(ai).getField());
        all.addAll(getZones(ai).getBattlezone());
        all.removeIf(CharacterCard::isDeath_status);
        return all;
    }

    private void checkDeathsAfterFight(CharacterCard a, CharacterCard d) {
        if (a.getToughness() <= 0 && !deathRevive.isDead(a.getOwner(), a)) {
            zoneManager.killCharacter(a.getOwner(), a);
            deathRevive.addDead(a.getOwner(), a);
        }
        if (d.getToughness() <= 0 && !deathRevive.isDead(d.getOwner(), d)) {
            zoneManager.killCharacter(d.getOwner(), d);
            deathRevive.addDead(d.getOwner(), d);
        }
    }

    private void checkAllDeaths() {
        for (CharacterCard c : getAllLivingCharacters()) {
            if (c.getToughness() <= 0 && !deathRevive.isDead(c.getOwner(), c)) {
                zoneManager.killCharacter(c.getOwner(), c);
                deathRevive.addDead(c.getOwner(), c);
            }
        }
    }

    private void checkWinCondition() {
        if (human.getHp() <= 0) endGame("Компьютер победил!");
        if (ai.getHp() <= 0) endGame("Вы победили!");
    }

    private void endGame(String message) {
        // уведомление UI
        if (gameEventListener != null) gameEventListener.onGameEnded(message);
    }

    // Слушатель для UI
    public interface GameEventListener {
        void onTurnStarted(boolean isHumanTurn);
        void onStateChanged();
        void onGameEnded(String message);
    }
    private GameEventListener gameEventListener;
    public void setGameEventListener(GameEventListener listener) { this.gameEventListener = listener; }
    private void notifyTurnStarted() { if (gameEventListener != null) gameEventListener.onTurnStarted(isHumanTurn); }
    private void notifyStateChanged() { if (gameEventListener != null) gameEventListener.onStateChanged(); }
    private void notifyTurnEnded() { /* аналогично */ }

    // Геттеры для UI (чтение текущего состояния)
    public Player getHuman() { return human; }
    public Player getAi() { return ai; }
    public PlayerZones getHumanZones() { return humanZones; }
    public PlayerZones getAiZones() { return aiZones; }
    public boolean isHumanTurn() { return isHumanTurn; }
    // AI ход: разыгрывает карты и атакует, пока есть энергия

    public void performAITurn() {
        if (isHumanTurn) return; // ход игрока – не вмешиваемся
        if (ai.getHp() <= 0 || human.getHp() <= 0) return;

        Player aiPlayer = ai;
        ZoneList aiZones = getZones(aiPlayer);
        Random rand = new Random();

        // 1. Разыгрываем карты действий из руки
        boolean played;
        do {
            played = false;
            List<ActionCard> hand = new ArrayList<>(aiZones.getHand());
            for (ActionCard card : hand) {
                if (aiPlayer.getEnergy() >= card.getEnergy_cost()) {
                    // Пробуем сыграть карту
                    if (playActionCard(aiPlayer, card)) {
                        played = true;
                        break; // после успешного розыгрыша начинаем перебор заново
                    }
                }
            }
        } while (played && aiPlayer.getEnergy() > 0 && !aiZones.getHand().isEmpty());

        // 2. Атакуем всеми живыми персонажами (каждый может атаковать один раз за ход)
        List<CharacterCard> allCharacters = new ArrayList<>();
        allCharacters.addAll(aiZones.getField());
        allCharacters.addAll(aiZones.getBattlezone());
        allCharacters.removeIf(CharacterCard::isDeath_status);

        for (CharacterCard attacker : allCharacters) {
            if (aiPlayer.getEnergy() >= 1) {
                assaultWithCharacter(attacker);
            } else break;
        }

        // 3. Завершаем ход компьютера
        endTurn();
    }
}