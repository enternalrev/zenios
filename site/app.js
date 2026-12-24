/* Zenios — landing page interactions (no dependencies) */
(function () {
  'use strict';

  var $ = function (sel, root) { return (root || document).querySelector(sel); };
  var $$ = function (sel, root) { return Array.prototype.slice.call((root || document).querySelectorAll(sel)); };

  /* ---------------- Nav scroll state ---------------- */
  var nav = $('#nav');
  function onScroll() {
    if (nav) nav.classList.toggle('is-scrolled', window.scrollY > 24);
  }
  window.addEventListener('scroll', onScroll, { passive: true });
  onScroll();

  /* ---------------- Reveal on scroll ---------------- */
  var revealEls = $$('.reveal');
  if ('IntersectionObserver' in window && !window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    var io = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (entry.isIntersecting) {
          entry.target.classList.add('is-in');
          io.unobserve(entry.target);
        }
      });
    }, { threshold: 0.1, rootMargin: '0px 0px -30px 0px' });
    revealEls.forEach(function (el, i) {
      el.style.transitionDelay = Math.min(i % 3, 2) * 60 + 'ms';
      io.observe(el);
    });
  } else {
    revealEls.forEach(function (el) { el.classList.add('is-in'); });
  }

  /* ---------------- Phone screen switcher ---------------- */
  var phone = $('#phone');
  var tabs = $$('.tab');
  var screens = $$('.screen', phone);
  function showScreen(name, autoplay) {
    if (!phone) return;
    phone.setAttribute('data-screen', name);
    screens.forEach(function (s) { s.classList.toggle('is-active', s.getAttribute('data-screen') === name); });
    tabs.forEach(function (t) {
      var on = t.getAttribute('data-screen') === name;
      t.classList.toggle('is-active', on);
      t.setAttribute('aria-selected', on ? 'true' : 'false');
    });
    if (autoplay) {
      restartAutoplay();
    }
  }
  tabs.forEach(function (t) {
    t.addEventListener('click', function () {
      clearInterval(autoplayTimer);
      showScreen(t.getAttribute('data-screen'));
      userPicked = true;
    });
  });

  var order = ['home', 'library', 'zen'];
  var idx = 0;
  var autoplayTimer = null;
  var userPicked = false;
  var visible = true;
  function restartAutoplay() {
    clearInterval(autoplayTimer);
    if (userPicked || !visible) return;
    autoplayTimer = setInterval(function () {
      if (!visible || userPicked) return;
      idx = (idx + 1) % order.length;
      showScreen(order[idx]);
    }, 4600);
  }
  if (phone && 'IntersectionObserver' in window) {
    new IntersectionObserver(function (entries) {
      visible = entries[0].isIntersecting;
      if (visible) restartAutoplay(); else clearInterval(autoplayTimer);
    }, { threshold: 0.25 }).observe(phone);
  } else {
    restartAutoplay();
  }

  /* ---------------- Volume rocker demo ---------------- */
  var LONG_PRESS = 420;
  var ACTIONS = {
    library: {
      title: 'App Library',
      desc: 'Opens your full app drawer with smart folders and an A–Z index.',
      body: 'The App Library sheet slides up over Home with every app sorted into Smart folders or a crisp A–Z list with an alphabet rail.'
    },
    zen: {
      title: 'Zen Center',
      desc: 'A glassy sheet with the controls you reach for most.',
      body: 'Zen Center gives you Ring / Silent, flashlight, Wi-Fi and Bluetooth tiles, plus sliders for brightness and media volume.'
    },
    search: {
      title: 'Zen Search',
      desc: 'A full-screen command palette for apps and quick actions.',
      body: 'Start typing to filter your apps by name, package or category. Results appear instantly — no web call, no suggestions from a server.'
    },
    ring: {
      title: function (silent) { return silent ? 'Ring' : 'Silent'; },
      desc: function (silent) { return silent ? 'Sound back on — ringer set to Ring mode.' : 'Ringer flipped to Silent — no ring, no buzz.'; },
      body: function (silent) {
        return silent
          ? 'One hold and your phone rings again. Zenios flips the ringer through the system Notification Policy access you grant once in Settings.'
          : 'One hold and notifications stop ringing. The tile in Zen Center shows the current mode, and you can flip it back the same way.';
      }
    }
  };
  var silent = false;
  var out = $('#rockerOut');
  var outKicker = $('#rockerKicker');
  var outTitle = $('#rockerTitle');
  var outDesc = $('#rockerDesc');
  var outIc = out ? $('.ro-ic use', out) : null;
  var outTimer = null;

  function fill(action, mode, keyLabel) {
    var a = ACTIONS[action];
    if (!a || !out) return;
    var title = typeof a.title === 'function' ? a.title(silent) : a.title;
    var desc = typeof a.desc === 'function' ? a.desc(silent) : a.desc;
    var body = typeof a.body === 'function' ? a.body(silent) : a.body;
    outKicker.textContent = (mode === 'long' ? 'Hold · ' : 'Tap · ') + keyLabel;
    outTitle.textContent = title;
    outDesc.textContent = body;
    if (outIc) outIc.setAttribute('href', '#i-' + (action === 'ring' ? 'bell' : action));
    out.classList.add('is-firing');
    clearTimeout(outTimer);
    outTimer = setTimeout(function () { out.classList.remove('is-firing'); }, 900);
  }

  function bindRocker(btn, shortAction, longAction, keyLabel) {
    if (!btn) return;
    var downAt = 0;
    var longFired = false;
    var holdTimer = null;

    function reset() {
      clearTimeout(holdTimer);
      btn.classList.remove('is-down', 'is-long');
    }
    function fire(kind) {
      if (kind === 'long') {
        if (longAction === 'ring') silent = !silent;
        fill(longAction, 'long', keyLabel + ' held 0.4 s');
      } else {
        fill(shortAction, 'short', keyLabel);
      }
    }

    btn.addEventListener('pointerdown', function (e) {
      if (e.button !== undefined && e.button !== 0) return;
      if (e.pointerType === 'mouse' && e.button !== 0) return;
      e.preventDefault();
      try { btn.setPointerCapture(e.pointerId); } catch (err) {}
      downAt = Date.now();
      longFired = false;
      btn.classList.add('is-down');
      holdTimer = setTimeout(function () {
        longFired = true;
        btn.classList.add('is-long');
        fire('long');
      }, LONG_PRESS);
    });

    function release(e) {
      if (!downAt) return;
      var held = Date.now() - downAt;
      downAt = 0;
      var wasLong = longFired;
      reset();
      if (wasLong) return;
      if (held < LONG_PRESS) fire('short');
    }
    btn.addEventListener('pointerup', release);
    btn.addEventListener('pointercancel', function () { downAt = 0; reset(); });
    btn.addEventListener('lostpointercapture', function () { if (downAt) { downAt = 0; reset(); } });
    btn.addEventListener('keydown', function (e) {
      if ((e.key === ' ' || e.key === 'Enter') && !e.repeat) {
        e.preventDefault();
        btn.classList.add('is-down');
        if (downAt) return;
        downAt = Date.now();
        longFired = false;
        holdTimer = setTimeout(function () { longFired = true; btn.classList.add('is-long'); fire('long'); }, LONG_PRESS);
      }
    });
    btn.addEventListener('keyup', function (e) {
      if (e.key === ' ' || e.key === 'Enter') {
        e.preventDefault();
        var held = Date.now() - downAt;
        var wasLong = longFired;
        downAt = 0;
        reset();
        if (!wasLong && held < LONG_PRESS) fire('short');
      }
    });
    btn.addEventListener('contextmenu', function (e) { e.preventDefault(); });
  }

  bindRocker($('#volUp'), 'library', 'search', 'Volume Up');
  bindRocker($('#volDown'), 'zen', 'ring', 'Volume Down');

  /* ---------------- Current year ---------------- */
  $$('[data-year]').forEach(function (el) { el.textContent = new Date().getFullYear(); });
})();
