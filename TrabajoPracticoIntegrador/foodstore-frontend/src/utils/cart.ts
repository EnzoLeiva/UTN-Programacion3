import type { CartItem, Producto } from '../types';
import { getUser } from './auth';

function getCartKey(): string {
  const user = getUser();
  return user ? `foodstore_cart_${user.id}` : 'foodstore_cart_guest';
}

export function getCart(): CartItem[] {
  const raw = localStorage.getItem(getCartKey());
  if (!raw) return [];
  try {
    return JSON.parse(raw) as CartItem[];
  } catch {
    return [];
  }
}

function saveCart(items: CartItem[]): void {
  localStorage.setItem(getCartKey(), JSON.stringify(items));
}

export function addToCart(producto: Producto, cantidad: number): void {
  const items = getCart();
  const existing = items.find(i => i.producto.id === producto.id);
  if (existing) {
    const newCantidad = existing.cantidad + cantidad;
    if (newCantidad > producto.stock) {
      throw new Error(`Stock insuficiente. Disponible: ${producto.stock}`);
    }
    existing.cantidad = newCantidad;
  } else {
    if (cantidad > producto.stock) {
      throw new Error(`Stock insuficiente. Disponible: ${producto.stock}`);
    }
    items.push({ producto, cantidad });
  }
  saveCart(items);
}

export function updateCartItem(productoId: number, cantidad: number, stock: number): void {
  if (cantidad > stock) {
    throw new Error(`Stock insuficiente. Disponible: ${stock}`);
  }
  const items = getCart();
  const item = items.find(i => i.producto.id === productoId);
  if (item) {
    item.cantidad = cantidad;
  }
  saveCart(items.filter(i => i.cantidad > 0));
}

export function removeFromCart(productoId: number): void {
  const items = getCart().filter(i => i.producto.id !== productoId);
  saveCart(items);
}

export function clearCart(): void {
  localStorage.removeItem(getCartKey());
}

export function getCartTotal(): number {
  return getCart().reduce((sum, item) => sum + item.producto.precio * item.cantidad, 0);
}

export function getCartCount(): number {
  return getCart().reduce((sum, item) => sum + item.cantidad, 0);
}
