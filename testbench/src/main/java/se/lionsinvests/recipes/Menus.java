package se.lionsinvests.recipes;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Menus: recipes that are meant to be served together, such as a main course with its side
 * and its sauce. Each is a small YAML file in the "menus" folder next to the recipes folder:
 *
 * <pre>
 * name:
 *   en: Ossobuco dinner
 *   sv: Ossobucomiddag
 * description:
 *   en: Braised veal shank on saffron risotto.
 * recipes:
 *   - Ossobucoallamilanese_685318
 *   - Saffransrisotto_581973
 * </pre>
 *
 * A recipe is named by its file name, with or without ".recipe". A menu that names a recipe
 * that does not exist fails the build, so a renamed recipe cannot quietly drop out of a menu.
 */
public final class Menus {

    private static final String EXTENSION = ".menu";
    private static final String RECIPE_EXTENSION = ".recipe";

    private Menus() {
    }

    /**
     * @param menusFolder       the folder of .menu files; may not exist, which means no menus
     * @param recipeFileNames   every recipe file name, e.g. "Gremolata_608566.recipe"
     * @return one entry per menu, ready to be written as JSON for the pages, sorted by file name
     */
    public static List<Map<String, Object>> load(File menusFolder, Set<String> recipeFileNames) throws IOException {
        List<Map<String, Object>> menus = new ArrayList<>();
        if (!menusFolder.isDirectory()) {
            return menus;
        }

        List<Path> files;
        try (Stream<Path> paths = Files.list(menusFolder.toPath())) {
            files = paths.filter(path -> path.getFileName().toString().endsWith(EXTENSION)).sorted().collect(Collectors.toList());
        }

        ObjectMapper yaml = new ObjectMapper(new YAMLFactory());
        for (Path file : files) {
            String fileName = file.getFileName().toString();
            try {
                Map<?, ?> content = yaml.readValue(file.toFile(), Map.class);
                menus.add(menu(fileName.substring(0, fileName.length() - EXTENSION.length()), content, recipeFileNames));
            } catch (Exception e) {
                throw new IllegalStateException("failed to read menu " + fileName + ": " + e.getMessage(), e);
            }
        }
        return menus;
    }

    private static Map<String, Object> menu(String id, Map<?, ?> content, Set<String> recipeFileNames) {
        Map<String, String> name = texts(content.get("name"));
        if (name.isEmpty()) {
            throw new IllegalStateException("a menu needs a name");
        }

        if (!(content.get("recipes") instanceof List<?> listed) || listed.size() < 2) {
            throw new IllegalStateException("a menu needs at least two recipes");
        }

        List<String> recipes = new ArrayList<>();
        for (Object entry : listed) {
            String recipe = String.valueOf(entry).trim();
            String fileName = recipe.endsWith(RECIPE_EXTENSION) ? recipe : recipe + RECIPE_EXTENSION;
            if (!recipeFileNames.contains(fileName)) {
                throw new IllegalStateException("there is no recipe file '" + fileName + "'");
            }
            // The address of the recipe's page, which is how the pages refer to a recipe.
            String url = fileName + ".html";
            if (recipes.contains(url)) {
                throw new IllegalStateException("recipe '" + fileName + "' is listed twice");
            }
            recipes.add(url);
        }

        Map<String, Object> menu = new LinkedHashMap<>();
        menu.put("id", id);
        menu.put("name", name);
        menu.put("description", texts(content.get("description")));
        menu.put("recipes", recipes);
        return menu;
    }

    /** A text per language ("en", "sv"). A plain text is taken to be the same in every language. */
    private static Map<String, String> texts(Object value) {
        Map<String, String> texts = new LinkedHashMap<>();
        if (value instanceof Map<?, ?> byLanguage) {
            byLanguage.forEach((language, text) -> {
                if (text != null && !String.valueOf(text).isBlank()) {
                    texts.put(String.valueOf(language), String.valueOf(text).trim());
                }
            });
        } else if (value != null && !String.valueOf(value).isBlank()) {
            texts.put("en", String.valueOf(value).trim());
            texts.put("sv", String.valueOf(value).trim());
        }
        return texts;
    }
}
