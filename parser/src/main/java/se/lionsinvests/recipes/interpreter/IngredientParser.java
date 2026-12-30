package se.lionsinvests.recipes.interpreter;

import se.lionsinvests.recipes.sdk.Ingredient;
import se.lionsinvests.recipes.sdk.Unit;
import se.lionsinvests.recipes.sdk.unitconversion.UnitConverter;

public class IngredientParser {

    private static final String HEADING_KEYWORD = "divider";

    public Ingredient parse(String data) {
        // "divider <text>" is a section heading in the ingredient list, not an amount.
        String trimmed = data.trim();
        if (trimmed.toLowerCase(java.util.Locale.ROOT).startsWith(HEADING_KEYWORD + " ")) {
            return new Ingredient(0, Unit.HEADING, trimmed.substring(HEADING_KEYWORD.length() + 1).trim());
        }

        String[] parts = data.split(" ");

        double quantity = Double.parseDouble(parts[0]);

        Unit unit;
        String description;
        if (parts.length == 2) {
            unit = Unit.QUANTITY;
            description = parts[1];
        } else {
            unit = UnitConverter.parse(parts[1]);
            description = data.substring(parts[0].length() + 1 + parts[1].length() + 1);
        }

        return new Ingredient(quantity, unit, description);
    }
}
