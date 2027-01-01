package se.lionsinvests.recipes.renderer;

import org.junit.jupiter.api.Test;
import se.lionsinvests.recipes.sdk.Ingredient;
import se.lionsinvests.recipes.sdk.Unit;
import se.lionsinvests.recipes.sdk.unitconversion.EnglishUnitTranslator;
import se.lionsinvests.recipes.sdk.unitconversion.IngredientWeights;
import se.lionsinvests.recipes.sdk.unitconversion.UnitTranslator;
import se.lionsinvests.recipes.sdk.unitconversion.WeightUnitConverter;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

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
    public void aStepAmountTakesItsWeightFromTheMatchingIngredient() {
        UnitHtmlRenderer renderer = new UnitHtmlRenderer(translator, WeightUnitConverter.getSupportedIngredients());
        // The recipe states what its two eggs weigh; the table knows what rolled oats weigh,
        // although the step does not name them right after the amount.
        List<Ingredient> ingredients = List.of(
                new Ingredient(2, Unit.QUANTITY, "eggs", 110.0),
                new Ingredient(3, Unit.DECILITRE, "rolled oats", null));

        assertEquals(
                "Whisk <span class=\"quantity\" data-qty=\"2\" data-unit=\"QUANTITY\" data-grams=\"110\">2 (110 g)</span> eggs "
                        + "into <span class=\"quantity\" data-qty=\"3\" data-unit=\"DECILITRE\" data-grams=\"105\" data-ml=\"300\">3 dl (300 ml, 105 g)</span> of the oats.",
                renderer.reformatQuantitiesAndUnits("Whisk 2 u eggs into 3 dl of the oats.", ingredients));
    }

    @Test
    public void ingredientsWithTheSameAmountAreToldApartByName() {
        UnitHtmlRenderer renderer = new UnitHtmlRenderer(translator, List.of());
        List<Ingredient> ingredients = List.of(
                new Ingredient(1.5, Unit.DECILITRE, "caster sugar", null),
                new Ingredient(1.5, Unit.DECILITRE, "soft brown sugar", null));

        String step = renderer.reformatQuantitiesAndUnits("Beat 1.5 dl caster sugar, 1.5 dl soft brown sugar and the butter.", ingredients);

        assertEquals(true, step.contains("1.5 dl (150 ml, 128 g)</span> caster sugar"), step);
        assertEquals(true, step.contains("1.5 dl (150 ml, 105 g)</span> soft brown sugar"), step);
    }

    @Test
    public void weightsComeFromTheIngredientTable() {
        assertEquals(60.0, IngredientWeights.gramsPerDecilitre("vetemjöl special"));
        assertEquals(130.0, IngredientWeights.gramsPerDecilitre("sötad kondenserad mjölk"));
        // A word counts where it ends a word: "salt" is not in "saltade", so the nuts decide.
        assertEquals(65.0, IngredientWeights.gramsPerDecilitre("saltade jordnötter, hackade"));
        assertNull(IngredientWeights.gramsPerDecilitre("saltade kex"));
        assertNull(IngredientWeights.grams(new Ingredient(2, Unit.QUANTITY, "ägg", null)));
        assertEquals(110.0, IngredientWeights.grams(new Ingredient(2, Unit.QUANTITY, "ägg", 110.0)));
    }

    @Test
    public void stepTextIsAnnotatedInEnglish() {
        UnitHtmlRenderer renderer = new UnitHtmlRenderer(translator, WeightUnitConverter.getSupportedIngredients());

        assertEquals(
                "Mix <span class=\"quantity\" data-qty=\"1.5\" data-unit=\"DECILITRE\" data-grams=\"90\" data-ml=\"150\">1.5 dl (150 ml, 90 g)</span> "
                        + "<span class=\"ingredientName\">flour</span> and "
                        + "<span class=\"quantity\" data-qty=\"2\" data-unit=\"TABLESPOON\" data-grams=\"25.5\" data-ml=\"30\">2 tbsp (30 ml, 26 g)</span> "
                        + "<span class=\"ingredientName\">sugar</span>.",
                renderer.reformatQuantitiesAndUnits("Mix 1.5 dl flour and 2 tbsp sugar."));
    }
}
