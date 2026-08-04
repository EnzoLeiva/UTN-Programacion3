import { requireUsuario as requireAuth } from '../../../utils/auth';
import { productoApi, getApiError } from '../../../utils/api';
import { renderNavbar } from '../../../components/navbar';
import { formatPrice } from '../../../utils/format';
import { addToCart } from '../../../utils/cart';
import type { Producto } from '../../../types';

if (!requireAuth()) throw new Error('Not authenticated');

renderNavbar(document.getElementById('navbar')!, 'home');

const params = new URLSearchParams(window.location.search);
const productId = Number(params.get('id'));

if (!productId) {
  window.location.href = '/src/pages/store/home/index.html';
}

let producto: Producto;
let cantidad = 1;

async function loadProduct() {
  try {
    producto = await productoApi.getById(productId);
    renderProduct();
  } catch {
    document.getElementById('productDetail')!.innerHTML = `
      <div class="p-8 text-center">
        <h2 class="text-xl font-semibold text-gray-700">Producto no encontrado</h2>
        <a href="/src/pages/store/home/index.html" class="btn-primary mt-4 inline-block">
          Volver al catálogo
        </a>
      </div>
    `;
  }
}

function renderProduct() {
  const detail = document.getElementById('productDetail')!;
  detail.innerHTML = `
    <div class="grid md:grid-cols-2 gap-0">
      <div class="relative bg-gray-100 flex items-center justify-center min-h-72 md:min-h-96">
        ${producto.imagen
          ? `<img src="${producto.imagen}" alt="${producto.nombre}" class="w-full h-full object-cover max-h-96"
                onerror="this.parentElement.innerHTML='<div class=\\'text-gray-400 text-sm p-8\\'>Sin imagen</div>'" />`
          : `<div class="text-gray-400 text-sm">Sin imagen</div>`
        }
        ${!producto.disponible
          ? `<div class="absolute inset-0 bg-black bg-opacity-40 flex items-center justify-center">
               <span class="badge bg-red-100 text-red-700 text-lg font-bold px-4 py-2">No disponible</span>
             </div>`
          : ''
        }
      </div>

      <div class="p-8 flex flex-col justify-between">
        <div>
          <span class="badge bg-orange-100 text-orange-600 mb-3">${producto.categoria.nombre}</span>
          <h1 class="text-2xl font-bold text-gray-900 mb-2">${producto.nombre}</h1>

          <div class="flex items-center gap-2 mb-4">
            <span class="badge ${producto.disponible ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}">
              ${producto.disponible ? 'Disponible' : 'No disponible'}
            </span>
            <span class="text-sm text-gray-500">Stock: ${producto.stock} unidades</span>
          </div>

          <p class="text-gray-600 text-sm leading-relaxed mb-6">${producto.descripcion ?? 'Sin descripción'}</p>

          <div class="text-3xl font-bold text-orange-500 mb-6">${formatPrice(producto.precio)}</div>

          ${producto.disponible && producto.stock > 0 ? `
          <div class="mb-6">
            <label class="block text-sm font-medium text-gray-700 mb-2">Cantidad</label>
            <div class="flex items-center gap-3">
              <button id="decreaseBtn"
                class="w-10 h-10 rounded-full bg-gray-100 hover:bg-gray-200 flex items-center justify-center text-xl font-bold transition-colors">
                −
              </button>
              <span id="cantidadDisplay" class="text-xl font-semibold w-8 text-center">1</span>
              <button id="increaseBtn"
                class="w-10 h-10 rounded-full bg-gray-100 hover:bg-gray-200 flex items-center justify-center text-xl font-bold transition-colors">
                +
              </button>
              <span class="text-sm text-gray-400 ml-2">(máx. ${producto.stock})</span>
            </div>
          </div>
          ` : ''}
        </div>

        <div class="flex gap-3">
          ${producto.disponible && producto.stock > 0 ? `
          <button id="addToCartBtn" class="btn-primary flex-1 flex items-center justify-center gap-2">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M3 3h2l.4 2M7 13h10l4-9H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2 2 0 100 4 2 2 0 000-4zm-8 2a2 2 0 11-4 0 2 2 0 014 0z"/>
            </svg>
            Agregar al Carrito
          </button>
          ` : `
          <button disabled class="btn-primary flex-1 opacity-50 cursor-not-allowed">
            No disponible
          </button>
          `}
          <button onclick="history.back()" class="btn-secondary px-6">Volver</button>
        </div>
      </div>
    </div>
  `;

  if (producto.disponible && producto.stock > 0) {
    document.getElementById('decreaseBtn')?.addEventListener('click', () => {
      if (cantidad > 1) {
        cantidad--;
        (document.getElementById('cantidadDisplay') as HTMLSpanElement).textContent = String(cantidad);
      }
    });

    document.getElementById('increaseBtn')?.addEventListener('click', () => {
      if (cantidad < producto.stock) {
        cantidad++;
        (document.getElementById('cantidadDisplay') as HTMLSpanElement).textContent = String(cantidad);
      }
    });

    document.getElementById('addToCartBtn')?.addEventListener('click', () => {
      const successMsg = document.getElementById('successMsg')!;
      const errorMsg = document.getElementById('errorMsg')!;
      try {
        addToCart(producto, cantidad);
        successMsg.classList.remove('hidden');
        errorMsg.classList.add('hidden');
        setTimeout(() => successMsg.classList.add('hidden'), 3000);
        renderNavbar(document.getElementById('navbar')!, 'home');
      } catch (err) {
        errorMsg.textContent = getApiError(err, 'Error al agregar al carrito');
        errorMsg.classList.remove('hidden');
        successMsg.classList.add('hidden');
      }
    });
  }
}

loadProduct();
