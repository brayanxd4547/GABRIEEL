document.addEventListener("DOMContentLoaded", () => {
  // Verifica logado
  const userLogged = localStorage.getItem("userLogged");

  // não estiver logado e não estiver na pagina login, redisiona
  const isLoginPage = window.location.pathname.includes("login.html");

  if (!userLogged && !isLoginPage) {
    window.location.href = "login.html";
  }
});