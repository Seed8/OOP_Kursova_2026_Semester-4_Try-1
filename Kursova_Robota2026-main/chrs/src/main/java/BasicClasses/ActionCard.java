package BasicClasses;

import Interfaces.CardEffect;
import java.io.Serializable;

public class ActionCard implements Serializable {
    private final String name;
    private final String type;
    private final int energyCost;
    private final String linkedCharacter;    // может быть null
    private final CardEffect effect;         // предопределённый эффект

    public ActionCard(String name, String type, int cost, String linkedCharacter, CardEffect effect) {
        this.name = name;
        this.type = type;
        this.energyCost = cost;
        this.linkedCharacter = linkedCharacter;
        this.effect = effect;
    }

    // геттеры
    public String getActionCard_name() { return name; }
    public String getType() { return type; }
    public int getEnergy_cost() { return energyCost; }
    public String getLinkedCharacter() { return linkedCharacter; }
    public CardEffect getEffect() { return effect; }
}