import { requireAdmin } from '../../../utils/auth';
import { categoriaApi, getApiError } from '../../../utils/api';
import { renderAdminSidebar } from '../../../components/adminSidebar';
import type { Categoria } from '../../../types';

if (!requireAdmin()) throw new Error('Not admin');

renderAdminSidebar(document.getElementById('adminSidebar')!, 'categories');

let categorias: Categoria[] = [];
let deletingId: number | null = null;

async function loadCategorias() {
  categorias = await categoriaApi.getAll();
  renderTable();
}

function renderTable() {
  const tbody = document.getElementById('categoriesTable')!;
  if (categorias.length === 0) {
    tbody.innerHTML = `
      <tr><td colspan="5" class="text-center py-12 text-gray-400">
        <p>No hay categorías.</p>
      </td></tr>
    `;
    return;
  }

  tbody.innerHTML = categorias.map(cat => `
    <tr class="border-b border-gray-100 hover:bg-gray-50 transition-colors">
      <td class="table-cell font-mono text-xs text-gray-400">#${cat.id}</td>
      <td class="table-cell">
        ${cat.imagen
          ? `<img src="${cat.imagen}" alt="${cat.nombre}" class="w-10 h-10 rounded-lg object-cover"
                onerror="this.style.display='none'" />`
          : `<div class="w-10 h-10 rounded-lg bg-orange-100"></div>`
        }
      </td>
      <td class="table-cell font-semibold text-gray-900">${cat.nombre}</td>
      <td class="table-cell text-gray-500 max-w-xs truncate">${cat.descripcion ?? '—'}</td>
      <td class="table-cell text-right">
        <div class="flex items-center justify-end gap-2">
          <button class="edit-btn text-blue-600 hover:bg-blue-50 px-3 py-1.5 rounded-lg text-sm font-medium transition-colors"
            data-id="${cat.id}">Editar</button>
          <button class="delete-btn text-red-500 hover:bg-red-50 px-3 py-1.5 rounded-lg text-sm font-medium transition-colors"
            data-id="${cat.id}">Eliminar</button>
        </div>
      </td>
    </tr>
  `).join('');

  document.querySelectorAll('.edit-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      const id = Number((btn as HTMLElement).dataset.id);
      const cat = categorias.find(c => c.id === id)!;
      openModal(cat);
    });
  });

  document.querySelectorAll('.delete-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      deletingId = Number((btn as HTMLElement).dataset.id);
      document.getElementById('confirmModal')!.classList.remove('hidden');
    });
  });
}

function openModal(cat?: Categoria) {
  const modal = document.getElementById('categoryModal')!;
  const title = document.getElementById('modalTitle')!;
  const idInput = document.getElementById('categoryId') as HTMLInputElement;
  const nombre = document.getElementById('catNombre') as HTMLInputElement;
  const descripcion = document.getElementById('catDescripcion') as HTMLTextAreaElement;
  const imagen = document.getElementById('catImagen') as HTMLInputElement;

  clearErrors();

  if (cat) {
    title.textContent = 'Editar Categoría';
    idInput.value = String(cat.id);
    nombre.value = cat.nombre;
    descripcion.value = cat.descripcion ?? '';
    imagen.value = cat.imagen ?? '';
    showImagePreview(cat.imagen ?? '');
  } else {
    title.textContent = 'Nueva Categoría';
    idInput.value = '';
    nombre.value = '';
    descripcion.value = '';
    imagen.value = '';
    document.getElementById('imagePreview')?.classList.add('hidden');
  }

  modal.classList.remove('hidden');
  nombre.focus();
}

function closeModal() {
  document.getElementById('categoryModal')?.classList.add('hidden');
  clearErrors();
}

function clearErrors() {
  ['nombre', 'descripcion', 'imagen', 'form'].forEach(f => {
    const el = document.getElementById(`${f}Error`);
    if (el) { el.textContent = ''; el.classList.add('hidden'); }
  });
}

function showError(field: string, msg: string) {
  const el = document.getElementById(`${field}Error`);
  if (el) { el.textContent = msg; el.classList.remove('hidden'); }
}

function showImagePreview(url: string) {
  const preview = document.getElementById('imagePreview')!;
  const img = document.getElementById('previewImg') as HTMLImageElement;
  if (url) {
    img.src = url;
    preview.classList.remove('hidden');
  } else {
    preview.classList.add('hidden');
  }
}

document.getElementById('catImagen')?.addEventListener('input', (e) => {
  showImagePreview((e.target as HTMLInputElement).value);
});

document.getElementById('newCategoryBtn')?.addEventListener('click', () => openModal());
document.getElementById('closeModal')?.addEventListener('click', closeModal);
document.getElementById('cancelBtn')?.addEventListener('click', closeModal);

document.getElementById('categoryModal')?.addEventListener('click', (e) => {
  if (e.target === document.getElementById('categoryModal')) closeModal();
});

document.getElementById('categoryForm')?.addEventListener('submit', async (e) => {
  e.preventDefault();
  clearErrors();

  const id = (document.getElementById('categoryId') as HTMLInputElement).value;
  const nombre = (document.getElementById('catNombre') as HTMLInputElement).value.trim();
  const descripcion = (document.getElementById('catDescripcion') as HTMLTextAreaElement).value.trim();
  const imagen = (document.getElementById('catImagen') as HTMLInputElement).value.trim();
  const submitBtn = document.getElementById('submitBtn') as HTMLButtonElement;

  let valid = true;
  if (!nombre || nombre.length < 2) {
    showError('nombre', 'El nombre debe tener al menos 2 caracteres');
    valid = false;
  }
  if (nombre.length > 100) {
    showError('nombre', 'El nombre no puede exceder 100 caracteres');
    valid = false;
  }
  if (descripcion.length > 500) {
    showError('descripcion', 'La descripción no puede exceder 500 caracteres');
    valid = false;
  }
  if (!valid) return;

  submitBtn.disabled = true;
  submitBtn.textContent = 'Guardando...';

  try {
    if (id) {
      await categoriaApi.update(Number(id), { nombre, descripcion: descripcion || undefined, imagen: imagen || undefined });
    } else {
      await categoriaApi.create({ nombre, descripcion: descripcion || undefined, imagen: imagen || undefined });
    }
    closeModal();
    await loadCategorias();
  } catch (err) {
    showError('form', getApiError(err, 'Error al guardar'));
  } finally {
    submitBtn.disabled = false;
    submitBtn.textContent = 'Guardar';
  }
});

document.getElementById('confirmDelete')?.addEventListener('click', async () => {
  if (!deletingId) return;
  try {
    await categoriaApi.delete(deletingId);
    document.getElementById('confirmModal')!.classList.add('hidden');
    deletingId = null;
    await loadCategorias();
  } catch (err) {
    alert(getApiError(err, 'Error al eliminar'));
  }
});

document.getElementById('cancelDelete')?.addEventListener('click', () => {
  document.getElementById('confirmModal')!.classList.add('hidden');
  deletingId = null;
});

loadCategorias().catch(console.error);
