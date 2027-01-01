package se.lionsinvests.recipes.renderer;

import org.junit.jupiter.api.Test;
import se.lionsinvests.recipes.sdk.Unit;
import se.lionsinvests.recipes.sdk.unitconversion.EnglishUnitTranslator;
import se.lionsinvests.recipes.sdk.unitconversion.UnitTranslator;
import se.lionsinvests.recipes.sdk.unitconversion.WeightUnitConverter;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class EnglishUnitsTest {

    private final UnitTranslator translator = new EnglishUnitTranslator();

    @Test
    public void measuresAreAbbreviatedWithADecimalPoint() {
        assertEquals("1.5 dl", translator.getUnitDisplayName(Unit.DECILITRE, 1.5));
        assertEquals("2 tbsp", translator.getUnitDisplayName(Unit.TABLESPOON, 2));
        assertEquals("200 g", translator.getUnitDisplayName(Unit.GRAM, 200));
    }

    @Test
    public void countedUnitsTakeAPlural() {
        assertEquals("1 clove", translator.getUnitDisplayName(Unit.CLOVE, 1));
        assertEquals("3 cloves", translator.getUnitDisplayName(Unit.CLOVE, 3));
        assertEquals("2 pinches", translator.getUnitDisplayName(Unit.PINCH, 2));
    }

    @Test
    public void aPlainCountHasNoUnitWord() {
        assertEquals("2", translator.getUnitDisplayName(Unit.QUANTITY, 2));
    }

    @Test
    public void stepTextIsAnnotatedInEnglish() {
        UnitHtmlRenderer renderer = new UnitHtmlRenderer(translator, WeightUnitConverter.getSupportedIngredients());

        assertEquals(
                "Mix <span class=\"quantity\">1.5 dl (150 ml, 75 g)</span> <span class=\"ingredientName\">flour</span> "
                        + "and <span class=\"quantity\">2 tbsp (30 ml, 24 g)</span> <span class=\"ingredientName\">sugar</span>.",
                renderer.reformatQuantitiesAndUnits("Mix 1.5 dl flour and 2 tbsp sugar."));
    }
}
