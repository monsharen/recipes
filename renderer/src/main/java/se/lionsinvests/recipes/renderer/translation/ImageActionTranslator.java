package se.lionsinvests.recipes.renderer.translation;

import se.lionsinvests.recipes.renderer.Translator;
import se.lionsinvests.recipes.sdk.Action;
import se.lionsinvests.recipes.sdk.Ingredient;

public class ImageActionTranslator implements Translator<Action> {
    @Override
    public String translate(Action action) {
        Ingredient[] ingredients = action.getIngredients();
        String caption = action.getDescription();

        boolean hasCaption = caption != null && !caption.isBlank();

        // The caption doubles as the alternative text; without one the photo only
        // illustrates the step above it, so it is hidden from screen readers.
        return "<figure class=\"step-figure\">\n" +
                "  <img src=\"" + ingredients[0].description + "\" loading=\"lazy\" alt=\"" + (hasCaption ? caption.replace("\"", "&quot;") : "") + "\">\n" +
                (hasCaption ? "  <figcaption>" + caption + "</figcaption>\n" : "") +
                "</figure>";
    }
}
