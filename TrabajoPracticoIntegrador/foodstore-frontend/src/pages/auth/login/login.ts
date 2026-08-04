import { authApi, getApiError } from '../../../utils/api';
import { saveUser, isAuthenticated, redirectByRole } from '../../../utils/auth';

if (isAuthenticated()) {
  redirectByRole();
}

const form = document.getElementById('loginForm') as HTMLFormElement;
const mailInput = document.getElementById('mail') as HTMLInputElement;
const passwordInput = document.getElementById('password') as HTMLInputElement;
const mailError = document.getElementById('mailError') as HTMLParagraphElement;
const passwordError = document.getElementById('passwordError') as HTMLParagraphElement;
const globalError = document.getElementById('globalError') as HTMLParagraphElement;
const submitBtn = document.getElementById('submitBtn') as HTMLButtonElement;

function clearErrors() {
  mailError.classList.add('hidden');
  passwordError.classList.add('hidden');
  globalError.classList.add('hidden');
}

function showError(el: HTMLParagraphElement, msg: string) {
  el.textContent = msg;
  el.classList.remove('hidden');
}

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  clearErrors();

  const mail = mailInput.value.trim();
  const password = passwordInput.value;

  let valid = true;
  if (!mail) {
    showError(mailError, 'El email es obligatorio');
    valid = false;
  }
  if (!password) {
    showError(passwordError, 'La contraseña es obligatoria');
    valid = false;
  }
  if (!valid) return;

  submitBtn.disabled = true;
  submitBtn.textContent = 'Ingresando...';

  try {
    const user = await authApi.login({ mail, password });
    saveUser(user);
    redirectByRole();
  } catch (err) {
    showError(globalError, getApiError(err, 'Error al iniciar sesión'));
    submitBtn.disabled = false;
    submitBtn.textContent = 'Ingresar';
  }
});
