package Logic;

import BasicClasses.CharacterCard;
import Interfaces.TargetSelector;
import javafx.scene.control.ChoiceDialog;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

public class HumanTargetSelector implements TargetSelector {
    @Override
    public CharacterCard selectTarget(List<CharacterCard> candidates, String prompt) {
        if (candidates.isEmpty()) return null;

        // Build display names: "Name (Owner)"
        List<String> displayNames = new ArrayList<>();
        for (CharacterCard c : candidates) {
            String ownerName = (c.getOwner() != null) ? c.getOwner().getName() : "?";
            displayNames.add(c.getCharacterCard_name() + " (" + ownerName + ")");
        }

        // Show dialog with strings
        ChoiceDialog<String> dialog = new ChoiceDialog<>(displayNames.get(0), displayNames);
        dialog.setTitle(prompt);
        dialog.setHeaderText("Выберите цель");

        Optional<String> result = dialog.showAndWait();

        // Map back to the chosen CharacterCard
        if (result.isPresent()) {
            int index = displayNames.indexOf(result.get());
            if (index >= 0) {
                return candidates.get(index);
            }
        }
        return null; // dialog closed / cancelled
    }
}