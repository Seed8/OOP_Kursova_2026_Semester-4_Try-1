package BasicClasses;

import Interfaces.CharacterCard_Interface;
import java.io.Serializable;

public class CharacterCard implements CharacterCard_Interface, Serializable {
    private String name;
    private int level, power, toughness;
    private boolean death, combat;
    private Player owner;          // кто владеет картой

    public CharacterCard(String name, int level, int power, int toughness, Player owner) {
        this.name = name;
        this.level = level;
        this.power = power;
        this.toughness = toughness;
        this.death = false;
        this.combat = false;
        this.owner = owner;
    }

    public Player getOwner() { return owner; }
    public void setOwner(Player owner) { this.owner = owner; }

    @Override public void setCharacterCard_name(String name) { this.name = name; }
    @Override public String getCharacterCard_name() { return name; }
    @Override public void setLevel(int level) { this.level = level; }
    @Override public int getLevel() { return level; }
    @Override public void setPower(int power) { this.power = power; }
    @Override public int getPower() { return power; }
    @Override public void setToughness(int toughness) { this.toughness = toughness; }
    @Override public int getToughness() { return toughness; }
    @Override public void setDeath_status(boolean death) { this.death = death; }
    @Override public boolean isDeath_status() { return death; }
    @Override public void setCombat_status(boolean combat) { this.combat = combat; }
    @Override public boolean isCombat_status() { return combat; }

    @Override
    public String toString() {
        return name;
    }
}