package se.lionsinvests.recipes.sdk.unitconversion;

import se.lionsinvests.recipes.sdk.Unit;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static se.lionsinvests.recipes.sdk.Unit.*;
import static se.lionsinvests.recipes.sdk.unitconversion.UnitUtil.DISPLAY_LOCALE;
import static se.lionsinvests.recipes.sdk.unitconversion.UnitUtil.hasFractionalPart;
import static se.lionsinvests.recipes.sdk.unitconversion.UnitUtil.hasMoreThanOneDecimal;

public class WeightUnitConverter {

    static final Map<Unit, Double> UNIT_ML_CONVERSION = new HashMap<>() {{
        put(TABLESPOON, 15.0);
        put(TEASPOON, 5.0);
        put(LITRE, 1000.0);
        put(DECILITRE, 100.0);
        put(CENTILITRE, 10.0);
        put(CUPS, 250.0);
        put(PINCH, 0.3);
    }};

    /** The ingredient words whose weight is known, longest first. See {@link IngredientWeights}. */
    public static List<String> getSupportedIngredients() {
        return IngredientWeights.words();
    }

    public static String getVolume(double quantity, Unit unit) {
        return getVolume(quantity, unit, DISPLAY_LOCALE);
    }

    public static String getVolume(double quantity, Unit unit, Locale locale) {
        Double ml = UNIT_ML_CONVERSION.get(unit);

        if (ml != null) {
            double result = Math.round(quantity * ml * 100.0) / 100.0;

            if (hasFractionalPart(result)) {

                if (hasMoreThanOneDecimal(result)) {
                    return String.format(locale, "%.2f ml", result);
                }

                return String.format(locale, "%.1f ml", result);
            }

            return String.format(locale, "%.0f ml", result);
        }

        return "";
    }

    public static String getWeightInGram(String ingredientId, Unit unit, double amount) {
        return getWeightInGram(ingredientId, unit, amount, DISPLAY_LOCALE);
    }

    public static String getWeightInGram(String ingredientId, Unit unit, double amount, Locale locale) {

        if (ingredientId == null) {
            return "";
        }

        Double grams = IngredientWeights.grams(amount, unit, ingredientId);
        if (grams == null) {
            return "";
        }

        double result = Math.round(grams);

        if (hasFractionalPart(result)) {

            if (hasMoreThanOneDecimal(result)) {
                return String.format(locale, "%.2f g", result);
            }

            return String.format(locale, "%.1f g", result);
        }

        return String.format(locale, "%.0f g", result);
    }


}
