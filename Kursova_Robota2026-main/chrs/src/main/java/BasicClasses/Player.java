package BasicClasses;

import java.io.Serializable;

public class Player implements Serializable {
    private String name;
    private int hp;
    private int energy;

    public Player(String name) {
        this.name = name;
        this.hp = 30;
        this.energy = 2;
    }

    // геттеры/сеттеры
    public String getName() { return name; }
    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = hp; }
    public int getEnergy() { return energy; }
    public void setEnergy(int energy) { this.energy = energy; }
}