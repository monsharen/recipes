// Remembered card/list preference (defaults to card view).
function readView() {
  try {
    return localStorage.getItem('recipeView') === 'list' ? 'list' : 'card';
  } catch (e) {
    return 'card';
  }
}

// Remembered sort preference (defaults to latest).
function readSort() {
  try {
    const stored = localStorage.getItem('recipeSort');
    return (stored === 'alphabetical' || stored === 'favorites') ? stored : 'latest';
  } catch (e) {
    return 'latest';
  }
}

// Favorited recipes are stored as a list of recipe urls, shared with the
// recipe pages (which write the same key when their star is toggled).
const FAVORITES_KEY = 'recipeFavorites';

function readFavorites() {
  try {
    const stored = JSON.parse(localStorage.getItem(FAVORITES_KEY));
    return Array.isArray(stored) ? stored.filter(url => typeof url === 'string') : [];
  } catch (e) {
    return [];
  }
}

// Remembered "only favorites" filter, like the view and sort preferences. Never
// restored while nothing is starred, so the list can't come back mysteriously empty.
function readFavoritesOnly(favorites) {
  try {
    return favorites.length > 0 && localStorage.getItem('recipeFavoritesOnly') === 'true';
  } catch (e) {
    return false;
  }
}

// The search text and ticked categories last for the browser session, so they are
// still there when coming back from a recipe, but a fresh visit starts unfiltered.
function readSession(key, fallback) {
  try {
    const stored = JSON.parse(sessionStorage.getItem(key));
    return stored === null || stored === undefined ? fallback : stored;
  } catch (e) {
    return fallback;
  }
}

function writeSession(key, value) {
  try {
    sessionStorage.setItem(key, JSON.stringify(value));
  } catch (e) { /* storage unavailable, ignore */ }
}

// The interface is in English unless the reader picks Swedish; the choice is shared
// with the recipe pages, which read the same key.
const LANG_KEY = 'recipeLang';
const LANGUAGES = ['en', 'sv'];

function readLang() {
  try {
    const stored = localStorage.getItem(LANG_KEY);
    return LANGUAGES.indexOf(stored) !== -1 ? stored : 'en';
  } catch (e) {
    return 'en';
  }
}

const STRINGS = {
  en: {
    title: 'Recipes', menus: 'Menus', show: 'Show', search: 'Search recipes or categories', searchMenus: 'Search menus',
    menuCount: (shown, total) => shown === total ? (total === 1 ? '1 menu' : total + ' menus') : shown + ' of ' + total + ' menus',
    noMenus: term => term ? 'No menus match "' + term + '".' : 'There are no menus yet.', filters: 'Filters', favorites: 'Favourites',
    sorting: 'Sort order', sortLatest: 'Latest first', sortAlphabetical: 'A–Z', sortFavorites: 'Favourites first',
    view: 'View', cardView: 'Card view', listView: 'List view', clearFilters: 'Clear filters',
    favoriteAdd: 'Save as favourite', favoriteRemove: 'Remove from favourites',
    favoriteAddNamed: name => 'Save ' + name + ' as favourite',
    favoriteRemoveNamed: name => 'Remove ' + name + ' from favourites',
    count: (shown, total) => shown === total ? total + ' recipes' : shown + ' of ' + total + ' recipes',
    noFavorites: 'You have no favourites yet. Press the star on a recipe to save it.',
    noMatchFor: term => 'No recipes match "' + term + '".',
    noMatch: 'No recipes match the filters.'
  },
  sv: {
    title: 'Recept', menus: 'Menyer', show: 'Visa', search: 'Sök recept eller kategori', searchMenus: 'Sök menyer',
    menuCount: (shown, total) => shown === total ? (total === 1 ? '1 meny' : total + ' menyer') : shown + ' av ' + total + ' menyer',
    noMenus: term => term ? 'Inga menyer matchar "' + term + '".' : 'Det finns inga menyer än.', filters: 'Filter', favorites: 'Favoriter',
    sorting: 'Sortering', sortLatest: 'Senaste först', sortAlphabetical: 'A–Ö', sortFavorites: 'Favoriter först',
    view: 'Vy', cardView: 'Kortvy', listView: 'Listvy', clearFilters: 'Rensa filter',
    favoriteAdd: 'Spara som favorit', favoriteRemove: 'Ta bort från favoriter',
    favoriteAddNamed: name => 'Spara ' + name + ' som favorit',
    favoriteRemoveNamed: name => 'Ta bort ' + name + ' från favoriter',
    count: (shown, total) => shown === total ? total + ' recept' : shown + ' av ' + total + ' recept',
    noFavorites: 'Du har inga favoriter än. Tryck på stjärnan på ett recept för att spara det.',
    noMatchFor: term => 'Inga recept matchar "' + term + '".',
    noMatch: 'Inga recept matchar filtren.'
  }
};

// Recipe files tag their category with these English words; each has a name per language.
const TYPE_LABELS = {
  // Course
  'main': { en: 'Main', sv: 'Huvudrätt' }, 'starter': { en: 'Starter', sv: 'Förrätt' },
  'side': { en: 'Side', sv: 'Tillbehör' }, 'dessert': { en: 'Dessert', sv: 'Efterrätt' },
  'drink': { en: 'Drink', sv: 'Dryck' }, 'sauce': { en: 'Sauce', sv: 'Sås' }, 'bread': { en: 'Bread', sv: 'Bröd' },
  // Main ingredient
  'chicken': { en: 'Chicken', sv: 'Kyckling' }, 'meat': { en: 'Meat', sv: 'Kött' },
  'fish': { en: 'Fish & seafood', sv: 'Fisk & skaldjur' }, 'vegetarian': { en: 'Vegetarian', sv: 'Vegetariskt' },
  // Kind of dish
  'soup': { en: 'Soup', sv: 'Soppa' }, 'stew': { en: 'Stew', sv: 'Gryta' }, 'pie': { en: 'Pie', sv: 'Paj' },
  'pasta': { en: 'Pasta', sv: 'Pasta' }, 'baking': { en: 'Baking', sv: 'Bakning' },
  'cake': { en: 'Cake', sv: 'Tårta & kaka' }, 'cookies': { en: 'Cookies', sv: 'Småkakor' },
  'ice cream': { en: 'Ice cream', sv: 'Glass' }, 'cocktail': { en: 'Cocktail', sv: 'Cocktail' },
  // Cuisine and occasion
  'swedish': { en: 'Swedish', sv: 'Svenskt' }, 'italian': { en: 'Italian', sv: 'Italienskt' },
  'christmas': { en: 'Christmas', sv: 'Jul' }
};

// The filters are shown in this order, by group, rather than jumbled by how common they are.
const TYPE_ORDER = Object.keys(TYPE_LABELS);

function typeLabel(type, lang) {
  const labels = TYPE_LABELS[String(type).toLowerCase()];
  return labels ? (labels[lang] || labels.en) : type;
}

const URL_PATTERN = /https?:\/\/[^\s<>"]+/gi;

// A web address shortened to its site name ("recepten.se").
function siteName(url) {
  try {
    return new URL(url).hostname.replace(/^www\./i, '');
  } catch (e) {
    return url;
  }
}

// Recipes or menus: the front page remembers which was showing.
function readSection(hasMenus) {
  try {
    return hasMenus && localStorage.getItem('recipeSection') === 'menus' ? 'menus' : 'recipes';
  } catch (e) {
    return 'recipes';
  }
}

// GitLab Pages serves everything with "Cache-Control: max-age=600" and custom
// headers can't be set on gitlab.com, so iOS Safari happily shows a stale list
// long after a rebuild. Bypass the HTTP cache for the data files: 'no-store'
// skips the cache entirely, and the cache-buster keeps intermediaries honest.
function fetchFresh(url) {
  return fetch(url + '?t=' + Date.now(), { cache: 'no-store' });
}

// Load recipe data (and optional git-based dates) then start the front-page app.
Promise.all([
  fetchFresh('./recipes.json').then(response => {
    if (!response.ok) {
      throw new Error('Network response was not ok');
    }
    return response.json();
  }),
  // dates.json is generated at build time (url -> last commit date). Optional.
  fetchFresh('./dates.json').then(response => (response.ok ? response.json() : {})).catch(() => ({})),
  // menus.json lists the recipes that are served together. Optional: without it there
  // is simply no Menus view.
  fetchFresh('./menus.json').then(response => (response.ok ? response.json() : [])).catch(() => [])
])
  .then(([recipes, dates, menus]) => {
    // Recipes get renamed and deleted, which would leave favorites pointing at pages
    // that no longer exist and a count that never matches the list. recipes.json is the
    // source of truth, so drop anything missing from it.
    const known = recipes.map(recipe => recipe.url);
    const stored = readFavorites();
    const favorites = stored.filter(url => known.indexOf(url) !== -1);

    if (favorites.length !== stored.length) {
      try {
        localStorage.setItem(FAVORITES_KEY, JSON.stringify(favorites));
      } catch (e) { /* storage unavailable, ignore */ }
    }

    const app = new Vue({
      el: '#recipeList',
      data: {
        lang: readLang(),
        search: String(readSession('recipeSearch', '')),
        checkedRecipeTypes: [],
        recipes: recipes,
        dates: dates,
        menus: Array.isArray(menus) ? menus : [],
        section: readSection(Array.isArray(menus) && menus.length > 0),
        sortBy: readSort(),
        viewMode: readView(),
        favorites: favorites,
        favoritesOnly: readFavoritesOnly(favorites),
      },
      methods: {
        typeLabel(type) {
          return typeLabel(type, this.lang);
        },
        // A text of the recipe ("name", "description", ...) in the chosen language, or in
        // the recipe's own first language when it is not written in the chosen one.
        text(recipe, field) {
          const translation = recipe.translations && recipe.translations[this.lang];
          if (translation) {
            return translation[field] || '';
          }
          return recipe[field] || '';
        },
        // The language that text is actually in, so long words hyphenate by the right rules.
        textLang(recipe) {
          if (recipe.translations && recipe.translations[this.lang]) {
            return this.lang;
          }
          return (recipe.languages && recipe.languages[0]) || 'sv';
        },
        favoriteLabel(recipe) {
          const name = this.text(recipe, 'name');
          return this.isFavorite(recipe) ? this.t.favoriteRemoveNamed(name) : this.t.favoriteAddNamed(name);
        },
        // "30 min · 4 portioner" - whichever of the two the recipe states.
        metaLine(recipe) {
          return [this.text(recipe, 'estimatedPrepTime'), this.text(recipe, 'servings')]
            .filter(value => value !== null && value !== undefined && String(value).trim() !== '')
            .join(' · ');
        },
        // The card shows the description only when it says something about the dish. A
        // description that is just the source link adds nothing on the front page.
        cardDescription(recipe) {
          const description = this.text(recipe, 'description').trim();
          // A bare "From" / "Från" is the description convention left without its source.
          if (description === '' || /^(from|från)[\s:]*$/i.test(description)) {
            return '';
          }
          return description
            // Drop a leading "From <address>" sentence...
            .replace(/^(from|från)\s+https?:\/\/\S+(\s+|$)/i, '')
            // ...and shorten any other address to its site name.
            .replace(URL_PATTERN, url => {
              const trailing = (url.match(/[.,;:!?)]+$/) || [''])[0];
              return siteName(url.slice(0, url.length - trailing.length)) + trailing;
            })
            .trim();
        },
        clearFilters() {
          this.search = '';
          this.checkedRecipeTypes = [];
          if (this.favoritesOnly) {
            this.toggleFavoritesOnly();
          }
        },
        setSection(section) {
          this.section = section;
          try {
            localStorage.setItem('recipeSection', section);
          } catch (e) { /* storage unavailable, ignore */ }
        },
        // A menu's name or description in the chosen language, or in whichever it has.
        menuText(menu, field) {
          const texts = menu[field] || {};
          return texts[this.lang] || texts.en || texts.sv || '';
        },
        // The recipes of a menu, in the order the menu lists them.
        menuRecipes(menu) {
          return (menu.recipes || [])
            .map(url => this.recipes.filter(recipe => recipe.url === url)[0])
            .filter(recipe => recipe);
        },
        setView(mode) {
          this.viewMode = mode;
          try {
            localStorage.setItem('recipeView', mode);
          } catch (e) { /* storage unavailable, ignore */ }
        },
        setSort(mode) {
          this.sortBy = mode;
          try {
            localStorage.setItem('recipeSort', mode);
          } catch (e) { /* storage unavailable, ignore */ }
        },
        // Recipes without a photo use the bundled empty.png placeholder; the front page
        // then shows a placeholder tile of the same size instead.
        hasImage(recipe) {
          const image = (recipe.image || '').trim();
          return image !== '' && image !== 'empty.png';
        },
        isFavorite(recipe) {
          return this.favorites.indexOf(recipe.url) !== -1;
        },
        toggleFavorite(recipe) {
          const index = this.favorites.indexOf(recipe.url);
          if (index === -1) {
            this.favorites.push(recipe.url);
          } else {
            this.favorites.splice(index, 1);
          }
          try {
            localStorage.setItem(FAVORITES_KEY, JSON.stringify(this.favorites));
          } catch (e) { /* storage unavailable, ignore */ }
        },
        toggleFavoritesOnly() {
          this.favoritesOnly = !this.favoritesOnly;
          try {
            localStorage.setItem('recipeFavoritesOnly', this.favoritesOnly ? 'true' : 'false');
          } catch (e) { /* storage unavailable, ignore */ }
        }
      },
      watch: {
        lang: {
          immediate: true,
          handler(value) {
            const title = (STRINGS[value] || STRINGS.en).title;
            document.documentElement.lang = value;
            document.title = title;
            // The banner sits outside this app, so its title is set by hand.
            const heading = document.getElementById('siteTitle');
            if (heading) heading.textContent = title;
          }
        },
        search(value) {
          writeSession('recipeSearch', value);
        },
        checkedRecipeTypes(value) {
          writeSession('recipeTypes', value);
        }
      },
      computed: {
        hasFilters() {
          return this.search.trim() !== '' || this.checkedRecipeTypes.length > 0 || this.favoritesOnly;
        },

        t() {
          return STRINGS[this.lang] || STRINGS.en;
        },

        countLabel() {
          if (this.section === 'menus') {
            return this.t.menuCount(this.filteredMenus.length, this.menus.length);
          }
          return this.t.count(this.filteredRecipes.length, this.recipes.length);
        },

        // Menus whose name, or one of whose recipes, matches the search in any language.
        filteredMenus() {
          const term = this.search.trim().toLowerCase();
          if (term === '') {
            return this.menus;
          }

          const names = recipe => [recipe.name].concat(Object.keys(recipe.translations || {}).map(lang => recipe.translations[lang].name));
          return this.menus.filter(menu => {
            const texts = Object.keys(menu.name || {}).map(lang => menu.name[lang])
              .concat(this.menuRecipes(menu).reduce((all, recipe) => all.concat(names(recipe)), []));
            return texts.some(text => (text || '').toLowerCase().indexOf(term) > -1);
          });
        },

        emptyMessage() {
          if (this.favoritesOnly && this.favorites.length === 0) {
            return this.t.noFavorites;
          }
          return this.search.trim() !== '' ? this.t.noMatchFor(this.search.trim()) : this.t.noMatch;
        },

        filteredRecipes() {
          const filtered = this.recipes.filter(recipe => {
            return this.checkedRecipeTypes.every(type => {
              let match = recipe?.types?.includes(type);
              return match;
            });
          }).filter(recipe => {
            let searchTerm = this.search.trim().toLowerCase();

            if (searchTerm.length === 0) {
              return true;
            }

            // Check recipe types against search term
            for (let i = 0; i < recipe?.types?.length; i++) {
              let type = recipe.types[i].toLowerCase();
              // A category matches under its tag or its name in either language.
              let match = type.indexOf(searchTerm) > -1
                || LANGUAGES.some(lang => typeLabel(type, lang).toLowerCase().indexOf(searchTerm) > -1);
              if (match) {
                return true;
              }
            }

            // Check the recipe name, in every language it has one
            const names = [recipe.name].concat(Object.keys(recipe.translations || {}).map(lang => recipe.translations[lang].name));
            return names.some(name => (name || '').toLowerCase().indexOf(searchTerm) > -1);
          }).filter(recipe => {
            return !this.favoritesOnly || this.isFavorite(recipe);
          });

          const dates = this.dates;
          const sorted = filtered.slice();
          // Names sort as shown, by the alphabet of the chosen language (å, ä, ö last in Swedish).
          const byName = (a, b) => this.text(a, 'name').localeCompare(this.text(b, 'name'), this.lang);

          // 'latest' — newest last-commit date first; undated recipes go last.
          const byLatest = (a, b) => {
            const da = dates[a.url] || '';
            const db = dates[b.url] || '';
            if (da === db) {
              return byName(a, b);
            }
            return db.localeCompare(da);
          };

          if (this.sortBy === 'alphabetical') {
            sorted.sort(byName);
          } else if (this.sortBy === 'favorites') {
            // Favorites float to the top, everything else keeps the latest order.
            sorted.sort((a, b) => {
              const fa = this.isFavorite(a) ? 0 : 1;
              const fb = this.isFavorite(b) ? 0 : 1;
              if (fa !== fb) {
                return fa - fb;
              }
              return byLatest(a, b);
            });
          } else {
            sorted.sort(byLatest);
          }

          return sorted;
        },

        recipeTypes() {
          // In the order of the list above: courses, main ingredients, kinds of dish, cuisines.
          // A tag the list does not know comes last, most used first.
          const counts = {};
          this.recipes.forEach(recipe => {
            recipe.types?.forEach(type => {
              counts[type] = (counts[type] || 0) + 1;
            });
          });

          const rank = type => {
            const index = TYPE_ORDER.indexOf(String(type).toLowerCase());
            return index === -1 ? TYPE_ORDER.length : index;
          };

          return Object.keys(counts).sort((a, b) => {
            if (rank(a) !== rank(b)) {
              return rank(a) - rank(b);
            }
            if (counts[a] !== counts[b]) {
              return counts[b] - counts[a];
            }
            return typeLabel(a, this.lang).localeCompare(typeLabel(b, this.lang), this.lang);
          });
        }
      }
    });

    const storedTypes = readSession('recipeTypes', []);
    if (Array.isArray(storedTypes)) {
      app.checkedRecipeTypes = storedTypes.filter(type => app.recipeTypes.indexOf(type) !== -1);
    }

    // The language is chosen under Settings in the menu (settings.js).
    window.addEventListener('recipelangchange', event => {
      app.lang = LANGUAGES.indexOf(event.detail) !== -1 ? event.detail : 'en';
    });

    // Stars can be toggled outside this page: on a recipe page the user came back
    // from (browsers restore the front page from memory rather than reloading it),
    // or in another tab. Re-read the stored list instead of trusting the copy in
    // memory, so the stars are never out of date.
    function syncFavorites() {
      app.favorites = readFavorites().filter(url => known.indexOf(url) !== -1);
    }

    window.addEventListener('pageshow', event => {
      if (event.persisted) {
        syncFavorites();
      }
    });

    window.addEventListener('storage', event => {
      if (event.key === FAVORITES_KEY) {
        syncFavorites();
      }
    });
  })
  .catch(error => {
    console.error('Error fetching recipes:', error);
  });
