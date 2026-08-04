import { requireAdmin } from '../../../utils/auth';
import { categoriaApi, productoApi, pedidoApi } from '../../../utils/api';
import { renderAdminSidebar } from '../../../components/adminSidebar';
import { getEstadoLabel, getEstadoBadgeClass } from '../../../utils/format';

if (!requireAdmin()) throw new Error('Not admin');

renderAdminSidebar(document.getElementById('adminSidebar')!, 'dashboard');

async function loadStats() {
  const [categorias, productos, pedidos] = await Promise.all([
    categoriaApi.getAll(),
    productoApi.getAll(),
    pedidoApi.getAll()
  ]);

  const disponibles = productos.filter(p => p.disponible).length;
  const inactivos = productos.filter(p => !p.disponible).length;

  (document.getElementById('statCategorias') as HTMLSpanElement).textContent = String(categorias.length);
  (document.getElementById('statProductos') as HTMLSpanElement).textContent = String(productos.length);
  (document.getElementById('statPedidos') as HTMLSpanElement).textContent = String(pedidos.length);
  (document.getElementById('statDisponibles') as HTMLSpanElement).textContent = String(disponibles);

  document.getElementById('quickSummary')!.innerHTML = `
    <div class="flex justify-between py-2 border-b border-gray-100">
      <span class="text-gray-500">Categorías activas</span>
      <span class="font-semibold text-gray-900">${categorias.length}</span>
    </div>
    <div class="flex justify-between py-2 border-b border-gray-100">
      <span class="text-gray-500">Productos disponibles</span>
      <span class="font-semibold text-green-600">${disponibles}</span>
    </div>
    <div class="flex justify-between py-2">
      <span class="text-gray-500">Productos no disponibles</span>
      <span class="font-semibold text-red-500">${inactivos}</span>
    </div>
  `;

  const estados = ['PENDIENTE', 'CONFIRMADO', 'TERMINADO', 'CANCELADO'];
  const countByState = estados.map(e => ({
    estado: e,
    count: pedidos.filter(p => p.estado === e).length
  }));

  document.getElementById('ordersByStatus')!.innerHTML = countByState.map(s => `
    <div class="flex items-center justify-between py-2 border-b border-gray-100 last:border-0">
      <span class="badge ${getEstadoBadgeClass(s.estado)}">${getEstadoLabel(s.estado)}</span>
      <span class="font-bold text-gray-900">${s.count}</span>
    </div>
  `).join('');
}

loadStats().catch(console.error);
