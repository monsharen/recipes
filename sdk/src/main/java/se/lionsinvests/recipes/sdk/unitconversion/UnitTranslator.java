package se.lionsinvests.recipes.sdk.unitconversion;

import se.lionsinvests.recipes.sdk.Unit;

import java.util.Locale;

public interface UnitTranslator {

    String getUnitDisplayName(Unit unit, double amount);

    /** Locale for numbers shown next to the unit: decides decimal comma or decimal point. */
    default Locale getLocale() {
        return UnitUtil.DISPLAY_LOCALE;
    }
}
