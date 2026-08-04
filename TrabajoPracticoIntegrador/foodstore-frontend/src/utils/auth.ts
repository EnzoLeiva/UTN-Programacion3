import type { Usuario } from '../types';

const USER_KEY = 'foodstore_user';

export function saveUser(user: Usuario): void {
  localStorage.setItem(USER_KEY, JSON.stringify(user));
}

export function getUser(): Usuario | null {
  const raw = localStorage.getItem(USER_KEY);
  if (!raw) return null;
  try {
    return JSON.parse(raw) as Usuario;
  } catch {
    return null;
  }
}

export function logout(): void {
  localStorage.removeItem(USER_KEY);
}

export function isAuthenticated(): boolean {
  return getUser() !== null;
}

export function isAdmin(): boolean {
  return getUser()?.rol === 'ADMIN';
}

export function isUsuario(): boolean {
  return getUser()?.rol === 'USUARIO';
}

export function requireAuth(redirectTo = '/src/pages/auth/login/index.html'): boolean {
  if (!isAuthenticated()) {
    window.location.href = redirectTo;
    return false;
  }
  return true;
}

export function requireAdmin(): boolean {
  if (!isAuthenticated() || !isAdmin()) {
    window.location.href = '/src/pages/auth/login/index.html';
    return false;
  }
  return true;
}

export function requireUsuario(): boolean {
  if (!isAuthenticated() || !isUsuario()) {
    if (!isAuthenticated()) {
      window.location.href = '/src/pages/auth/login/index.html';
    } else {
      window.location.href = '/src/pages/admin/adminHome/index.html';
    }
    return false;
  }
  return true;
}

export function redirectByRole(): void {
  const user = getUser();
  if (!user) {
    window.location.href = '/src/pages/auth/login/index.html';
    return;
  }
  if (user.rol === 'ADMIN') {
    window.location.href = '/src/pages/admin/adminHome/index.html';
  } else {
    window.location.href = '/src/pages/store/home/index.html';
  }
}
