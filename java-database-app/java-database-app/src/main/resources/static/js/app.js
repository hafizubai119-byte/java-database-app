document.addEventListener('DOMContentLoaded', () => {
  // Theme toggle (remembered)
  document.getElementById('themeToggle')?.addEventListener('click', () => {
    const dark = getComputedStyle(document.documentElement).colorScheme === 'dark';
    const next = dark ? 'light' : 'dark';
    document.documentElement.dataset.theme = next;
    try { localStorage.setItem('theme', next); } catch (e) {}
  });

  // Alerts fade out
  document.querySelectorAll('.alert').forEach(a =>
    setTimeout(() => { a.style.opacity = '0'; setTimeout(() => a.remove(), 400); }, 5000));

  // Modals
  document.querySelectorAll('[data-open]').forEach(btn => btn.addEventListener('click', () => {
    const m = document.getElementById(btn.dataset.open);
    m.hidden = false;
    m.querySelector('input')?.focus();
  }));
  document.querySelectorAll('.modal').forEach(m =>
    m.addEventListener('click', e => { if (e.target === m || e.target.closest('[data-close]')) m.hidden = true; }));
  document.addEventListener('keydown', e => {
    if (e.key === 'Escape') document.querySelectorAll('.modal').forEach(m => (m.hidden = true));
  });

  // Department filter submits immediately
  document.getElementById('deptFilter')?.addEventListener('change', () =>
    document.getElementById('filterForm').submit());

  // Animate department bars on load
  document.querySelectorAll('.bars__fill').forEach(bar => {
    const w = bar.style.width; bar.style.width = '0';
    requestAnimationFrame(() => requestAnimationFrame(() => (bar.style.width = w)));
  });

  // Client-side validation + double-submit guard
  document.querySelectorAll('form[data-validate]').forEach(form => form.addEventListener('submit', e => {
    let ok = true;
    form.querySelectorAll('input[required]').forEach(i => {
      const bad = !i.value.trim() || (i.type === 'number' && parseFloat(i.value) <= 0);
      i.classList.toggle('invalid', bad);
      if (bad) ok = false;
    });
    if (!ok) { e.preventDefault(); return; }
    const b = form.querySelector('button[type=submit]');
    if (b) setTimeout(() => { b.disabled = true; b.textContent = 'Saving…'; }, 0);
  }));

  // Confirm deletes
  document.querySelectorAll('form[data-confirm]').forEach(f =>
    f.addEventListener('submit', e => { if (!confirm(f.dataset.confirm)) e.preventDefault(); }));
});
