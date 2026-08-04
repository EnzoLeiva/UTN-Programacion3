import { requireAdmin } from '../../../utils/auth';
import { productoApi, categoriaApi, getApiError } from '../../../utils/api';
import { renderAdminSidebar } from '../../../components/adminSidebar';
import { formatPrice } from '../../../utils/format';
import type { Producto, Categoria } from '../../../types';

if (!requireAdmin()) throw new Error('Not admin');

renderAdminSidebar(document.getElementById('adminSidebar')!, 'products');

let productos: Producto[] = [];
let categorias: Categoria[] = [];
let deletingId: number | null = null;

async function loadData() {
  [productos, categorias] = await Promise.all([
    productoApi.getAll(),
    categoriaApi.getAll()
  ]);
  renderTable();
  populateCategoriaSelect();
}

function populateCategoriaSelect() {
  const select = document.getElementById('prodCategoria') as HTMLSelectElement;
  select.innerHTML = `<option value="">Seleccioná una categoría</option>` +
    categorias.map(c => `<option value="${c.id}">${c.nombre}</option>`).join('');
}

function renderTable() {
  const tbody = document.getElementById('productsTable')!;

  if (productos.length === 0) {
    tbody.innerHTML = `
      <tr><td colspan="9" class="text-center py-12 text-gray-400">
        <p>No hay productos.</p>
      </td></tr>
    `;
    return;
  }

  tbody.innerHTML = productos.map(p => `
    <tr class="border-b border-gray-100 hover:bg-gray-50 transition-colors">
      <td class="table-cell font-mono text-xs text-gray-400">#${p.id}</td>
      <td class="table-cell">
        ${p.imagen
          ? `<img src="${p.imagen}" alt="${p.nombre}" class="w-10 h-10 rounded-lg object-cover"
                onerror="this.style.display='none'" />`
          : `<div class="w-10 h-10 rounded-lg bg-orange-100"></div>`
        }
      </td>
      <td class="table-cell font-semibold text-gray-900 max-w-xs truncate">${p.nombre}</td>
      <td class="table-cell text-gray-500 max-w-xs truncate">${p.descripcion ?? '—'}</td>
      <td class="table-cell font-medium text-orange-600">${formatPrice(p.precio)}</td>
      <td class="table-cell text-gray-600">${p.categoria.nombre}</td>
      <td class="table-cell">
        <span class="font-medium ${p.stock < 5 ? 'text-red-500' : 'text-gray-700'}">${p.stock}</span>
      </td>
      <td class="table-cell">
        <span class="badge ${p.disponible ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-500'}">
          ${p.disponible ? 'Disponible' : 'No disponible'}
        </span>
      </td>
      <td class="table-cell text-right">
        <div class="flex items-center justify-end gap-2">
          <button class="edit-prod-btn text-blue-600 hover:bg-blue-50 px-3 py-1.5 rounded-lg text-sm font-medium transition-colors"
            data-id="${p.id}">Editar</button>
          <button class="delete-prod-btn text-red-500 hover:bg-red-50 px-3 py-1.5 rounded-lg text-sm font-medium transition-colors"
            data-id="${p.id}">Eliminar</button>
        </div>
      </td>
    </tr>
  `).join('');

  document.querySelectorAll('.edit-prod-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      const id = Number((btn as HTMLElement).dataset.id);
      const p = productos.find(x => x.id === id)!;
      openModal(p);
    });
  });

  document.querySelectorAll('.delete-prod-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      deletingId = Number((btn as HTMLElement).dataset.id);
      document.getElementById('confirmProductModal')!.classList.remove('hidden');
    });
  });
}

function openModal(p?: Producto) {
  const modal = document.getElementById('productModal')!;
  const title = document.getElementById('productModalTitle')!;

  clearErrors();

  if (p) {
    title.textContent = 'Editar Producto';
    (document.getElementById('productId') as HTMLInputElement).value = String(p.id);
    (document.getElementById('prodNombre') as HTMLInputElement).value = p.nombre;
    (document.getElementById('prodDescripcion') as HTMLTextAreaElement).value = p.descripcion ?? '';
    (document.getElementById('prodPrecio') as HTMLInputElement).value = String(p.precio);
    (document.getElementById('prodStock') as HTMLInputElement).value = String(p.stock);
    (document.getElementById('prodImagen') as HTMLInputElement).value = p.imagen ?? '';
    (document.getElementById('prodDisponible') as HTMLInputElement).checked = p.disponible;
    (document.getElementById('prodCategoria') as HTMLSelectElement).value = String(p.categoria.id);
  } else {
    title.textContent = 'Nuevo Producto';
    (document.getElementById('productId') as HTMLInputElement).value = '';
    (document.getElementById('prodNombre') as HTMLInputElement).value = '';
    (document.getElementById('prodDescripcion') as HTMLTextAreaElement).value = '';
    (document.getElementById('prodPrecio') as HTMLInputElement).value = '';
    (document.getElementById('prodStock') as HTMLInputElement).value = '';
    (document.getElementById('prodImagen') as HTMLInputElement).value = '';
    (document.getElementById('prodDisponible') as HTMLInputElement).checked = true;
    (document.getElementById('prodCategoria') as HTMLSelectElement).value = '';
  }

  modal.classList.remove('hidden');
  (document.getElementById('prodNombre') as HTMLInputElement).focus();
}

function closeModal() {
  document.getElementById('productModal')?.classList.add('hidden');
  clearErrors();
}

function clearErrors() {
  ['prodNombre', 'prodPrecio', 'prodStock', 'prodCategoria', 'productForm'].forEach(id => {
    const el = document.getElementById(`${id}Error`);
    if (el) { el.textContent = ''; el.classList.add('hidden'); }
  });
}

function showError(fieldId: string, msg: string) {
  const el = document.getElementById(`${fieldId}Error`);
  if (el) { el.textContent = msg; el.classList.remove('hidden'); }
}

document.getElementById('newProductBtn')?.addEventListener('click', () => openModal());
document.getElementById('closeProductModal')?.addEventListener('click', closeModal);
document.getElementById('cancelProductBtn')?.addEventListener('click', closeModal);

document.getElementById('productModal')?.addEventListener('click', (e) => {
  if (e.target === document.getElementById('productModal')) closeModal();
});

document.getElementById('productForm')?.addEventListener('submit', async (e) => {
  e.preventDefault();
  clearErrors();

  const id = (document.getElementById('productId') as HTMLInputElement).value;
  const nombre = (document.getElementById('prodNombre') as HTMLInputElement).value.trim();
  const descripcion = (document.getElementById('prodDescripcion') as HTMLTextAreaElement).value.trim();
  const precioStr = (document.getElementById('prodPrecio') as HTMLInputElement).value;
  const stockStr = (document.getElementById('prodStock') as HTMLInputElement).value;
  const imagen = (document.getElementById('prodImagen') as HTMLInputElement).value.trim();
  const disponible = (document.getElementById('prodDisponible') as HTMLInputElement).checked;
  const categoriaId = (document.getElementById('prodCategoria') as HTMLSelectElement).value;
  const submitBtn = document.getElementById('productSubmitBtn') as HTMLButtonElement;

  let valid = true;

  if (!nombre || nombre.length < 2) {
    showError('prodNombre', 'El nombre debe tener al menos 2 caracteres');
    valid = false;
  }
  if (nombre.length > 100) {
    showError('prodNombre', 'El nombre no puede exceder 100 caracteres');
    valid = false;
  }

  const precio = parseFloat(precioStr);
  if (!precioStr || isNaN(precio) || precio <= 0) {
    showError('prodPrecio', 'El precio debe ser mayor a 0');
    valid = false;
  }

  const stock = parseInt(stockStr);
  if (stockStr === '' || isNaN(stock) || stock < 0) {
    showError('prodStock', 'El stock no puede ser negativo');
    valid = false;
  }

  if (!categoriaId) {
    showError('prodCategoria', 'Seleccioná una categoría');
    valid = false;
  }

  if (!valid) return;

  submitBtn.disabled = true;
  submitBtn.textContent = 'Guardando...';

  try {
    const payload = {
      nombre,
      descripcion: descripcion || undefined,
      precio,
      stock,
      imagen: imagen || undefined,
      disponible,
      idCategoria: Number(categoriaId)
    };

    if (id) {
      await productoApi.update(Number(id), payload);
    } else {
      await productoApi.create(payload);
    }

    closeModal();
    await loadData();
  } catch (err) {
    showError('productForm', getApiError(err, 'Error al guardar el producto'));
  } finally {
    submitBtn.disabled = false;
    submitBtn.textContent = 'Guardar';
  }
});

document.getElementById('confirmProductDelete')?.addEventListener('click', async () => {
  if (!deletingId) return;
  try {
    await productoApi.delete(deletingId);
    document.getElementById('confirmProductModal')!.classList.add('hidden');
    deletingId = null;
    await loadData();
  } catch (err) {
    alert(getApiError(err, 'Error al eliminar el producto'));
  }
});

document.getElementById('cancelProductDelete')?.addEventListener('click', () => {
  document.getElementById('confirmProductModal')!.classList.add('hidden');
  deletingId = null;
});

loadData().catch(console.error);
