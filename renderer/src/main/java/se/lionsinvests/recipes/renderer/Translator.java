package se.lionsinvests.recipes.renderer;

import se.lionsinvests.recipes.sdk.Recipe;

public interface Translator<A> {

    String translate(A obj);

    /** Translates with the whole recipe at hand, for translators that need more than the one step. */
    default String translate(A obj, Recipe recipe) {
        return translate(obj);
    }
}
