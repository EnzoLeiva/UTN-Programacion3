export type Rol = 'ADMIN' | 'USUARIO';
export type Estado = 'PENDIENTE' | 'CONFIRMADO' | 'TERMINADO' | 'CANCELADO';
export type FormaPago = 'TARJETA' | 'TRANSFERENCIA' | 'EFECTIVO';

export interface Usuario {
  id: number;
  nombre: string;
  apellido: string;
  mail: string;
  celular?: string;
  rol: Rol;
}

export interface Categoria {
  id: number;
  nombre: string;
  descripcion?: string;
  imagen?: string;
}

export interface Producto {
  id: number;
  nombre: string;
  descripcion?: string;
  precio: number;
  stock: number;
  imagen?: string;
  disponible: boolean;
  categoria: Categoria;
}

export interface DetallePedido {
  id: number;
  cantidad: number;
  subtotal: number;
  producto: Producto;
}

export interface Pedido {
  id: number;
  fecha: string;
  estado: Estado;
  total: number;
  formaPago: FormaPago;
  idUsuario: number;
  nombreUsuario: string;
  detalles: DetallePedido[];
}

export interface CartItem {
  producto: Producto;
  cantidad: number;
}

export interface LoginRequest {
  mail: string;
  password: string;
}

export interface RegisterRequest {
  nombre: string;
  apellido: string;
  mail: string;
  celular?: string;
  password: string;
}

export interface CreatePedidoRequest {
  estado: Estado;
  formaPago: FormaPago;
  idUsuario: number;
  detallePedido: { idProducto: number; cantidad: number }[];
}

export interface UpdatePedidoRequest {
  estado?: Estado;
  formaPago?: FormaPago;
}

export interface CreateCategoriaRequest {
  nombre: string;
  descripcion?: string;
  imagen?: string;
}

export interface CreateProductoRequest {
  nombre: string;
  descripcion?: string;
  precio: number;
  stock: number;
  imagen?: string;
  disponible?: boolean;
  idCategoria: number;
}

export interface ApiError {
  status: number;
  message: string;
  timestamp: string;
  errors?: Record<string, string>;
}
