import { requireUsuario as requireAuth, getUser } from '../../../utils/auth';
import { pedidoApi, getApiError } from '../../../utils/api';
import { renderNavbar } from '../../../components/navbar';
import { formatPrice } from '../../../utils/format';
import { getCart, updateCartItem, removeFromCart, clearCart, getCartTotal } from '../../../utils/cart';
import type { CartItem, FormaPago } from '../../../types';

if (!requireAuth()) throw new Error('Not authenticated');

renderNavbar(document.getElementById('navbar')!, '');

const SHIPPING = 500;

function renderCart() {
  const items = getCart();
  const container = document.getElementById('cartContent')!;

  if (items.length === 0) {
    container.innerHTML = `
      <div class="text-center py-16">
        <h3 class="text-xl font-semibold text-gray-700">Tu carrito está vacío</h3>
        <p class="text-gray-500 mt-2 mb-6">Agregá productos desde el catálogo</p>
        <a href="/src/pages/store/home/index.html" class="btn-primary">
          Ver catálogo
        </a>
      </div>
    `;
    return;
  }

  const subtotal = getCartTotal();
  const total = subtotal + SHIPPING;

  container.innerHTML = `
    <div class="grid lg:grid-cols-3 gap-6">
      <div class="lg:col-span-2 space-y-3">
        ${items.map(item => renderCartItem(item)).join('')}

        <button id="clearCartBtn"
          class="text-red-500 hover:text-red-700 text-sm font-medium flex items-center gap-2 transition-colors mt-2">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"/>
          </svg>
          Vaciar Carrito
        </button>
      </div>

      <div class="lg:col-span-1">
        <div class="card sticky top-24">
          <h2 class="font-bold text-gray-900 text-lg mb-4">Resumen del Pedido</h2>

          <div class="space-y-3 mb-4">
            <div class="flex justify-between text-sm text-gray-600">
              <span>Subtotal</span>
              <span>${formatPrice(subtotal)}</span>
            </div>
            <div class="flex justify-between text-sm text-gray-600">
              <span>Envío</span>
              <span>${formatPrice(SHIPPING)}</span>
            </div>
          </div>

          <div class="border-t pt-4 mb-6">
            <div class="flex justify-between font-bold text-gray-900 text-lg">
              <span>Total</span>
              <span class="text-orange-500">${formatPrice(total)}</span>
            </div>
          </div>

          <button id="checkoutBtn" class="btn-primary w-full py-3">
            Proceder al Pago
          </button>
        </div>
      </div>
    </div>
  `;

  attachEvents(items);
}

function renderCartItem(item: CartItem): string {
  return `
    <div class="card flex items-center gap-4" data-product-id="${item.producto.id}">
      <div class="w-20 h-20 bg-gray-100 rounded-lg flex-shrink-0 overflow-hidden">
        ${item.producto.imagen
          ? `<img src="${item.producto.imagen}" alt="${item.producto.nombre}" class="w-full h-full object-cover" />`
          : `<div class="w-full h-full flex items-center justify-center text-gray-300 text-xs">Sin imagen</div>`
        }
      </div>

      <div class="flex-1 min-w-0">
        <h3 class="font-semibold text-gray-900 text-sm truncate">${item.producto.nombre}</h3>
        <p class="text-orange-500 font-medium">${formatPrice(item.producto.precio)} c/u</p>
        <p class="text-sm text-gray-500 mt-1">Subtotal: ${formatPrice(item.producto.precio * item.cantidad)}</p>
      </div>

      <div class="flex items-center gap-2 flex-shrink-0">
        <button class="decrease-btn w-8 h-8 rounded-full bg-gray-100 hover:bg-gray-200 flex items-center justify-center font-bold transition-colors"
          data-id="${item.producto.id}" data-stock="${item.producto.stock}">−</button>
        <span class="w-6 text-center font-semibold">${item.cantidad}</span>
        <button class="increase-btn w-8 h-8 rounded-full bg-gray-100 hover:bg-gray-200 flex items-center justify-center font-bold transition-colors"
          data-id="${item.producto.id}" data-stock="${item.producto.stock}">+</button>
      </div>

      <button class="remove-btn text-red-400 hover:text-red-600 transition-colors ml-2"
        data-id="${item.producto.id}">
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
        </svg>
      </button>
    </div>
  `;
}

function attachEvents(items: CartItem[]) {
  document.getElementById('clearCartBtn')?.addEventListener('click', () => {
    if (confirm('¿Vaciar el carrito?')) {
      clearCart();
      renderCart();
      renderNavbar(document.getElementById('navbar')!, '');
    }
  });

  document.getElementById('checkoutBtn')?.addEventListener('click', () => {
    showCheckoutModal();
  });

  document.querySelectorAll('.decrease-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      const id = Number((btn as HTMLElement).dataset.id);
      const item = items.find(i => i.producto.id === id)!;
      if (item.cantidad <= 1) {
        removeFromCart(id);
      } else {
        updateCartItem(id, item.cantidad - 1, item.producto.stock);
      }
      renderCart();
      renderNavbar(document.getElementById('navbar')!, '');
    });
  });

  document.querySelectorAll('.increase-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      const id = Number((btn as HTMLElement).dataset.id);
      const stock = Number((btn as HTMLElement).dataset.stock);
      const item = items.find(i => i.producto.id === id)!;
      try {
        updateCartItem(id, item.cantidad + 1, stock);
        renderCart();
        renderNavbar(document.getElementById('navbar')!, '');
      } catch (err) {
        alert(getApiError(err, 'Stock insuficiente'));
      }
    });
  });

  document.querySelectorAll('.remove-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      const id = Number((btn as HTMLElement).dataset.id);
      removeFromCart(id);
      renderCart();
      renderNavbar(document.getElementById('navbar')!, '');
    });
  });
}

function showCheckoutModal() {
  const modal = document.getElementById('checkoutModal')!;
  const subtotal = getCartTotal();
  const total = subtotal + SHIPPING;

  (document.getElementById('modalSubtotal') as HTMLSpanElement).textContent = formatPrice(subtotal);
  (document.getElementById('modalTotal') as HTMLSpanElement).textContent = formatPrice(total);

  modal.classList.remove('hidden');
}

document.getElementById('closeModal')?.addEventListener('click', () => {
  document.getElementById('checkoutModal')?.classList.add('hidden');
});

document.getElementById('checkoutModal')?.addEventListener('click', (e) => {
  if (e.target === document.getElementById('checkoutModal')) {
    document.getElementById('checkoutModal')?.classList.add('hidden');
  }
});

document.getElementById('checkoutForm')?.addEventListener('submit', async (e) => {
  e.preventDefault();

  const telefono = (document.getElementById('telefono') as HTMLInputElement).value.trim();
  const formaPago = (document.getElementById('formaPago') as HTMLSelectElement).value as FormaPago;
  const telefonoError = document.getElementById('telefonoError')!;
  const formaPagoError = document.getElementById('formaPagoError')!;
  const checkoutError = document.getElementById('checkoutError')!;
  const confirmBtn = document.getElementById('confirmBtn') as HTMLButtonElement;

  telefonoError.classList.add('hidden');
  formaPagoError.classList.add('hidden');
  checkoutError.classList.add('hidden');

  let valid = true;
  if (!telefono) { telefonoError.classList.remove('hidden'); valid = false; }
  if (!formaPago) { formaPagoError.classList.remove('hidden'); valid = false; }
  if (!valid) return;

  const user = getUser()!;
  const items = getCart();

  confirmBtn.disabled = true;
  confirmBtn.textContent = 'Confirmando...';

  try {
    await pedidoApi.create({
      estado: 'PENDIENTE',
      formaPago,
      idUsuario: user.id,
      detallePedido: items.map(i => ({ idProducto: i.producto.id, cantidad: i.cantidad }))
    });

    clearCart();
    document.getElementById('checkoutModal')?.classList.add('hidden');

    document.getElementById('cartContent')!.innerHTML = `
      <div class="text-center py-16">
        <h3 class="text-xl font-semibold text-gray-700">Pedido confirmado</h3>
        <p class="text-gray-500 mt-2 mb-6">Tu pedido fue recibido y está siendo procesado.</p>
        <a href="/src/pages/client/orders/index.html" class="btn-primary">
          Ver mis pedidos
        </a>
      </div>
    `;
  } catch (err) {
    checkoutError.textContent = getApiError(err, 'Error al confirmar el pedido');
    checkoutError.classList.remove('hidden');
    confirmBtn.disabled = false;
    confirmBtn.textContent = 'Confirmar Pedido';
  }
});

renderCart();
