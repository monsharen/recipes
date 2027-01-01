package se.lionsinvests.recipes;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.java.Log;
import se.lionsinvests.recipes.files.DryRunFileManager;
import se.lionsinvests.recipes.files.FileManager;
import se.lionsinvests.recipes.files.RealFileManager;
import se.lionsinvests.recipes.interpreter.Interpreter;
import se.lionsinvests.recipes.renderer.*;
import se.lionsinvests.recipes.renderer.dto.RecipeDTO;
import se.lionsinvests.recipes.sdk.Recipe;
import se.lionsinvests.recipes.sdk.unitconversion.EnglishUnitTranslator;
import se.lionsinvests.recipes.sdk.unitconversion.SwedishUnitTranslator;
import se.lionsinvests.recipes.sdk.unitconversion.UnitTranslator;
import se.lionsinvests.recipes.sdk.unitconversion.UnitConverter;
import se.lionsinvests.recipes.sdk.unitconversion.WeightUnitConverter;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

@Log
public class Main {

    private static final String IMAGES_FOLDER = "images";
    private static final String MENUS_FOLDER = "menus";

    public static void main(String[] args) throws Exception {
        Objects.requireNonNull(args);
        if (args.length < 1) {
            log.info("Usage: java -jar testbench-1.0-SNAPSHOT.jar <recipes-folder> <output-folder> [--dry-run]");
            return;
        }

        Objects.requireNonNull(args[0], "missing recipes folder argument");

        File recipesFolder = new File(args[0]);

        File recipeTemplate = File.createTempFile("recipes-", ".html");
        recipeTemplate.deleteOnExit();

        if (!recipesFolder.exists() || !recipesFolder.isDirectory()) {
            throw new IllegalStateException("could not find recipes folder or is not a folder");
        }

        FileManager fileManager = getFileManager(args);
        fileManager.exportResource("/style.css");
        fileManager.exportResource("/empty.png");
        fileManager.exportResource("/index.html");
        fileManager.exportResource("/recipes.js");
        fileManager.exportResource("/settings.js");
        fileManager.exportResource("/recipe.html", recipeTemplate);

        // Recipe photos kept in the repository live in an "images" folder next to the
        // recipes folder; a recipe refers to one as "images/<file>".
        File imagesFolder = new File(recipesFolder.getAbsoluteFile().getParentFile(), IMAGES_FOLDER);
        if (imagesFolder.isDirectory()) {
            fileManager.copyFolder(imagesFolder, IMAGES_FOLDER);
            log.info("copied " + IMAGES_FOLDER + " folder");
        }

        // Progressive web app: manifest, service worker and icons.
        fileManager.exportResource("/manifest.webmanifest");
        fileManager.exportResource("/service-worker.js");
        fileManager.exportResource("/pwa.js");
        fileManager.exportResource("/icon-192.png");
        fileManager.exportResource("/icon-512.png");
        fileManager.exportResource("/apple-touch-icon.png");
        fileManager.exportResource("/favicon.png");

        List<RecipeDTO> recipeList = new ArrayList<>();
        Set<String> recipeFileNames = new HashSet<>();

        Interpreter interpreter = new Interpreter();

        // Unit names, number formats and the text of the steps differ by language.
        Map<String, UnitTranslator> unitTranslators = new LinkedHashMap<>();
        unitTranslators.put("sv", new SwedishUnitTranslator());
        unitTranslators.put("en", new EnglishUnitTranslator());

        List<String> supportedIngredients = WeightUnitConverter.getSupportedIngredients();
        Map<String, ActionTranslator> actionTranslators = new HashMap<>();
        Map<String, UnitConverter> unitConverters = new HashMap<>();
        unitTranslators.forEach((language, unitTranslator) -> {
            actionTranslators.put(language, new ActionTranslator(new UnitHtmlRenderer(unitTranslator, supportedIngredients)));
            unitConverters.put(language, new UnitConverter(unitTranslator));
        });

        Path path = recipesFolder.toPath();
        PageRenderer<Recipe> pageRenderer = new ThymeleafRecipePageRenderer(actionTranslators, unitConverters, recipeTemplate);

        try (Stream<Path> pathStream = Files.find(path, Integer.MAX_VALUE, (filePath, fileAttr) ->
                // Only recipe files: anything else in the folder is not a recipe to interpret.
                fileAttr.isRegularFile() && filePath.getFileName().toString().endsWith(".recipe"))) {
            pathStream.forEach(recipeFile -> {
                Recipe recipe = getRecipe(interpreter, recipeFile);
                String html;
                try {
                    html = pageRenderer.render(recipe);
                } catch (Exception e) {
                    throw new IllegalStateException("failed to render recipe " + recipeFile.toFile().getName(), e);
                }

                String targetFileName = getTargetFileName(recipeFile.toFile().getName());
                fileManager.writeRecipeToFile(targetFileName, html);
                log.info("rendered " + targetFileName);

                RecipeDTO recipeDto = map(recipe, targetFileName);
                recipeList.add(recipeDto);
                recipeFileNames.add(recipeFile.toFile().getName());
            });
        }

        // TODO: Generate recipes.json
        JsonRenderer jsonRenderer = new JsonRenderer(recipeList);
        String json = jsonRenderer.render();
        fileManager.writeToFile("recipes.json", json);
        log.info("created recipes.json containing " + recipeList.size() + " recipes");

        // Menus - recipes that are served together - live in a "menus" folder next to the
        // recipes folder. The file is always written, so the pages can rely on it.
        File menusFolder = new File(recipesFolder.getAbsoluteFile().getParentFile(), MENUS_FOLDER);
        List<Map<String, Object>> menus = Menus.load(menusFolder, recipeFileNames);
        fileManager.writeToFile("menus.json", new ObjectMapper().writeValueAsString(menus));
        log.info("created menus.json containing " + menus.size() + " menus");
    }

    private static FileManager getFileManager(String[] args) throws IOException {

        if (isDryRun(args)) {
            log.info("running in dry-run mode. won't save files to disk");
            return new DryRunFileManager();
        }

        Objects.requireNonNull(args[1], "missing output folder argument");
        File outputFolder = new File(args[1]);

        if (outputFolder.exists()) {
            RealFileManager.deleteDirectoryStream(outputFolder.toPath());
        }

        if (!outputFolder.mkdir()) {
            throw new IllegalStateException("failed to create output folder '" + outputFolder.getAbsolutePath() + "'");
        }

        return new RealFileManager(outputFolder);
    }

    private static boolean isDryRun(String[] args) {

        if (args.length < 2) {
            return true;
        }

        for (String arg : args) {
            if (arg.equals("--dry-run")) {
                return true;
            }
        }

        return false;
    }

    private static RecipeDTO map(Recipe recipe, String fileName) {
        Map<String, Map<String, String>> translations = new LinkedHashMap<>();
        translations.put(recipe.getLanguage(), texts(recipe));
        recipe.getTranslations().forEach((language, translation) -> translations.put(language, texts(translation)));

        return RecipeDTO.builder()
                .name(recipe.getMetadata().getName())
                .description(recipe.getMetadata().getDescription())
                .image(recipe.getMetadata().getImages().get(0))
                .types(recipe.getMetadata().getTypes())
                .url(fileName)
                .estimatedPrepTime(recipe.getMetadata().getEstimatedPrepTime())
                .servings(recipe.getMetadata().getServings())
                .languages(recipe.getMetadata().getLanguages())
                .translations(translations)
                .build();
    }

    /** What the front page shows of a recipe, in one language. Missing fields are left out. */
    private static Map<String, String> texts(Recipe recipe) {
        Map<String, String> texts = new LinkedHashMap<>();
        putIfPresent(texts, "name", recipe.getMetadata().getName());
        putIfPresent(texts, "description", recipe.getMetadata().getDescription());
        putIfPresent(texts, "servings", recipe.getMetadata().getServings());
        putIfPresent(texts, "estimatedPrepTime", recipe.getMetadata().getEstimatedPrepTime());
        return texts;
    }

    private static void putIfPresent(Map<String, String> map, String key, String value) {
        if (value != null && !value.isBlank()) {
            map.put(key, value);
        }
    }



    private static Recipe getRecipe(Interpreter interpreter, Path path) {
        try {
            return interpreter.interpret(path.toFile());
        } catch (Exception e) {
            throw new IllegalStateException("failed to interpret file " + path.toString(), e);
        }
    }

    private static String getTargetFileName(String originalFileName) {
        return originalFileName + ".html";
    }
}
