package Libraries;

import BasicClasses.ActionCard;
import BasicClasses.CharacterCard;
import Interfaces.CardEffect;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.util.*;

public class CardLibrary {
    private static CardLibrary instance;
    private List<CharacterCard> allCharacters;
    private List<ActionCard> allActions;

    // Словарь именованных эффектов
    private static final Map<String, CardEffect> EFFECT_MAP = new HashMap<>();
    static {
        EFFECT_MAP.put("attack", (caster, target, ctx) -> {
            target.setPower(target.getPower() + 2);
            target.setToughness(target.getToughness() + 2);
        });
        EFFECT_MAP.put("spellDamage", (caster, target, ctx) -> {
            target.setToughness(target.getToughness() - 3);
        });
        EFFECT_MAP.put("spellHeal", (caster, target, ctx) -> {
            target.setToughness(target.getToughness() + 3);
        });
    }

    private CardLibrary() {
        allCharacters = new ArrayList<>();
        allActions = new ArrayList<>();
        loadFromFile("cards.json");
    }

    public static CardLibrary getInstance() {
        if (instance == null) instance = new CardLibrary();
        return instance;
    }

    private void loadFromFile(String filename) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(filename)) {
            if (is == null) {
                createDefaultCards();
                return;
            }
            String json = new Scanner(is).useDelimiter("\\A").next();
            Gson gson = new Gson();
            Type type = new TypeToken<Map<String, List<Map<String, Object>>>>(){}.getType();
            Map<String, List<Map<String, Object>>> data = gson.fromJson(json, type);

            // Персонажи – пятым параметром передаём null (владелец задастся позже)
            for (Map<String, Object> ch : data.get("characters")) {
                CharacterCard c = new CharacterCard(
                        (String) ch.get("name"),
                        ((Double) ch.get("level")).intValue(),
                        ((Double) ch.get("power")).intValue(),
                        ((Double) ch.get("toughness")).intValue(),
                        null                        // <-- владелец не указан
                );
                allCharacters.add(c);
            }

            // Действия – берём эффект по имени из JSON
            for (Map<String, Object> ac : data.get("actions")) {
                String effectName = (String) ac.get("effect");
                CardEffect effect = EFFECT_MAP.getOrDefault(effectName, (c, t, ctx) -> {});
                ActionCard a = new ActionCard(
                        (String) ac.get("name"),
                        (String) ac.get("type"),
                        ((Double) ac.get("energyCost")).intValue(),
                        (String) ac.get("linkedCharacter"),
                        effect                      // <-- подставленный эффект
                );
                allActions.add(a);
            }
        } catch (Exception e) {
            createDefaultCards();
        }
    }

    private void createDefaultCards() {
        // Персонажи
        allCharacters.add(new CharacterCard("Warrior", 1, 5, 8, null));
        allCharacters.add(new CharacterCard("Mage",    1, 4, 6, null));
        allCharacters.add(new CharacterCard("Rogue",   1, 6, 5, null));
        allCharacters.add(new CharacterCard("Cleric",  1, 3, 9, null));

        // Действия (берём эффекты из той же карты EFFECT_MAP)
        for (CharacterCard ch : allCharacters) {
            String chName = ch.getCharacterCard_name();
            // Attack всегда attack
            allActions.add(new ActionCard(chName + "_Attack", "Attack", 1, chName, EFFECT_MAP.get("attack")));

            // Spell: для Cleric – heal, для остальных – damage
            CardEffect spellEffect = chName.equals("Cleric") ? EFFECT_MAP.get("spellHeal") : EFFECT_MAP.get("spellDamage");
            allActions.add(new ActionCard(chName + "_Spell", "Spell", 1, chName, spellEffect));
        }
    }

    public List<CharacterCard> getDefaultDeckCharacters() {
        return new ArrayList<>(allCharacters);
    }

    public List<ActionCard> getDefaultDeckActions() {
        return new ArrayList<>(allActions);
    }
}