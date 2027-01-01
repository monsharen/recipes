package se.lionsinvests.recipes.sdk;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@AllArgsConstructor
@Builder
@Data
public class Ingredient {
    public double quantity;
    public Unit unit;
    public String description;
    /** Weight of the whole amount in grams, when the recipe states it: "2 st ägg [110 g]". Null otherwise. */
    public Double grams;

}
