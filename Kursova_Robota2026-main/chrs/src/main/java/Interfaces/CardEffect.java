package Interfaces;

import BasicClasses.CharacterCard;
import BasicClasses.Player;
import Logic.GameContext;

public interface CardEffect {
    void apply(Player caster, CharacterCard target, GameContext context);
}