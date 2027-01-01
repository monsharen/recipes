package se.lionsinvests.recipes.interpreter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import se.lionsinvests.recipes.interpreter.actions.ActionParser;
import se.lionsinvests.recipes.sdk.Action;
import se.lionsinvests.recipes.sdk.Ingredient;
import se.lionsinvests.recipes.sdk.Metadata;
import se.lionsinvests.recipes.sdk.Recipe;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static com.fasterxml.jackson.databind.DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT;
import static com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES;

public class Interpreter {

    public static final List<String> SUPPORTED_LANGUAGES = List.of("sv", "en");

    public Recipe interpret(File file) throws Exception {
        ObjectMapper objectMapper = new ObjectMapper(new YAMLFactory());
        objectMapper.findAndRegisterModules();
        objectMapper.configure(ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);
        objectMapper.configure(FAIL_ON_UNKNOWN_PROPERTIES, false);

        RecipeFile recipeFile = objectMapper.readValue(file, RecipeFile.class);

        Metadata metadata = recipeFile.getMetadata();
        List<String> languages = declaredLanguages(metadata);
        metadata.setLanguages(languages);
        metadata.setLanguage(languages.get(0));

        Map<String, RecipeTranslation> translationFiles =
                recipeFile.getTranslations() != null ? recipeFile.getTranslations() : Map.of();

        // Every declared language must be written, and nothing may be written undeclared:
        // a half-finished translation should fail the build rather than ship.
        Map<String, Recipe> translations = new LinkedHashMap<>();
        for (String language : languages.subList(1, languages.size())) {
            RecipeTranslation translation = translationFiles.get(language);
            if (translation == null) {
                throw new IllegalStateException("language '" + language + "' is declared but has no 'translations." + language + "' block");
            }
            translations.put(language, translate(metadata, language, translation, recipeFile.getIngredients()));
        }
        for (String language : translationFiles.keySet()) {
            if (!translations.containsKey(language)) {
                throw new IllegalStateException("'translations." + language + "' is written but '" + language + "' is not declared in metadata.languages");
            }
        }

        return Recipe.builder()
                .metadata(metadata)
                .ingredients(parseIngredients(recipeFile.getIngredients()))
                .actions(parseActions(recipeFile.getActions()))
                .language(languages.get(0))
                .translations(translations)
                .build();
    }

    /**
     * The languages a recipe declares, main body first. A recipe that declares none is in one
     * language: its older single "language" field, or Swedish.
     */
    private List<String> declaredLanguages(Metadata metadata) {
        List<String> languages = new ArrayList<>();

        if (metadata.getLanguages() != null) {
            for (String language : metadata.getLanguages()) {
                String code = language == null ? "" : language.trim().toLowerCase(Locale.ROOT);
                if (!SUPPORTED_LANGUAGES.contains(code)) {
                    throw new IllegalStateException("unsupported language '" + language + "', expected one of " + SUPPORTED_LANGUAGES);
                }
                if (languages.contains(code)) {
                    throw new IllegalStateException("language '" + code + "' is declared twice");
                }
                languages.add(code);
            }
        }

        if (languages.isEmpty()) {
            String single = metadata.getLanguage() == null ? "" : metadata.getLanguage().trim().toLowerCase(Locale.ROOT);
            languages.add(SUPPORTED_LANGUAGES.contains(single) ? single : "sv");
        }

        return languages;
    }

    private Recipe translate(Metadata original, String language, RecipeTranslation translation, List<String> originalIngredients) {
        if (translation.getName() == null || translation.getName().isBlank()) {
            throw new IllegalStateException("'translations." + language + "' has no name");
        }
        if (translation.getIngredients() == null || translation.getActions() == null) {
            throw new IllegalStateException("'translations." + language + "' needs both ingredients and actions");
        }

        Metadata metadata = Metadata.builder()
                .name(translation.getName())
                .description(translation.getDescription())
                .notes(translation.getNotes())
                .servings(translation.getServings())
                .estimatedPrepTime(translation.getEstimatedPrepTime())
                .language(language)
                .languages(original.getLanguages())
                .types(original.getTypes())
                .images(original.getImages())
                .build();

        // A weight stated on an ingredient ("2 st ägg [110 g]") holds in every language, so a
        // translation does not have to repeat it: the line at the same position passes it on.
        List<Ingredient> ingredients = parseIngredients(translation.getIngredients());
        List<Ingredient> originals = parseIngredients(originalIngredients);
        for (int i = 0; i < ingredients.size() && i < originals.size(); i++) {
            Ingredient translated = ingredients.get(i);
            Ingredient source = originals.get(i);
            if (translated.grams == null && source.grams != null
                    && translated.unit == source.unit && translated.quantity == source.quantity) {
                translated.grams = source.grams;
            }
        }

        return Recipe.builder()
                .metadata(metadata)
                .ingredients(ingredients)
                .actions(parseActions(translation.getActions()))
                .language(language)
                .translations(Map.of())
                .build();
    }

    private List<Ingredient> parseIngredients(List<String> lines) {
        IngredientParser ingredientParser = new IngredientParser();
        List<Ingredient> ingredients = new ArrayList<>();
        for (String line : lines) {
            ingredients.add(ingredientParser.parse(line));
        }
        return ingredients;
    }

    private List<Action> parseActions(List<String> lines) {
        ActionParser actionParser = new ActionParser();
        List<Action> actions = new ArrayList<>();
        for (String line : lines) {
            actions.add(actionParser.parse(line));
        }
        return actions;
    }

}
