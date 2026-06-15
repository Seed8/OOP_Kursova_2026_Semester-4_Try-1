package Logic;

import BasicClasses.CharacterCard;
import Interfaces.TargetSelector;

import java.util.List;
import java.util.Random;

public class AITargetSelector implements TargetSelector {
    private Random random = new Random();
    @Override
    public CharacterCard selectTarget(List<CharacterCard> candidates, String prompt) {
        if (candidates.isEmpty()) return null;
        return candidates.get(random.nextInt(candidates.size()));
    }
}