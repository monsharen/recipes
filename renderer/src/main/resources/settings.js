/*
 * The menu at the top right of every page, and the Settings dialog it opens. Loaded by both
 * index.html and the recipe pages, and builds its own markup inside #siteMenu.
 *
 * Settings holds the language. The choice is stored under "recipeLang" and announced with a
 * "recipelangchange" event on window; each page decides what to do with it.
 */
(function () {
  var mount = document.getElementById('siteMenu');
  if (!mount) return;

  var LANG_KEY = 'recipeLang';

  var LANGUAGES = [
    { code: 'en', name: 'English', flag: '<svg viewBox="0 0 60 40" aria-hidden="true" focusable="false"><rect width="60" height="40" fill="#012169"/><path d="M0 0l60 40M60 0L0 40" stroke="#fff" stroke-width="8"/><path d="M0 0l60 40M60 0L0 40" stroke="#C8102E" stroke-width="3"/><path d="M30 0v40M0 20h60" stroke="#fff" stroke-width="13"/><path d="M30 0v40M0 20h60" stroke="#C8102E" stroke-width="7"/></svg>' },
    { code: 'sv', name: 'Svenska', flag: '<svg viewBox="0 0 60 40" aria-hidden="true" focusable="false"><rect width="60" height="40" fill="#006AA7"/><path d="M20 0v40M0 20h60" stroke="#FECC02" stroke-width="8"/></svg>' }
  ];

  var STRINGS = {
    en: { menu: 'Menu', settings: 'Settings', language: 'Language', done: 'Done' },
    sv: { menu: 'Meny', settings: 'Inställningar', language: 'Språk', done: 'Klar' }
  };

  function readLang() {
    try {
      var stored = localStorage.getItem(LANG_KEY);
      for (var i = 0; i < LANGUAGES.length; i++) {
        if (LANGUAGES[i].code === stored) return stored;
      }
    } catch (e) { /* storage unavailable, keep the default */ }
    return 'en';
  }

  var lang = readLang();

  function t(key) {
    return (STRINGS[lang] || STRINGS.en)[key];
  }

  mount.innerHTML =
    '<button type="button" class="menu-btn" aria-haspopup="menu" aria-expanded="false">' +
      '<svg viewBox="0 0 24 24" aria-hidden="true" focusable="false"><circle cx="5" cy="12" r="1.9"/><circle cx="12" cy="12" r="1.9"/><circle cx="19" cy="12" r="1.9"/></svg>' +
    '</button>' +
    '<div class="menu-list" role="menu" hidden>' +
      '<button type="button" class="menu-item" role="menuitem" data-action="settings">' +
        '<svg viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M4 7h8M18 7h2M4 12h2M12 12h8M4 17h10M20 17h0"/><circle cx="15" cy="7" r="2.4"/><circle cx="9" cy="12" r="2.4"/><circle cx="17" cy="17" r="2.4"/></svg>' +
        '<span data-text="settings"></span>' +
      '</button>' +
    '</div>' +
    '<dialog class="settings-dialog" aria-labelledby="settingsTitle">' +
      '<div class="settings-head">' +
        '<h2 id="settingsTitle" data-text="settings"></h2>' +
        '<button type="button" class="text-btn" data-action="close" data-text="done"></button>' +
      '</div>' +
      '<h3 class="settings-label" id="settingsLanguage" data-text="language"></h3>' +
      '<div class="settings-group" role="radiogroup" aria-labelledby="settingsLanguage">' +
        LANGUAGES.map(function (language) {
          return '<button type="button" class="settings-option" role="radio" data-lang="' + language.code + '">' +
            '<span class="settings-flag">' + language.flag + '</span>' +
            '<span class="settings-option-name" lang="' + language.code + '">' + language.name + '</span>' +
            '<svg class="settings-check" viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="m5 12.5 4.5 4.5L19 7.5"/></svg>' +
          '</button>';
        }).join('') +
      '</div>' +
    '</dialog>';

  var button = mount.querySelector('.menu-btn');
  var list = mount.querySelector('.menu-list');
  var dialog = mount.querySelector('.settings-dialog');
  var options = Array.prototype.slice.call(mount.querySelectorAll('.settings-option'));

  function paint() {
    button.setAttribute('aria-label', t('menu'));
    button.setAttribute('title', t('menu'));
    Array.prototype.forEach.call(mount.querySelectorAll('[data-text]'), function (el) {
      el.textContent = t(el.getAttribute('data-text'));
    });
    options.forEach(function (option) {
      var chosen = option.getAttribute('data-lang') === lang;
      option.classList.toggle('active', chosen);
      option.setAttribute('aria-checked', chosen ? 'true' : 'false');
    });
  }

  function openMenu() {
    list.hidden = false;
    button.setAttribute('aria-expanded', 'true');
    var first = list.querySelector('.menu-item');
    if (first) first.focus();
  }

  function closeMenu(returnFocus) {
    if (list.hidden) return;
    list.hidden = true;
    button.setAttribute('aria-expanded', 'false');
    if (returnFocus) button.focus();
  }

  function openSettings() {
    closeMenu(false);
    if (typeof dialog.showModal === 'function') {
      dialog.showModal();
    } else {
      // Browsers without <dialog>: show it in place rather than not at all.
      dialog.setAttribute('open', '');
    }
  }

  function closeSettings() {
    if (typeof dialog.close === 'function') {
      dialog.close();
    } else {
      dialog.removeAttribute('open');
    }
    button.focus();
  }

  function setLang(code) {
    if (code === lang) return;
    lang = code;
    try {
      localStorage.setItem(LANG_KEY, code);
    } catch (e) { /* storage unavailable, the choice lasts for this page only */ }
    paint();

    var event;
    try {
      event = new CustomEvent('recipelangchange', { detail: code });
    } catch (e) {
      event = document.createEvent('CustomEvent');
      event.initCustomEvent('recipelangchange', false, false, code);
    }
    window.dispatchEvent(event);
  }

  button.addEventListener('click', function () {
    if (list.hidden) {
      openMenu();
    } else {
      closeMenu(true);
    }
  });

  list.addEventListener('click', function (event) {
    var item = event.target.closest ? event.target.closest('.menu-item') : null;
    if (item && item.getAttribute('data-action') === 'settings') openSettings();
  });

  // A click anywhere else, or Escape, closes the menu.
  document.addEventListener('click', function (event) {
    if (!mount.contains(event.target)) closeMenu(false);
  });

  document.addEventListener('keydown', function (event) {
    if (event.key === 'Escape') closeMenu(true);
  });

  dialog.addEventListener('click', function (event) {
    // A click on the backdrop lands on the dialog element itself.
    if (event.target === dialog) {
      closeSettings();
      return;
    }
    var target = event.target.closest ? event.target : null;
    if (!target) return;
    if (target.closest('[data-action="close"]')) {
      closeSettings();
      return;
    }
    var option = target.closest('.settings-option');
    if (option) setLang(option.getAttribute('data-lang'));
  });

  paint();
})();
