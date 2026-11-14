let usuarioLogado = null;
let usuariosDatabase = [];
let chavePixDatabase = [];
let transacoesDatabase = [];
let contasDatabase = [];
let contatosUsuario = [];

const API_BASE_URL =
  window.location.port === "8080"
    ? ""
    : `${window.location.protocol}//${window.location.hostname}:8080`;

function apiFetch(path, options) {
  return fetch(`${API_BASE_URL}${path}`, options);
}

async function carregarDadosPersistidos() {
  const [usuariosResponse, contasResponse, transacoesResponse] =
    await Promise.all([
      apiFetch("/api/usuarios"),
      apiFetch("/api/contas"),
      apiFetch("/api/pix/transacoes"),
    ]);

  if (!usuariosResponse.ok || !contasResponse.ok || !transacoesResponse.ok) {
    throw new Error("Não foi possível carregar os dados do banco");
  }

  usuariosDatabase = await usuariosResponse.json();
  contasDatabase = await contasResponse.json();
  const transacoes = await transacoesResponse.json();
  transacoesDatabase = transacoes.map((transacao) => ({
    ...transacao,
    contaOrigemId: transacao.origem?.id,
    contaDestinoId: transacao.destino?.id,
    tipo: transacao.origem?.usuarioId === usuarioLogado?.id ? "sent" : "received",
    nomeOrigem: nomeDoUsuario(
      usuariosDatabase.find(
        (usuario) => usuario.id === transacao.origem?.usuarioId,
      ),
    ),
    nomeDestino: nomeDoUsuario(
      usuariosDatabase.find(
        (usuario) => usuario.id === transacao.destino?.usuarioId,
      ),
    ),
    descricao:
      transacao.origem?.usuarioId === usuarioLogado?.id
        ? `Transferência para ${nomeDoUsuario(
            usuariosDatabase.find(
              (usuario) => usuario.id === transacao.destino?.usuarioId,
            ),
          )}`
        : `Transferência de ${nomeDoUsuario(
            usuariosDatabase.find(
              (usuario) => usuario.id === transacao.origem?.usuarioId,
            ),
          )}`,
    data: transacao.dataHora
      ? new Date(transacao.dataHora).toLocaleDateString("pt-BR")
      : "",
    hora: transacao.dataHora
      ? new Date(transacao.dataHora).toLocaleTimeString("pt-BR")
      : "",
  }));
  chavePixDatabase = contasDatabase.flatMap((conta) =>
    (conta.chavesPix || []).map((chave) => ({
      ...chave,
      chave: chave.valor,
      usuarioId: conta.usuarioId,
      contaId: conta.id,
    })),
  );
}

function encontrarContaDoUsuario(usuarioId) {
  return contasDatabase.find((conta) => conta.usuarioId === usuarioId);
}

async function obterOuCriarContaDoUsuario(usuarioId) {
  const contaExistente = encontrarContaDoUsuario(usuarioId);
  if (contaExistente) return contaExistente;

  const response = await apiFetch("/api/contas", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      usuarioId,
      agencia: "0001",
      numero: `9${Date.now().toString().slice(-6)}`,
    }),
  });

  if (!response.ok) {
    const erro = await response.json().catch(() => ({}));
    throw new Error(erro.erro || "Não foi possível criar a conta bancária");
  }

  const conta = await response.json();
  contasDatabase.push(conta);
  return conta;
}

function nomeDoUsuario(usuario) {
  return usuario?.nome || usuario?.name || "Usuário";
}

function toggleAuthForm() {
  const login = document.getElementById("loginForm");
  const register = document.getElementById("registerForm");
  if (login.style.display === "none") {
    login.style.display = "block";
    register.style.display = "none";
  } else {
    login.style.display = "none";
    register.style.display = "block";
  }
}

function validateEmail(email) {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
}

function validateCPF(documento) {
  return documento.replace(/\D/g, "").length === 11;
}

async function handleRegister() {
  const name = document.getElementById("registerName").value.trim();
  const email = document
    .getElementById("registerEmail")
    .value.trim()
    .toLowerCase();
  const documento = document.getElementById("registerCpf").value.trim();
  const password = document.getElementById("registerPassword").value;
  const passwordConfirm = document.getElementById(
    "registerPasswordConfirm",
  ).value;

  // Validações de front-end mantidas...
  if (
    !name ||
    !validateEmail(email) ||
    !validateCPF(documento) ||
    password !== passwordConfirm
  ) {
    return showNotification("Verifique os dados informados", "error");
  }

  const payload = {
    nome: name,
    email: email,
    documento: documento.replace(/\D/g, ""),
    telefone: "",
    senha: password,
  };

  try {
    const response = await apiFetch("/api/usuarios", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });

    if (response.ok) {
      showNotification("Conta criada! Faça login", "success");
      toggleAuthForm();
    } else {
      const errorData = await response.text();
      showNotification(errorData || "Erro ao cadastrar", "error");
    }
  } catch (error) {
    showNotification("Erro de conexão com o servidor", "error");
  }
}
async function handleLogin() {
  const email = document
    .getElementById("loginEmail")
    .value.trim()
    .toLowerCase();
  const password = document.getElementById("loginPassword").value;

  try {
    // Direciona a requisição para o mapeamento do seu UsuarioRestController
    const response = await apiFetch("/api/usuarios/login", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({ email: email, senha: password }),
    });

    if (response.ok) {
      const usuario = await response.json();
      usuarioLogado = usuario;
      await carregarDadosPersistidos();
      localStorage.setItem("usuarioLogado", JSON.stringify(usuario));

      // Transição de tela
      document.getElementById("authSection").style.display = "none";
      document.getElementById("appContainer").classList.add("active");
      document.getElementById("saudacaoUsuario").textContent =
        `Olá, ${nomeDoUsuario(usuario).split(" ")[0]}`;

      atualizarDashboard().catch((error) => {
        console.error("Erro ao carregar dashboard:", error);
      });
      showNotification(
        "Bem-vindo " + nomeDoUsuario(usuario).split(" ")[0] + "! 👋",
        "success",
      );
    } else {
      showNotification("Email ou senha incorretos", "error");
    }
  } catch (error) {
    showNotification("Erro de conexão com o servidor.", "error");
  }
}

function handleLogout() {
  usuarioLogado = null;
  localStorage.removeItem("usuarioLogado");
  document.getElementById("authSection").style.display = "flex";
  document.getElementById("appContainer").classList.remove("active");
  document.getElementById("loginPassword").value = "";
  navigateTo("home");
}

function navigateTo(page) {
  document
    .querySelectorAll(".page")
    .forEach((p) => p.classList.remove("active"));
  document
    .querySelectorAll(".nav-link, .bottom-nav-item")
    .forEach((l) => l.classList.remove("active"));

  document.getElementById(page + "Page").classList.add("active");

  // Atualiza classes ativas tanto no nav top quanto no bottom
  const navLinks = document.querySelectorAll(
    `[onclick="navigateTo('${page}')"]`,
  );
  navLinks.forEach((link) => link.classList.add("active"));

  if (page === "home") carregarUltimasTransacoes();
  else if (page === "history") carregarHistorico();
  else if (page === "account") carregarDadosConta();
  else if (page === "pix") {
    carregarMinhasChavesPix();
    carregarContatosUsuario();
  }
}

function openModal(modalId) {
  document.getElementById(modalId).classList.add("active");
}
function closeModal(modalId) {
  document.getElementById(modalId).classList.remove("active");
  if (modalId === "enviarPixModal") {
    document.getElementById("enviarPixStep1").style.display = "block";
    document.getElementById("enviarPixStep2").style.display = "none";
    document.getElementById("enviarPixProximo").style.display = "block";
    document.getElementById("enviarPixConfirmar").style.display = "none";
    document.getElementById("enviarPixChave").value = "";
    document.getElementById("enviarPixValor").value = "";
    document.getElementById("enviarPixDescricao").value = "";
  } else if (modalId === "novoContatoModal") {
    document.getElementById("novoContatoNome").value = "";
    document.getElementById("novoContatoChave").value = "";
    document.getElementById("novoContatoNomeError").classList.remove("show");
    document.getElementById("novoContatoChaveError").classList.remove("show");
  }
}

function validarChavePix() {
  const chave = document.getElementById("pixChaveDestino").value.trim();
  if (!chave) return showNotification("Insira uma chave Pix", "error");

  const usuarioDestino = usuariosDatabase.find(
    (u) =>
      u.email === chave.toLowerCase() ||
      u.documento === chave ||
      chavePixDatabase.find((c) => c.chave === chave && c.usuarioId === u.id),
  );
  if (!usuarioDestino)
    return showNotification("Chave Pix não encontrada", "error");

  showNotification(`Destinatário: ${nomeDoUsuario(usuarioDestino)}`, "success");
}

async function enviarPixProximo() {
  await carregarDadosPersistidos();
  const chave = document.getElementById("enviarPixChave").value.trim();
  const errorElem = document.getElementById("enviarPixChaveError");
  if (!chave) {
    errorElem.textContent = "Insira a chave";
    errorElem.classList.add("show");
    return;
  }

  const usuarioDestino =
    usuariosDatabase.find(
      (u) => u.email === chave.toLowerCase() || u.documento === chave,
    ) ||
    usuariosDatabase.find((u) =>
      chavePixDatabase.find((c) => c.chave === chave && c.usuarioId === u.id),
    );

  if (!usuarioDestino) {
    errorElem.textContent = "Chave Pix não encontrada";
    errorElem.classList.add("show");
    return;
  }

  if (usuarioDestino.id === usuarioLogado.id) {
    errorElem.textContent = "Você não pode transferir para si mesmo";
    errorElem.classList.add("show");
    return;
  }

  document.getElementById("enviarPixDestinatario").textContent =
    nomeDoUsuario(usuarioDestino);
  document.getElementById("enviarPixChaveDisplay").textContent = chave;
  errorElem.classList.remove("show");

  document.getElementById("enviarPixStep1").style.display = "none";
  document.getElementById("enviarPixStep2").style.display = "block";
  document.getElementById("enviarPixProximo").style.display = "none";
  document.getElementById("enviarPixConfirmar").style.display = "block";
}

async function confirmarEnviarPix() {
  const chave = document.getElementById("enviarPixChave").value.trim();
  const valor = parseFloat(document.getElementById("enviarPixValor").value);
  const descricao = document.getElementById("enviarPixDescricao").value.trim();

  if (!valor || valor <= 0)
    return showNotification("Insira um valor válido", "error");

  const horaAtual = new Date().getHours();
  const horarioNoturno = horaAtual >= 22 || horaAtual < 6;
  if (horarioNoturno && valor > 2000) {
    return showNotification(
      "Transferências acima de R$ 2.000,00 não são permitidas após as 22:00,.",
      "error",
    );
  }

  try {
    const contaOrigem = await obterOuCriarContaDoUsuario(usuarioLogado.id);
    const response = await apiFetch("/api/pix/transferir", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        contaOrigemId: contaOrigem.id,
        chaveDestino: chave,
        valor: valor,
        descricao: descricao,
      }),
    });

    if (!response.ok) {
      const erro = await response.json().catch(() => ({}));
      showNotification(erro.erro || "Não foi possível criar a transferência", "error");
      return;
    }

    const transacao = await response.json();
    const execucaoResponse = await apiFetch(
      `/api/pix/transacoes/${transacao.id}/executar`,
      { method: "POST" },
    );

    if (!execucaoResponse.ok) {
      const erro = await execucaoResponse.json().catch(() => ({}));
      showNotification(erro.erro || "Não foi possível concluir o Pix", "error");
      return;
    }

    showNotification("Pix enviado com sucesso!", "success");
    closeModal("enviarPixModal");
    await atualizarDashboard();
  } catch (error) {
    showNotification("Erro ao processar transação", "error");
  }
}

// Cadastro de nova chave
async function gerarChavePix() {
  const tipo = document.getElementById("tipoChavePix").value;
  let chave =
    tipo === "aleatoria"
      ? Math.random().toString(36).substring(2, 15) +
        Math.random().toString(36).substring(2, 15)
      : document.getElementById("valorChavePix").value.trim();

  if (!chave) return showNotification("Insira um valor", "error");

  try {
    const conta = await obterOuCriarContaDoUsuario(usuarioLogado.id);

    const response = await apiFetch("/api/pix/chaves", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        contaId: conta.id,
        tipo: tipo.toUpperCase(),
        valor: chave,
      }),
    });

    if (response.ok) {
      showNotification("Chave registrada!", "success");
      document.getElementById("valorChavePix").value = "";
      closeModal("gerarChavePixModal");
      await carregarDadosPersistidos();
      carregarMinhasChavesPix();
    } else {
      showNotification("Erro ao registrar chave", "error");
    }
  } catch (error) {
    showNotification("Erro de conexão", "error");
  }
}

function carregarMinhasChavesPix() {
  const minhasChaves = chavePixDatabase.filter(
    (c) => c.usuarioId === usuarioLogado.id,
  );
  const container = document.getElementById("minhasChavesPix");
  const receberContainer = document.getElementById("receberPixChaves");

  if (minhasChaves.length === 0) {
    container.innerHTML = `<div class="empty-state"><div class="empty-state-icon">🔑</div><div class="empty-state-text">Nenhuma chave cadastrada</div></div>`;
    receberContainer.innerHTML =
      '<div style="color: var(--text-light); text-align: center;">Nenhuma chave</div>';
  } else {
    container.innerHTML = minhasChaves
      .map(
        (c) => `
            <div style="background: var(--bg-color); padding: 12px 16px; border-radius: var(--radius-sm); margin-bottom: 8px; display: flex; justify-content: space-between; align-items: center;">
                <div>
                    <div style="font-size: 11px; color: var(--text-light); text-transform: uppercase; font-weight: bold;">${c.tipo}</div>
                                <strong style="color: var(--text-dark);">${c.chave}</strong>
                </div>
                <button onclick="removerChavePix('${c.chave}')" style="background: none; border: none; color: var(--danger-red); font-size: 16px;"><i class="fas fa-trash-alt"></i></button>
            </div>`,
      )
      .join("");

    receberContainer.innerHTML = minhasChaves
      .map(
        (c) => `
            <div style="background: white; padding: 12px; border-radius: var(--radius-sm); border: 1px solid var(--border-color); cursor: pointer;" onclick="navigator.clipboard.writeText('${c.chave}'); showNotification('Copiado!', 'success');">
                <div style="font-size: 11px; color: var(--text-light); text-transform: uppercase; font-weight: bold; margin-bottom: 4px;">${c.tipo}</div>
                <strong style="word-break: break-all; color: var(--primary-color);">${c.chave}</strong>
                <i class="far fa-copy" style="float: right; color: var(--text-light);"></i>
            </div>`,
      )
      .join("");
  }
}

async function removerChavePix(valor) {
  if (confirm("Remover esta chave?")) {
    const response = await apiFetch(`/api/pix/chaves/${encodeURIComponent(valor)}`, {
      method: "DELETE",
    });
    if (response.ok) {
      await carregarDadosPersistidos();
      carregarMinhasChavesPix();
    } else {
      showNotification("Erro ao remover chave", "error");
    }
  }
}

function renderTransacoes(transacoes, containerId) {
  const container = document.getElementById(containerId);
  if (transacoes.length === 0) {
    container.innerHTML = `<div class="empty-state"><div class="empty-state-icon">📭</div><div class="empty-state-text">Nenhuma movimentação</div></div>`;
  } else {
    container.innerHTML = transacoes
      .map(
        (t) => `
            <div class="transaction-item">
                <div class="transaction-icon ${t.tipo}">${t.tipo === "sent" ? '<i class="fas fa-arrow-up"></i>' : '<i class="fas fa-arrow-down"></i>'}</div>
                <div class="transaction-info">
                    <div class="transaction-description">${t.descricao}</div>
                    <div class="transaction-date">${t.data} - ${t.hora}</div>
                </div>
                <div class="transaction-amount ${t.tipo}">${t.tipo === "sent" ? "-" : "+"} R$ ${t.valor.toFixed(2).replace(".", ",")}</div>
            </div>`,
      )
      .join("");
  }
}

function aplicarFiltros() {
  const inicio = document.getElementById("filterDataInicio").value;
  const fim = document.getElementById("filterDataFim").value;
  const tipo = document.getElementById("filterTipo").value;

  const c = encontrarContaDoUsuario(usuarioLogado.id);
  if (!c) return showNotification("Conta bancária não encontrada", "error");
  let ts = transacoesDatabase
    .filter((t) => t.contaOrigemId === c.id || t.contaDestinoId === c.id)
    .sort((a, b) => new Date(b.id) - new Date(a.id));

  if (tipo) ts = ts.filter((t) => t.tipo === tipo);
  if (inicio || fim) {
    ts = ts.filter((t) => {
      const dt = new Date(t.data.split("/").reverse().join("-"));
      return (
        dt >= (inicio ? new Date(inicio) : new Date("1900-01-01")) &&
        dt <= (fim ? new Date(fim) : new Date("2099-12-31"))
      );
    });
  }
  renderTransacoes(ts, "historicoTransacoes");
}

function carregarUltimasTransacoes() {
  const conta = encontrarContaDoUsuario(usuarioLogado.id);
  if (!conta) {
    renderTransacoes([], "ultimasTransacoes");
    return;
  }

  const ultimasTransacoes = transacoesDatabase
    .filter(
      (transacao) =>
        transacao.contaOrigemId === conta.id ||
        transacao.contaDestinoId === conta.id,
    )
    .sort((a, b) => new Date(b.dataHora) - new Date(a.dataHora))
    .slice(0, 5);

  renderTransacoes(ultimasTransacoes, "ultimasTransacoes");
}

function carregarDadosConta() {
  const nome = nomeDoUsuario(usuarioLogado);
  document.getElementById("accountName").value = nome;
  document.getElementById("accountEmail").value = usuarioLogado.email;
  document.getElementById("accountCpf").value = usuarioLogado.documento;
  document.getElementById("editarNome").value = nome;
  document.getElementById("editarEmail").value = usuarioLogado.email;
}

async function salvarEditarConta() {
  const nome = document.getElementById("editarNome").value.trim();
  const email = document
    .getElementById("editarEmail")
    .value.trim()
    .toLowerCase();
  const response = await apiFetch(`/api/usuarios/${usuarioLogado.id}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ nome, email }),
  });
  if (!response.ok) return showNotification("Erro ao atualizar perfil", "error");
  usuarioLogado = await response.json();
  await carregarDadosPersistidos();

  const primeiroNome = nomeDoUsuario(usuarioLogado).split(" ")[0];
  document.getElementById("saudacaoUsuario").textContent =
    `Olá, ${primeiroNome}`;

  showNotification("Perfil atualizado!", "success");
  closeModal("editarContaModal");
  carregarDadosConta();
}

async function salvarAlterarSenha() {
  const atual = document.getElementById("senhaAtual").value;
  const nova = document.getElementById("novaSenha").value;
  const conf = document.getElementById("confirmarNovaSenha").value;

  if (!atual) return showNotification("Informe a senha atual", "error");
  if (nova.length < 6)
    return showNotification("Nova senha muito curta", "error");
  if (nova !== conf) return showNotification("Senhas não conferem", "error");

  const response = await apiFetch(`/api/usuarios/${usuarioLogado.id}/senha`, {
    method: "PATCH",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ senhaAtual: atual, novaSenha: nova }),
  });
  if (!response.ok) {
    const erro = await response.json().catch(() => ({}));
    return showNotification(erro.erro || "Erro ao alterar senha", "error");
  }

  showNotification("Senha alterada!", "success");
  document.getElementById("senhaAtual").value = "";
  document.getElementById("novaSenha").value = "";
  document.getElementById("confirmarNovaSenha").value = "";
  closeModal("alterarSenhaModal");
}

async function deletarConta() {
  const c = encontrarContaDoUsuario(usuarioLogado.id);
  if (c?.saldo > 0)
    return showNotification("Transfira seu saldo antes de encerrar", "error");

  const response = await apiFetch(`/api/usuarios/${usuarioLogado.id}`, {
    method: "DELETE",
  });
  if (!response.ok) return showNotification("Erro ao excluir conta", "error");

  handleLogout();
}

function gerarRelatorio() {
  const c = encontrarContaDoUsuario(usuarioLogado.id);
  if (!c) return showNotification("Conta bancária não encontrada", "error");
  const ts = transacoesDatabase.filter(
    (t) => t.contaOrigemId === c.id || t.contaDestinoId === c.id,
  );
  let enviado = 0,
    recebido = 0;
  ts.forEach((t) =>
    t.tipo === "sent" ? (enviado += t.valor) : (recebido += t.valor),
  );

  document.getElementById("relatorioResultado").innerHTML = `
        <div style="background: var(--bg-color); padding: 16px; border-radius: var(--radius-sm);">
            <div style="margin-bottom: 8px;">Saídas: <strong style="color: var(--danger-red)">R$ ${enviado.toFixed(2)}</strong></div>
            <div>Entradas: <strong style="color: var(--success-green)">R$ ${recebido.toFixed(2)}</strong></div>
        </div>`;
}

async function atualizarDashboard() {
  try {
    await carregarDadosPersistidos();
    const conta = encontrarContaDoUsuario(usuarioLogado.id);

    if (conta) {

      // Atualiza a UI
      document.getElementById("saldoDisplay").textContent =
        `R$ ${conta.saldo.toFixed(2).replace(".", ",")}`;
      document.getElementById("numeroContaDisplay").textContent = conta.numero;

      carregarUltimasTransacoes();
      carregarMinhasChavesPix();
      carregarHistorico();
      await carregarContatosUsuario();
    }
  } catch (error) {
    console.error("Erro ao carregar dashboard:", error);
  }
}

async function carregarHistorico() {
  try {
    await carregarDadosPersistidos();
    const conta = encontrarContaDoUsuario(usuarioLogado.id);
    const transacoes = transacoesDatabase.filter(
      (transacao) =>
        transacao.contaOrigemId === conta?.id ||
        transacao.contaDestinoId === conta?.id,
    );
    renderTransacoes(transacoes, "historicoTransacoes");
  } catch (error) {
    showNotification("Erro ao carregar histórico", "error");
  }
}

function showNotification(message, type = "success") {
  const notif = document.getElementById("notification");
  notif.className = `notification ${type}`;
  document.getElementById("notificationText").textContent = message;
  notif.classList.add("show");
  setTimeout(() => notif.classList.remove("show"), 3000);
}

// ===== GERENCIAMENTO DE CONTATOS PIX =====

async function carregarContatosUsuario() {
  if (!usuarioLogado) return;
  try {
    const response = await apiFetch(`/api/contatos/usuario/${usuarioLogado.id}`);
    if (response.ok) {
      contatosUsuario = await response.json();
      renderizarContatosPix();
    }
  } catch (error) {
    console.error("Erro ao carregar contatos:", error);
  }
}

function renderizarContatosPix() {
  const container = document.getElementById("listaContatosPix");
  if (!container) return;

  if (!contatosUsuario || contatosUsuario.length === 0) {
    container.innerHTML = `
      <div style="text-align: center; padding: 24px 10px; color: var(--text-light);">
        <i class="fas fa-user-friends" style="font-size: 32px; margin-bottom: 8px; opacity: 0.4;"></i>
        <p style="margin: 0; font-size: 13px;">Você ainda não possui contatos salvos.</p>
        <button class="btn-primary-custom" onclick="openModal('novoContatoModal')" style="margin-top: 10px; padding: 6px 14px; font-size: 12px;">+ Adicionar Primeiro Contato</button>
      </div>
    `;
    return;
  }

  container.innerHTML = contatosUsuario.map(contato => {
    const iniciais = contato.nome ? contato.nome.split(" ").map(p => p[0]).slice(0, 2).join("").toUpperCase() : "PIX";
    return `
      <div class="contato-item">
        <div class="contato-info">
          <div class="contato-avatar-large">${iniciais}</div>
          <div class="contato-detalhes">
            <div class="contato-nome">${contato.nome} <span class="contato-badge-tipo">${contato.tipoChave || 'PIX'}</span></div>
            <div class="contato-chave">${contato.chavePix}</div>
          </div>
        </div>
        <button class="btn-remover-contato" onclick="removerContatoPix('${contato.id}', '${contato.nome}')" title="Excluir contato">
          <i class="fas fa-trash-alt"></i>
        </button>
      </div>
    `;
  }).join("");
}

async function salvarNovoContato() {
  const nomeInput = document.getElementById("novoContatoNome");
  const chaveInput = document.getElementById("novoContatoChave");
  const tipoInput = document.getElementById("novoContatoTipo");

  const nome = nomeInput.value.trim();
  const chave = chaveInput.value.trim();
  const tipo = tipoInput.value;

  const nomeError = document.getElementById("novoContatoNomeError");
  const chaveError = document.getElementById("novoContatoChaveError");

  nomeError.classList.remove("show");
  chaveError.classList.remove("show");

  if (!nome) {
    nomeError.textContent = "Digite o nome do contato";
    nomeError.classList.add("show");
    return;
  }

  if (!chave) {
    chaveError.textContent = "Digite a chave Pix";
    chaveError.classList.add("show");
    return;
  }

  try {
    const response = await apiFetch("/api/contatos", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        usuarioId: usuarioLogado.id,
        nome: nome,
        chavePix: chave,
        tipo: tipo
      })
    });

    const result = await response.json();
    if (!response.ok) {
      showNotification(result.erro || "Não foi possível salvar o contato", "error");
      return;
    }

    showNotification(`Contato "${nome}" salvo com sucesso!`, "success");
    closeModal("novoContatoModal");
    await carregarContatosUsuario();
  } catch (error) {
    showNotification("Erro ao conectar com o servidor.", "error");
  }
}

async function removerContatoPix(contatoId, nome) {
  if (!confirm(`Deseja remover "${nome}" dos seus contatos Pix?`)) {
    return;
  }

  try {
    const response = await apiFetch(`/api/contatos/${contatoId}?usuarioId=${usuarioLogado.id}`, {
      method: "DELETE"
    });

    if (response.ok) {
      showNotification(`Contato "${nome}" removido.`, "success");
      await carregarContatosUsuario();
    } else {
      const err = await response.json().catch(() => ({}));
      showNotification(err.erro || "Erro ao remover contato", "error");
    }
  } catch (error) {
    showNotification("Erro ao conectar com o servidor.", "error");
  }
}

document.addEventListener("DOMContentLoaded", () => {
  const user = localStorage.getItem("usuarioLogado");
  if (user) {
    usuarioLogado = JSON.parse(user);
    document.getElementById("authSection").style.display = "none";
    document.getElementById("appContainer").classList.add("active");

    carregarDadosPersistidos().catch(() => {});
    const primeiroNome = nomeDoUsuario(usuarioLogado).split(" ")[0];
    document.getElementById("saudacaoUsuario").textContent =
      `Olá, ${primeiroNome}`;

    atualizarDashboard();
  }
});

document.querySelectorAll(".modal-overlay").forEach((m) =>
  m.addEventListener("click", (e) => {
    if (e.target === m) closeModal(m.id);
  }),
);
