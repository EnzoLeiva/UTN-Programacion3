import { requireAuth, getUser } from '../../../utils/auth';
import { pedidoApi } from '../../../utils/api';
import { renderNavbar } from '../../../components/navbar';
import { formatPrice, formatDate, getEstadoLabel, getEstadoBadgeClass, getFormaPagoLabel } from '../../../utils/format';
import type { Pedido } from '../../../types';

if (!requireAuth()) throw new Error('Not authenticated');

renderNavbar(document.getElementById('navbar')!, 'orders');

const user = getUser()!;
let allOrders: Pedido[] = [];

async function loadOrders() {
  try {
    allOrders = await pedidoApi.getByUsuario(user.id);
    allOrders.sort((a, b) => new Date(b.fecha).getTime() - new Date(a.fecha).getTime());
    renderOrders();
  } catch {
    document.getElementById('ordersList')!.innerHTML = `
      <div class="text-center py-16">
        <p class="text-gray-500">Error al cargar los pedidos</p>
      </div>
    `;
  }
}

function renderOrders() {
  const filter = (document.getElementById('filterStatus') as HTMLSelectElement).value;
  const filtered = filter === 'all' ? allOrders : allOrders.filter(o => o.estado === filter);
  const container = document.getElementById('ordersList')!;

  if (filtered.length === 0) {
    container.innerHTML = `
      <div class="text-center py-16">
        <h3 class="text-xl font-semibold text-gray-700">No tenés pedidos</h3>
        <p class="text-gray-500 mt-2 mb-6">Cuando realices compras, aparecerán aquí</p>
        <a href="/src/pages/store/home/index.html" class="btn-primary">Ir al catálogo</a>
      </div>
    `;
    return;
  }

  container.innerHTML = filtered.map(order => `
    <div class="card mb-4 cursor-pointer hover:shadow-md transition-shadow order-card" data-id="${order.id}">
      <div class="flex items-start justify-between gap-4">
        <div class="flex-1">
          <div class="flex items-center gap-3 mb-2">
            <span class="font-bold text-gray-900 text-sm">Pedido #ORD-${String(order.id).padStart(16, '0')}</span>
            <span class="badge ${getEstadoBadgeClass(order.estado)}">${getEstadoLabel(order.estado)}</span>
          </div>
          <p class="text-xs text-gray-500 mb-2">${formatDate(order.fecha)}</p>

          <div class="flex flex-wrap gap-1 mt-2">
            ${order.detalles.slice(0, 3).map(d =>
              `<span class="text-xs text-gray-600 bg-gray-100 rounded px-2 py-0.5">${d.producto.nombre} x${d.cantidad}</span>`
            ).join('')}
            ${order.detalles.length > 3
              ? `<span class="text-xs text-orange-500 font-medium">+${order.detalles.length - 3} más</span>`
              : ''
            }
          </div>
        </div>

        <div class="text-right flex-shrink-0">
          <p class="text-xl font-bold text-orange-500">${formatPrice(order.total)}</p>
          <p class="text-xs text-gray-400 mt-1">${getFormaPagoLabel(order.formaPago)}</p>
        </div>
      </div>
    </div>
  `).join('');

  document.querySelectorAll('.order-card').forEach(card => {
    card.addEventListener('click', () => {
      const id = Number((card as HTMLElement).dataset.id);
      const order = filtered.find(o => o.id === id)!;
      showOrderModal(order);
    });
  });
}

function showOrderModal(order: Pedido) {
  const modal = document.getElementById('orderModal')!;
  const content = document.getElementById('orderModalContent')!;

  const estadoMessages: Record<string, string> = {
    PENDIENTE: 'Tu pedido está siendo procesado.',
    CONFIRMADO: 'Tu pedido fue confirmado y está siendo preparado.',
    TERMINADO: 'Tu pedido fue entregado.',
    CANCELADO: 'Tu pedido fue cancelado.'
  };

  content.innerHTML = `
    <div class="flex items-center justify-between mb-6">
      <div>
        <h2 class="text-lg font-bold text-gray-900">Detalle del Pedido</h2>
        <p class="text-xs text-gray-500">#ORD-${String(order.id).padStart(16, '0')}</p>
      </div>
      <button id="closeOrderModal" class="text-gray-400 hover:text-gray-600">
        <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
        </svg>
      </button>
    </div>

    <div class="flex items-center gap-3 mb-4 p-3 bg-gray-50 rounded-xl">
      <span class="badge ${getEstadoBadgeClass(order.estado)} text-sm px-3 py-1">${getEstadoLabel(order.estado)}</span>
      <span class="text-sm text-gray-500">${formatDate(order.fecha)}</span>
    </div>

    <div class="mb-4 p-3 bg-blue-50 rounded-xl">
      <h3 class="font-semibold text-blue-800 text-sm mb-2">Entrega</h3>
      <p class="text-blue-700 text-sm">Método de pago: ${getFormaPagoLabel(order.formaPago)}</p>
    </div>

    <h3 class="font-semibold text-gray-900 mb-3">Productos</h3>
    <div class="space-y-3 mb-4">
      ${order.detalles.map(d => `
        <div class="flex items-center gap-3">
          <div class="w-12 h-12 bg-gray-100 rounded-lg flex-shrink-0 overflow-hidden">
            ${d.producto.imagen
              ? `<img src="${d.producto.imagen}" class="w-full h-full object-cover" />`
              : `<div class="w-full h-full"></div>`
            }
          </div>
          <div class="flex-1">
            <p class="font-medium text-sm text-gray-900">${d.producto.nombre}</p>
            <p class="text-xs text-gray-500">Cantidad: ${d.cantidad} × ${formatPrice(d.producto.precio)}</p>
          </div>
          <p class="font-semibold text-gray-900 text-sm">${formatPrice(d.subtotal)}</p>
        </div>
      `).join('')}
    </div>

    <div class="border-t pt-4 space-y-2 mb-4">
      <div class="flex justify-between text-sm text-gray-600">
        <span>Productos</span>
        <span>${formatPrice(order.total)}</span>
      </div>
      <div class="flex justify-between text-sm text-gray-600">
        <span>Envío</span>
        <span>${formatPrice(500)}</span>
      </div>
      <div class="flex justify-between font-bold text-gray-900 text-lg">
        <span>Total</span>
        <span class="text-orange-500">${formatPrice(order.total + 500)}</span>
      </div>
    </div>

    <div class="p-3 rounded-xl ${
      order.estado === 'CANCELADO' ? 'bg-red-50 text-red-700' :
      order.estado === 'TERMINADO' ? 'bg-green-50 text-green-700' :
      'bg-orange-50 text-orange-700'
    } text-sm">
      ${estadoMessages[order.estado] ?? ''}
    </div>
  `;

  modal.classList.remove('hidden');

  document.getElementById('closeOrderModal')?.addEventListener('click', () => {
    modal.classList.add('hidden');
  });
}

document.getElementById('orderModal')?.addEventListener('click', (e) => {
  if (e.target === document.getElementById('orderModal')) {
    document.getElementById('orderModal')?.classList.add('hidden');
  }
});

document.getElementById('filterStatus')?.addEventListener('change', renderOrders);

loadOrders();
