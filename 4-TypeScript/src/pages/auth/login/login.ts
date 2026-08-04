import type { IUser } from "../../../types/IUser";
import { saveUser } from "../../../utils/localstorage";
import { navigate } from "../../../utils/navigate";

const form = document.getElementById("form") as HTMLFormElement;
const inputEmail = document.getElementById("email") as HTMLInputElement;
const inputPassword = document.getElementById("password") as HTMLInputElement;

form.addEventListener("submit", (e: SubmitEvent) => {
  e.preventDefault();

  const usersStorage = localStorage.getItem("users");
  
  if (!usersStorage) {
    alert("No hay usuarios registrados en el sistema.");
    return;
  }

  const users: IUser[] = JSON.parse(usersStorage);

  const validUser = users.find(
    (u) => u.email === inputEmail.value && u.password === inputPassword.value
  );

  if (validUser) {
    // Si existe, armamos la sesión
    const sessionUser: IUser = {
      email: validUser.email,
      role: validUser.role,
      loggedIn: true,
    };

    saveUser(sessionUser);

    if (sessionUser.role === "admin") {
      navigate("/src/pages/admin/home/home.html");
    } else {
      navigate("/src/pages/client/home/home.html");
    }
  } else {
    alert("Credenciales incorrectas.");
  }
});