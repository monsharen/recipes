package se.lionsinvests.recipes.renderer.translation;

import lombok.AllArgsConstructor;
import se.lionsinvests.recipes.renderer.Translator;
import se.lionsinvests.recipes.renderer.UnitHtmlRenderer;
import se.lionsinvests.recipes.sdk.Action;
import se.lionsinvests.recipes.sdk.Ingredient;
import se.lionsinvests.recipes.sdk.Recipe;

import java.util.List;

@AllArgsConstructor
public class FreeTextActionTranslator implements Translator<Action> {

    private final UnitHtmlRenderer unitHtmlRenderer;
    public String translate(Action action) {
        return translate(action, List.of());
    }

    @Override
    public String translate(Action action, Recipe recipe) {
        return translate(action, recipe != null && recipe.getIngredients() != null ? recipe.getIngredients() : List.of());
    }

    private String translate(Action action, List<Ingredient> ingredients) {
        String result = addLineEnding(action.getDescription());

        result = unitHtmlRenderer.reformatTimes(result);
        result = unitHtmlRenderer.reformatQuantitiesAndUnits(result, ingredients);
        result = unitHtmlRenderer.reformatTemperature(result);
        return result;
    }

    private String addLineEnding(String value) {
        if (!value.endsWith(".")) {
            return value + ".";
        }

        return value;
    }

}
