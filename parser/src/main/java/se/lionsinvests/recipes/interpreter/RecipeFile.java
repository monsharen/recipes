package se.lionsinvests.recipes.interpreter;

import lombok.*;
import se.lionsinvests.recipes.sdk.Metadata;

import java.util.List;
import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@ToString
public class RecipeFile {
    private Metadata metadata;
    private List<String> ingredients;
    private List<String> actions;
    /** The recipe in its other declared languages, keyed by language code. */
    private Map<String, RecipeTranslation> translations;
}
