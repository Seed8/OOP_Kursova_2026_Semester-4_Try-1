package Logic;

import BasicClasses.Player;
import BasicClasses.PlayerZones;

public class GameContext {
    private GameLogic gameLogic;
    private ZoneManager zoneManager;
    private Mechanics mechanics;

    public GameContext(GameLogic gameLogic, ZoneManager zoneManager, Mechanics mechanics) {
        this.gameLogic = gameLogic;
        this.zoneManager = zoneManager;
        this.mechanics = mechanics;
    }

    public GameLogic getGameLogic() { return gameLogic; }
    public ZoneManager getZoneManager() { return zoneManager; }
    public Mechanics getMechanics() { return mechanics; }
}