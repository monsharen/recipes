package se.lionsinvests.recipes.renderer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import se.lionsinvests.recipes.renderer.ActionTranslator;
import se.lionsinvests.recipes.renderer.UnitHtmlRenderer;
import se.lionsinvests.recipes.sdk.unitconversion.IngredientWeights;
import se.lionsinvests.recipes.sdk.unitconversion.UnitConverter;
import se.lionsinvests.recipes.sdk.Action;
import se.lionsinvests.recipes.sdk.ActionIdentifier;
import se.lionsinvests.recipes.sdk.Ingredient;
import se.lionsinvests.recipes.sdk.Recipe;
import se.lionsinvests.recipes.sdk.Unit;

import java.net.URI;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@AllArgsConstructor
@Builder
@Data
public class RecipePageDTO {

    private static final Pattern URL = Pattern.compile("(?i)\\bhttps?://[^\\s<>\"]+");
    private static final Pattern SOURCE_PREFIX = Pattern.compile("(?i)^(from|från)\\s+(?=https?://)");

    private final Recipe recipe;
    private final UnitConverter unitConverter;
    private final ActionTranslator actionTranslator;
    /** Language code of this version of the recipe ("sv", "en"). */
    private final String lang;
    /** The same for every language of a recipe, so ticked-off steps are remembered under one name. */
    private final String progressKey;
    private int actionCounter = 0;

    public String getIngredientListAmountAndUnit(Ingredient ingredient) {
        if (ingredient == null) {
            return "";
        }
        return unitConverter.getUnitDisplayName(ingredient.unit, ingredient.quantity);
    }

    public int nextActionCount() {
        actionCounter += 1;
        return actionCounter;
    }

    public boolean isNumberedAction(Action action) {
        if (
                ActionIdentifier.IMAGE.equals(action.getActionIdentifier()) ||
                ActionIdentifier.YOUTUBE.equals(action.getActionIdentifier()) ||
                ActionIdentifier.DIVIDER.equals(action.getActionIdentifier())) {
            return false;
        }

        return true;
    }

    public String getActionClass(Action action) {

        if (ActionIdentifier.DIVIDER.equals(action.getActionIdentifier())) {
            return "empty_action step-divider";
        }

        if (
                ActionIdentifier.IMAGE.equals(action.getActionIdentifier()) ||
                        ActionIdentifier.YOUTUBE.equals(action.getActionIdentifier())) {
            return "empty_action step-media";
        }

        return "action";
    }

    public String getActionDescription(Action action) {
        try {
            return actionTranslator.translate(recipe, action);
        } catch (Exception e) {
            throw new IllegalStateException("failed to translate action " + action + " (" + actionCounter + ") for recipe " + recipe);
        }
    }

    /**
     * True when the recipe has a real photo. Recipes without one use the bundled
     * empty.png placeholder (or list nothing), and should not reserve space for it.
     */
    public boolean hasPresentationImage() {
        if (recipe.getMetadata().getImages() == null || recipe.getMetadata().getImages().isEmpty()) {
            return false;
        }

        String image = recipe.getMetadata().getImages().get(0);
        return image != null && !image.isBlank() && !image.trim().equals("empty.png");
    }

    /** The ingredient's amount in grams for the page's scripts, or null when it cannot be weighed. */
    public String getGrams(Ingredient ingredient) {
        Double grams = IngredientWeights.grams(ingredient);
        return grams == null ? null : UnitHtmlRenderer.number(grams);
    }

    /** The ingredient's amount in millilitres for the page's scripts, or null when it has no volume. */
    public String getMillilitres(Ingredient ingredient) {
        Double millilitres = IngredientWeights.millilitres(ingredient);
        return millilitres == null ? null : UnitHtmlRenderer.number(millilitres);
    }

    public boolean isIngredientHeading(Ingredient ingredient) {
        return ingredient != null && Unit.HEADING == ingredient.unit;
    }

    public boolean hasDescription() {
        String description = recipe.getMetadata().getDescription();
        // A bare "From" / "Från" is the description convention left without its source.
        return description != null && !description.isBlank()
                && !description.trim().matches("(?i)(from|från)[\\s:]*");
    }

    /**
     * The description as HTML: everything is escaped, and web addresses become short links
     * showing only the site name, so a long source URL can't run off a narrow screen.
     * A leading "From <url>" / "Från <url>" is shown as "Source: <site>", or "Källa: <site>" in Swedish.
     */
    public String getDescriptionHtml() {
        if (!hasDescription()) {
            return "";
        }

        String description = SOURCE_PREFIX.matcher(recipe.getMetadata().getDescription().trim()).replaceFirst("sv".equals(lang) ? "Källa: " : "Source: ");
        Matcher matcher = URL.matcher(description);
        StringBuilder html = new StringBuilder();
        int last = 0;

        while (matcher.find()) {
            String url = matcher.group();
            String trailing = "";
            // Sentence punctuation right after an address is not part of it.
            while (!url.isEmpty() && ".,;:!?)".indexOf(url.charAt(url.length() - 1)) >= 0) {
                trailing = url.charAt(url.length() - 1) + trailing;
                url = url.substring(0, url.length() - 1);
            }

            html.append(escape(description.substring(last, matcher.start())));
            html.append("<a class=\"source-link\" href=\"").append(escape(url))
                    .append("\" target=\"_blank\" rel=\"noopener noreferrer\">")
                    .append(escape(siteName(url))).append("</a>");
            html.append(escape(trailing));
            last = matcher.end();
        }

        html.append(escape(description.substring(last)));
        return html.toString();
    }

    private static String siteName(String url) {
        try {
            String host = URI.create(url).getHost();
            if (host == null || host.isBlank()) {
                return url;
            }
            return host.toLowerCase(Locale.ROOT).startsWith("www.") ? host.substring(4) : host;
        } catch (IllegalArgumentException e) {
            return url;
        }
    }

    private static String escape(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    public String getPresentationImage() {
        if (recipe.getMetadata().getImages() == null || recipe.getMetadata().getImages().size() == 0) {
            return "https://i.imgur.com/u37OTv1.png";
        }

        return recipe.getMetadata().getImages().get(0);
    }
}
