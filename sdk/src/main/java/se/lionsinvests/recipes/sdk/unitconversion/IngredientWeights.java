package se.lionsinvests.recipes.sdk.unitconversion;

import se.lionsinvests.recipes.sdk.Ingredient;
import se.lionsinvests.recipes.sdk.Unit;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * What an ingredient weighs, for cooking with a scale instead of measuring cups.
 *
 * An amount is turned into grams from, in order: the weight the recipe states for it
 * ("2 st ägg [110 g]"), its own unit when that is already a weight, or its volume and how
 * much a decilitre of that ingredient weighs. A plain count with no stated weight has no
 * answer: nobody can say what "1 onion" weighs.
 *
 * The table is the one place these weights live. The ingredient list, the amounts written
 * into the steps and the gram/millilitre views of the page all read it, so they agree.
 */
public final class IngredientWeights {

    private IngredientWeights() {
    }

    /** Millilitres in one of each volume unit. */
    private static final Map<Unit, Double> MILLILITRES = Map.of(
            Unit.TABLESPOON, 15.0,
            Unit.TEASPOON, 5.0,
            Unit.LITRE, 1000.0,
            Unit.MILLILITRE, 1.0,
            Unit.DECILITRE, 100.0,
            Unit.CENTILITRE, 10.0,
            Unit.CUPS, 250.0,
            // A pinch, as the rest of the unit code has always counted it.
            Unit.PINCH, 0.3);

    /**
     * Grams per decilitre, by a word found in the ingredient's description, in Swedish and
     * in English. Typical kitchen values: a level measure, not packed unless the word says so.
     * A word matches where it ends a word ("mjöl" in "vetemjöl", "oil" in "olive oil"), so
     * "salt" does not match "saltade jordnötter"; the longest matching word wins.
     */
    private static final Map<String, Double> GRAMS_PER_DECILITRE = new LinkedHashMap<>();

    private static void put(double gramsPerDecilitre, String... words) {
        for (String word : words) {
            GRAMS_PER_DECILITRE.put(word, gramsPerDecilitre);
        }
    }

    static {
        // Flour and starch
        put(60, "vetemjöl", "mjöl", "grahamsmjöl", "flour", "plain flour", "bread flour", "wheat flour", "graham flour");
        put(55, "rågmjöl", "dinkelmjöl", "rågsikt", "rye flour", "spelt flour");
        put(45, "mandelmjöl", "almond flour", "ground almonds");
        put(80, "potatismjöl", "potato starch", "potato flour");
        put(55, "maizena", "majsstärkelse", "cornstarch", "cornflour");
        // Sugar
        put(85, "strösocker", "socker", "råsocker", "sugar", "caster sugar", "granulated sugar");
        put(60, "florsocker", "icing sugar", "powdered sugar", "confectioners' sugar", "confectioners’ sugar");
        put(70, "farinsocker", "brown sugar", "vaniljsocker", "vanilla sugar", "pärlsocker", "pearl sugar");
        // Baking
        put(100, "bakpulver", "bikarbonat", "baking powder", "baking soda", "bicarbonate of soda");
        put(120, "salt", "flingsalt", "havssalt");
        put(40, "kakao", "kakaopulver", "cocoa", "cocoa powder");
        put(60, "torrjäst", "dried yeast", "dry yeast");
        // Grains, nuts, dried fruit
        put(35, "havregryn", "kokosflingor", "kokos", "mandelspån", "oats", "rolled oats", "desiccated coconut",
                "coconut flakes", "flaked almonds");
        put(55, "ströbröd", "breadcrumbs", "graham cracker crumbs", "grahamskexsmulor", "grahamskex");
        put(25, "panko", "panko breadcrumbs");
        put(85, "ris", "risottoris", "rice");
        put(60, "russin", "raisins", "pistagenötter", "pistachios", "pinjenötter", "pine nuts");
        put(65, "mandel", "sötmandel", "hasselnötter", "jordnötter", "almonds", "hazelnuts", "peanuts");
        put(45, "valnötter", "walnuts", "pecans", "pekannötter");
        // Fat
        put(95, "smör", "margarin", "butter", "margarine");
        put(105, "jordnötssmör", "peanut butter");
        put(90, "olja", "rapsolja", "olivolja", "oil", "olive oil");
        // Dairy and other liquids that weigh about the same as water
        put(100, "vatten", "mjölk", "grädde", "vispgrädde", "matlagningsgrädde", "filmjölk", "yoghurt", "gräddfil",
                "crème fraiche", "creme fraiche", "kvarg", "vinäger", "ättika", "buljong", "fond", "vin", "kaffe", "juice",
                "saft", "citronsaft", "limejuice", "limesaft", "kokosmjölk", "glögg", "öl",
                "water", "milk", "cream", "yogurt", "yoghurt", "soured cream", "sour cream", "crème fraîche",
                "vinegar", "stock", "broth", "wine", "coffee", "lemon juice", "lime juice", "coconut milk", "beer");
        put(95, "vodka", "rom", "whisky", "whiskey", "konjak", "gin", "amaretto", "likör", "rum", "cognac", "liqueur");
        // Thick and sweet
        put(140, "honung", "sirap", "honey", "syrup", "golden syrup");
        put(130, "kondenserad mjölk", "condensed milk");
        put(110, "tomatpuré", "tomato purée", "tomato puree", "tomato paste", "ketchup", "chilisås", "tacosås");
        put(105, "senap", "dijonsenap", "mustard", "dijon mustard", "majonnäs", "mayonnaise");
        put(115, "soja", "sojasås", "soy sauce", "fisksås", "fish sauce");
        // Cheese and spices
        put(40, "riven ost", "riven parmesan", "parmesan", "västerbottensost", "grated cheese", "grated parmesan",
                "parmesan cheese");
        put(50, "kanel", "kardemumma", "ingefära", "kryddnejlika", "curry", "paprikapulver", "gurkmeja", "spiskummin",
                "cinnamon", "cardamom", "ground ginger", "turmeric", "cumin", "paprika");
        put(45, "svartpeppar", "vitpeppar", "peppar", "pepper", "black pepper", "white pepper");
        put(55, "vitlökspulver", "lökpulver", "brödkummin", "garlic powder", "onion powder", "caraway seeds");
        // Dried and chopped fresh herbs are light
        put(20, "timjan", "persilja", "dill", "basilika", "salvia", "oregano", "dragon", "gräslök", "koriander",
                "thyme", "parsley", "basil", "sage", "tarragon", "chives", "coriander");
        put(40, "limeskal", "citronskal", "apelsinskal", "lime zest", "lemon zest", "orange zest");
        // Chocolate
        put(65, "chokladknappar", "chocolate chips", "chokladbitar");
        put(45, "riven choklad", "grated chocolate");
        // More liquids close to water
        put(100, "ättiksprit", "ättika", "äggvita", "äggvitor", "äggula", "äggulor", "sky", "extrakt", "mandelextrakt",
                "vaniljextrakt", "prosecco", "egg white", "egg whites", "egg yolks", "extract", "pan juices");
        put(105, "cointreau", "campari", "baileys", "aperol", "st. germain", "st germain", "triple sec", "apelsinlikör");
        put(125, "sockerlag", "simple syrup", "sugar syrup");
        put(40, "parmesanost", "parmigiano reggiano", "grana padano", "pecorino");
        put(110, "harissa", "sardellcrème", "senapskräm", "pesto");
        put(60, "oliver", "olives", "kapris", "capers");
    }

    /** Longest first, so "kondenserad mjölk" is tried before "mjölk". */
    private static final List<String> WORDS;
    private static final Map<String, Pattern> WORD_PATTERNS = new LinkedHashMap<>();

    static {
        List<String> words = new ArrayList<>(GRAMS_PER_DECILITRE.keySet());
        words.sort(Comparator.comparingInt(String::length).reversed().thenComparing(Comparator.naturalOrder()));
        WORDS = List.copyOf(words);
        for (String word : WORDS) {
            WORD_PATTERNS.put(word, Pattern.compile(Pattern.quote(word) + "(?![\\p{L}])"));
        }
    }

    /** Every ingredient word the table knows, longest first. */
    public static List<String> words() {
        return WORDS;
    }

    /** How much a decilitre of the described ingredient weighs, or null when the table does not know it. */
    public static Double gramsPerDecilitre(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }

        String text = description.toLowerCase(Locale.ROOT);
        for (String word : WORDS) {
            if (WORD_PATTERNS.get(word).matcher(text).find()) {
                return GRAMS_PER_DECILITRE.get(word);
            }
        }
        return null;
    }

    public static boolean isVolume(Unit unit) {
        return MILLILITRES.containsKey(unit);
    }

    public static boolean isWeight(Unit unit) {
        return unit == Unit.GRAM || unit == Unit.KILOGRAM;
    }

    /** The amount in grams, or null when it cannot be known. */
    public static Double grams(Ingredient ingredient) {
        if (ingredient == null || ingredient.unit == null) {
            return null;
        }
        if (ingredient.grams != null) {
            return ingredient.grams;
        }
        return grams(ingredient.quantity, ingredient.unit, ingredient.description);
    }

    public static Double grams(double quantity, Unit unit, String description) {
        if (unit == Unit.GRAM) {
            return quantity;
        }
        if (unit == Unit.KILOGRAM) {
            return quantity * 1000;
        }

        Double millilitres = MILLILITRES.get(unit);
        Double gramsPerDecilitre = gramsPerDecilitre(description);
        if (millilitres == null || gramsPerDecilitre == null) {
            return null;
        }
        return quantity * millilitres / 100 * gramsPerDecilitre;
    }

    /** The amount in millilitres, or null when it cannot be known. */
    public static Double millilitres(Ingredient ingredient) {
        if (ingredient == null || ingredient.unit == null) {
            return null;
        }
        return millilitres(ingredient.quantity, ingredient.unit, ingredient.description);
    }

    public static Double millilitres(double quantity, Unit unit, String description) {
        Double millilitres = MILLILITRES.get(unit);
        if (millilitres != null) {
            return quantity * millilitres;
        }

        Double gramsPerDecilitre = gramsPerDecilitre(description);
        if (isWeight(unit) && gramsPerDecilitre != null) {
            double grams = unit == Unit.KILOGRAM ? quantity * 1000 : quantity;
            return grams / gramsPerDecilitre * 100;
        }
        return null;
    }
}
