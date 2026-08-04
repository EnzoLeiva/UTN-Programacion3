import { getUser, logout, isAdmin } from '../utils/auth';
import { getCartCount } from '../utils/cart';

export function renderNavbar(container: HTMLElement, activePage: string = ''): void {
  const user = getUser();
  if (!user) return;

  const cartCount = getCartCount();
  const admin = isAdmin();

  container.innerHTML = `
    <nav class="bg-white border-b border-gray-200 sticky top-0 z-40">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex items-center justify-between h-16">
          <div class="flex items-center gap-6">
            <a href="${admin ? '/src/pages/admin/adminHome/index.html' : '/src/pages/store/home/index.html'}"
               class="text-xl font-bold text-orange-500">
              Food Store
            </a>
            ${!admin ? `
            <div class="hidden sm:flex items-center gap-4">
              <a href="/src/pages/store/home/index.html"
                 class="text-sm font-medium ${activePage === 'home' ? 'text-orange-500' : 'text-gray-600 hover:text-gray-900'}">
                Inicio
              </a>
              <a href="/src/pages/client/orders/index.html"
                 class="text-sm font-medium ${activePage === 'orders' ? 'text-orange-500' : 'text-gray-600 hover:text-gray-900'}">
                Mis Pedidos
              </a>
            </div>
            ` : `
            <div class="hidden sm:flex items-center gap-4">
              <a href="/src/pages/admin/adminHome/index.html"
                 class="text-sm font-medium ${activePage === 'dashboard' ? 'text-orange-500' : 'text-gray-600 hover:text-gray-900'}">
                Panel Admin
              </a>
            </div>
            `}
          </div>

          <div class="flex items-center gap-3">
            ${!admin ? `
            <a href="/src/pages/store/cart/index.html"
               class="relative p-2 text-gray-600 hover:text-orange-500 transition-colors">
              <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="M3 3h2l.4 2M7 13h10l4-9H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2 2 0 100 4 2 2 0 000-4zm-8 2a2 2 0 11-4 0 2 2 0 014 0z"/>
              </svg>
              ${cartCount > 0 ? `
              <span class="absolute -top-1 -right-1 bg-orange-500 text-white text-xs rounded-full w-5 h-5 flex items-center justify-center font-bold">
                ${cartCount > 9 ? '9+' : cartCount}
              </span>
              ` : ''}
            </a>
            ` : ''}

            <div class="flex items-center gap-2">
              <div class="w-8 h-8 rounded-full bg-orange-100 flex items-center justify-center text-orange-600 font-bold text-sm">
                ${user.nombre.charAt(0).toUpperCase()}
              </div>
              <span class="hidden sm:block text-sm font-medium text-gray-700">${user.nombre}</span>
            </div>

            <button id="logoutBtn"
              class="text-sm text-gray-500 hover:text-red-500 font-medium px-3 py-1.5 rounded-lg hover:bg-red-50 transition-colors">
              Cerrar Sesión
            </button>
          </div>
        </div>
      </div>
    </nav>
  `;

  document.getElementById('logoutBtn')?.addEventListener('click', () => {
    logout();
    window.location.href = '/src/pages/auth/login/index.html';
  });
}
