# Recipe file format

Reference for translating real-world recipes into this project's `.recipe` format.
Files live in `recipes/` (subfolders like `bread/`, `mains/`, `sauce/` are allowed and
scanned recursively). A `.recipe` file is **YAML** with three top-level keys:
`metadata`, `ingredients`, `actions`, and a fourth, `translations`, when the recipe is
written in more than one language (see [Languages](#languages)).

Parsing is done in `parser/` (see `Interpreter.java`, `IngredientParser.java`,
`ActionParser.java`). Unknown YAML properties are ignored; **an invalid file fails the
build**, so structure matters.

## File naming

`NameWithoutSpaces_NNNNNN.recipe` — the recipe name with spaces stripped, an underscore,
then a 6-digit number (effectively random/unique). Example: `Chocolatechipcookies_721358.recipe`.

## metadata

```yaml
metadata:
  name: Chocolate chip cookies        # MANDATORY — display title
  images:                             # MANDATORY — needs at least one entry
    - https://example.com/photo.jpg
  description: From https://source... # free text; convention is "From <source url>"
  notes: "Optional extra tip."        # optional; quote if it contains ':' or special chars
  types: [Cookies]                    # category tags, comma-separated inside []
  languages: [sv, en]                 # languages the recipe is written in, main body first
  estimatedPrepTime: 30 min           # free-form string (e.g. "2 h", "1 tim 30 min")
  servings: 20 st                     # free-form string (e.g. "6", "1 glass", "10-12 st")
```

### Mandatory fields (the build FAILS without them)

- **`name`** — identifies the recipe; without it the front-page card and page have no title.
- **`images`** — must contain **at least one entry**. The front-page renderer calls
  `images.get(0)` unconditionally (`Main.map()`), so a missing `images:` key or an empty list
  throws a `NullPointerException` and fails the pipeline. If you have no photo yet, use a
  placeholder: `- empty.png` (a bundled fallback image). A recipe whose first image is
  `empty.png` has no photo: its recipe page leaves the image area out, and the front page
  shows a placeholder tile of the same size so cards and list rows stay aligned. An empty list item (`- ` with no
  value) counts as one entry but renders as a broken card — prefer `empty.png`.
  An entry is either a full web address or a photo kept in this repository: put the file
  in the top-level `images/` folder and refer to it as `images/<file>` (for example
  `- images/citronpaj.jpg`). The build copies that folder into the site. Record where each
  such photo came from in `images/CREDITS.md`.

Everything else is optional. Every value is
stored as-is (strings), so `estimatedPrepTime` and `servings` accept any human text.

**types** are the tags used for filtering on the front page. Give a recipe every tag that
fits, course first: `types: [Main, Stew, Chicken, Italian]`. Write them in English exactly as
below; the front page shows them in the reader's language (the names are in `recipes.js`), and
a tag it does not know is shown as written and becomes its own filter.

| Group | Tags |
|---|---|
| Course | `Main`, `Starter`, `Side`, `Dessert`, `Drink`, `Sauce`, `Bread` |
| Main ingredient | `Chicken`, `Meat`, `Fish` (fish and seafood), `Vegetarian` |
| Kind of dish | `Soup`, `Stew`, `Pie`, `Pasta`, `Baking`, `Cake`, `Cookies`, `Ice Cream`, `Cocktail` |
| Cuisine and occasion | `Swedish`, `Italian`, `Christmas` |

- `Baking` is anything baked from a dough or batter: bread, cakes, cookies and sweet pies.
- `Sauce` also covers marinades and condiments.
- `Vegetarian` is for savoury dishes without meat, fish or their stock; desserts do not need it.
- `Cocktail` is a drink with alcohol.
- Add a new tag when several recipes would share it, and give it a name in both languages
  in `recipes.js`.

## ingredients

A YAML list. **Each line must be `<quantity> <unit> <description>`** and must start with a
number (parsed as a `double` — use a period for decimals, e.g. `0.5`, never a comma; ranges
like `10-12` are NOT valid here — put those in `servings` instead).

```yaml
ingredients:
 - 200 g smör, rumsvarmt
 - 1.5 dl strösocker
 - 4 dl vetemjöl
 - 0.5 tsk salt
 - 1 st ägg          # "st" / "u" = a count of whole items
```

Parsing rule (`IngredientParser`): split on spaces.
- `parts[0]` → quantity (double).
- If there are exactly **two** tokens (`3 lemons`), the unit becomes QUANTITY and the second
  token is the description.
- Otherwise `parts[1]` is looked up as a **unit** (must be a known keyword — see below) and
  the rest of the line is the description.

Because `parts[1]` must resolve to a known unit when there are 3+ tokens, an ingredient like
`2 large eggs` would try to parse `large` as a unit and fail. Use a real unit (`2 st ägg`,
`2 u eggs`) or keep it to two tokens.

### Weights, for cooking with a scale

The recipe page can show every amount in grams ("Show amounts in: Grams"), in the ingredient
list and in the steps, so a cook can put a bowl on a scale and pour. Where the grams come
from, in order:

1. **A weight the recipe states.** Write it in square brackets at the end of the line, in
   `g` or `kg`. Use this for things that are counted, and wherever the table below would be
   wrong for your ingredient:

   ```yaml
   ingredients:
    - 2 st ägg [110 g]
    - 1 st citron, saften [45 g]
    - 1 dl hackade valnötter [50 g]
   ```

2. **The unit itself**, when the line is already in `g` or `kg`.
3. **The ingredient table.** A line in a volume unit (`dl`, `msk`, `tsk`, `cups`, ...) is
   converted with what a decilitre of that ingredient weighs, found by a word in the
   description (flour, sugar, butter, milk, oil, cocoa, oats, salt and many more, in Swedish
   and English). The table is `IngredientWeights.java`; add a word there when an ingredient
   you use often is missing.

A counted ingredient with no stated weight ("1 st lök") cannot be weighed and is shown as
written, dimmed, in the grams view. A translation does not need to repeat a stated weight:
the line at the same position in the main body passes it on.

### Section headings

A line `divider <text>` is a heading inside the ingredient list, for recipes made of
several parts (it is the same keyword as the `divider` action). Everything after it belongs
to that section until the next heading. With headings there is no need to repeat the part
in each description (`, till botten`).

```yaml
ingredients:
 - divider Botten
 - 1.5 dl vetemjöl
 - 50 g smör
 - divider Fyllning
 - 2 st ägg
 - 2 dl socker
```

### Supported units (keyword → meaning)

Volume/weight: `l` litre, `dl` decilitre, `cl` centilitre, `ml` millilitre,
`g` gram, `kg` kilogram, `cups`/`kopp` cups.
Spoons: `tbsp`/`msk`/`klick` tablespoon, `tsp`/`tsk` teaspoon.
Counts & misc: `st`/`u` quantity (whole items), `piece`, `clove`/`cloves`/`klyfta`/`klyftor`,
`can`/`cans`/`burk`, `jar`/`jars`, `packet`/`packets`/`paket`, `pinch`/`pinches`/`krm`,
`dash`/`dashes`/`nypa`/`nypor`, `bottle`/`flaska`.

Both English and Swedish keywords work. Unknown units fail the build.

### Writing rules

- Never use a fraction — `2 1/2 dl` → `2.5 dl`.
- Unquantified items (salt, pepper, garnishes) still need a number and unit:
  `1 st salt och peppar`.
- When the same ingredient appears in several parts, group the parts under section
  headings (`divider Deg` / `divider Fyllning`). Only in a recipe without sections,
  disambiguate in the description: `1 st ägg, till degen` / `4 st ägg, till fyllningen`.
- List ingredients in the order they are used.

## actions

A YAML list of steps. Each line is `<action_type> <content>`. Four action types:

```yaml
actions:
 - divider Make the dough                     # section heading / group label
 - free_text Mix all ingredients. Do not knead.  # a normal instruction step
 - image https://example.com/step.jpg, Optional caption   # inline image (caption after comma)
 - youtube https://www.youtube.com/embed/VIDEO_ID          # embedded video
```

- **free_text** — the workhorse; a plain instruction. Inline HTML is allowed and rendered,
  e.g. `Skär köttet i <b>3 cm</b> tärningar.`
- **divider** — a heading that visually groups the steps under it (e.g. "On the evening" /
  "Bake the bread").
- **image** — `image <url>` optionally followed by `, <caption>`. The URL is everything up to
  the first comma.
- **youtube** — `youtube <embed-url>`. Use the `/embed/` form of the YouTube URL.

The action keyword is case-insensitive and matched by the text before the first space.

### Writing rules

- Keep each step to a single instruction — split multi-action paragraphs into separate
  `free_text` lines.
- Restate quantities inline in each step (`Vispa ihop 4 ägg, 2.5 dl vispgrädde och 1 dl
  mjölk.`) so a step reads on its own.
- Keep the source recipe's wording and language in the main body rather than paraphrasing
  or translating it. The other language goes in `translations` (see below).

## Languages

The site is shown in English or Swedish (the reader chooses under Settings; English is the
default). A recipe declares the languages it is written in with `metadata.languages`. The
first one is the language of the main body; every other one needs a block under
`translations` with the whole recipe in that language.

```yaml
metadata:
  name: Citronpaj
  images:
    - images/citronpaj.jpg
  types: [Dessert, Pie]
  languages: [sv, en]
  servings: 8 bitar

ingredients:
 - divider Botten
 - 1.5 dl vetemjöl
 - 2 st ägg

actions:
 - free_text Blanda 1.5 dl mjöl och 2 ägg.

translations:
  en:
    name: Lemon pie
    servings: 8 slices
    ingredients:
     - divider Base
     - 1.5 dl plain flour
     - 2 u eggs
    actions:
     - free_text Mix 1.5 dl flour and 2 eggs.
```

A translation block takes `name` (mandatory), `description`, `notes`, `servings`,
`estimatedPrepTime`, `ingredients` and `actions`. Photos and `types` are shared and are not
repeated.

### Rules

- **Supported codes:** `sv` and `en`. A recipe without `languages` counts as Swedish only.
- **Declared means written:** a declared language without a `translations` block, or a block
  for an undeclared language, fails the build.
- **Same structure:** a translation has the same ingredient lines and the same steps, in the
  same order, with the same amounts. Steps ticked off while cooking are remembered by
  position, so a different number of steps would tick the wrong ones after a language switch.
- **Units:** keep the amounts and units of the original; do not convert decilitres to cups.
  Write the unit with a keyword of the translation's language (`msk` → `tbsp`, `tsk` → `tsp`,
  `krm` → `pinch`, `nypa` → `dash`, `klyfta` → `clove`, `burk` → `can`, `paket` → `packet`).
  For a plain count use `u` in English: `2 u eggs` is shown as "2 eggs".
- **Pictures and videos:** copy `image` and `youtube` lines unchanged; only a caption is
  translated.
- **Dish names:** translate what the dish is, and keep a proper name in brackets where it
  helps: `Flying Jacob (Flygande Jakob)`.
- **Reader falls back:** where a recipe is not written in the chosen language it is shown in
  its own first language, with the interface still in the chosen one.

## Menus: recipes that go together

Recipes that are served together - a main course with its side and its sauce, the dishes of
a holiday table - are grouped in a menu. A menu is a small file in the `menus` folder, next
to the `recipes` folder, named `<anything>.menu`:

```yaml
name:
  en: Ossobuco dinner
  sv: Ossobucomiddag
description:
  en: Braised veal shank on saffron risotto, with gremolata on top.
  sv: Långkokt kalvlägg på saffransrisotto, toppad med gremolata.
recipes:
  - Ossobucoallamilanese_685318
  - Saffransrisotto_581973
  - Gremolata_608566
```

- **name** is required; **description** is optional. Each is given per language, or as one
  plain text used for both.
- **recipes** lists at least two recipes by file name, with or without `.recipe`, in the
  order they should be shown (main dish first reads best).
- A recipe may be in several menus.
- The build fails if a menu names a recipe file that does not exist.

The front page shows the menus under "Menus", and each recipe in a menu links to the others
right under its header.

## Minimal template

```yaml
metadata:
  name: Recipe Name
  images:
    - https://example.com/photo.jpg
  description: From https://original-source
  types: [Main]
  estimatedPrepTime: 30 min
  servings: 4

ingredients:
 - 500 g flour
 - 1 tsp salt
 - 3 dl water

actions:
 - divider Prep
 - free_text Do the first thing.
 - free_text Do the next thing.
```
