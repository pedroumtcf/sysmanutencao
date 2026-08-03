const API_URL = window.location.origin + "/api";

let conversaAtual = null;
let intervaloChat = null;

document.addEventListener("DOMContentLoaded", function () {
    configurarLogin();
    configurarCadastro();
    configurarChamado();
    configurarChat();
    carregarChamadosCliente();
    carregarChamadosProfissional();
    iniciarNotificacoes();
});

function exibirMensagem(idElemento, texto, tipo) {
    const msg = document.getElementById(idElemento);
    if (!msg) return;
    msg.className = "mensagem";
    msg.classList.add(tipo);
    msg.textContent = texto;
}

function obterUsuarioLogado() {
    return JSON.parse(sessionStorage.getItem("usuarioLogado"));
}

function sair() {
    sessionStorage.removeItem("usuarioLogado");
    sessionStorage.removeItem("jwtToken");
    window.location.href = "login.html";
}
// ✅ NOVO: abre o perfil público de outro usuário (clique na foto ou no nome)
function abrirPerfilUsuario(email) {
    if (!email) return;
    window.location.href = "usuario-perfil.html?email=" + encodeURIComponent(email);
}

// ✅ Função central para chamadas autenticadas com JWT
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

function configurarLogin() {
    const form = document.getElementById("formLogin");
    if (!form) return;

    form.addEventListener("submit", async function (e) {
        e.preventDefault();

        const email = document.getElementById("email").value.trim();
        const senha = document.getElementById("senha").value.trim();
        const tipoUsuario = document.getElementById("tipoLogin").value.trim();

        if (email === "" || senha === "" || tipoUsuario === "") {
            exibirMensagem("mensagemLogin", "Preencha todos os campos.", "erro");
            return;
        }

        try {
            const resposta = await fetch(`${API_URL}/auth/login`, {
                method: "POST",
                headers: {"Content-Type": "application/json"},
                body: JSON.stringify({email, senha, tipoUsuario})
            });

            if (!resposta.ok) {
                const erro = await resposta.text();
                throw new Error(erro);
            }

            const dados = await resposta.json();

            // ✅ Salva o token JWT e o usuário sem senha
            sessionStorage.setItem("jwtToken", dados.token);
            sessionStorage.setItem("usuarioLogado", JSON.stringify(dados.usuario));

            exibirMensagem("mensagemLogin", "Login realizado com sucesso!", "sucesso");

            setTimeout(() => {
                if (dados.usuario.tipoUsuario === "cliente") {
                    window.location.href = "cliente-dashboard.html";
                } else {
                    window.location.href = "profissional-dashboard.html";
                }
            }, 800);

        } catch (erro) {
            exibirMensagem("mensagemLogin", erro.message, "erro");
        }
    });
}

function configurarCadastro() {
    const form = document.getElementById("formCadastro");
    if (!form) return;

    form.addEventListener("submit", async function (e) {
        e.preventDefault();

        const nome = document.getElementById("nome").value.trim();
        const email = document.getElementById("emailCadastro").value.trim();
        const senha = document.getElementById("senhaCadastro").value.trim();
        const telefone = document.getElementById("telefone").value.trim();
         const endereco    = document.getElementById("endereco").value.trim();
        const cidade      = document.getElementById("cidade").value.trim();
        const tipoUsuario = document.getElementById("tipoUsuario").value.trim();

        const usuario = {nome, email, senha, telefone, endereco, cidade, tipoUsuario};
        try {
            const resposta = await fetch(`${API_URL}/usuarios`, {
                method: "POST",
                headers: {"Content-Type": "application/json"},
                body: JSON.stringify(usuario)
            });

            if (!resposta.ok) {
                const erro = await resposta.text();
                throw new Error(erro);
            }

            exibirMensagem("mensagemCadastro", "Cadastro realizado com sucesso!", "sucesso");
            form.reset();

        } catch (erro) {
            exibirMensagem("mensagemCadastro", erro.message, "erro");
        }
    });
}

// ── CHAMADO COM SUPORTE A FOTO ──────────────────────────────────────────────
function configurarChamado() {
    const form = document.getElementById("formChamado");
    if (!form) return;

    const TIPOS_OK  = ["image/jpeg", "image/png", "image/webp"];
    const MAX_BYTES = 5 * 1024 * 1024;

    const inputFoto        = document.getElementById("inputFoto");
    const uploadArea       = document.getElementById("uploadArea");
    const previewContainer = document.getElementById("previewContainer");
    const previewFoto      = document.getElementById("previewFoto");
    const infoFoto         = document.getElementById("infoFoto");
    const btnRemover       = document.getElementById("btnRemoverFoto");
    const barraUpload      = document.getElementById("barraUpload");
    const progresso        = document.getElementById("progressoUpload");
    const statusUpload     = document.getElementById("statusUpload");

    if (inputFoto && uploadArea) {

        function formatarBytes(b) {
            return b < 1024 * 1024
                ? (b / 1024).toFixed(1) + " KB"
                : (b / 1024 / 1024).toFixed(2) + " MB";
        }

        function validarArquivo(file) {
            if (!TIPOS_OK.includes(file.type)) {
                alert("Formato não suportado. Use JPEG, PNG ou WebP.");
                return false;
            }
            if (file.size > MAX_BYTES) {
                alert("Imagem muito grande. O limite é 5 MB.");
                return false;
            }
            return true;
        }

        function mostrarPreview(file) {
            const reader = new FileReader();
            reader.onload = function(e) {
                previewFoto.src = e.target.result;
                infoFoto.textContent = file.name + " · " + formatarBytes(file.size);
                previewContainer.style.display = "block";
                uploadArea.style.display = "none";
            };
            reader.readAsDataURL(file);
        }

        uploadArea.addEventListener("click", function() {
            inputFoto.click();
        });

        inputFoto.addEventListener("change", function() {
            const file = inputFoto.files[0];
            if (file && validarArquivo(file)) {
                mostrarPreview(file);
            } else {
                inputFoto.value = "";
            }
        });

        if (btnRemover) {
            btnRemover.addEventListener("click", function() {
                inputFoto.value = "";
                previewFoto.src = "";
                previewContainer.style.display = "none";
                uploadArea.style.display = "block";
            });
        }

        uploadArea.addEventListener("dragover", function(e) {
            e.preventDefault();
            uploadArea.classList.add("drag-over");
        });

        uploadArea.addEventListener("dragleave", function() {
            uploadArea.classList.remove("drag-over");
        });

        uploadArea.addEventListener("drop", function(e) {
            e.preventDefault();
            uploadArea.classList.remove("drag-over");
            const file = e.dataTransfer.files[0];
            if (file && validarArquivo(file)) {
                const dt = new DataTransfer();
                dt.items.add(file);
                inputFoto.files = dt.files;
                mostrarPreview(file);
            }
        });
    }

    form.addEventListener("submit", async function (e) {
        e.preventDefault();

        const usuarioLogado = obterUsuarioLogado();
        if (!usuarioLogado || usuarioLogado.tipoUsuario !== "cliente") {
            exibirMensagem("mensagemChamado", "É necessário estar logado como cliente.", "erro");
            return;
        }

   const chamado = {
    titulo:            document.getElementById("tituloChamado").value.trim(),
    descricao:         document.getElementById("descricaoChamado").value.trim(),
    categoria:         document.getElementById("categoria").value.trim(),
    prioridade:        document.getElementById("prioridade").value.trim(),
    status:            "Aberto",
    clienteNome:       usuarioLogado.nome,
    clienteEmail:      usuarioLogado.email,
    cidadeCliente:     usuarioLogado.cidade || "",
    profissionalNome:  "",
    profissionalEmail: ""
};

        // 1) Salva o chamado ✅ com token JWT
        let chamadoSalvo;
        try {
            const resposta = await fetchAutenticado(`${API_URL}/chamados`, {
                method: "POST",
                body: JSON.stringify(chamado)
            });
            if (!resposta.ok) {
                const erro = await resposta.text();
                throw new Error(erro);
            }
            chamadoSalvo = await resposta.json();
        } catch (erro) {
            exibirMensagem("mensagemChamado", erro.message, "erro");
            return;
        }

        // 2) Se tem foto, envia via XHR com token JWT ✅
        const arquivo = inputFoto ? inputFoto.files[0] : null;
        if (arquivo) {
            if (barraUpload) barraUpload.style.display = "block";
            if (statusUpload) statusUpload.textContent = "Enviando foto…";

            const formData = new FormData();
            formData.append("foto", arquivo);

            await new Promise(function(resolve, reject) {
                const xhr = new XMLHttpRequest();
                xhr.open("POST", `${API_URL}/chamados/${chamadoSalvo.id}/foto`);

                // ✅ Envia o token JWT no header do XHR
                const token = sessionStorage.getItem("jwtToken");
                if (token) {
                    xhr.setRequestHeader("Authorization", "Bearer " + token);
                }

                xhr.upload.onprogress = function(ev) {
                    if (ev.lengthComputable && progresso) {
                        const pct = Math.round(ev.loaded / ev.total * 100);
                        progresso.value = pct;
                        if (statusUpload) statusUpload.textContent = "Enviando foto… " + pct + "%";
                    }
                };

                xhr.onload = function() {
                    if (xhr.status >= 200 && xhr.status < 300) {
                        if (statusUpload) statusUpload.textContent = "Foto enviada!";
                        resolve();
                    } else {
                        reject(new Error(xhr.responseText || "Erro ao enviar foto."));
                    }
                };

                xhr.onerror = function() {
                    reject(new Error("Falha de rede ao enviar foto."));
                };

                xhr.send(formData);
            }).catch(function(err) {
                if (statusUpload) statusUpload.textContent = "Aviso: " + err.message;
            });
        }

        // 3) Feedback e limpeza
        exibirMensagem("mensagemChamado", "Chamado enviado com sucesso!", "sucesso");
        form.reset();
        if (previewContainer) previewContainer.style.display = "none";
        if (uploadArea) uploadArea.style.display = "block";
        setTimeout(function() {
            if (barraUpload) barraUpload.style.display = "none";
            if (progresso) progresso.value = 0;
        }, 2000);
    });
}
// ── FIM CHAMADO ─────────────────────────────────────────────────────────────

async function carregarChamadosCliente() {
    const tabela = document.getElementById("tabelaCliente");
    if (!tabela) return;

    const usuarioLogado = obterUsuarioLogado();
    if (!usuarioLogado) {
        tabela.innerHTML = `<tr><td colspan="6">Faça login para visualizar seus chamados.</td></tr>`;
        return;
    }

    try {
        // ✅ Com token JWT
        const resposta = await fetchAutenticado(`${API_URL}/chamados/cliente/${usuarioLogado.email}`);
        const chamados = await resposta.json();
        tabela.innerHTML = "";

        if (chamados.length === 0) {
            tabela.innerHTML = `<tr><td colspan="6">Nenhum chamado encontrado.</td></tr>`;
            return;
        }

        chamados.sort((a, b) => new Date(b.dataAbertura) - new Date(a.dataAbertura));

        chamados.forEach(chamado => {
            tabela.innerHTML += `
                <tr>
                    <td>${chamado.id}</td>
                    <td>${chamado.titulo}</td>
                    <td>${chamado.categoria}</td>
                    <td>${chamado.status}</td>
                    <td>${chamado.prioridade}</td>
                    <td>${chamado.profissionalNome || "Não atribuído"}</td>
                </tr>
            `;
        });

    } catch {
        tabela.innerHTML = `<tr><td colspan="6">Erro ao carregar chamados.</td></tr>`;
    }
}

// ── CARREGAR CHAMADOS PROFISSIONAL ──────────────────────────────────────────
async function carregarChamadosProfissional() {
    const tabela = document.getElementById("tabelaProfissional");
    if (!tabela) return;

    const usuarioLogado = obterUsuarioLogado();
    if (!usuarioLogado) return;

    try {
        // ✅ Com token JWT
        const resposta = await fetchAutenticado(`${API_URL}/chamados`);
        const todos = await resposta.json();

        const meusAtendimentos = todos.filter(function(c) {
            return c.profissionalEmail === usuarioLogado.email
                && c.status
                && c.status.toLowerCase() !== "aberto";
        });

        tabela.innerHTML = "";

        if (meusAtendimentos.length === 0) {
            tabela.innerHTML = `<tr><td colspan="6">Nenhum atendimento encontrado.</td></tr>`;
            return;
        }

        meusAtendimentos.forEach(function(chamado) {
            const colFoto = chamado.fotoBase64
                ? `<button class="btn-foto" onclick='abrirModal(${JSON.stringify(chamado.fotoBase64)}, ${JSON.stringify(chamado.fotoNome)})'>📷 Ver foto</button>`
                : `<span class="sem-foto">Sem foto</span>`;

            tabela.innerHTML += `
                <tr>
                    <td>${chamado.id}</td>
                    <td>${chamado.titulo}</td>
                    <td>${chamado.clienteNome}</td>
                    <td>${chamado.status}</td>
                    <td>${colFoto}</td>
                    <td>
                        <button onclick="atualizarStatusChamado(${chamado.id}, 'Finalizado')">Finalizar</button>
                    </td>
                </tr>
            `;
        });

    } catch {
        tabela.innerHTML = `<tr><td colspan="6">Erro ao carregar atendimentos.</td></tr>`;
    }
}
// ── FIM CARREGAR CHAMADOS PROFISSIONAL ──────────────────────────────────────

async function atualizarStatusChamado(idChamado, novoStatus) {
    const usuarioLogado = obterUsuarioLogado();

    // ✅ Com token JWT
    await fetchAutenticado(`${API_URL}/chamados/${idChamado}/status`, {
        method: "PUT",
        body: JSON.stringify({
            status: novoStatus,
            profissionalNome: usuarioLogado.nome,
            profissionalEmail: usuarioLogado.email
        })
    });

    if (typeof carregarMeusAtendimentos === "function") {
        carregarMeusAtendimentos();
    } else {
        carregarChamadosProfissional();
    }
}

function filtrarChamados(idTabela, idFiltro) {
    const filtro = document.getElementById(idFiltro).value.toLowerCase();
    const linhas = document.querySelectorAll(`#${idTabela} tr`);

    linhas.forEach(linha => {
        if (linha.cells.length < 4) return;
        const status = linha.cells[3].textContent.toLowerCase();
        linha.style.display = filtro === "todos" || status === filtro ? "" : "none";
    });
}

async function configurarChat() {
    const tipoChat = document.body.dataset.chat;
    if (!tipoChat) return;

    const listaContatos = document.getElementById("listaContatos");
    const form          = document.getElementById("formChat");
    const usuarioLogado = obterUsuarioLogado();

    if (!listaContatos || !usuarioLogado) return;

    listaContatos.innerHTML = `<div class="chat-contato">Carregando contatos...</div>`;

    const cidade     = usuarioLogado.cidade ? usuarioLogado.cidade.trim() : "";
    const tipoOposto = tipoChat === "profissional" ? "cliente" : "profissional";

    try {
        // ── 1) Busca chamados "Em andamento" que envolvem o usuário logado ──
        let emailsLiberados = new Set();

        if (tipoChat === "cliente") {
            // Cliente: chamados onde ele é o cliente e têm profissional aceito
            const respChamados = await fetchAutenticado(
                `${window.location.origin}/api/chamados/cliente/${encodeURIComponent(usuarioLogado.email)}`
            );
            const chamados = await respChamados.json();
            chamados.forEach(c => {
                if ("em andamento".equalsIgnoreCase
                    ? "em andamento".equalsIgnoreCase(c.status)
                    : (c.status || "").toLowerCase() === "em andamento") {
                    if (c.profissionalEmail) emailsLiberados.add(c.profissionalEmail.toLowerCase());
                }
            });
        } else {
            // Profissional: chamados que ele aceitou (tem seu email como profissional)
            const respChamados = await fetchAutenticado(
                `${window.location.origin}/api/chamados`
            );
            const chamados = await respChamados.json();
            chamados.forEach(c => {
                if ((c.status || "").toLowerCase() === "em andamento"
                        && c.profissionalEmail
                        && c.profissionalEmail.toLowerCase() === usuarioLogado.email.toLowerCase()) {
                    if (c.clienteEmail) emailsLiberados.add(c.clienteEmail.toLowerCase());
                }
            });
        }

        // ── 2) Busca contatos da cidade ──
        let todosDaCidade = [];

        if (cidade) {
            const resp = await fetchAutenticado(
                `${window.location.origin}/api/usuarios/contatos?cidade=${encodeURIComponent(cidade)}&tipo=${tipoOposto}`
            );
            if (resp.ok) todosDaCidade = await resp.json();
        } else {
            // Fallback sem cidade: usa chamados direto
            const respChamados = await fetchAutenticado(`${window.location.origin}/api/chamados`);
            const chamados = await respChamados.json();
            const vistos = new Set();
            chamados.forEach(c => {
                const email = tipoChat === "cliente" ? c.profissionalEmail : c.clienteEmail;
                const nome  = tipoChat === "cliente" ? c.profissionalNome  : c.clienteNome;
                if (email && !vistos.has(email)) {
                    vistos.add(email);
                    todosDaCidade.push({ nome, email });
                }
            });
        }

        // ── 3) Filtra: só aparece quem tem chamado aceito com o usuário logado ──
        const contatos = todosDaCidade.filter(c =>
            emailsLiberados.has((c.email || "").toLowerCase())
        );

        // ── 4) Renderiza lista ──
        listaContatos.innerHTML = "";

        if (contatos.length === 0) {
            listaContatos.innerHTML = `
                <div class="chat-contato" style="color:#aaa; font-size:0.85rem; padding:16px; text-align:center;">
                    ${emailsLiberados.size === 0
                        ? "Nenhum chamado aceito ainda.<br>O chat é liberado quando um profissional aceitar seu chamado."
                        : "Nenhum contato disponível na sua cidade."
                    }
                </div>`;
            return;
        }

        contatos.forEach(contato => {
            const div = document.createElement("div");
            div.className = "chat-contato";
            div.innerHTML = `<strong>${contato.nome}</strong><span>${contato.email}</span>`;
            div.addEventListener("click", () => selecionarConversa(contato));
            listaContatos.appendChild(div);
        });

        selecionarConversa(contatos[0]);

        if (form) {
            form.addEventListener("submit", async function (e) {
                e.preventDefault();
                const campo = document.getElementById("textoMensagem");
                const texto = campo.value.trim();
                if (texto === "") return;
                await enviarMensagem(texto);
                campo.value = "";
            });
        }

        intervaloChat = setInterval(() => {
            if (conversaAtual) renderizarMensagens(conversaAtual);
        }, 2000);

    } catch (err) {
        listaContatos.innerHTML = `<div class="chat-contato">Erro ao carregar contatos.</div>`;
        console.error("Erro em configurarChat:", err);
    }
}

function selecionarConversa(contato) {
    conversaAtual = contato;
    const nomeContato = document.getElementById("nomeContato");
    const statusContato = document.getElementById("statusContato");
    if (nomeContato) nomeContato.textContent = contato.nome;
    if (statusContato) statusContato.textContent = "Conversa ativa";
    renderizarMensagens(contato);
}

async function enviarMensagem(texto) {
    const usuarioLogado = obterUsuarioLogado();
    const mensagem = {
        remetenteNome: usuarioLogado.nome,
        remetenteEmail: usuarioLogado.email,
        destinatarioNome: conversaAtual.nome,
        destinatarioEmail: conversaAtual.email,
        texto
    };
    // ✅ Com token JWT
    await fetchAutenticado(`${API_URL}/mensagens`, {
        method: "POST",
        body: JSON.stringify(mensagem)
    });
    renderizarMensagens(conversaAtual);
}

async function renderizarMensagens(contato) {
    const chatBox = document.getElementById("chatBox");
    const usuarioLogado = obterUsuarioLogado();
    if (!chatBox || !usuarioLogado || !contato) return;

    // ✅ Com token JWT
    const resposta = await fetchAutenticado(`${API_URL}/mensagens/conversa?email1=${usuarioLogado.email}&email2=${contato.email}`);
    const mensagens = await resposta.json();

    chatBox.innerHTML = "";

    if (mensagens.length === 0) {
        chatBox.innerHTML = `<div class="msg msg-sistema">Nenhuma mensagem ainda.</div>`;
        return;
    }

    mensagens.forEach(msg => {
        const enviadaPorMim = msg.remetenteEmail === usuarioLogado.email;
        const classe = enviadaPorMim ? "msg msg-enviada" : "msg msg-recebida";
        chatBox.innerHTML += `<div class="${classe}">${msg.texto}</div>`;
    });

    chatBox.scrollTop = chatBox.scrollHeight;
}
    
    // ════════════════════════════════════════════════════════════
//  PERFIL DO USUÁRIO
// ════════════════════════════════════════════════════════════

async function carregarPerfil() {
    try {
        const resp = await fetchAutenticado(`${API_URL}/usuarios/me`);
        if (!resp || !resp.ok) return;
        const usuario = await resp.json();

        document.getElementById("perfilNome").value     = usuario.nome     || "";
        document.getElementById("perfilEmail").value    = usuario.email    || "";
        document.getElementById("perfilTelefone").value = usuario.telefone || "";
        document.getElementById("perfilEndereco").value = usuario.endereco || "";
        document.getElementById("perfilCidade").value   = usuario.cidade   || "";

        // ── Atualiza o avatar (foto ou inicial) ──
        const avatarEl = document.getElementById("avatarPreview");
        if (avatarEl) {
            if (usuario.fotoPerfil) {
                avatarEl.innerHTML = `<img src="${usuario.fotoPerfil}" alt="Foto de perfil">`;
            } else {
                const letra = usuario.nome ? usuario.nome.charAt(0).toUpperCase() : "?";
                document.getElementById("avatarLetra").textContent = letra;
            }
        }

        // ── Atualiza sessionStorage com dados frescos ──
        const usuarioAtual = obterUsuarioLogado() || {};
        const atualizado = { ...usuarioAtual, ...usuario };
        sessionStorage.setItem("usuarioLogado", JSON.stringify(atualizado));

    } catch (e) {
        console.error("Erro ao carregar perfil:", e);
    }
}

async function salvarPerfil(event) {
    event.preventDefault();
    const msg  = document.getElementById("msgPerfil");
    const btn  = document.getElementById("btnSalvarPerfil");
    msg.textContent = "";

    const nome     = document.getElementById("perfilNome").value.trim();
    const telefone = document.getElementById("perfilTelefone").value.trim();
    const endereco = document.getElementById("perfilEndereco").value.trim();
    const cidade   = document.getElementById("perfilCidade").value.trim();

    if (!nome) {
        msg.className = "erro"; msg.textContent = "O nome é obrigatório."; return;
    }

    // ── Lê a foto selecionada (se houver) ──
    const inputFoto = document.getElementById("inputFotoPerfil");
    const arquivo   = inputFoto && inputFoto.files[0] ? inputFoto.files[0] : null;

    const dados = { nome, telefone, endereco, cidade };

    if (arquivo) {
        // Converte para base64 antes de enviar
        dados.fotoPerfil = await new Promise((resolve) => {
            const reader = new FileReader();
            reader.onload = (e) => resolve(e.target.result);
            reader.readAsDataURL(arquivo);
        });
    }

    btn.disabled = true;
    btn.textContent = "Salvando...";

    try {
        const resp = await fetchAutenticado(`${API_URL}/usuarios/perfil`, {
            method: "PUT",
            body: JSON.stringify(dados)
        });

        if (resp && resp.ok) {
            const usuarioAtualizado = await resp.json();

            // ── Atualiza sessionStorage ──
            const usuarioAtual = obterUsuarioLogado() || {};
            sessionStorage.setItem("usuarioLogado", JSON.stringify({
                ...usuarioAtual, ...usuarioAtualizado
            }));

            msg.className = "sucesso";
            msg.textContent = "✅ Perfil atualizado com sucesso!";
            if (inputFoto) inputFoto.value = "";
        } else {
            const erro = await resp.text();
            msg.className = "erro";
            msg.textContent = erro || "Erro ao salvar perfil.";
        }
    } catch {
        msg.className = "erro";
        msg.textContent = "Erro de conexão. Tente novamente.";
    } finally {
        btn.disabled = false;
        btn.textContent = "💾 Salvar alterações";
    }
}

// ════════════════════════════════════════════════════════════
//  SISTEMA DE NOTIFICAÇÕES (mensagens novas + chamados novos)
//  - Notificação de TEXTO: API Notification do navegador + toast visual
//  - Notificação SONORA: gerada via Web Audio API (sem arquivo externo)
// ════════════════════════════════════════════════════════════

const Notificacoes = (function () {

    let audioCtx = null;
    let toastContainer = null;
    let permissaoSolicitada = false;

    // ── Destrava/cria o contexto de áudio (precisa de 1 gesto do usuário) ──
    function ativarAudio() {
        try {
            if (!audioCtx) {
                const AC = window.AudioContext || window.webkitAudioContext;
                audioCtx = new AC();
            }
            if (audioCtx.state === "suspended") audioCtx.resume();
        } catch (e) { /* navegador sem suporte a áudio */ }
    }

    // ── Toca um "ding-dong" curto de dois tons ──
    function tocarSom() {
        try {
            ativarAudio();
            if (!audioCtx) return;

            const agora = audioCtx.currentTime;
            [880, 1175].forEach(function (freq, i) {
                const osc  = audioCtx.createOscillator();
                const gain = audioCtx.createGain();
                osc.type = "sine";
                osc.frequency.value = freq;

                const inicio = agora + i * 0.18;
                gain.gain.setValueAtTime(0.0001, inicio);
                gain.gain.exponentialRampToValueAtTime(0.25, inicio + 0.02);
                gain.gain.exponentialRampToValueAtTime(0.0001, inicio + 0.16);

                osc.connect(gain);
                gain.connect(audioCtx.destination);
                osc.start(inicio);
                osc.stop(inicio + 0.18);
            });
        } catch (e) {
            console.warn("Não foi possível tocar o som da notificação:", e);
        }
    }

    // ── Pede permissão de notificação do navegador ──
    function pedirPermissao() {
        if (permissaoSolicitada) return;
        permissaoSolicitada = true;
        if ("Notification" in window && Notification.permission === "default") {
            Notification.requestPermission().catch(function () {});
        }
    }

    // ── Garante o container dos toasts ──
    function garantirToastContainer() {
        if (toastContainer && document.body.contains(toastContainer)) return;
        toastContainer = document.createElement("div");
        toastContainer.id = "notif-toast-container";
        toastContainer.style.cssText =
            "position:fixed;top:72px;right:12px;left:auto;z-index:99999;display:flex;" +
            "flex-direction:column;gap:10px;width:min(330px, calc(100vw - 24px));pointer-events:none;";
        document.body.appendChild(toastContainer);
    }

    // ── Toast visual na tela (sempre aparece, mesmo sem permissão) ──
    function mostrarToast(titulo, corpo, emoji) {
        garantirToastContainer();

        const card = document.createElement("div");
        card.style.cssText =
            "pointer-events:auto;background:#ffffff;border-left:4px solid #4a90e2;" +
            "border-radius:8px;box-shadow:0 4px 16px rgba(0,0,0,.18);padding:12px 14px;" +
            "font-family:inherit;cursor:pointer;opacity:0;transform:translateX(20px);";

        card.innerHTML =
            '<div style="display:flex;align-items:flex-start;gap:10px;">' +
                '<span style="font-size:1.3rem;line-height:1;">' + (emoji || "🔔") + '</span>' +
                '<div style="flex:1;min-width:0;">' +
                    '<strong style="display:block;font-size:.92rem;color:#222;">' + titulo + '</strong>' +
                    '<span style="display:block;font-size:.82rem;color:#555;margin-top:2px;word-wrap:break-word;">' + (corpo || "") + '</span>' +
                '</div>' +
            '</div>';

        toastContainer.appendChild(card);

        requestAnimationFrame(function () {
            card.style.transition = "opacity .25s ease, transform .25s ease";
            card.style.opacity = "1";
            card.style.transform = "translateX(0)";
        });

        function remover() {
            card.style.opacity = "0";
            card.style.transform = "translateX(20px)";
            setTimeout(function () { card.remove(); }, 250);
        }
        card.addEventListener("click", remover);
        setTimeout(remover, 6000);
    }

    // ── Notificação nativa do navegador (desktop/sistema) ──
    function notificacaoNavegador(titulo, corpo, icone) {
        if (!("Notification" in window)) return false;
        if (Notification.permission !== "granted") return false;
        try {
            const n = new Notification(titulo, {
                body: corpo || "",
                icon: icone || undefined,
                tag: "sysmanutencao",
                renotify: true
            });
            n.onclick = function () { window.focus(); n.close(); };
            return true;
        } catch (e) {
            return false;
        }
    }

    // ── API pública: dispara TUDO (texto + som) ──
    function notificar(titulo, corpo, opcoes) {
        opcoes = opcoes || {};
        if (opcoes.som !== false) tocarSom();                 // sonora
        notificacaoNavegador(titulo, corpo, opcoes.icone);    // texto (sistema)
        mostrarToast(titulo, corpo, opcoes.emoji || "🔔");    // texto (na tela)
    }

    return {
        notificar: notificar,
        pedirPermissao: pedirPermissao,
        ativarAudio: ativarAudio,
        tocarSom: tocarSom
    };
})();


// ════════════════════════════════════════════════════════════════════
//  ✅ NOVO: CONTADOR AGREGADO DE AVISOS NÃO LIDOS (bolinha no menu)
//  Reaproveita os monitores abaixo: cada um calcula os não lidos da sua
//  categoria e chama atualizarBadgeNotificacoes(), que soma tudo numa
//  única bolinha vermelha.
// ════════════════════════════════════════════════════════════════════
let _unreadMsg = 0;       // mensagens recebidas (todos)
let _unreadChamado = 0;   // profissional: novos chamados | cliente: chamados aceitos
let _unreadResposta = 0;  // cliente: respostas aos comentários

function _path() {
    return (window.location.pathname || "").toLowerCase();
}

// Atualiza TODAS as bolinhas (.notif-badge) com a soma das categorias
function atualizarBadgeNotificacoes() {
    const total = (_unreadMsg || 0) + (_unreadChamado || 0) + (_unreadResposta || 0);
    document.querySelectorAll(".notif-badge").forEach(function (b) {
        b.textContent = total > 99 ? "99+" : String(total);
        b.classList.toggle("visivel", total > 0);
    });
}

// Conta itens novos pela MAIOR id já lida (mensagens, chamados novos).
// 1ª vez OU estando na página onde a categoria é lida → marca tudo como lido.
function _contarNaoLidosPorId(itens, chave, naPaginaDeLeitura) {
    const maxId = itens.reduce((m, x) => Math.max(m, x.id || 0), 0);
    const bruto = localStorage.getItem(chave);
    if (bruto === null || naPaginaDeLeitura) {
        localStorage.setItem(chave, String(maxId));
        return 0;
    }
    const lido = parseInt(bruto || "0", 10);
    return itens.filter(x => (x.id || 0) > lido).length;
}

// Conta itens novos por CONJUNTO de ids lidos (chamados aceitos, respostas).
function _contarNaoLidosPorConjunto(ids, chave, naPaginaDeLeitura) {
    // Na página de leitura (ou 1ª vez): marca TODOS os atuais como lidos.
    if (naPaginaDeLeitura || localStorage.getItem(chave) === null) {
        localStorage.setItem(chave, JSON.stringify(ids));
        return 0;
    }
    let lidos = [];
    try { lidos = JSON.parse(localStorage.getItem(chave) || "[]"); } catch (e) { lidos = []; }

    // "Poda": remove do conjunto lido os ids que não existem mais,
    // assim um item recriado (ex.: resposta removida e refeita) volta a contar.
    const atuais = new Set(ids);
    const lidosPodados = lidos.filter(id => atuais.has(id));
    if (lidosPodados.length !== lidos.length) {
        localStorage.setItem(chave, JSON.stringify(lidosPodados));
    }

    const set = new Set(lidosPodados);
    return ids.filter(id => !set.has(id)).length;
}


// ── Monitor de NOVAS MENSAGENS recebidas (para todos os usuários) ──
let _notifMsgBaseline = null;

async function monitorarMensagens() {
    const usuario = obterUsuarioLogado();
    if (!usuario || !usuario.email) return;

    try {
        const resp = await fetchAutenticado(
            `${API_URL}/mensagens/recebidas?email=${encodeURIComponent(usuario.email)}`
        );
        if (!resp || !resp.ok) return;

        const mensagens = await resp.json();
        if (!Array.isArray(mensagens) || mensagens.length === 0) {
            _unreadMsg = 0;
            atualizarBadgeNotificacoes();
            return;
        }

        const chave = "notif_ultimaMsg_" + usuario.email.toLowerCase();
        const maxId = mensagens.reduce((m, msg) => Math.max(m, msg.id || 0), 0);

        // Primeira execução: estabelece a "marca" sem notificar mensagens antigas
        if (_notifMsgBaseline === null) {
            const salvo = parseInt(localStorage.getItem(chave) || "0", 10);
            _notifMsgBaseline = salvo > 0 ? salvo : maxId;
            localStorage.setItem(chave, String(_notifMsgBaseline));
        }

        const novas = mensagens
            .filter(m => (m.id || 0) > _notifMsgBaseline)
            .sort((a, b) => (a.id || 0) - (b.id || 0));

        novas.forEach(function (m) {
            // Não notifica se o usuário já está vendo essa conversa aberta e com a janela em foco
            const vendoEssaConversa =
                document.hasFocus() &&
                typeof conversaAtual !== "undefined" &&
                conversaAtual &&
                conversaAtual.email &&
                conversaAtual.email.toLowerCase() === (m.remetenteEmail || "").toLowerCase();

            if (!vendoEssaConversa) {
                const remetente = m.remetenteNome || m.remetenteEmail || "Alguém";
                const previa = (m.texto || "").length > 60
                    ? m.texto.substring(0, 60) + "…"
                    : (m.texto || "");
                Notificacoes.notificar(
                    "Nova mensagem de " + remetente,
                    previa,
                    { emoji: "💬" }
                );
            }
        });

        if (maxId > _notifMsgBaseline) {
            _notifMsgBaseline = maxId;
            localStorage.setItem(chave, String(maxId));
        }

        // ✅ contador agregado (mensagens são "lidas" na página de chat)
        _unreadMsg = _contarNaoLidosPorId(
            mensagens,
            "lastReadMsg_" + usuario.email.toLowerCase(),
            _path().includes("chat"));
        atualizarBadgeNotificacoes();
    } catch (e) {
        console.warn("monitorarMensagens:", e);
    }
}


// ── Monitor de NOVOS CHAMADOS na cidade (apenas profissionais) ──
let _notifChamadoBaseline = null;

async function monitorarChamados() {
    const usuario = obterUsuarioLogado();
    if (!usuario || !usuario.email) return;
    if ((usuario.tipoUsuario || "").toLowerCase() !== "profissional") return;

    const cidade = usuario.cidade ? usuario.cidade.trim() : "";
    const url = cidade
        ? `${API_URL}/chamados/cidade/${encodeURIComponent(cidade)}`
        : `${API_URL}/chamados`;

    try {
        const resp = await fetchAutenticado(url);
        if (!resp || !resp.ok) return;

        const chamados = await resp.json();
        if (!Array.isArray(chamados)) return;

        // Apenas chamados ainda "Aberto" (novos, não aceitos)
        const abertos = chamados.filter(
            c => (c.status || "").toLowerCase() === "aberto"
        );
        if (abertos.length === 0) {
            _unreadChamado = 0;
            atualizarBadgeNotificacoes();
            return;
        }

        const chave = "notif_ultimoChamado_" + usuario.email.toLowerCase();
        const maxId = abertos.reduce((m, c) => Math.max(m, c.id || 0), 0);

        if (_notifChamadoBaseline === null) {
            const salvo = parseInt(localStorage.getItem(chave) || "0", 10);
            _notifChamadoBaseline = salvo > 0 ? salvo : maxId;
            localStorage.setItem(chave, String(_notifChamadoBaseline));
        }

        const novos = abertos
            .filter(c => (c.id || 0) > _notifChamadoBaseline)
            .sort((a, b) => (a.id || 0) - (b.id || 0));

        novos.forEach(function (c) {
            Notificacoes.notificar(
                "Novo chamado disponível",
                (c.titulo || "Chamado") + (c.clienteNome ? " · " + c.clienteNome : ""),
                { emoji: "🛠️" }
            );
            // Atualiza o feed do dashboard automaticamente, se a função existir
            if (typeof carregarFeed === "function") {
                try { carregarFeed(); } catch (e) {}
            }
        });

        if (maxId > _notifChamadoBaseline) {
            _notifChamadoBaseline = maxId;
            localStorage.setItem(chave, String(maxId));
        }

        // ✅ contador agregado (chamados são "lidos" no dashboard/chamados do profissional)
        _unreadChamado = _contarNaoLidosPorId(
            abertos,
            "lastReadChamadoNovo_" + usuario.email.toLowerCase(),
            _path().includes("profissional-dashboard") || _path().includes("profissional-chamados"));
        atualizarBadgeNotificacoes();
    } catch (e) {
        console.warn("monitorarChamados:", e);
    }
}


// ── Monitor de CHAMADO ACEITO (apenas clientes) ──
// Notifica o cliente quando um chamado dele passa de "Aberto" para "Em andamento".
let _notifAceiteIniciado = false;

async function monitorarChamadosAceitos() {
    const usuario = obterUsuarioLogado();
    if (!usuario || !usuario.email) return;
    if ((usuario.tipoUsuario || "").toLowerCase() !== "cliente") return;

    try {
        const resp = await fetchAutenticado(
            `${API_URL}/chamados/cliente/${encodeURIComponent(usuario.email)}`
        );
        if (!resp || !resp.ok) return;

        const chamados = await resp.json();
        if (!Array.isArray(chamados)) return;

        const chave = "notif_chamadosAceitos_" + usuario.email.toLowerCase();

        // ids dos chamados que estão "Em andamento" AGORA
        const aceitosAgora = chamados
            .filter(c => (c.status || "").toLowerCase() === "em andamento")
            .map(c => c.id);

        // ✅ contador agregado (chamados aceitos são "lidos" em Meus Chamados)
        _unreadChamado = _contarNaoLidosPorConjunto(
            aceitosAgora,
            "lastReadChamadoAceito_" + usuario.email.toLowerCase(),
            _path().includes("cliente-meus-chamados"));
        atualizarBadgeNotificacoes();

        // conjunto já conhecido (persistido entre recarregamentos)
        let jaConhecidos = [];
        try {
            jaConhecidos = JSON.parse(localStorage.getItem(chave) || "[]");
        } catch (e) { jaConhecidos = []; }

        // Primeira execução: estabelece a marca sem notificar os já aceitos
        if (!_notifAceiteIniciado) {
            _notifAceiteIniciado = true;
            localStorage.setItem(chave, JSON.stringify(aceitosAgora));
            return;
        }

        const conhecidosSet = new Set(jaConhecidos);
        const novosAceitos = chamados.filter(c =>
            (c.status || "").toLowerCase() === "em andamento" &&
            !conhecidosSet.has(c.id)
        );

        novosAceitos.forEach(function (c) {
            const prof = c.profissionalNome ? " por " + c.profissionalNome : "";
            Notificacoes.notificar(
                "Seu chamado foi aceito" + prof,
                (c.titulo || "Chamado") + " agora está em andamento.",
                { emoji: "✅" }
            );
        });

        if (novosAceitos.length > 0 && typeof carregarChamadosCliente === "function") {
            try { carregarChamadosCliente(); } catch (e) {}
        }

        localStorage.setItem(chave, JSON.stringify(aceitosAgora));
    } catch (e) {
        console.warn("monitorarChamadosAceitos:", e);
    }
}


// ── Monitor de RESPOSTAS aos comentários (apenas clientes) ──
// Notifica o cliente quando o profissional responde a um comentário dele.
let _notifRespostaIniciado = false;

async function monitorarRespostasComentarios() {
    const usuario = obterUsuarioLogado();
    if (!usuario || !usuario.email) return;
    if ((usuario.tipoUsuario || "").toLowerCase() !== "cliente") return;

    try {
        const resp = await fetchAutenticado(
            `${API_URL}/posts/comentarios/respondidos?email=${encodeURIComponent(usuario.email)}`
        );
        if (!resp || !resp.ok) return;

        const comentarios = await resp.json();
        if (!Array.isArray(comentarios)) return;

        const chave = "notif_respostasComent_" + usuario.email.toLowerCase();

        // ids dos comentários que JÁ têm resposta AGORA
        const respondidosAgora = comentarios.map(c => c.id);

        // ✅ contador agregado (respostas são "lidas" no feed do cliente)
        _unreadResposta = _contarNaoLidosPorConjunto(
            respondidosAgora,
            "lastReadResposta_" + usuario.email.toLowerCase(),
            _path().includes("cliente-dashboard"));
        atualizarBadgeNotificacoes();

        // conjunto já conhecido (persistido entre recarregamentos)
        let jaConhecidos = [];
        try {
            jaConhecidos = JSON.parse(localStorage.getItem(chave) || "[]");
        } catch (e) { jaConhecidos = []; }

        // Primeira execução: marca os já respondidos sem notificar os antigos
        if (!_notifRespostaIniciado) {
            _notifRespostaIniciado = true;
            localStorage.setItem(chave, JSON.stringify(respondidosAgora));
            return;
        }

        const conhecidosSet = new Set(jaConhecidos);
        const novasRespostas = comentarios.filter(c => !conhecidosSet.has(c.id));

        novasRespostas.forEach(function (c) {
            const prof = c.respostaProfissionalNome
                ? c.respostaProfissionalNome
                : "O profissional";
            const previa = (c.respostaProfissional || "").length > 60
                ? c.respostaProfissional.substring(0, 60) + "…"
                : (c.respostaProfissional || "");
            Notificacoes.notificar(
                prof + " respondeu seu comentário",
                previa,
                { emoji: "↩️" }
            );
        });

        // Se algo novo chegou, atualiza o feed do cliente para exibir a resposta
        if (novasRespostas.length > 0 && typeof carregarFeedPosts === "function") {
            try { carregarFeedPosts(); } catch (e) {}
        }

        localStorage.setItem(chave, JSON.stringify(respondidosAgora));
    } catch (e) {
        console.warn("monitorarRespostasComentarios:", e);
    }
}


// ── Inicialização do sistema de notificações ──
function iniciarNotificacoes() {
    const usuario = obterUsuarioLogado();
    if (!usuario || !usuario.email) return;   // só para usuários logados

    // Pede permissão e destrava o áudio no primeiro gesto do usuário
    Notificacoes.pedirPermissao();
    const destravar = function () {
        Notificacoes.pedirPermissao();
        Notificacoes.ativarAudio();
    };
    document.addEventListener("click", destravar, { once: true });
    document.addEventListener("keydown", destravar, { once: true });

    // Primeira checagem (estabelece a marca inicial) + polling contínuo
    monitorarMensagens();
    monitorarChamados();
    monitorarChamadosAceitos();
    monitorarRespostasComentarios();
    setInterval(monitorarMensagens, 5000);        // mensagens a cada 5s
    setInterval(monitorarChamados, 8000);         // novos chamados (profissional) a cada 8s
    setInterval(monitorarChamadosAceitos, 8000);  // chamado aceito (cliente) a cada 8s
    setInterval(monitorarRespostasComentarios, 8000); // resposta a comentário (cliente) a cada 8s
}