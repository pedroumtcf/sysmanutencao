/**
 * auth-guard.js
 * Inclua este script no <head> de todas as páginas protegidas,
 * ANTES de qualquer outro script.
 */
(function () {
    const token = sessionStorage.getItem("jwtToken");
    const usuario = sessionStorage.getItem("usuarioLogado");

    if (!token || !usuario) {
        window.location.replace("login.html");
    }
})();

/**
 * Verifica se o tipo de usuário tem permissão para esta página.
 * @param {string} tipoEsperado - "cliente" ou "profissional"
 */
function verificarTipoUsuario(tipoEsperado) {
    const usuario = JSON.parse(sessionStorage.getItem("usuarioLogado") || "{}");
    if (!usuario || usuario.tipoUsuario !== tipoEsperado) {
        alert("Acesso não autorizado.");
        window.location.replace("login.html");
    }
}

/**
 * Realiza fetch autenticado enviando o token JWT no header.
 * Use no lugar de fetch() para todas as chamadas a rotas protegidas.
 */
async function fetchAutenticado(url, opcoes = {}) {
    const token = sessionStorage.getItem("jwtToken");
    if (!token) {
        window.location.replace("login.html");
        return null;
    }
    const headers = {
        "Authorization": `Bearer ${token}`,
        ...(opcoes.headers || {})
    };
    // ✅ NÃO definir Content-Type quando o corpo é FormData: o navegador precisa
    // gerar "multipart/form-data; boundary=..." sozinho, senão o upload quebra.
    const ehFormData = (typeof FormData !== "undefined") && (opcoes.body instanceof FormData);
    if (!ehFormData && !headers["Content-Type"] && !headers["content-type"]) {
        headers["Content-Type"] = "application/json";
    }
    return fetch(url, { ...opcoes, headers });
}