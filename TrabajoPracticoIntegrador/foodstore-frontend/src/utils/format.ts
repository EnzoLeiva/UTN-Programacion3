export function formatPrice(price: number): string {
  return new Intl.NumberFormat('es-AR', {
    style: 'currency',
    currency: 'ARS'
  }).format(price);
}

export function formatDate(dateStr: string): string {
  const [year, month, day] = dateStr.split('-').map(Number);
  const date = new Date(year, month - 1, day);
  return new Intl.DateTimeFormat('es-AR', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  }).format(date);
}

export function getEstadoLabel(estado: string): string {
  const map: Record<string, string> = {
    PENDIENTE: 'Pendiente',
    CONFIRMADO: 'Confirmado',
    TERMINADO: 'Entregado',
    CANCELADO: 'Cancelado'
  };
  return map[estado] ?? estado;
}

export function getEstadoBadgeClass(estado: string): string {
  const map: Record<string, string> = {
    PENDIENTE: 'bg-yellow-100 text-yellow-800',
    CONFIRMADO: 'bg-blue-100 text-blue-800',
    TERMINADO: 'bg-green-100 text-green-800',
    CANCELADO: 'bg-red-100 text-red-800'
  };
  return map[estado] ?? 'bg-gray-100 text-gray-800';
}

export function getFormaPagoLabel(fp: string): string {
  const map: Record<string, string> = {
    TARJETA: 'Tarjeta',
    TRANSFERENCIA: 'Transferencia',
    EFECTIVO: 'Efectivo'
  };
  return map[fp] ?? fp;
}
