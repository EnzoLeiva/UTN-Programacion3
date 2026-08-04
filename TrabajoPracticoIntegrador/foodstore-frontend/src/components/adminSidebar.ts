import { getUser, logout } from '../utils/auth';

export function renderAdminSidebar(container: HTMLElement, activePage: string): void {
  const user = getUser()!;

  const links = [
    { id: 'dashboard', label: 'Dashboard', href: '/src/pages/admin/adminHome/index.html' },
    { id: 'categories', label: 'Categorías', href: '/src/pages/admin/categories/index.html' },
    { id: 'products', label: 'Productos', href: '/src/pages/admin/products/index.html' },
    { id: 'orders', label: 'Pedidos', href: '/src/pages/admin/orders/index.html' },
    { id: 'store', label: 'Ver Tienda', href: '/src/pages/store/home/index.html' },
  ];

  container.innerHTML = `
    <aside class="w-64 bg-white border-r border-gray-200 flex flex-col min-h-screen">
      <div class="p-6 border-b border-gray-100">
        <h1 class="text-xl font-bold text-orange-500">Food Store</h1>
        <p class="text-xs text-gray-500 mt-1">Panel de Administración</p>
      </div>

      <nav class="flex-1 p-4 space-y-1">
        ${links.map(link => `
          <a href="${link.href}"
             class="sidebar-link ${activePage === link.id ? 'sidebar-link-active' : 'sidebar-link-inactive'}">
            ${link.label}
          </a>
        `).join('')}
      </nav>

      <div class="p-4 border-t border-gray-100">
        <div class="flex items-center gap-3 mb-3">
          <div class="w-9 h-9 rounded-full bg-orange-100 flex items-center justify-center text-orange-600 font-bold">
            ${user.nombre.charAt(0).toUpperCase()}
          </div>
          <div>
            <p class="text-sm font-medium text-gray-900">${user.nombre} ${user.apellido}</p>
            <p class="text-xs text-gray-500">${user.mail}</p>
          </div>
        </div>
        <button id="adminLogoutBtn"
          class="w-full text-sm text-red-500 hover:bg-red-50 py-2 px-3 rounded-lg transition-colors text-left font-medium">
          Cerrar Sesión
        </button>
      </div>
    </aside>
  `;

  document.getElementById('adminLogoutBtn')?.addEventListener('click', () => {
    logout();
    window.location.href = '/src/pages/auth/login/index.html';
  });
}
