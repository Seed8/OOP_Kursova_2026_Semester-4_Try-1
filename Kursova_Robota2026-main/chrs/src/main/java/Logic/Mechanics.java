package Logic;

import BasicClasses.CharacterCard;
import Interfaces.Mechanics_Interface;

public class Mechanics implements Mechanics_Interface {
    private CharacterCard attacker;
    private CharacterCard defender;

    @Override
    public void fight(CharacterCard attacker, CharacterCard defender) {
        defender.setToughness(defender.getToughness() - attacker.getPower());
        attacker.setToughness(attacker.getToughness() - defender.getPower());
        checkDeath(attacker);
        checkDeath(defender);
        if (defender == null){

        }
    }

    private void checkDeath(CharacterCard c) {
        if (c.getToughness() <= 0) {
            c.setDeath_status(true);
            c.setCombat_status(false);
            c.setToughness(0);
        }
        if(c.isDeath_status()){
            c.setDeath_status(true);
            c.setCombat_status(false);
            c.setToughness(0);
        }
    }

    @Override
    public void heal(CharacterCard target, int amount) {
        target.setToughness(target.getToughness() + amount);
    }

    @Override
    public void destroy(CharacterCard target) {
        target.setDeath_status(true);
        target.setCombat_status(false);
        target.setToughness(0);
    }
}
