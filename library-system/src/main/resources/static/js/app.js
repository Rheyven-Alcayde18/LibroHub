/* LibroHub shared UI helpers. Pure front-end: no backend or business rules are touched. */
(function () {
  'use strict';

  /* Show / hide password: <button type="button" data-toggle-password="inputId"><i class="bi bi-eye"></i></button> */
  document.querySelectorAll('[data-toggle-password]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var input = document.getElementById(btn.dataset.togglePassword);
      if (!input) return;
      var show = input.type === 'password';
      input.type = show ? 'text' : 'password';
      btn.setAttribute('aria-label', show ? 'Hide password' : 'Show password');
      btn.setAttribute('aria-pressed', String(show));
      var icon = btn.querySelector('i');
      if (icon) icon.className = show ? 'bi bi-eye-slash' : 'bi bi-eye';
    });
  });

  /* Confirm-password check: <input data-match="passwordInputId"> */
  document.querySelectorAll('[data-match]').forEach(function (confirm) {
    var original = document.getElementById(confirm.dataset.match);
    if (!original) return;
    var check = function () {
      confirm.setCustomValidity(confirm.value && confirm.value !== original.value ? 'Passwords do not match.' : '');
    };
    confirm.addEventListener('input', check);
    original.addEventListener('input', check);
  });

  /* Live filter (one group per page):
       input  [data-filter-input]         text box
       select [data-filter-status]        optional, compared with item data-status
       items  [data-filter-item]          each carries data-search (lower-case text) and data-status
       [data-filter-empty]                shown (hidden attribute removed) when nothing matches
       [data-filter-count]                number of visible items */
  var input = document.querySelector('[data-filter-input]');
  if (input) {
    var items = Array.prototype.slice.call(document.querySelectorAll('[data-filter-item]'));
    var statusBox = document.querySelector('[data-filter-status]');
    var empty = document.querySelector('[data-filter-empty]');
    var count = document.querySelector('[data-filter-count]');
    var apply = function () {
      var q = input.value.trim().toLowerCase();
      var status = statusBox ? statusBox.value : '';
      var shown = 0;
      items.forEach(function (el) {
        var ok = (!q || (el.dataset.search || '').indexOf(q) !== -1) && (!status || el.dataset.status === status);
        el.hidden = !ok;
        if (ok) shown++;
      });
      if (count) count.textContent = shown;
      if (empty) empty.hidden = shown !== 0 || items.length === 0;
    };
    input.addEventListener('input', apply);
    if (statusBox) statusBox.addEventListener('change', apply);
    apply();
  }
})();
