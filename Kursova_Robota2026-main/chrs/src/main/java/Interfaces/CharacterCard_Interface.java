package Interfaces;

public interface CharacterCard_Interface {
    void setCharacterCard_name(String name);
    String getCharacterCard_name();
    void setLevel(int level);
    int getLevel();
    void setPower(int power);
    int getPower();
    void setToughness(int toughness);
    int getToughness();
    void setDeath_status(boolean death);
    boolean isDeath_status();
    void setCombat_status(boolean combat);
    boolean isCombat_status();
}