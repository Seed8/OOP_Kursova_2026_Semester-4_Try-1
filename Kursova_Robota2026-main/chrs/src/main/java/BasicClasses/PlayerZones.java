package BasicClasses;

import Logic.ZoneList;
import java.io.Serializable;

public class PlayerZones implements Serializable {
    private ZoneList zones;

    public PlayerZones() {
        this.zones = new ZoneList();
    }

    public ZoneList getZones() { return zones; }
}