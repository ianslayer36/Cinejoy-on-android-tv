(function () {
  if (window.__tv) return;
  var top_ = window === window.top, last = null;
  var MENUS = '[role=menu],[role=listbox],[role=dialog],.vjs-menu-button-popup .vjs-menu,' +
    '.jw-settings-menu,.plyr__menu__container,.art-settings,.vds-menu-items,' +
    '[class*=settings-menu],[class*=subtitle-menu],[class*=subtitles-menu],[class*=caption-menu]';
  var ITEMS = 'a[href],button,input,select,textarea,summary,[role=button],[role^=menuitem],' +
    '[role=option],[role=radio],[role=tab],[tabindex],[onclick],[class*=cursor-pointer],' +
    '.vjs-menu-item,.jw-settings-content-item,.art-setting-item';
  var DIR = { ArrowLeft: [-1, 0], ArrowRight: [1, 0], ArrowUp: [0, -1], ArrowDown: [0, 1] };

  function visible(el) {
    var r = el.getBoundingClientRect();
    if (r.width < 4 || r.height < 4 || el.disabled) return false;
    for (var n = el; n && n.nodeType === 1; n = n.parentElement) {
      var s = getComputedStyle(n);
      if (s.display === 'none' || s.opacity === '0' || n.getAttribute('aria-hidden') === 'true') return false;
      if (n === el && s.visibility === 'hidden') return false;
    }
    return true;
  }
  function menu() {
    var all = document.querySelectorAll(MENUS);
    for (var i = all.length - 1; i >= 0; i--)
      if (visible(all[i]) && items(all[i]).length) return all[i];
    return null;
  }
  function items(scope) {
    var found = scope.querySelectorAll(scope === document ? ITEMS : ITEMS + ',li');
    return Array.prototype.filter.call(found, function (el) {
      if (el.tagName !== 'INPUT' && el.getAttribute('tabindex') === '-1' && !el.dataset.tv && scope === document) return false;
      // Skip wrappers that only hold other choices.
      if (el.tagName === 'LI' && el.querySelector(ITEMS)) return false;
      return visible(el);
    });
  }
  function bigFrames() {
    return Array.prototype.filter.call(document.querySelectorAll('iframe'), function (f) {
      var r = f.getBoundingClientRect();
      return r.width > innerWidth * 0.4 && r.height > innerHeight * 0.4 && visible(f);
    });
  }
  function playing() {
    var v = document.querySelector('video');
    if (!v) return null;
    var r = v.getBoundingClientRect();
    return r.width > innerWidth * 0.6 && r.height > innerHeight * 0.5 ? v : null;
  }
  function focus(el) {
    if (!el.matches('a[href],button,input,select,textarea,iframe,[tabindex]')) {
      el.setAttribute('tabindex', '-1'); el.dataset.tv = '1';
    }
    el.focus({ preventScroll: true });
    if (el.tagName !== 'IFRAME') el.scrollIntoView({ block: 'nearest', inline: 'nearest' });
    last = el.getBoundingClientRect();
  }
  function move(list, d) {
    var cur = document.activeElement;
    if (list.indexOf(cur) < 0) {
      // Focus was lost: pick the item closest to where it was.
      var p = last || { left: 0, top: 0 }, best = null, score = 1e9;
      list.forEach(function (el) {
        var r = el.getBoundingClientRect();
        if (r.bottom < 0 || r.top > innerHeight || r.right < 0 || r.left > innerWidth) return;
        var s = Math.abs(r.left - p.left) + Math.abs(r.top - p.top);
        if (s < score) { score = s; best = el; }
      });
      if (best) focus(best);
      return !!best;
    }
    var a = cur.getBoundingClientRect(), next = null, min = 1e9;
    list.forEach(function (el) {
      if (el === cur) return;
      var b = el.getBoundingClientRect();
      var dx = (b.left + b.width / 2) - (a.left + a.width / 2);
      var dy = (b.top + b.height / 2) - (a.top + a.height / 2);
      var along = dx * d[0] + dy * d[1];
      if (along <= 2) return;
      var gap = d[0] ? Math.max(0, b.top - a.bottom, a.top - b.bottom)
                     : Math.max(0, b.left - a.right, a.left - b.right);
      var s = along + gap * 4 + Math.abs(d[0] ? dy : dx) * 0.3;
      if (s < min && Math.abs(d[0] ? dy : dx) < (d[0] ? innerHeight : innerWidth)) { min = s; next = el; }
    });
    if (next) focus(next);
    return !!next;
  }
  function stop(e) { e.preventDefault(); e.stopImmediatePropagation(); }

  window.addEventListener('keydown', function (e) {
    var a = document.activeElement, m = menu(), d = DIR[e.key], v = playing();
    if (d) {
      if (!m) {
        if (v) return; // Menu closed during playback: the player keeps its own seek keys.
        if (a && a.matches('input,textarea') && d[0]) return;
      }
      var list = items(m || document);
      if (!m) list = list.concat(bigFrames());
      if (!list.length && !m && !top_) return;
      stop(e); // With a menu open the player never sees the arrows.
      if (!move(list, d) && !m) scrollBy(d[0] * innerWidth * 0.5, d[1] * innerHeight * 0.5);
    } else if (e.key === 'Enter' && a && a !== document.body && a.tagName !== 'VIDEO') {
      if (a.matches('input,textarea,select')) return;
      stop(e);
      if (!e.repeat) a.click();
    } else if (v && e.key === 'MediaPlayPause') {
      stop(e); v.paused ? v.play() : v.pause();
    } else if (v && (e.key === 'MediaFastForward' || e.key === 'MediaRewind')) {
      stop(e); v.currentTime += e.key === 'MediaRewind' ? -10 : 10;
    }
  }, true);

  // OK on the bare video toggles play/pause, only if the player did not handle it.
  window.addEventListener('keydown', function (e) {
    var v = playing(), a = document.activeElement;
    if (e.key === 'Enter' && v && !e.defaultPrevented && !e.repeat && (a === document.body || a === v))
      v.paused ? v.play() : v.pause();
  });

  function back() {
    var m = menu(), a = document.activeElement;
    if (m) {
      var k = { key: 'Escape', code: 'Escape', keyCode: 27, bubbles: true };
      (m.contains(a) ? a : m).dispatchEvent(new KeyboardEvent('keydown', k));
      return true;
    }
    if (a && a.tagName === 'IFRAME') { a.contentWindow.postMessage('tv-back', '*'); return true; }
    return false;
  }
  window.addEventListener('message', function (e) {
    var a = document.activeElement;
    if (e.data === 'tv-back' && !top_ && e.source === window.parent) {
      if (!back()) window.parent.postMessage('tv-release', '*');
    } else if (e.data === 'tv-release' && a && a.tagName === 'IFRAME' && e.source === a.contentWindow) {
      a.blur();
    }
  });
  window.__tv = { back: back };

  function style() {
    var css = ':focus{outline:4px solid #95FF50!important;outline-offset:-4px!important}video:focus{outline:none!important}';
    // Lighter rendering for the site itself; player frames are left alone.
    if (top_) css += '*,*:before,*:after{backdrop-filter:none!important;box-shadow:none!important;' +
      'text-shadow:none!important;scroll-behavior:auto!important;' +
      'transition-duration:.01ms!important;animation-duration:.01ms!important;animation-iteration-count:1!important}';
    var s = document.createElement('style');
    s.textContent = css;
    (document.head || document.documentElement).appendChild(s);
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', style); else style();
})();
