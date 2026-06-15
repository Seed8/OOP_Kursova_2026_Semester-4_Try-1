package Interfaces;

import BasicClasses.CharacterCard;
import java.util.List;

public interface TargetSelector {
    CharacterCard selectTarget(List<CharacterCard> candidates, String prompt);
}