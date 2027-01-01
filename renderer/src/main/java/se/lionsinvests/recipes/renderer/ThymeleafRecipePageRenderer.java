package se.lionsinvests.recipes.renderer;

import lombok.AllArgsConstructor;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.FileTemplateResolver;
import org.thymeleaf.templateresolver.ITemplateResolver;
import se.lionsinvests.recipes.renderer.dto.RecipePageDTO;
import se.lionsinvests.recipes.sdk.Recipe;
import se.lionsinvests.recipes.sdk.unitconversion.UnitConverter;

import java.io.File;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Renders one page per recipe, holding the recipe in every language it declares. The page
 * shows one of them; which one is the reader's choice, made in the browser.
 */
@AllArgsConstructor
public class ThymeleafRecipePageRenderer implements PageRenderer<Recipe> {

    /** Step text and unit names differ by language, so each language has its own pair. */
    private final Map<String, ActionTranslator> actionTranslators;
    private final Map<String, UnitConverter> unitConverters;
    private final File thymeleafTemplate;

    @Override
    public String render(Recipe recipe) {
        List<RecipePageDTO> variants = new ArrayList<>();
        variants.add(variant(recipe, recipe));

        if (recipe.getTranslations() != null) {
            for (Recipe translation : recipe.getTranslations().values()) {
                variants.add(variant(recipe, translation));
            }
        }

        Context context = new Context();
        context.setVariable("variants", variants);
        context.setVariable("original", variants.get(0));

        StringWriter stringWriter = new StringWriter();
        TemplateEngine templateEngine = new TemplateEngine();
        ITemplateResolver templateResolver = new FileTemplateResolver();
        templateEngine.setTemplateResolver(templateResolver);
        templateEngine.process(thymeleafTemplate.getAbsolutePath(), context, stringWriter);
        return stringWriter.toString();
    }

    private RecipePageDTO variant(Recipe original, Recipe version) {
        String language = version.getLanguage();
        ActionTranslator actionTranslator = actionTranslators.get(language);
        UnitConverter unitConverter = unitConverters.get(language);

        if (actionTranslator == null || unitConverter == null) {
            throw new IllegalStateException("no renderer for language '" + language + "'");
        }

        return RecipePageDTO.builder()
                .recipe(version)
                .unitConverter(unitConverter)
                .actionTranslator(actionTranslator)
                .lang(language)
                .progressKey(original.getMetadata().getName())
                .build();
    }
}
