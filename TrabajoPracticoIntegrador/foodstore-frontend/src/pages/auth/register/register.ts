import { authApi, getApiError } from '../../../utils/api';
import { saveUser, isAuthenticated, redirectByRole } from '../../../utils/auth';

if (isAuthenticated()) redirectByRole();

const form = document.getElementById('registerForm') as HTMLFormElement;
const submitBtn = document.getElementById('submitBtn') as HTMLButtonElement;
const globalError = document.getElementById('globalError') as HTMLParagraphElement;

function getField(id: string) {
  return document.getElementById(id) as HTMLInputElement;
}
function getError(id: string) {
  return document.getElementById(id) as HTMLParagraphElement;
}

function clearErrors() {
  ['nombre','apellido','mail','password','global'].forEach(f => {
    const el = getError(`${f}Error`);
    if (el) { el.textContent = ''; el.classList.add('hidden'); }
  });
}

function showError(id: string, msg: string) {
  const el = getError(`${id}Error`);
  if (el) { el.textContent = msg; el.classList.remove('hidden'); }
}

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  clearErrors();

  const nombre = getField('nombre').value.trim();
  const apellido = getField('apellido').value.trim();
  const mail = getField('mail').value.trim();
  const password = getField('password').value;

  let valid = true;
  if (!nombre || nombre.length < 2) { showError('nombre', 'El nombre es obligatorio (mín. 2 caracteres)'); valid = false; }
  if (!apellido || apellido.length < 2) { showError('apellido', 'El apellido es obligatorio (mín. 2 caracteres)'); valid = false; }
  if (!mail) { showError('mail', 'El email es obligatorio'); valid = false; }
  if (!password || password.length < 6) { showError('password', 'La contraseña debe tener al menos 6 caracteres'); valid = false; }
  if (!valid) return;

  submitBtn.disabled = true;
  submitBtn.textContent = 'Registrando...';

  try {
    const user = await authApi.register({ nombre, apellido, mail, password });
    saveUser(user);
    window.location.href = '/src/pages/store/home/index.html';
  } catch (err) {
    const msg = getApiError(err, 'Error al registrarse');
    showError('global', msg);
    submitBtn.disabled = false;
    submitBtn.textContent = 'Registrarse';
  }
});
