import type {
  Categoria, Producto, Pedido, Usuario,
  LoginRequest, RegisterRequest,
  CreateCategoriaRequest, CreateProductoRequest,
  CreatePedidoRequest, UpdatePedidoRequest
} from '../types';

async function req<T>(method: string, path: string, body?: unknown): Promise<T> {
  const res = await fetch(`/api${path}`, {
    method,
    headers: { 'Content-Type': 'application/json' },
    ...(body !== undefined && { body: JSON.stringify(body) })
  });
  if (!res.ok) {
    const e = await res.json().catch(() => ({ message: 'Error de red' }));
    throw e;
  }
  if (res.status === 204) return undefined as T;
  return res.json();
}

export const authApi = {
  login: (d: LoginRequest) => req<Usuario>('POST', '/auth/login', d),
  register: (d: RegisterRequest) => req<Usuario>('POST', '/auth/register', d),
};

export const categoriaApi = {
  getAll: () => req<Categoria[]>('GET', '/categories'),
  getById: (id: number) => req<Categoria>('GET', `/categories/${id}`),
  create: (d: CreateCategoriaRequest) => req<Categoria>('POST', '/categories', d),
  update: (id: number, d: Partial<CreateCategoriaRequest>) => req<Categoria>('PUT', `/categories/${id}`, d),
  delete: (id: number) => req<void>('DELETE', `/categories/${id}`),
};

export const productoApi = {
  getAll: () => req<Producto[]>('GET', '/products'),
  getById: (id: number) => req<Producto>('GET', `/products/${id}`),
  getByCategoria: (id: number) => req<Producto[]>('GET', `/products/categoria/${id}`),
  create: (d: CreateProductoRequest) => req<Producto>('POST', '/products', d),
  update: (id: number, d: Partial<CreateProductoRequest>) => req<Producto>('PUT', `/products/${id}`, d),
  delete: (id: number) => req<void>('DELETE', `/products/${id}`),
};

export const pedidoApi = {
  getAll: () => req<Pedido[]>('GET', '/orders'),
  getById: (id: number) => req<Pedido>('GET', `/orders/${id}`),
  getByUsuario: (id: number) => req<Pedido[]>('GET', `/orders/usuario/${id}`),
  create: (d: CreatePedidoRequest) => req<Pedido>('POST', '/orders', d),
  updateStatus: (id: number, d: UpdatePedidoRequest) => req<Pedido>('PATCH', `/orders/${id}/status`, d),
  delete: (id: number) => req<void>('DELETE', `/orders/${id}`),
};

export const usuarioApi = {
  getAll: () => req<Usuario[]>('GET', '/users'),
  getById: (id: number) => req<Usuario>('GET', `/users/${id}`),
  update: (id: number, d: Partial<RegisterRequest>) => req<Usuario>('PUT', `/users/${id}`, d),
  delete: (id: number) => req<void>('DELETE', `/users/${id}`),
};

export function getApiError(err: unknown, fallback = 'Error desconocido'): string {
  if (err && typeof err === 'object' && 'message' in err) {
    return String((err as Record<string, unknown>).message);
  }
  return fallback;
}
