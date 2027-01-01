package se.lionsinvests.recipes.sdk;

import lombok.*;

import java.util.List;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Metadata {
    private String name;
    private String description;
    private String notes;
    private String servings;
    private String estimatedPrepTime;
    private String language;
    /** Languages the recipe is written in, the language of the main body first ("sv", "en"). */
    private List<String> languages;
    private List<String> types;
    private List<String> images;
}
