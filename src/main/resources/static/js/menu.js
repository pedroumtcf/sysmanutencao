document.addEventListener("DOMContentLoaded", function () {
    const header = document.querySelector(".topo");
    const nav    = header ? header.querySelector("nav") : null;
    if (!header || !nav) return;

    // Cria o botão hambúrguer
    const btn = document.createElement("button");
    btn.className = "btn-menu";
    btn.setAttribute("aria-label", "Abrir menu");
    btn.innerHTML = "<span></span><span></span><span></span>";

    // Garante que h1 exista no header
    let titulo = header.querySelector("h1");
    if (!titulo) {
        titulo = document.createElement("h1");
        titulo.textContent = "SysManutenção";
        titulo.style.cssText = "color:white;font-size:1rem;margin:0;";
        header.insertBefore(titulo, nav);
    }

    // Insere o botão entre o h1 e o nav
    header.insertBefore(btn, nav);

    // Toggle abrir/fechar
    btn.addEventListener("click", function (e) {
        e.stopPropagation();
        const aberto = nav.classList.toggle("aberto");
        btn.classList.toggle("aberto", aberto);
        btn.setAttribute("aria-label", aberto ? "Fechar menu" : "Abrir menu");
    });

    // Fecha ao clicar fora
    document.addEventListener("click", function () {
        nav.classList.remove("aberto");
        btn.classList.remove("aberto");
    });

    // Fecha ao clicar em um link do menu
    nav.querySelectorAll("a").forEach(function (link) {
        link.addEventListener("click", function () {
            nav.classList.remove("aberto");
            btn.classList.remove("aberto");
        });
    });
});