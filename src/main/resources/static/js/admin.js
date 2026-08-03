/**
 * admin.js — lógica do Painel de Controle (somente admin).
 * Requer auth-guard.js carregado ANTES (fornece fetchAutenticado e verificarTipoUsuario).
 */

const API_URL = window.location.origin + "/api";

document.addEventListener("DOMContentLoaded", () => {
    verificarTipoUsuario("admin");
    const u = JSON.parse(sessionStorage.getItem("usuarioLogado") || "{}");
    const elNome = document.getElementById("adminNome");
    if (elNome) elNome.textContent = u.nome || "Administrador";
    abrirAba("acessos");
});

function sairAdmin() {
    sessionStorage.removeItem("usuarioLogado");
    sessionStorage.removeItem("jwtToken");
    window.location.href = "admin-login.html";
}

function toast(msg) {
    const t = document.getElementById("toast");
    if (!t) { alert(msg); return; }
    t.textContent = msg;
    t.classList.add("show");
    setTimeout(() => t.classList.remove("show"), 2500);
}

function fmtData(iso) {
    if (!iso) return "—";
    try { return new Date(iso).toLocaleString("pt-BR"); } catch (e) { return iso; }
}

function esc(txt) {
    if (txt == null) return "";
    return String(txt)
        .replace(/&/g, "&amp;").replace(/</g, "&lt;")
        .replace(/>/g, "&gt;").replace(/"/g, "&quot;");
}

function abrirAba(nome) {
    document.querySelectorAll(".painel-aba").forEach(b => b.classList.remove("ativa"));
    document.querySelectorAll(".painel-secao").forEach(s => s.classList.remove("ativa"));
    const btn = document.querySelector(`.painel-aba[data-aba="${nome}"]`);
    const sec = document.getElementById("secao-" + nome);
    if (btn) btn.classList.add("ativa");
    if (sec) sec.classList.add("ativa");

    if (nome === "acessos")   carregarAcessos();
    if (nome === "usuarios")  carregarUsuarios();
    if (nome === "conversas") carregarConversas();
    if (nome === "posts")     carregarPosts();
    if (nome === "anuncios")  carregarAnuncios();
}

// ── ACESSOS ──
let acessosCache = [];
async function carregarAcessos() {
    const cont = document.getElementById("listaAcessos");
    cont.innerHTML = "<p class='vazio'>Carregando acessos...</p>";
    try {
        const r = await fetchAutenticado(`${API_URL}/admin/acessos`);
        acessosCache = await r.json();
        renderAcessos();
    } catch (e) { cont.innerHTML = "<p class='vazio'>Erro ao carregar acessos.</p>"; }
}

function renderAcessos() {
    const cont = document.getElementById("listaAcessos");
    const resumo = document.getElementById("acessosResumo");
    const fNome = (document.getElementById("filtroAcessoNome").value || "").trim().toLowerCase();
    const fRegiao = (document.getElementById("filtroAcessoRegiao").value || "").trim().toLowerCase();

    const filtrados = acessosCache.filter(a => {
        const okNome = !fNome || (a.usuarioNome || "").toLowerCase().includes(fNome);
        const local = `${a.cidade || ""} ${a.regiao || ""} ${a.pais || ""}`.toLowerCase();
        const okRegiao = !fRegiao || local.includes(fRegiao);
        return okNome && okRegiao;
    });

    // Resumo: total geral + total exibido + usuários únicos
    const unicos = new Set(acessosCache.map(a => a.usuarioEmail)).size;
    resumo.innerHTML = `
        <div class="resumo-card">
            <div class="num">${acessosCache.length}</div>
            <div class="rotulo">Total de acessos</div>
        </div>
        <div class="resumo-card">
            <div class="num">${unicos}</div>
            <div class="rotulo">Usuários distintos</div>
        </div>
        <div class="resumo-card destaque">
            <div class="num">${filtrados.length}</div>
            <div class="rotulo">Exibidos no filtro</div>
        </div>`;

    if (!acessosCache.length) { cont.innerHTML = "<p class='vazio'>Nenhum acesso registrado ainda.</p>"; return; }
    if (!filtrados.length) { cont.innerHTML = "<p class='vazio'>Nenhum acesso corresponde ao filtro.</p>"; return; }

    let html = `<table class="tabela"><thead><tr>
        <th>Data/Hora</th><th>Nome</th><th>E-mail</th><th>Tipo</th>
        <th>Telefone</th><th>Cidade</th><th>Região</th><th>País</th>
        <th>IP</th><th>Dispositivo</th></tr></thead><tbody>`;
    filtrados.forEach(a => {
        html += `<tr>
            <td>${fmtData(a.dataHora)}</td>
            <td>${esc(a.usuarioNome)}</td>
            <td>${esc(a.usuarioEmail)}</td>
            <td><span class="tag tag-${esc(a.tipoUsuario)}">${esc(a.tipoUsuario)}</span></td>
            <td>${esc(a.telefone) || "—"}</td>
            <td>${esc(a.cidade) || "—"}</td>
            <td>${esc(a.regiao) || "—"}</td>
            <td>${esc(a.pais) || "—"}</td>
            <td>${esc(a.ip)}</td>
            <td class="ua" title="${esc(a.userAgent)}">${esc((a.userAgent || "").substring(0, 40))}</td>
        </tr>`;
    });
    html += "</tbody></table>";
    cont.innerHTML = html;
}

function limparFiltrosAcessos() {
    document.getElementById("filtroAcessoNome").value = "";
    document.getElementById("filtroAcessoRegiao").value = "";
    renderAcessos();
}

// ── USUÁRIOS ──
let usuariosCache = [];
async function carregarUsuarios() {
    const cont = document.getElementById("listaUsuarios");
    cont.innerHTML = "<p class='vazio'>Carregando usuários...</p>";
    try {
        const r = await fetchAutenticado(`${API_URL}/admin/usuarios`);
        usuariosCache = await r.json();
        renderUsuarios();
    } catch (e) { cont.innerHTML = "<p class='vazio'>Erro ao carregar usuários.</p>"; }
}

function renderUsuarios() {
    const cont = document.getElementById("listaUsuarios");
    const fNome = (document.getElementById("filtroUsuarioNome").value || "").trim().toLowerCase();
    const lista = usuariosCache.filter(u => !fNome || (u.nome || "").toLowerCase().includes(fNome));

    if (!usuariosCache.length) { cont.innerHTML = "<p class='vazio'>Nenhum usuário.</p>"; return; }
    if (!lista.length) { cont.innerHTML = "<p class='vazio'>Nenhum usuário corresponde ao filtro.</p>"; return; }

    let html = `<table class="tabela"><thead><tr>
        <th>ID</th><th>Nome</th><th>E-mail</th><th>Tipo</th>
        <th>Cidade</th><th>Status</th><th>Ações</th></tr></thead><tbody>`;
    lista.forEach(u => {
        const bloqueado = u.bloqueado === true;
        const ehAdmin = (u.tipoUsuario || "").toLowerCase() === "admin";
        const statusHtml = bloqueado
            ? `<span class="status-bloqueado">Bloqueado</span>`
            : `<span class="status-ativo">Ativo</span>`;
        let acoes = "—";
        if (!ehAdmin) {
            acoes = `
                <button class="btn-mini ${bloqueado ? 'btn-verde' : 'btn-amarelo'}"
                        onclick="alternarBloqueio(${u.id}, ${!bloqueado})">
                    ${bloqueado ? "Desbloquear" : "Bloquear"}
                </button>
                <button class="btn-mini btn-vermelho" onclick="excluirUsuario(${u.id}, '${esc(u.nome)}')">
                    Excluir
                </button>`;
        }
        html += `<tr>
            <td>${u.id}</td>
            <td>${esc(u.nome)}</td>
            <td>${esc(u.email)}</td>
            <td><span class="tag tag-${esc(u.tipoUsuario)}">${esc(u.tipoUsuario)}</span></td>
            <td>${esc(u.cidade) || "—"}</td>
            <td>${statusHtml}</td>
            <td>${acoes}</td>
        </tr>`;
    });
    html += "</tbody></table>";
    cont.innerHTML = html;
}

function limparFiltroUsuarios() {
    document.getElementById("filtroUsuarioNome").value = "";
    renderUsuarios();
}

async function alternarBloqueio(id, bloquear) {
    try {
        const r = await fetchAutenticado(`${API_URL}/admin/usuarios/${id}/bloqueio`, {
            method: "PUT", body: JSON.stringify({ bloquear })
        });
        if (!r.ok) throw new Error(await r.text());
        toast(bloquear ? "Usuário bloqueado." : "Usuário desbloqueado.");
        carregarUsuarios();
    } catch (e) { toast(e.message || "Erro."); }
}

async function excluirUsuario(id, nome) {
    if (!confirm(`Excluir o usuário "${nome}"? Os posts dele também serão removidos. Esta ação é permanente.`)) return;
    try {
        const r = await fetchAutenticado(`${API_URL}/admin/usuarios/${id}`, { method: "DELETE" });
        if (!r.ok) throw new Error(await r.text());
        toast("Usuário excluído.");
        carregarUsuarios();
    } catch (e) { toast(e.message || "Erro."); }
}

// ── CONVERSAS ──
let conversasCache = [];
let conversasGrupos = [];
async function carregarConversas() {
    const cont = document.getElementById("listaConversas");
    cont.innerHTML = "<p class='vazio'>Carregando conversas...</p>";
    document.getElementById("detalheConversa").innerHTML = "";
    try {
        const r = await fetchAutenticado(`${API_URL}/admin/mensagens`);
        const msgs = await r.json();
        conversasCache = msgs;
        const grupos = {};
        msgs.forEach(m => {
            const par = [m.remetenteEmail, m.destinatarioEmail].sort();
            const chave = par.join("|");
            if (!grupos[chave]) grupos[chave] = { email1: par[0], email2: par[1], qtd: 0, ultima: null };
            grupos[chave].qtd++;
            if (!grupos[chave].ultima || new Date(m.dataEnvio) > new Date(grupos[chave].ultima)) {
                grupos[chave].ultima = m.dataEnvio;
            }
        });
        conversasGrupos = Object.values(grupos);
        renderConversas();
    } catch (e) { cont.innerHTML = "<p class='vazio'>Erro ao carregar conversas.</p>"; }
}

function renderConversas() {
    const cont = document.getElementById("listaConversas");
    const fEmail = (document.getElementById("filtroConversaEmail").value || "").trim().toLowerCase();
    const arr = conversasGrupos.filter(g =>
        !fEmail || (g.email1 || "").toLowerCase().includes(fEmail) || (g.email2 || "").toLowerCase().includes(fEmail)
    );

    if (!conversasGrupos.length) { cont.innerHTML = "<p class='vazio'>Nenhuma conversa.</p>"; return; }
    if (!arr.length) { cont.innerHTML = "<p class='vazio'>Nenhuma conversa com esse e-mail.</p>"; return; }

    let html = "";
    arr.forEach(g => {
        html += `<div class="conversa-item" onclick="abrirConversa('${esc(g.email1)}','${esc(g.email2)}')">
            <div><strong>${esc(g.email1)}</strong> ↔ <strong>${esc(g.email2)}</strong></div>
            <div class="conversa-meta">${g.qtd} mensagem(ns) · última: ${fmtData(g.ultima)}</div>
        </div>`;
    });
    cont.innerHTML = html;
}

function limparFiltroConversas() {
    document.getElementById("filtroConversaEmail").value = "";
    renderConversas();
}

async function abrirConversa(email1, email2) {
    const det = document.getElementById("detalheConversa");
    det.innerHTML = "<p class='vazio'>Carregando mensagens...</p>";
    try {
        const url = `${API_URL}/admin/conversa?email1=${encodeURIComponent(email1)}&email2=${encodeURIComponent(email2)}`;
        const r = await fetchAutenticado(url);
        const msgs = await r.json();
        let html = `<div class="conversa-header">
            <span>Conversa entre <strong>${esc(email1)}</strong> e <strong>${esc(email2)}</strong></span>
            <button class="btn-mini btn-vermelho" onclick="excluirConversa('${esc(email1)}','${esc(email2)}')">
                Apagar conversa inteira
            </button></div>`;
        if (!msgs.length) {
            html += "<p class='vazio'>Sem mensagens.</p>";
        } else {
            html += "<div class='msgs'>";
            msgs.forEach(m => {
                html += `<div class="msg-linha">
                    <div class="msg-conteudo">
                        <span class="msg-de">${esc(m.remetenteNome || m.remetenteEmail)}:</span>
                        ${esc(m.texto)}
                        <span class="msg-data">${fmtData(m.dataEnvio)}</span>
                    </div>
                    <button class="btn-mini btn-vermelho" onclick="excluirMensagem(${m.id},'${esc(email1)}','${esc(email2)}')">✕</button>
                </div>`;
            });
            html += "</div>";
        }
        det.innerHTML = html;
    } catch (e) { det.innerHTML = "<p class='vazio'>Erro ao abrir conversa.</p>"; }
}

async function excluirMensagem(id, email1, email2) {
    if (!confirm("Apagar esta mensagem?")) return;
    try {
        const r = await fetchAutenticado(`${API_URL}/admin/mensagens/${id}`, { method: "DELETE" });
        if (!r.ok) throw new Error(await r.text());
        toast("Mensagem apagada.");
        abrirConversa(email1, email2);
    } catch (e) { toast(e.message || "Erro."); }
}

async function excluirConversa(email1, email2) {
    if (!confirm("Apagar TODA a conversa entre estes dois usuários? Ação permanente.")) return;
    try {
        const url = `${API_URL}/admin/conversa?email1=${encodeURIComponent(email1)}&email2=${encodeURIComponent(email2)}`;
        const r = await fetchAutenticado(url, { method: "DELETE" });
        if (!r.ok) throw new Error(await r.text());
        toast(await r.text());
        carregarConversas();
    } catch (e) { toast(e.message || "Erro."); }
}

// ── POSTS ──
async function carregarPosts() {
    const cont = document.getElementById("listaPosts");
    cont.innerHTML = "<p class='vazio'>Carregando posts...</p>";
    try {
        const r = await fetchAutenticado(`${API_URL}/admin/posts`);
        const lista = await r.json();
        if (!lista.length) { cont.innerHTML = "<p class='vazio'>Nenhum post.</p>"; return; }
        let html = "";
        lista.forEach(p => {
            const foto = p.fotoBase64 ? `<img class="post-thumb" src="${p.fotoBase64}" alt="">` : "";
            let comentarios = "";
            if (p.comentarios && p.comentarios.length) {
                comentarios = "<div class='post-comentarios'><strong>Comentários:</strong>";
                p.comentarios.forEach(c => {
                    comentarios += `<div class="coment-linha">
                        <span>${esc(c.autorNome || c.autorEmail)}: ${esc(c.texto)}</span>
                        <button class="btn-mini btn-vermelho" onclick="excluirComentario(${c.id})">✕</button>
                    </div>`;
                });
                comentarios += "</div>";
            }
            html += `<div class="post-card-admin">
                ${foto}
                <div class="post-info">
                    <div class="post-topo">
                        <strong>${esc(p.titulo)}</strong>
                        <button class="btn-mini btn-vermelho" onclick="excluirPost(${p.id})">Excluir post</button>
                    </div>
                    <div class="post-autor">${esc(p.profissionalNome)} · ${esc(p.profissionalEmail)} · ${esc(p.cidadeProfissional) || "—"}</div>
                    <p class="post-desc">${esc(p.descricao)}</p>
                    <div class="post-meta">${esc(p.categoria) || ""} · ${fmtData(p.dataPublicacao)} · ${p.curtidas ? p.curtidas.split(",").filter(Boolean).length : 0} curtida(s)</div>
                    ${comentarios}
                </div>
            </div>`;
        });
        cont.innerHTML = html;
    } catch (e) { cont.innerHTML = "<p class='vazio'>Erro ao carregar posts.</p>"; }
}

async function excluirPost(id) {
    if (!confirm("Excluir este post? Os comentários dele também serão removidos.")) return;
    try {
        const r = await fetchAutenticado(`${API_URL}/admin/posts/${id}`, { method: "DELETE" });
        if (!r.ok) throw new Error(await r.text());
        toast("Post excluído.");
        carregarPosts();
    } catch (e) { toast(e.message || "Erro."); }
}

async function excluirComentario(id) {
    if (!confirm("Apagar este comentário?")) return;
    try {
        const r = await fetchAutenticado(`${API_URL}/admin/comentarios/${id}`, { method: "DELETE" });
        if (!r.ok) throw new Error(await r.text());
        toast("Comentário apagado.");
        carregarPosts();
    } catch (e) { toast(e.message || "Erro."); }
}

// ── ANÚNCIOS ──
async function carregarAnuncios() {
    const cont = document.getElementById("listaAnuncios");
    cont.innerHTML = "<p class='vazio'>Carregando anúncios...</p>";
    try {
        const r = await fetchAutenticado(`${API_URL}/admin/anuncios`);
        const lista = await r.json();
        if (!lista.length) { cont.innerHTML = "<p class='vazio'>Nenhum anúncio cadastrado.</p>"; return; }
        let html = "<div class='anuncios-grid'>";
        lista.forEach(a => {
            html += `<div class="anuncio-card ${a.ativo ? '' : 'inativo'}">
                <img src="${a.imagemBase64}" alt="${esc(a.titulo)}">
                <div class="anuncio-info">
                    <strong>${esc(a.titulo)}</strong>
                    <div class="anuncio-meta">Posição: ${esc(a.posicao)} · Público: ${esc(a.publicoAlvo)}</div>
                    <div class="anuncio-meta">${a.ativo ? "🟢 Ativo" : "⚪ Inativo"}</div>
                    ${a.linkDestino ? `<div class="anuncio-meta">🔗 ${esc(a.linkDestino)}</div>` : ""}
                    <div class="anuncio-acoes">
                        <button class="btn-mini btn-amarelo" onclick="alternarAnuncio(${a.id})">${a.ativo ? "Desativar" : "Ativar"}</button>
                        <button class="btn-mini btn-vermelho" onclick="excluirAnuncio(${a.id})">Excluir</button>
                    </div>
                </div>
            </div>`;
        });
        html += "</div>";
        cont.innerHTML = html;
    } catch (e) { cont.innerHTML = "<p class='vazio'>Erro ao carregar anúncios.</p>"; }
}

async function criarAnuncio(e) {
    e.preventDefault();
    const titulo = document.getElementById("anTitulo").value.trim();
    const link = document.getElementById("anLink").value.trim();
    const posicao = document.getElementById("anPosicao").value;
    const publico = document.getElementById("anPublico").value;
    const arquivo = document.getElementById("anImagem").files[0];
    if (!titulo || !arquivo) { toast("Informe o título e a imagem."); return; }

    const fd = new FormData();
    fd.append("titulo", titulo);
    fd.append("linkDestino", link);
    fd.append("posicao", posicao);
    fd.append("publicoAlvo", publico);
    fd.append("imagem", arquivo);

    try {
        // Upload multipart: NÃO usar fetchAutenticado (ele força Content-Type JSON).
        const token = sessionStorage.getItem("jwtToken");
        const r = await fetch(`${API_URL}/admin/anuncios`, {
            method: "POST",
            headers: { "Authorization": `Bearer ${token}` },
            body: fd
        });
        if (!r.ok) throw new Error(await r.text());
        toast("Anúncio criado.");
        document.getElementById("formAnuncio").reset();
        carregarAnuncios();
    } catch (e) { toast(e.message || "Erro ao criar anúncio."); }
}

async function alternarAnuncio(id) {
    try {
        const r = await fetchAutenticado(`${API_URL}/admin/anuncios/${id}/ativo`, { method: "PUT" });
        if (!r.ok) throw new Error(await r.text());
        carregarAnuncios();
    } catch (e) { toast(e.message || "Erro."); }
}

async function excluirAnuncio(id) {
    if (!confirm("Excluir este anúncio?")) return;
    try {
        const r = await fetchAutenticado(`${API_URL}/admin/anuncios/${id}`, { method: "DELETE" });
        if (!r.ok) throw new Error(await r.text());
        toast("Anúncio excluído.");
        carregarAnuncios();
    } catch (e) { toast(e.message || "Erro."); }
}