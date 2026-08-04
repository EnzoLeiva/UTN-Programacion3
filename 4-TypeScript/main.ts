import { checkAuhtUser } from "./src/utils/auth";

const currentPath = window.location.pathname;

if (currentPath.includes("/pages/admin/")) {
  checkAuhtUser(
    "/src/pages/auth/login/login.html", 
    "/src/pages/client/home/home.html", 
    "admin"
  );
}

if (currentPath.includes("/pages/client/")) {
  checkAuhtUser(
    "/src/pages/auth/login/login.html", 
    "/src/pages/admin/home/home.html", 
    "client"
  );
}