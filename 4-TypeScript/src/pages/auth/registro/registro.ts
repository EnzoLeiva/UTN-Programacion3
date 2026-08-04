import type { IUser } from "../../../types/IUser";
import { navigate } from "../../../utils/navigate";

const form = document.getElementById("form-registro") as HTMLFormElement;
const inputEmail = document.getElementById("email") as HTMLInputElement;
const inputPassword = document.getElementById("password") as HTMLInputElement;

form.addEventListener("submit", (e: SubmitEvent) => {
  e.preventDefault();
  
  const newUser: IUser = {
    email: inputEmail.value,
    password: inputPassword.value,
    role: "client", 
    loggedIn: false,
  };

  const usersStorage = localStorage.getItem("users");
  const users: IUser[] = usersStorage ? JSON.parse(usersStorage) : [];

  const userExists = users.some(u => u.email === newUser.email);
  if (userExists) {
    alert("Este email ya está registrado.");
    return;
  }

  users.push(newUser);
  localStorage.setItem("users", JSON.stringify(users));

  alert("Registro exitoso. Redirigiendo al login...");
  navigate("/src/pages/auth/login/login.html");
});