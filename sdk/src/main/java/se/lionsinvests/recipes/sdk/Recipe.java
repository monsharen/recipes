package se.lionsinvests.recipes.sdk;

import lombok.*;

import java.util.List;
import java.util.Map;

@AllArgsConstructor
@Data
@Builder
@ToString
public class Recipe {
    private Metadata metadata;
    private List<Ingredient> ingredients;
    private List<Action> actions;
    /** Language code of this text ("sv", "en"). */
    private String language;
    /** The same recipe in its other declared languages, in declared order. Empty for a translation. */
    private Map<String, Recipe> translations;
}
