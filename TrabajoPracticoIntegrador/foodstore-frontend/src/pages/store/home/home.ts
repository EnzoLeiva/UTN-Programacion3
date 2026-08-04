import { requireUsuario as requireAuth } from '../../../utils/auth';
import { categoriaApi, productoApi } from '../../../utils/api';
import { renderNavbar } from '../../../components/navbar';
import { formatPrice } from '../../../utils/format';
import type { Producto, Categoria } from '../../../types';

if (!requireAuth()) throw new Error('Not authenticated');

renderNavbar(document.getElementById('navbar')!, 'home');

let allProducts: Producto[] = [];
let filteredProducts: Producto[] = [];
let selectedCatId: string = 'all';

async function loadData() {
  const [productos, categorias] = await Promise.all([
    productoApi.getAll(),
    categoriaApi.getAll()
  ]);
  allProducts = productos;
  renderCategorias(categorias);
  applyFilters();
}

function renderCategorias(cats: Categoria[]) {
  const list = document.getElementById('categoriasList')!;
  const extra = cats.map(c => `
    <li>
      <button data-cat-id="${c.id}"
        class="sidebar-link sidebar-link-inactive w-full text-left cat-btn flex items-center gap-2">
        ${c.imagen ? `<img src="${c.imagen}" class="w-5 h-5 rounded object-cover" onerror="this.style.display='none'" />` : ''}
        ${c.nombre}
      </button>
    </li>
  `).join('');
  list.innerHTML = list.innerHTML.split('</li>')[0] + '</li>' + extra;

  document.querySelectorAll('.cat-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      selectedCatId = (btn as HTMLElement).dataset.catId ?? 'all';
      document.querySelectorAll('.cat-btn').forEach(b => {
        b.classList.remove('sidebar-link-active');
        b.classList.add('sidebar-link-inactive');
      });
      btn.classList.add('sidebar-link-active');
      btn.classList.remove('sidebar-link-inactive');
      applyFilters();
    });
  });
}

function applyFilters() {
  const search = (document.getElementById('searchInput') as HTMLInputElement).value.toLowerCase();
  const sort = (document.getElementById('sortSelect') as HTMLSelectElement).value;

  filteredProducts = allProducts.filter(p => {
    const matchCat = selectedCatId === 'all' || String(p.categoria.id) === selectedCatId;
    const matchSearch = !search ||
      p.nombre.toLowerCase().includes(search) ||
      (p.descripcion ?? '').toLowerCase().includes(search);
    return matchCat && matchSearch;
  });

  filteredProducts.sort((a, b) => {
    if (sort === 'name-asc') return a.nombre.localeCompare(b.nombre);
    if (sort === 'name-desc') return b.nombre.localeCompare(a.nombre);
    if (sort === 'price-asc') return a.precio - b.precio;
    if (sort === 'price-desc') return b.precio - a.precio;
    return 0;
  });

  renderProducts();
}

function renderProducts() {
  const grid = document.getElementById('productGrid')!;
  const empty = document.getElementById('emptyState')!;
  const count = document.getElementById('productCount')!;

  count.textContent = `${filteredProducts.length} producto${filteredProducts.length !== 1 ? 's' : ''} encontrado${filteredProducts.length !== 1 ? 's' : ''}`;

  if (filteredProducts.length === 0) {
    grid.innerHTML = '';
    empty.classList.remove('hidden');
    return;
  }

  empty.classList.add('hidden');
  grid.innerHTML = filteredProducts.map(p => `
    <div class="bg-white rounded-xl border border-gray-100 overflow-hidden hover:shadow-md transition-shadow cursor-pointer product-card"
         data-id="${p.id}">
      <div class="relative h-48 bg-gray-100">
        ${p.imagen
          ? `<img src="${p.imagen}" alt="${p.nombre}" class="w-full h-full object-cover"
                onerror="this.onerror=null;this.src='/placeholder.svg'" />`
          : `<div class="w-full h-full flex items-center justify-center text-gray-300 text-sm">Sin imagen</div>`
        }
        ${!p.disponible
          ? `<div class="absolute inset-0 bg-black bg-opacity-50 flex items-center justify-center">
               <span class="badge bg-red-100 text-red-700 text-sm font-semibold">No disponible</span>
             </div>`
          : `<span class="absolute top-2 right-2 badge bg-green-100 text-green-700">Disponible</span>`
        }
      </div>
      <div class="p-4">
        <p class="text-xs text-orange-500 font-medium mb-1">${p.categoria.nombre}</p>
        <h3 class="font-semibold text-gray-900 text-sm mb-1 line-clamp-1">${p.nombre}</h3>
        <p class="text-xs text-gray-500 mb-3 line-clamp-2">${p.descripcion ?? ''}</p>
        <div class="flex items-center justify-between">
          <span class="text-orange-500 font-bold">${formatPrice(p.precio)}</span>
          <button class="btn-primary text-xs py-1.5 px-3 add-to-cart" data-id="${p.id}"
            ${!p.disponible ? 'disabled' : ''}>
            Agregar
          </button>
        </div>
      </div>
    </div>
  `).join('');

  document.querySelectorAll('.product-card').forEach(card => {
    card.addEventListener('click', (e) => {
      const target = e.target as HTMLElement;
      if (target.closest('.add-to-cart')) return;
      const id = (card as HTMLElement).dataset.id;
      window.location.href = `/src/pages/store/productDetail/index.html?id=${id}`;
    });
  });

  document.querySelectorAll('.add-to-cart').forEach(btn => {
    btn.addEventListener('click', (e) => {
      e.stopPropagation();
      const id = Number((btn as HTMLElement).dataset.id);
      window.location.href = `/src/pages/store/productDetail/index.html?id=${id}`;
    });
  });
}

document.getElementById('searchInput')?.addEventListener('input', applyFilters);
document.getElementById('sortSelect')?.addEventListener('change', applyFilters);

document.getElementById('mobileSidebarToggle')?.addEventListener('click', () => {
  document.getElementById('sidebar')?.classList.toggle('hidden');
});
document.getElementById('toggleSidebar')?.addEventListener('click', () => {
  document.getElementById('sidebar')?.classList.add('hidden');
});

loadData().catch(console.error);
