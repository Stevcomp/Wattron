document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('[data-sidebar-toggle]').forEach((button) => {
    button.addEventListener('click', () => {
      const sidebar = button.closest('.admin-sidebar, .client-sidebar');
      const collapsed = document.body.classList.toggle('sidebar-collapsed');
      button.setAttribute('aria-expanded', String(!collapsed));
      button.setAttribute('aria-label', collapsed ? 'Expandir menu' : 'Recolher menu');
      if (sidebar) sidebar.classList.toggle('is-collapsed', collapsed);
    });
  });
  const path = window.location.pathname;
  document.querySelectorAll('.admin-sidebar nav a, .client-sidebar nav a').forEach((link) => {
    const href = new URL(link.href).pathname;
    if (href === path || (href !== '/admin' && href !== '/cliente' && path.startsWith(href + '/'))) {
      link.setAttribute('aria-current', 'page');
    }
  });
});
