package se.lionsinvests.recipes.renderer;

import lombok.extern.java.Log;
import se.lionsinvests.recipes.sdk.Ingredient;
import se.lionsinvests.recipes.sdk.Unit;
import se.lionsinvests.recipes.sdk.unitconversion.IngredientWeights;
import se.lionsinvests.recipes.sdk.unitconversion.UnitConverter;
import se.lionsinvests.recipes.sdk.unitconversion.UnitTranslator;
import se.lionsinvests.recipes.sdk.unitconversion.WeightUnitConverter;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static se.lionsinvests.recipes.sdk.unitconversion.UnitConverter.getAllUnitsMinusTemperature;

@Log
public class UnitHtmlRenderer {

    private static final Pattern NEXT_ITEM = Pattern.compile("[,.;:()\\d]|\\s(and|och|samt|with|med)\\s");

    private final Pattern quantityUnitPattern;
    private final Pattern timePattern;
    private final Pattern temperaturePattern;
    private final UnitTranslator unitTranslator;

    public UnitHtmlRenderer(UnitTranslator unitTranslator, List<String> supportedIngredients) {
        this.unitTranslator = unitTranslator;
        String regex = getQuantityUnitRegularExpression(supportedIngredients);
        quantityUnitPattern = Pattern.compile(regex);
        timePattern = Pattern.compile("\\b\\d+\\s+(s|minuter|minutes|min|h|timme|timmar|hours|hrs|sekunder|seconds|sec)(?=\\s|\\.|,|;|!|\\?|\\n)");
        temperaturePattern = Pattern.compile("\\b\\d+\\s*°?\\s*(C(?!\\w)|Celsius|F(?!\\w)|Fahrenheit|grader)\\b(?=\\s|[.,;!?]|\\n|$)");
    }

    public String reformatQuantitiesAndUnits(String sentence) {
        return reformatQuantitiesAndUnits(sentence, List.of());
    }

    /**
     * Marks up every amount in a step ("1.5 dl mjöl") with its unit name, its volume and
     * weight, and the figures the page needs to rescale it or show it in grams.
     *
     * @param ingredients the recipe's ingredient list, used to find what an amount weighs
     */
    public String reformatQuantitiesAndUnits(String sentence, List<Ingredient> ingredients) {
        Matcher matcher = quantityUnitPattern.matcher(sentence);
        StringBuilder reformattedSentence = new StringBuilder();

        while (matcher.find()) {
            String quantity = matcher.group(1);
            String unitString = matcher.group(2);
            String ingredientId = matcher.group(3);
            String punctuation = matcher.group(4) != null ? matcher.group(4) : "";
            Unit unit = UnitConverter.parse(unitString);
            double amount = Double.parseDouble(quantity.replace(',', '.'));

            // What the step says right after the amount: "1.5 dl soft brown sugar and ...".
            // It ends at the next amount, punctuation mark or "and", so it names one ingredient.
            String rest = sentence.substring(matcher.end(), Math.min(sentence.length(), matcher.end() + 60));
            String after = (ingredientId != null ? ingredientId + " " : "") + NEXT_ITEM.split(rest, 2)[0];
            Ingredient ingredient = sameAmount(amount, unit, after, ingredients);

            Double grams = gramsFor(amount, unit, ingredientId, ingredient);
            Double millilitres = millilitresFor(amount, unit, ingredientId, ingredient);

            String unitDisplayName = "<span class=\"quantity\"" + attributes(amount, unit, grams, millilitres) + ">"
                    + unitTranslator.getUnitDisplayName(unit, amount) + getWeightAndVolume(unit, amount, grams) + "</span>" +
                    getIngredientName(ingredientId) +
                    punctuation;

            matcher.appendReplacement(reformattedSentence, Matcher.quoteReplacement(unitDisplayName));
        }

        matcher.appendTail(reformattedSentence);

        return reformattedSentence.toString();
    }

    /**
     * What an amount in a step weighs. Steps repeat amounts from the ingredient list, so
     * the ingredient with the same amount and unit says what it is (and carries any weight
     * the recipe states); failing that, the ingredient word written after the amount.
     */
    private Double gramsFor(double amount, Unit unit, String followingWord, Ingredient ingredient) {
        if (ingredient != null) {
            Double grams = IngredientWeights.grams(ingredient);
            if (grams != null) {
                return grams;
            }
        }
        return IngredientWeights.grams(amount, unit, followingWord);
    }

    private Double millilitresFor(double amount, Unit unit, String followingWord, Ingredient ingredient) {
        if (ingredient != null) {
            Double millilitres = IngredientWeights.millilitres(ingredient);
            if (millilitres != null) {
                return millilitres;
            }
        }
        return IngredientWeights.millilitres(amount, unit, followingWord);
    }

    /**
     * The ingredient of the recipe an amount in a step refers to: the one with the same
     * amount and unit. Where several share it ("1.5 dl" of two sugars), the one whose name
     * has most words in common with what the step says next; none if that does not settle it.
     */
    private Ingredient sameAmount(double amount, Unit unit, String after, List<Ingredient> ingredients) {
        List<String> said = words(after);
        Ingredient best = null;
        int bestScore = -1;
        boolean tied = false;

        for (Ingredient ingredient : ingredients) {
            if (ingredient.unit != unit || Math.abs(ingredient.quantity - amount) > 1e-9) {
                continue;
            }

            int score = 0;
            for (String word : words(ingredient.description)) {
                if (said.contains(word)) {
                    score++;
                }
            }

            if (score > bestScore) {
                best = ingredient;
                bestScore = score;
                tied = false;
            } else if (score == bestScore) {
                tied = true;
            }
        }

        return tied ? null : best;
    }

    /** The words of a text that can tell ingredients apart: lower case, three letters or more. */
    private static List<String> words(String text) {
        if (text == null) {
            return List.of();
        }
        List<String> words = new java.util.ArrayList<>();
        for (String word : text.toLowerCase(Locale.ROOT).split("[^\\p{L}]+")) {
            if (word.length() >= 3) {
                words.add(word);
            }
        }
        return words;
    }

    private String attributes(double amount, Unit unit, Double grams, Double millilitres) {
        StringBuilder attributes = new StringBuilder();
        attributes.append(" data-qty=\"").append(number(amount)).append("\"");
        attributes.append(" data-unit=\"").append(unit.name()).append("\"");
        if (grams != null) {
            attributes.append(" data-grams=\"").append(number(grams)).append("\"");
        }
        if (millilitres != null) {
            attributes.append(" data-ml=\"").append(number(millilitres)).append("\"");
        }
        return attributes.toString();
    }

    /** A figure for the page's scripts: plain digits with a decimal point, whatever the language. */
    public static String number(double value) {
        double rounded = Math.round(value * 1000.0) / 1000.0;
        if (rounded == Math.rint(rounded)) {
            return String.format(Locale.ROOT, "%.0f", rounded);
        }
        return String.valueOf(rounded);
    }

    private String getIngredientName(String ingredientId) {
        if (ingredientId == null ||  ingredientId.isBlank()) {
            return "";
        }

        return " <span class=\"ingredientName\">" + ingredientId + "</span>";
    }

    private String getWeightAndVolume(Unit unit, double amount, Double grams) {
        Locale locale = unitTranslator.getLocale();
        String volume = WeightUnitConverter.getVolume(amount, unit, locale);
        String weight = "";
        if (grams != null && !IngredientWeights.isWeight(unit)) {
            weight = String.format(locale, "%.0f g", (double) Math.round(grams));
        }

        if (volume.isBlank() && weight.isBlank()) {
            return "";
        }

        String result = " (";

        if (!volume.isEmpty()) {
            result += volume;

            if (!weight.isEmpty()) {
                result += ", ";
            }
        }

        if (!weight.isEmpty()) {
            result += weight;
        }

        result += ")";

        return result;
    }

    public String reformatTimes(String sentence) {
        Matcher matcher = timePattern.matcher(sentence);
        StringBuilder reformattedSentence = new StringBuilder();

        while (matcher.find()) {
            String time = matcher.group(0);

            String unitDisplayName = "<span class=\"time\">" + time + "</span>";

            matcher.appendReplacement(reformattedSentence, unitDisplayName);
        }
        matcher.appendTail(reformattedSentence);

        return reformattedSentence.toString();
    }

    public String reformatTemperature(String sentence) {
        Matcher matcher = temperaturePattern.matcher(sentence);
        StringBuilder reformattedSentence = new StringBuilder();

        while (matcher.find()) {
            String temperature = matcher.group(0);

            // Recalculate Farenheit/C/etc

            String unitDisplayName = "<span class=\"temperature\">" + temperature + "</span>";

            matcher.appendReplacement(reformattedSentence, unitDisplayName);
        }
        matcher.appendTail(reformattedSentence);

        return reformattedSentence.toString();
    }

    private String getQuantityUnitRegularExpression(List<String> supportedIngredients) {
        String numberPattern = "(\\d+[,.]?\\d*)";
        //.map(Pattern::quote) // Quote each key to handle special regex characters

        String unitPattern = String.join("|", getAllUnitsMinusTemperature());

        String ingredientPattern = supportedIngredients.stream().map(Pattern::quote).collect(Collectors.joining("|"));

        // Make the ingredient pattern optional and non-capturing for the group itself, but capturing for the match
        // This pattern assumes an ingredient might follow the unit directly or be separated by whitespace
        return numberPattern + "\\s*(" + unitPattern + ")" +
                "(?!\\w)(?:\\s+(" + ingredientPattern + ")(?![\\p{L}]))?" +
                "([,\\.]?\\s*|$)";
    }
}
