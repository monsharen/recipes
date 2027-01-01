package se.lionsinvests.recipes.renderer.dto;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@AllArgsConstructor
public class RecipeDTO {

    private final String name;
    private final List<String> types;
    private final String image;
    private final String url;
    private final String description;
    private final String servings;
    private final String estimatedPrepTime;
    /** Languages the recipe is written in, the language of the fields above first. */
    private final List<String> languages;
    /** name, description, servings and estimatedPrepTime again, per language code. */
    private final Map<String, Map<String, String>> translations;
}
