import { requireAdmin } from '../../../utils/auth';
import { pedidoApi, getApiError } from '../../../utils/api';
import { renderAdminSidebar } from '../../../components/adminSidebar';
import { formatPrice, formatDate, getEstadoLabel, getEstadoBadgeClass, getFormaPagoLabel } from '../../../utils/format';
import type { Pedido, Estado } from '../../../types';

if (!requireAdmin()) throw new Error('Not admin');

renderAdminSidebar(document.getElementById('adminSidebar')!, 'orders');

let allOrders: Pedido[] = [];
let currentOrder: Pedido | null = null;

async function loadOrders() {
  try {
    allOrders = await pedidoApi.getAll();
    allOrders.sort((a, b) => new Date(b.fecha).getTime() - new Date(a.fecha).getTime());
    renderOrders();
  } catch {
    document.getElementById('ordersContainer')!.innerHTML = `
      <div class="text-center py-16">
        <p class="text-gray-500">Error al cargar los pedidos</p>
      </div>
    `;
  }
}

function renderOrders() {
  const filter = (document.getElementById('filterStatus') as HTMLSelectElement).value;
  const filtered = filter === 'all' ? allOrders : allOrders.filter(o => o.estado === filter);
  const container = document.getElementById('ordersContainer')!;

  if (filtered.length === 0) {
    container.innerHTML = `
      <div class="text-center py-16">
        <h3 class="text-xl font-semibold text-gray-700">No hay pedidos</h3>
        <p class="text-gray-500 mt-2">No se encontraron pedidos con el filtro seleccionado.</p>
      </div>
    `;
    return;
  }

  container.innerHTML = filtered.map(order => `
    <div class="card cursor-pointer hover:shadow-md transition-shadow order-row" data-id="${order.id}">
      <div class="flex items-start justify-between gap-4">
        <div class="flex-1">
          <div class="flex flex-wrap items-center gap-3 mb-2">
            <span class="font-bold text-gray-900 text-sm">
              Pedido #ORD-${String(order.id).padStart(16, '0')}
            </span>
            <span class="badge ${getEstadoBadgeClass(order.estado)}">${getEstadoLabel(order.estado)}</span>
          </div>

          <div class="flex flex-wrap gap-4 text-xs text-gray-500 mb-3">
            <span>${order.nombreUsuario}</span>
            <span>${formatDate(order.fecha)}</span>
            <span>${getFormaPagoLabel(order.formaPago)}</span>
            <span>${order.detalles.length} producto${order.detalles.length !== 1 ? 's' : ''}</span>
          </div>

          <div class="flex flex-wrap gap-1">
            ${order.detalles.slice(0, 3).map(d =>
              `<span class="text-xs text-gray-600 bg-gray-100 rounded px-2 py-0.5">${d.producto.nombre} ×${d.cantidad}</span>`
            ).join('')}
            ${order.detalles.length > 3
              ? `<span class="text-xs text-orange-500 font-medium">+${order.detalles.length - 3} más</span>`
              : ''
            }
          </div>
        </div>

        <div class="text-right flex-shrink-0">
          <p class="text-xl font-bold text-orange-500">${formatPrice(order.total)}</p>
        </div>
      </div>
    </div>
  `).join('');

  document.querySelectorAll('.order-row').forEach(row => {
    row.addEventListener('click', () => {
      const id = Number((row as HTMLElement).dataset.id);
      const order = filtered.find(o => o.id === id)!;
      showOrderDetail(order);
    });
  });
}

function showOrderDetail(order: Pedido) {
  currentOrder = order;
  const modal = document.getElementById('orderDetailModal')!;
  const content = document.getElementById('orderDetailContent')!;

  content.innerHTML = `
    <div class="flex items-center justify-between mb-6">
      <div>
        <h2 class="text-xl font-bold text-gray-900">Detalle del Pedido</h2>
        <p class="text-sm text-gray-500 font-mono">#ORD-${String(order.id).padStart(16, '0')}</p>
      </div>
      <button id="closeOrderDetail" class="text-gray-400 hover:text-gray-600">
        <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
        </svg>
      </button>
    </div>

    <div class="bg-gray-50 rounded-xl p-4 mb-4">
      <h3 class="font-semibold text-gray-700 text-sm mb-2">Cliente</h3>
      <div class="grid grid-cols-2 gap-2 text-sm text-gray-600">
        <div><span class="font-medium">Nombre:</span> ${order.nombreUsuario}</div>
        <div><span class="font-medium">Fecha:</span> ${formatDate(order.fecha)}</div>
        <div><span class="font-medium">Pago:</span> ${getFormaPagoLabel(order.formaPago)}</div>
        <div>
          <span class="font-medium">Estado:</span>
          <span class="badge ${getEstadoBadgeClass(order.estado)} ml-1">${getEstadoLabel(order.estado)}</span>
        </div>
      </div>
    </div>

    <h3 class="font-semibold text-gray-900 mb-3">Productos</h3>
    <div class="space-y-3 mb-4">
      ${order.detalles.map(d => `
        <div class="flex items-center gap-3 p-2 rounded-lg hover:bg-gray-50">
          <div class="w-12 h-12 bg-gray-100 rounded-lg flex-shrink-0 overflow-hidden">
            ${d.producto.imagen
              ? `<img src="${d.producto.imagen}" class="w-full h-full object-cover"
                    onerror="this.style.display='none'" />`
              : `<div class="w-full h-full"></div>`
            }
          </div>
          <div class="flex-1">
            <p class="font-medium text-sm text-gray-900">${d.producto.nombre}</p>
            <p class="text-xs text-gray-500">Cant: ${d.cantidad} × ${formatPrice(d.producto.precio)}</p>
          </div>
          <p class="font-semibold text-gray-900">${formatPrice(d.subtotal)}</p>
        </div>
      `).join('')}
    </div>

    <div class="border-t pt-4 space-y-2 mb-6">
      <div class="flex justify-between text-sm text-gray-600">
        <span>Productos</span>
        <span>${formatPrice(order.total)}</span>
      </div>
      <div class="flex justify-between text-sm text-gray-600">
        <span>Envío</span>
        <span>${formatPrice(500)}</span>
      </div>
      <div class="flex justify-between font-bold text-gray-900 text-lg border-t pt-2">
        <span>Total</span>
        <span class="text-orange-500">${formatPrice(order.total + 500)}</span>
      </div>
    </div>

    <div class="bg-orange-50 rounded-xl p-4">
      <h3 class="font-semibold text-orange-800 text-sm mb-3">Cambiar Estado</h3>
      <div class="flex gap-3">
        <select id="newEstado" class="input-field flex-1">
          <option value="PENDIENTE" ${order.estado === 'PENDIENTE' ? 'selected' : ''}>Pendiente</option>
          <option value="CONFIRMADO" ${order.estado === 'CONFIRMADO' ? 'selected' : ''}>Confirmado</option>
          <option value="TERMINADO" ${order.estado === 'TERMINADO' ? 'selected' : ''}>Entregado</option>
          <option value="CANCELADO" ${order.estado === 'CANCELADO' ? 'selected' : ''}>Cancelado</option>
        </select>
        <button id="updateStatusBtn" class="btn-primary whitespace-nowrap">
          Actualizar
        </button>
      </div>
      <p class="text-xs text-red-500 mt-2 hidden" id="updateStatusError"></p>
    </div>
  `;

  modal.classList.remove('hidden');

  document.getElementById('closeOrderDetail')?.addEventListener('click', () => {
    modal.classList.add('hidden');
    currentOrder = null;
  });

  document.getElementById('updateStatusBtn')?.addEventListener('click', async () => {
    if (!currentOrder) return;

    const estado = (document.getElementById('newEstado') as HTMLSelectElement).value as Estado;
    const btn = document.getElementById('updateStatusBtn') as HTMLButtonElement;
    const errorEl = document.getElementById('updateStatusError')!;

    errorEl.classList.add('hidden');
    btn.disabled = true;
    btn.textContent = 'Actualizando...';

    try {
      const updated = await pedidoApi.updateStatus(currentOrder.id, { estado });
      const idx = allOrders.findIndex(o => o.id === updated.id);
      if (idx !== -1) allOrders[idx] = updated;
      currentOrder = updated;

      modal.classList.add('hidden');
      renderOrders();
    } catch (err) {
      errorEl.textContent = getApiError(err, 'Error al actualizar el estado');
      errorEl.classList.remove('hidden');
    } finally {
      btn.disabled = false;
      btn.textContent = 'Actualizar';
    }
  });
}

document.getElementById('orderDetailModal')?.addEventListener('click', (e) => {
  if (e.target === document.getElementById('orderDetailModal')) {
    document.getElementById('orderDetailModal')?.classList.add('hidden');
    currentOrder = null;
  }
});

document.getElementById('filterStatus')?.addEventListener('change', renderOrders);

loadOrders();
