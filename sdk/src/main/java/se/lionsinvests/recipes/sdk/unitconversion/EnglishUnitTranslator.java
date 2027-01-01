package se.lionsinvests.recipes.sdk.unitconversion;

import se.lionsinvests.recipes.sdk.Unit;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static se.lionsinvests.recipes.sdk.Unit.*;
import static se.lionsinvests.recipes.sdk.unitconversion.UnitUtil.hasFractionalPart;

/**
 * Unit names for the English version of a recipe. Measures use the abbreviations an English
 * recipe would ("2 tbsp", "1.5 dl", "200 g"); a plain count has no unit word at all ("2 eggs").
 */
public class EnglishUnitTranslator implements UnitTranslator {

    private static final Locale LOCALE = Locale.forLanguageTag("en-GB");

    private static final Map<Unit, String> SINGULAR = new HashMap<>()
    {{
        put(TABLESPOON, "tbsp");
        put(TEASPOON, "tsp");
        put(LITRE, "l");
        put(MILLILITRE, "ml");
        put(DECILITRE, "dl");
        put(CENTILITRE, "cl");
        put(GRAM, "g");
        put(KILOGRAM, "kg");
        put(CUPS, "cup");
        put(PINCH, "pinch");
        put(QUANTITY, "");
        put(PIECE, "piece");
        put(CLOVE, "clove");
        put(CAN, "can");
        put(JAR, "jar");
        put(PACKET, "packet");
        put(DASH, "dash");
        put(BOTTLE, "bottle");
    }};

    private static final Map<Unit, String> PLURAL = new HashMap<>()
    {{
        put(CUPS, "cups");
        put(PINCH, "pinches");
        put(PIECE, "pieces");
        put(CLOVE, "cloves");
        put(CAN, "cans");
        put(JAR, "jars");
        put(PACKET, "packets");
        put(DASH, "dashes");
        put(BOTTLE, "bottles");
    }};

    @Override
    public Locale getLocale() {
        return LOCALE;
    }

    @Override
    public String getUnitDisplayName(Unit unit, double amount) {
        String name = getName(unit, amount);

        if (amount == 0) {
            return name;
        }

        String displayAmount = hasFractionalPart(amount)
                ? String.format(LOCALE, "%.1f", amount)
                : String.format(LOCALE, "%.0f", amount);

        return name.isEmpty() ? displayAmount : displayAmount + " " + name;
    }

    private String getName(Unit unit, double amount) {
        String name = null;

        if (amount >= 2) {
            name = PLURAL.get(unit);
        }

        if (name == null) {
            name = SINGULAR.get(unit);
        }

        return name != null ? name : unit.getDisplayName();
    }
}
