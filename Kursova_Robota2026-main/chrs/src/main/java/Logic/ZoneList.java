package Logic;

import BasicClasses.ActionCard;
import BasicClasses.CharacterCard;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ZoneList implements Serializable {
    private List<CharacterCard> Battlezone;   // боевая зона (0 или 1 персонаж)
    private final List<CharacterCard> Field;        // резерв (поле)
    private final List<CharacterCard> Dead;         // мёртвые персонажи (ждут возрождения)
    private final List<ActionCard> Hand;
    private final List<ActionCard> Graveyard;
    private final List<ActionCard> Library;

    public ZoneList() {
        this.Battlezone = new ArrayList<>();
        this.Field = new ArrayList<>();
        this.Dead = new ArrayList<>();
        this.Hand = new ArrayList<>();
        this.Graveyard = new ArrayList<>();
        this.Library = new ArrayList<>();
    }

    // геттеры и сеттеры
    public List<CharacterCard> getBattlezone() { return Battlezone; }
    public void setBattlezone(List<CharacterCard> battlezone) { Battlezone = battlezone; }
    public List<CharacterCard> getField() { return Field; }
    public List<CharacterCard> getDead() { return Dead; }
    public List<ActionCard> getHand() { return Hand; }
    public List<ActionCard> getGraveyard() { return Graveyard; }
    public List<ActionCard> getLibrary() { return Library; }
}