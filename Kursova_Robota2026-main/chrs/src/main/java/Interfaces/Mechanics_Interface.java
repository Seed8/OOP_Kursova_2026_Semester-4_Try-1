package Interfaces;

import BasicClasses.CharacterCard;

public interface Mechanics_Interface {
    void fight(CharacterCard attacker, CharacterCard defender);
    void heal(CharacterCard target, int amount);
    void destroy(CharacterCard target);
}