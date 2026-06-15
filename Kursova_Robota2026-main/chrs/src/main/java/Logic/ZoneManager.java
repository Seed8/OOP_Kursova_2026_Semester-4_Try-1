package Logic;

import BasicClasses.ActionCard;
import BasicClasses.CharacterCard;
import BasicClasses.Player;
import BasicClasses.PlayerZones;
import java.util.List;

public class ZoneManager {
    private PlayerZones humanZones;
    private PlayerZones aiZones;

    public ZoneManager(PlayerZones humanZones, PlayerZones aiZones) {
        this.humanZones = humanZones;
        this.aiZones = aiZones;
    }

    private ZoneList getZones(Player player) {
        return player.getName().equals("Игрок") ? humanZones.getZones() : aiZones.getZones();
    }

    // Взять карту из библиотеки в руку
    public void drawCard(Player player) {
        ZoneList zones = getZones(player);
        if (!zones.getLibrary().isEmpty()) {
            ActionCard card = zones.getLibrary().remove(0);
            zones.getHand().add(card);
            if (zones.getHand().size() > 6) {
                discardCard(player, zones.getHand().remove(0));
            }
        }
    }

    // Сбросить карту на кладбище
    public void discardCard(Player player, ActionCard card) {
        ZoneList zones = getZones(player);
        zones.getHand().remove(card);
        zones.getGraveyard().add(card);
    }

    // Переместить персонажа в боевую зону (с учётом правила "только один")
    public void moveToCombat(Player player, CharacterCard character) {
        ZoneList zones = getZones(player);
        if (character.isDeath_status()) return;
        if (!character.isCombat_status()) {
            // удаляем из любой зоны, где он есть
            zones.getField().remove(character);
            // если в боевой зоне уже есть живой персонаж, вернуть его в резерв
            if (!zones.getBattlezone().isEmpty()) {
                CharacterCard existing = zones.getBattlezone().get(0);
                if (!existing.isDeath_status()) {
                    zones.getBattlezone().remove(existing);
                    zones.getField().add(existing);
                    existing.setCombat_status(false);
                } else {
                    zones.getBattlezone().clear();
                }
            }
            zones.getBattlezone().add(character);
            character.setCombat_status(true);
        }
    }

    // Вернуть персонажа из боя в резерв
    public void moveToReserve(Player player, CharacterCard character) {
        ZoneList zones = getZones(player);
        if (zones.getBattlezone().remove(character)) {
            zones.getField().add(character);
            character.setCombat_status(false);
        }
    }

    // Отправить персонажа в мёртвые (установить таймер)
    public void killCharacter(Player player, CharacterCard character) {
        ZoneList zones = getZones(player);
        character.setDeath_status(true);
        character.setCombat_status(false);
        zones.getBattlezone().remove(character);
        zones.getField().remove(character);
        zones.getDead().add(character);
        // таймер – 3 хода (храним отдельно в DeathRevive)
    }

    // Воскресить персонажа (вернуть в резерв)
    public void reviveCharacter(Player player, CharacterCard character) {
        ZoneList zones = getZones(player);
        character.setDeath_status(false);
        character.setToughness(5);   // воскрешение с 5 выносливостью
        zones.getDead().remove(character);
        zones.getField().add(character);
    }

    // Остальные методы (shuffle, etc.)
}