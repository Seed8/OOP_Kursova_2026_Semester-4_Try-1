package Logic;

import BasicClasses.CharacterCard;
import BasicClasses.Player;
import BasicClasses.PlayerZones;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class DeathRevive {
    private final Map<Player, Map<CharacterCard, Integer>> deathTimers;

    public DeathRevive() {
        deathTimers = new HashMap<>();
    }

    public void registerPlayer(Player player) {
        deathTimers.put(player, new HashMap<>());
    }

    public void addDead(Player player, CharacterCard character) {
        deathTimers.get(player).put(character, 3);
    }

    // вызывается в конце каждого хода для обоих игроков
    public void updateTimers(Player player, ZoneManager zoneManager) {
        Map<CharacterCard, Integer> timers = deathTimers.get(player);
        Iterator<Map.Entry<CharacterCard, Integer>> it = timers.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<CharacterCard, Integer> entry = it.next();
            int left = entry.getValue() - 1;
            if (left <= 0) {
                zoneManager.reviveCharacter(player, entry.getKey());
                it.remove();
            } else {
                entry.setValue(left);
            }
        }
    }

    public boolean isDead(Player player, CharacterCard character) {
        return deathTimers.get(player).containsKey(character);
    }
}