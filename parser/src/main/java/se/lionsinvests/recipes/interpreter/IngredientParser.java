package se.lionsinvests.recipes.interpreter;

import se.lionsinvests.recipes.sdk.Ingredient;
import se.lionsinvests.recipes.sdk.Unit;
import se.lionsinvests.recipes.sdk.unitconversion.UnitConverter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class IngredientParser {

    private static final String HEADING_KEYWORD = "divider";
    private static final Pattern STATED_WEIGHT = Pattern.compile("\\s*\\[\\s*(\\d+(?:\\.\\d+)?)\\s*(g|kg)\\s*]\\s*$", Pattern.CASE_INSENSITIVE);

    public Ingredient parse(String data) {
        // "divider <text>" is a section heading in the ingredient list, not an amount.
        String trimmed = data.trim();
        if (trimmed.toLowerCase(java.util.Locale.ROOT).startsWith(HEADING_KEYWORD + " ")) {
            return new Ingredient(0, Unit.HEADING, trimmed.substring(HEADING_KEYWORD.length() + 1).trim(), null);
        }

        // A weight in square brackets at the end is what the whole amount weighs, for
        // cooking with a scale: "2 st ägg [110 g]", "1 st citron, saften [0.05 kg]".
        Double grams = null;
        Matcher weight = STATED_WEIGHT.matcher(data);
        if (weight.find()) {
            grams = Double.parseDouble(weight.group(1));
            if ("kg".equalsIgnoreCase(weight.group(2))) {
                grams *= 1000;
            }
            data = data.substring(0, weight.start()).trim();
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

        return new Ingredient(quantity, unit, description, grams);
    }
}
