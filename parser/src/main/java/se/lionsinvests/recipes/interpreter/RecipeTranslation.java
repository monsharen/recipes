package se.lionsinvests.recipes.interpreter;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * One translation of a recipe: everything a reader sees, in another language. Photos and
 * category tags are shared with the main body and are not repeated here.
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class RecipeTranslation {
    private String name;
    private String description;
    private String notes;
    private String servings;
    private String estimatedPrepTime;
    private List<String> ingredients;
    private List<String> actions;
}
