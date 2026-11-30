let usuarioLogado = null;
let usuariosDatabase = [];
let chavePixDatabase = [];
let transacoesDatabase = [];
let contasDatabase = [];
let notificacoesInicializadas = false;
let notificacoesExibidas = new Set();
let notificationTimeout = null;

const API_BASE_URL =
  (window.location.hostname === "localhost" || window.location.hostname === "127.0.0.1") &&
  window.location.port &&
  window.location.port !== "8080"
    ? `http://${window.location.hostname}:8080`
    : "";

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
  chavePixDatabase = contasDatabase.flatMap((conta) => {
    const chaves = [...(conta.chavesPix || [])];
    if (conta.chavePix && !chaves.some((c) => (c.valor || c.chave) === conta.chavePix)) {
      chaves.push({ valor: conta.chavePix, tipo: "CHAVE" });
    }
    return chaves.map((chave) => ({
      ...chave,
      chave: chave.valor || chave.chave,
      usuarioId: conta.usuarioId || conta.usuario?.id,
      contaId: conta.id,
    }));
  });
}

function encontrarContaDoUsuario(usuarioId) {
  if (!usuarioId) return null;
  return contasDatabase.find(
    (conta) =>
      conta.usuarioId === usuarioId ||
      conta.usuario?.id === usuarioId ||
      String(conta.usuarioId) === String(usuarioId) ||
      String(conta.usuario?.id) === String(usuarioId),
  );
}

async function criarContaDoUsuario(usuarioId) {

  const numeroAleatorio = `${Math.floor(10000 + Math.random() * 90000)}-${Math.floor(Math.random() * 10)}`;
  const response = await apiFetch("/api/contas", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      usuarioId,
      agencia: "0001",
      numero: numeroAleatorio,
    }),
  });

  if (!response.ok) {
    const erro = await response.json().catch(() => ({}));
    throw new Error(erro.erro || "Não foi possível criar a conta bancária");
  }

  const conta = await response.json();
  const idx = contasDatabase.findIndex((c) => c.id === conta.id);
  if (idx >= 0) {
    contasDatabase[idx] = conta;
  } else {
    contasDatabase.push(conta);
  }
  return conta;
}

async function obterOuCriarContaDoUsuario(usuarioId) {
  const contaExistente = encontrarContaDoUsuario(usuarioId);
  if (contaExistente) return contaExistente;
  return await criarContaDoUsuario(usuarioId);
}

function obterContaDoUsuario(usuarioId) {
  const conta = encontrarContaDoUsuario(usuarioId);
  if (!conta) {
    throw new Error("Conta bancária não encontrada para este usuário.");
  }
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
      const usuarioCriado = await response.json().catch(() => null);
      if (usuarioCriado && usuarioCriado.id) {
        try {
          await obterOuCriarContaDoUsuario(usuarioCriado.id);
        } catch (e) {
          console.warn("Conta já criada ou erro ao criar conta:", e);
        }
      }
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
      notificacoesInicializadas = false;
      notificacoesExibidas.clear();
      await carregarDadosPersistidos();
      let conta = encontrarContaDoUsuario(usuario.id);
      if (!conta) {
        try {
          await obterOuCriarContaDoUsuario(usuario.id);
          await carregarDadosPersistidos();
        } catch (e) {
          console.warn("Erro ao assegurar conta no login:", e);
        }
      }
      localStorage.setItem("usuarioLogado", JSON.stringify(usuario));

      // Transição de tela
      document.getElementById("authSection").style.display = "none";
      document.getElementById("appContainer").classList.add("active");
      document.getElementById("saudacaoUsuario").textContent =
        `Olá, ${nomeDoUsuario(usuario).split(" ")[0]}`;

      atualizarDashboard().catch((error) => {
        console.error("Erro ao carregar dashboard:", error);
      });
      await verificarNovasNotificacoes();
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

async function handleLogout() {
  try {
    await apiFetch("/api/usuarios/logout", { method: "POST" });
  } catch (error) {
    console.error("Não foi possível encerrar a sessão no servidor:", error);
  }
  usuarioLogado = null;
  ultimoRelatorioDetalhado = null;
  const relatorioEl = document.getElementById("relatorioResultado");
  if (relatorioEl) relatorioEl.innerHTML = "";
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
  else if (page === "activities") carregarHistoricoAtividades();
  else if (page === "notifications") {
    atualizarDestinatarioNotificacao();
    carregarNotificacoes();
  }
  else if (page === "account") carregarDadosConta();
  else if (page === "pix") carregarMinhasChavesPix();
}

function atualizarDestinatarioNotificacao() {
  const campo = document.getElementById("notificacaoDestinatario");
  if (!campo || !usuarioLogado) return;
  const canal = document.getElementById("notificacaoCanal").value;
  campo.type = canal === "EMAIL" ? "email" : "tel";
  campo.placeholder = canal === "EMAIL" ? "usuario@email.com" : "(11) 99999-9999";
  campo.value = canal === "EMAIL" ? (usuarioLogado.email || "") : (usuarioLogado.telefone || "");
}

async function simularNotificacao() {
  const canal = document.getElementById("notificacaoCanal").value;
  const destinatario = document.getElementById("notificacaoDestinatario").value.trim();
  const mensagem = document.getElementById("notificacaoMensagem").value.trim();
  if (!destinatario || !mensagem) {
    showNotification("Informe o destinatário e a mensagem", "error");
    return;
  }

  try {
    const response = await apiFetch("/api/notificacoes/simular", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ canal, destinatario, mensagem }),
    });
    const resultado = await response.json();
    if (!response.ok) {
      showNotification(resultado.erro || "Não foi possível simular o envio", "error");
      return;
    }
    showNotification(`${canal === "SMS" ? "SMS" : "Email"} simulado enviado com sucesso`, "success");
    document.getElementById("notificacaoMensagem").value = "";
    carregarNotificacoes();
  } catch (error) {
    showNotification("Erro de conexão com o servidor", "error");
  }
}

async function carregarNotificacoes() {
  const container = document.getElementById("historicoNotificacoes");
  if (!container) return;
  try {
    const response = await apiFetch(
      `/api/notificacoes?usuarioId=${encodeURIComponent(usuarioLogado.id)}`,
    );
    if (!response.ok) throw new Error("Falha ao carregar notificações");
    const notificacoes = await response.json();
    container.replaceChildren();
    if (!notificacoes.length) {
      container.innerHTML = '<div class="empty-state-text">Nenhuma notificação simulada.</div>';
      return;
    }
    notificacoes.forEach((item) => {
      notificacoesExibidas.add(`${item.dataHora}|${item.mensagem}`);
    });
    notificacoes.slice().reverse().forEach((item) => {
      const registro = document.createElement("article");
      registro.className = "notification-history-item";
      registro.innerHTML = `
        <strong>${item.canal === "SMS" ? "SMS" : item.canal === "EMAIL" ? "Email" : "App"}</strong>
        <span>${item.destinatario || "Notificação interna"}</span>
        <p>${item.mensagem}</p>
        <small>${item.dataHora ? new Date(item.dataHora).toLocaleString("pt-BR") : ""} · ${item.status}</small>`;
      container.appendChild(registro);
    });
  } catch (error) {
    container.textContent = "Não foi possível carregar as notificações.";
  }
}

async function verificarNovasNotificacoes() {
    if (!usuarioLogado?.id) return;
    try {
      const response = await apiFetch(
        `/api/notificacoes?usuarioId=${encodeURIComponent(usuarioLogado.id)}`,
      );
      if (!response.ok) return;
      const notificacoes = await response.json();
      if (!notificacoesInicializadas) {
        notificacoes.forEach((item) =>
          notificacoesExibidas.add(`${item.dataHora}|${item.mensagem}`),
        );
        notificacoesInicializadas = true;
        return;
      }
      const novasNotificacoes = notificacoes.filter((item) => {
        const chave = `${item.dataHora}|${item.mensagem}`;
        if (notificacoesExibidas.has(chave)) return;
        notificacoesExibidas.add(chave);
        return true;
      });
      const alertaSeguranca = novasNotificacoes.find((item) =>
        item.mensagem?.includes("bloqueada por segurança"),
      );
      if (alertaSeguranca) {
        showNotification(alertaSeguranca.mensagem, "error", 8000);
        return;
      }
      novasNotificacoes.forEach((item) =>
        showNotification(item.mensagem, "success", 5000),
      );
    } catch (error) {
      console.error("Erro ao consultar notificações:", error);
  }
}

function openModal(modalId) {
  document.getElementById(modalId).classList.add("active");
}
function abrirModalPixAgendado() {
  openModal("enviarPixModal");
  document.getElementById("enviarPixTipo").value = "agendado";
  atualizarTipoAgendamento();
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
    document.getElementById("enviarPixTipo").value = "agora";
    document.getElementById("enviarPixDataAgendamento").value = "";
    atualizarTipoAgendamento();
  }
}

function atualizarTipoAgendamento() {
  const agendado = document.getElementById("enviarPixTipo").value === "agendado";
  document.getElementById("enviarPixDataAgendamentoContainer").style.display =
    agendado ? "block" : "none";
  document.getElementById("enviarPixConfirmar").textContent = agendado
    ? "Agendar Pix"
    : "Transferir";
  if (agendado) {
    const agora = new Date();
    agora.setMinutes(agora.getMinutes() + 1);
    const dataMinima = new Date(agora.getTime() - agora.getTimezoneOffset() * 60000)
      .toISOString()
      .slice(0, 16);
    document.getElementById("enviarPixDataAgendamento").min = dataMinima;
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
      (u) =>
        u.email === chave.toLowerCase() ||
        u.documento === chave ||
        chavePixDatabase.find(
          (c) => c.chave?.toLowerCase() === chave.toLowerCase() && c.usuarioId === u.id,
        ),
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
  const agendado = document.getElementById("enviarPixTipo").value === "agendado";
  const dataAgendamento = document.getElementById("enviarPixDataAgendamento").value;

  if (!valor || valor <= 0)
    return showNotification("Insira um valor válido", "error");

  if (agendado && (!dataAgendamento || new Date(dataAgendamento) <= new Date())) {
    return showNotification("Escolha uma data e horário futuros para o Pix", "error");
  }

  const dataExecucao = agendado ? new Date(dataAgendamento) : new Date();
  const horaExecucao = dataExecucao.getHours();
  const horarioNoturno = horaExecucao >= 21 || horaExecucao < 6;
  if (horarioNoturno && valor > 2000) {
    return showNotification(
      "Transferências acima de R$ 2.000,00 não são permitidas entre 21:00 e 06:00.",
      "error",
    );
  }

  try {
    let latitude = null;
    let longitude = null;
    let cidade = null;
    let estado = null;
    let motivoLocalizacaoIndisponivel = "";

    if (!window.isSecureContext) {
      motivoLocalizacaoIndisponivel = "a página precisa estar em HTTPS ou localhost";
    } else if (!navigator.geolocation) {
      motivoLocalizacaoIndisponivel = "este navegador não oferece geolocalização";
    } else {
      try {
        const pos = await new Promise((resolve, reject) => {
          navigator.geolocation.getCurrentPosition(resolve, reject, {
            enableHighAccuracy: false,
            maximumAge: 60000,
            timeout: 10000,
          });
        });
        if (pos && pos.coords) {
          latitude = pos.coords.latitude;
          longitude = pos.coords.longitude;
        }
      } catch (erro) {
        motivoLocalizacaoIndisponivel = erro.code === 1
          ? "permissão de localização negada"
          : erro.code === 3
            ? "o navegador demorou para obter sua posição"
            : "não foi possível obter sua posição";
      }
    }

    const contaOrigem = obterContaDoUsuario(usuarioLogado.id);
    const response = await apiFetch(
      agendado ? "/api/pix/agendar" : "/api/pix/transferir",
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          contaOrigemId: contaOrigem.id,
          chaveDestino: chave,
          valor: valor,
          descricao: descricao,
          latitude: latitude,
          longitude: longitude,
          cidade: cidade,
          estado: estado,
          ...(agendado ? { dataAgendamento } : {}),
        }),
      },
    );

    if (!response.ok) {
      const erro = await response.json().catch(() => ({}));
      showNotification(erro.erro || "Não foi possível criar a transferência", "error");
      return;
    }

    const transacao = await response.json();
    if (agendado) {
      const avisoLocalizacao = motivoLocalizacaoIndisponivel
        ? ` Localização não registrada: ${motivoLocalizacaoIndisponivel}.`
        : "";
      showNotification(`Pix agendado com sucesso!${avisoLocalizacao}`, "success", 6000);
      closeModal("enviarPixModal");
      await atualizarDashboard();
      return;
    }
    const execucaoResponse = await apiFetch(
      `/api/pix/transacoes/${transacao.id}/executar`,
      { method: "POST" },
    );

    if (!execucaoResponse.ok) {
      const erro = await execucaoResponse.json().catch(() => ({}));
      showNotification(erro.erro || "Não foi possível concluir o Pix", "error");
      return;
    }

    const avisoLocalizacao = motivoLocalizacaoIndisponivel
      ? ` Localização não registrada: ${motivoLocalizacaoIndisponivel}.`
      : "";
    showNotification(`Pix enviado com sucesso!${avisoLocalizacao}`, "success", 6000);
    await verificarNovasNotificacoes();
    closeModal("enviarPixModal");
    await atualizarDashboard();
  } catch (error) {
    showNotification(error.message || "Erro ao processar transação", "error");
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
    const conta = obterContaDoUsuario(usuarioLogado.id);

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
    showNotification(error.message || "Erro ao registrar chave", "error");
  }
}

let chavePixSelecionada = null;

function carregarMinhasChavesPix() {
  const conta = encontrarContaDoUsuario(usuarioLogado?.id);
  const minhasChaves = chavePixDatabase.filter(
    (c) => c.usuarioId === usuarioLogado?.id || (conta && c.contaId === conta.id),
  );
  const container = document.getElementById("minhasChavesPix");

  const chavesUnicas = [];
  const valoresVistos = new Set();
  for (const c of minhasChaves) {
    const v = (c.chave || c.valor || "").trim();
    if (v && !valoresVistos.has(v)) {
      valoresVistos.add(v);
      chavesUnicas.push(c);
    }
  }

  if (chavePixSelecionada && !valoresVistos.has(chavePixSelecionada)) {
    chavePixSelecionada = null;
  }

  if (chavesUnicas.length === 0) {
    container.innerHTML = `<div class="empty-state"><div class="empty-state-icon">🔑</div><div class="empty-state-text">Nenhuma chave Pix cadastrada ainda. Cadastre uma nova chave abaixo para começar.</div></div>`;
  } else {
    container.innerHTML = chavesUnicas
      .map((c) => {
        const selecionada = chavePixSelecionada === c.chave;
        return `
            <div class="pix-key-item${selecionada ? " selected" : ""}" onclick="selecionarChavePix('${c.chave}')">
                <div class="pix-key-info">
                    <div class="pix-key-type">${c.tipo}</div>
                    <strong class="pix-key-value">${c.chave}</strong>
                </div>
                <div class="pix-key-actions">
                    <button type="button" class="pix-key-action-btn" title="Copiar chave" aria-label="Copiar chave" onclick="event.stopPropagation(); copiarChavePix('${c.chave}')">
                        <i class="far fa-copy"></i>
                    </button>
                    <button type="button" class="pix-key-action-btn pix-key-delete-btn" title="Excluir chave" aria-label="Excluir chave" onclick="event.stopPropagation(); removerChavePix('${c.chave}')">
                        <i class="fas fa-trash-alt"></i>
                    </button>
                </div>
            </div>`;
      })
      .join("");
  }
}

function selecionarChavePix(valor) {
  chavePixSelecionada = chavePixSelecionada === valor ? null : valor;
  carregarMinhasChavesPix();
}

function copiarChavePix(valor) {
  navigator.clipboard.writeText(valor);
  showNotification("Chave Pix copiada!", "success");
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
  const contaUsuario = usuarioLogado
    ? encontrarContaDoUsuario(usuarioLogado.id)
    : null;
  if (transacoes.length === 0) {
    container.innerHTML = `<div class="empty-state"><div class="empty-state-icon">📭</div><div class="empty-state-text">Nenhuma movimentação</div></div>`;
  } else {
    container.innerHTML = transacoes
      .map(
        (t) => {
          const loc = t.cidade
            ? (t.estado ? `${t.cidade}, ${t.estado}` : t.cidade)
            : (t.latitude != null && t.longitude != null
              ? `${t.latitude.toFixed(4)}, ${t.longitude.toFixed(4)}`
              : null);
          const locBadge = loc
            ? `<span class="transaction-location" title="Localização registrada"><i class="fas fa-map-marker-alt"></i> ${loc}</span>`
            : '<span class="transaction-location transaction-location-missing" title="O dispositivo não forneceu localização"><i class="fas fa-location-crosshairs"></i> Localização não registrada</span>';
          const statusTransacao = {
            PENDENTE: "Pendente",
            CONCLUIDA: "Concluída",
            CANCELADA: "Cancelada",
            ESTORNADA: "Estornada",
          }[t.status] || "Status indisponível";
          const podeEstornar = t.status === "CONCLUIDA"
            && t.contaDestinoId === contaUsuario?.id;
          const botaoEstorno = podeEstornar
            ? `<button type="button" class="transaction-refund-button" onclick="estornarPix('${t.id}')"><i class="fas fa-rotate-left"></i> Estornar Pix</button>`
            : "";
          return `
            <div class="transaction-item">
                <div class="transaction-icon ${t.tipo}">${t.tipo === "sent" ? '<i class="fas fa-arrow-up"></i>' : '<i class="fas fa-arrow-down"></i>'}</div>
                <div class="transaction-info">
                    <div class="transaction-description">${t.descricao}</div>
                    <div class="transaction-date">${t.data} - ${t.hora} · ${statusTransacao} ${locBadge}</div>
                    ${botaoEstorno}
                </div>
                <div class="transaction-amount ${t.tipo}">${t.tipo === "sent" ? "-" : "+"} R$ ${t.valor.toFixed(2).replace(".", ",")}</div>
            </div>`;
        },
      )
      .join("");
  }
}

async function estornarPix(transacaoId) {
  if (!confirm("Confirma o estorno deste Pix recebido? O valor será debitado da sua conta.")) {
    return;
  }
  const motivo = prompt("Informe o motivo do estorno (opcional):");
  if (motivo === null) return;

  try {
    const response = await apiFetch(`/api/pix/transacoes/${transacaoId}/estornar`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ motivo }),
    });
    const resultado = await response.json().catch(() => ({}));
    if (!response.ok) {
      showNotification(resultado.erro || "Não foi possível estornar este Pix", "error");
      return;
    }
    await atualizarDashboard();
    showNotification(resultado.mensagem || "Pix estornado com sucesso", "success");
  } catch (error) {
    showNotification("Erro de conexão ao solicitar o estorno", "error");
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
  if (!response.ok) {
    const erro = await response.json().catch(() => ({}));
    return showNotification(erro.erro || "Erro ao excluir conta", "error");
  }

  handleLogout();
}

let ultimoRelatorioDetalhado = null;

function formatarMoeda(valor) {
  return (Number(valor) || 0).toLocaleString("pt-BR", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });
}

function escaparHtml(texto) {
  const div = document.createElement("div");
  div.textContent = texto == null ? "" : String(texto);
  return div.innerHTML;
}

function formatarDataIsoInput(data) {
  const ano = data.getFullYear();
  const mes = String(data.getMonth() + 1).padStart(2, "0");
  const dia = String(data.getDate()).padStart(2, "0");
  return `${ano}-${mes}-${dia}`;
}

function selecionarPeriodoRelatorio(dias, botao) {
  document.querySelectorAll(".relatorio-preset-btn").forEach((btn) => {
    btn.classList.remove("active");
  });
  if (botao) botao.classList.add("active");

  const inputInicio = document.getElementById("relatorioDataInicio");
  const inputFim = document.getElementById("relatorioDataFim");

  if (dias === null) {
    inputInicio.value = "";
    inputFim.value = "";
  } else {
    const hoje = new Date();
    const inicio = new Date(hoje);
    inicio.setDate(hoje.getDate() - dias);
    inputInicio.value = formatarDataIsoInput(inicio);
    inputFim.value = formatarDataIsoInput(hoje);
  }

  if (usuarioLogado) {
    gerarRelatorio();
  }
}

function montarResumoLocalFallback(conta, inicioStr, fimStr) {
  const inicioDt = inicioStr ? new Date(`${inicioStr}T00:00:00`) : null;
  const fimDt = fimStr ? new Date(`${fimStr}T23:59:59`) : null;

  const itens = transacoesDatabase
    .filter((t) => {
      if (t.contaOrigemId !== conta.id && t.contaDestinoId !== conta.id) return false;
      if (!inicioDt && !fimDt) return true;
      if (!t.dataHora) return false;
      const dt = new Date(t.dataHora);
      if (inicioDt && dt < inicioDt) return false;
      if (fimDt && dt > fimDt) return false;
      return true;
    })
    .sort((a, b) => new Date(b.dataHora || 0) - new Date(a.dataHora || 0))
    .map((t) => ({
      id: t.id,
      dataHora: t.dataHora,
      tipo: t.tipo === "sent" ? "ENVIO" : "RECEBIMENTO",
      valor: t.valor,
      status: t.status || "CONCLUIDA",
      origemNumero: t.origem?.numero || "N/D",
      destinoNumero: t.destino?.numero || "N/D",
      localizacao: t.localizacaoFormatada || (t.cidade ? `${t.cidade}, ${t.estado || ""}`.trim() : "Localização não informada"),
      motivoEstorno: t.motivoEstorno || null,
    }));

  return { transacoes: itens, relatorioTexto: null };
}

async function gerarRelatorio() {
  if (!usuarioLogado) return;
  const conta = encontrarContaDoUsuario(usuarioLogado.id);
  if (!conta) return showNotification("Conta bancária não encontrada", "error");

  const inicioStr = document.getElementById("relatorioDataInicio").value;
  const fimStr = document.getElementById("relatorioDataFim").value;
  const filtroTipo = document.getElementById("relatorioFiltroTipo").value;
  const filtroStatus = document.getElementById("relatorioFiltroStatus").value;

  if (inicioStr && fimStr && inicioStr > fimStr) {
    return showNotification("A data inicial não pode ser maior que a data final", "error");
  }

  const container = document.getElementById("relatorioResultado");
  container.innerHTML = '<div class="empty-state-text">Gerando relatório detalhado...</div>';

  let dadosApi = null;
  try {
    const params = new URLSearchParams();
    if (inicioStr) params.set("inicio", `${inicioStr}T00:00:00`);
    if (fimStr) params.set("fim", `${fimStr}T23:59:59`);
    const query = params.toString() ? `?${params.toString()}` : "";
    const response = await apiFetch(
      `/api/relatorios/usuario/${encodeURIComponent(usuarioLogado.id)}/detalhado${query}`,
    );
    if (response.ok) {
      dadosApi = await response.json();
    }
  } catch (error) {
    console.warn("Erro ao consultar relatório detalhado na API, usando dados locais:", error);
  }

  const base = dadosApi || montarResumoLocalFallback(conta, inicioStr, fimStr);
  const todasTransacoes = Array.isArray(base.transacoes) ? base.transacoes : [];

  const transacoesFiltradas = todasTransacoes.filter((t) => {
    if (filtroTipo && t.tipo !== filtroTipo) return false;
    if (filtroStatus && t.status !== filtroStatus) return false;
    return true;
  });

  let totalEnviado = 0;
  let totalRecebido = 0;
  let quantidadeEnviadas = 0;
  let quantidadeRecebidas = 0;
  let maiorTransacao = 0;
  let concluidas = 0;
  let pendentes = 0;
  let canceladas = 0;
  let estornadas = 0;

  transacoesFiltradas.forEach((t) => {
    const valor = Number(t.valor) || 0;
    if (valor > maiorTransacao) maiorTransacao = valor;

    if (t.status === "CONCLUIDA") {
      concluidas++;
      if (t.tipo === "ENVIO") {
        totalEnviado += valor;
        quantidadeEnviadas++;
      } else if (t.tipo === "RECEBIMENTO") {
        totalRecebido += valor;
        quantidadeRecebidas++;
      }
    } else if (t.status === "PENDENTE") {
      pendentes++;
    } else if (t.status === "CANCELADA") {
      canceladas++;
    } else if (t.status === "ESTORNADA") {
      estornadas++;
    }
  });

  const saldoLiquido = totalRecebido - totalEnviado;
  const ticketMedio = concluidas > 0 ? (totalEnviado + totalRecebido) / concluidas : 0;
  const volumeTotal = totalEnviado + totalRecebido;
  const percEntradas = volumeTotal > 0 ? Math.round((totalRecebido / volumeTotal) * 100) : 50;
  const percSaidas = volumeTotal > 0 ? 100 - percEntradas : 50;

  const labelPeriodo = inicioStr || fimStr
    ? `${inicioStr ? inicioStr.split("-").reverse().join("/") : "Início"} até ${fimStr ? fimStr.split("-").reverse().join("/") : "Hoje"}`
    : "Todo o histórico";

  ultimoRelatorioDetalhado = {
    labelPeriodo,
    totalTransacoes: transacoesFiltradas.length,
    totalEnviado,
    totalRecebido,
    saldoLiquido,
    maiorTransacao,
    ticketMedio,
    concluidas,
    pendentes,
    canceladas,
    estornadas,
    transacoes: transacoesFiltradas,
    relatorioTexto: !filtroTipo && !filtroStatus ? base.relatorioTexto : null,
  };

  const nomesStatus = {
    CONCLUIDA: "Concluída",
    PENDENTE: "Pendente",
    CANCELADA: "Cancelada",
    ESTORNADA: "Estornada",
  };

  const listaHtml = transacoesFiltradas.length === 0
    ? '<div class="empty-state-text" style="padding: 16px 0; text-align: center;">Nenhuma movimentação encontrada para os filtros selecionados.</div>'
    : transacoesFiltradas
        .map((t) => {
          const dataFormatada = t.dataHora
            ? new Date(t.dataHora).toLocaleString("pt-BR")
            : "N/D";
          const isEnvio = t.tipo === "ENVIO";
          const statusCls = (t.status || "concluida").toLowerCase();
          const statusLabel = nomesStatus[t.status] || t.status || "N/D";
          const sinal = isEnvio ? "-" : "+";
          const valorCls = isEnvio ? "sent" : "received";
          const tipoLabel = t.tipo === "PROPRIA"
            ? "Entre contas próprias"
            : isEnvio
              ? `Envio · Destino ${escaparHtml(t.destinoNumero || "N/D")}`
              : `Recebimento · Origem ${escaparHtml(t.origemNumero || "N/D")}`;
          const locHtml = t.localizacao && t.localizacao !== "Localização não informada"
            ? `<span class="relatorio-tx-loc"><i class="fas fa-map-marker-alt"></i> ${escaparHtml(t.localizacao)}</span>`
            : "";

          return `
            <div class="relatorio-tx-row">
              <div class="relatorio-tx-main">
                <div class="relatorio-tx-title">${tipoLabel}</div>
                <div class="relatorio-tx-meta">${dataFormatada} ${locHtml}</div>
              </div>
              <div class="relatorio-tx-right">
                <strong class="transaction-amount ${valorCls}">${sinal} R$ ${formatarMoeda(t.valor)}</strong>
                <span class="relatorio-status-pill status-${statusCls}">${statusLabel}</span>
              </div>
            </div>`;
        })
        .join("");

  container.innerHTML = `
    <div class="relatorio-detalhado-box">
      <div class="relatorio-meta-bar">
        <span><strong>Período:</strong> ${escaparHtml(labelPeriodo)}</span>
        <span><strong>${transacoesFiltradas.length}</strong> transação(ões) encontrada(s)</span>
      </div>

      <div class="relatorio-kpi-grid">
        <div class="relatorio-kpi-card">
          <span class="relatorio-kpi-label">Entradas (Concluídas)</span>
          <strong class="relatorio-kpi-value positive">+ R$ ${formatarMoeda(totalRecebido)}</strong>
          <small>${quantidadeRecebidas} recebimento(s)</small>
        </div>
        <div class="relatorio-kpi-card">
          <span class="relatorio-kpi-label">Saídas (Concluídas)</span>
          <strong class="relatorio-kpi-value negative">- R$ ${formatarMoeda(totalEnviado)}</strong>
          <small>${quantidadeEnviadas} envio(s)</small>
        </div>
        <div class="relatorio-kpi-card">
          <span class="relatorio-kpi-label">Saldo Líquido</span>
          <strong class="relatorio-kpi-value ${saldoLiquido >= 0 ? "positive" : "negative"}">${saldoLiquido >= 0 ? "+" : "-"} R$ ${formatarMoeda(Math.abs(saldoLiquido))}</strong>
          <small>Resultado do período</small>
        </div>
        <div class="relatorio-kpi-card">
          <span class="relatorio-kpi-label">Ticket Médio</span>
          <strong class="relatorio-kpi-value">R$ ${formatarMoeda(ticketMedio)}</strong>
          <small>Maior Pix: R$ ${formatarMoeda(maiorTransacao)}</small>
        </div>
      </div>

      <div class="relatorio-balance-bar-wrap">
        <div class="relatorio-balance-labels">
          <span>Entradas (${volumeTotal > 0 ? percEntradas : 0}%)</span>
          <span>Saídas (${volumeTotal > 0 ? percSaidas : 0}%)</span>
        </div>
        <div class="relatorio-balance-bar">
          <div class="relatorio-bar-in" style="width: ${volumeTotal > 0 ? percEntradas : 50}%"></div>
          <div class="relatorio-bar-out" style="width: ${volumeTotal > 0 ? percSaidas : 50}%"></div>
        </div>
      </div>

      <div class="relatorio-status-summary">
        <span class="relatorio-status-pill status-concluida">Concluídas: ${concluidas}</span>
        <span class="relatorio-status-pill status-pendente">Pendentes: ${pendentes}</span>
        <span class="relatorio-status-pill status-cancelada">Canceladas: ${canceladas}</span>
        <span class="relatorio-status-pill status-estornada">Estornadas: ${estornadas}</span>
      </div>

      <div class="relatorio-tx-list">
        ${listaHtml}
      </div>

      <div class="relatorio-export-actions">
        <button type="button" class="btn-secondary-custom" onclick="baixarRelatorioTxt()">
          <i class="fas fa-file-alt"></i> Baixar TXT
        </button>
        <button type="button" class="btn-secondary-custom" onclick="baixarRelatorioCsv()">
          <i class="fas fa-file-csv"></i> Exportar CSV
        </button>
        <button type="button" class="btn-secondary-custom" onclick="copiarResumoRelatorio()">
          <i class="far fa-copy"></i> Copiar Resumo
        </button>
      </div>
    </div>`;
}

function construirTextoResumoAtual() {
  if (!ultimoRelatorioDetalhado) return "";
  if (ultimoRelatorioDetalhado.relatorioTexto) {
    return ultimoRelatorioDetalhado.relatorioTexto;
  }
  const r = ultimoRelatorioDetalhado;
  const linhas = [
    "=== RELATÓRIO DETALHADO FINHUB ===",
    `Período: ${r.labelPeriodo}`,
    `Total de transações: ${r.totalTransacoes}`,
    `Entradas concluídas: R$ ${formatarMoeda(r.totalRecebido)}`,
    `Saídas concluídas: R$ ${formatarMoeda(r.totalEnviado)}`,
    `Saldo líquido: R$ ${formatarMoeda(r.saldoLiquido)}`,
    `Ticket médio: R$ ${formatarMoeda(r.ticketMedio)} | Maior movimentação: R$ ${formatarMoeda(r.maiorTransacao)}`,
    `Status: ${r.concluidas} concluída(s), ${r.pendentes} pendente(s), ${r.canceladas} cancelada(s), ${r.estornadas} estornada(s)`,
    "-----------------------------------",
  ];
  r.transacoes.forEach((t) => {
    const dt = t.dataHora ? new Date(t.dataHora).toLocaleString("pt-BR") : "N/D";
    linhas.push(`${dt} | ${t.tipo} | R$ ${formatarMoeda(t.valor)} | ${t.status} | ${t.localizacao || "N/D"}`);
  });
  return linhas.join("\n");
}

function baixarArquivoTexto(nomeArquivo, conteudo, mimeType) {
  const blob = new Blob([conteudo], { type: mimeType });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = nomeArquivo;
  document.body.appendChild(link);
  link.click();
  link.remove();
  URL.revokeObjectURL(url);
}

function baixarRelatorioTxt() {
  if (!ultimoRelatorioDetalhado) return;
  baixarArquivoTexto("relatorio-finhub.txt", construirTextoResumoAtual(), "text/plain;charset=utf-8");
  showNotification("Relatório TXT baixado!", "success");
}

function baixarRelatorioCsv() {
  if (!ultimoRelatorioDetalhado) return;
  const cabecalho = "Data/Hora;Tipo;Valor;Status;Conta Origem;Conta Destino;Localizacao";
  const linhas = ultimoRelatorioDetalhado.transacoes.map((t) => {
    const dt = t.dataHora ? new Date(t.dataHora).toLocaleString("pt-BR") : "N/D";
    const val = (Number(t.valor) || 0).toFixed(2).replace(".", ",");
    const loc = (t.localizacao || "").replace(/;/g, ",");
    return `${dt};${t.tipo};${val};${t.status};${t.origemNumero || ""};${t.destinoNumero || ""};${loc}`;
  });
  const csv = "\uFEFF" + [cabecalho, ...linhas].join("\n");
  baixarArquivoTexto("relatorio-finhub.csv", csv, "text/csv;charset=utf-8");
  showNotification("Relatório CSV exportado!", "success");
}

async function copiarResumoRelatorio() {
  if (!ultimoRelatorioDetalhado) return;
  try {
    await navigator.clipboard.writeText(construirTextoResumoAtual());
    showNotification("Resumo copiado para a área de transferência!", "success");
  } catch (error) {
    showNotification("Não foi possível copiar o resumo", "error");
  }
}

async function atualizarDashboard() {
  try {
    await carregarDadosPersistidos();
    let conta = encontrarContaDoUsuario(usuarioLogado.id);
    if (!conta) {
      try {
        conta = await obterOuCriarContaDoUsuario(usuarioLogado.id);
        await carregarDadosPersistidos();
        conta = encontrarContaDoUsuario(usuarioLogado.id) || conta;
      } catch (e) {
        console.warn("Erro ao obter ou criar conta na dashboard:", e);
      }
    }

    if (conta) {
      // Atualiza a UI
      document.getElementById("saldoDisplay").textContent =
        `R$ ${(conta.saldo || 0).toFixed(2).replace(".", ",")}`;
      document.getElementById("numeroContaDisplay").textContent = conta.numero || "-";

      carregarUltimasTransacoes();
      carregarMinhasChavesPix();
      carregarHistorico();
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
  await carregarHistoricoAtividades();
}

async function carregarHistoricoAtividades() {
  const container = document.getElementById("historicoAtividades");
  if (!container || !usuarioLogado?.id) return;

  container.textContent = "Carregando atividades...";
  try {
    const response = await apiFetch(
      `/api/historico/usuario/${encodeURIComponent(usuarioLogado.id)}`,
    );
    if (!response.ok) throw new Error("Não foi possível consultar o histórico");

    const atividades = await response.json();
    container.replaceChildren();
    if (atividades.length === 0) {
      const empty = document.createElement("div");
      empty.className = "empty-state-text";
      empty.textContent = "Nenhum login ou atividade registrada ainda.";
      container.appendChild(empty);
      return;
    }

    const nomesAtividade = {
      LOGIN: "Login",
      LOGIN_FALHOU: "Tentativa de login",
      CADASTRO: "Cadastro",
      DADOS_ATUALIZADOS: "Dados atualizados",
      SENHA_ALTERADA: "Senha alterada",
      CONTA_ENCERRADA: "Conta encerrada",
      PIX_INICIADO: "Pix iniciado",
      PIX_CONCLUIDO: "Pix concluído",
      PIX_RECEBIDO: "Pix recebido",
      PIX_CANCELADO: "Pix cancelado",
    };

    atividades.forEach((atividade) => {
      const item = document.createElement("article");
      item.className = "activity-history-item";

      const titulo = document.createElement("strong");
      titulo.textContent = nomesAtividade[atividade.tipo] || atividade.tipo;
      const descricao = document.createElement("p");
      descricao.textContent = atividade.descricao;
      const data = document.createElement("time");
      data.dateTime = atividade.dataHora;
      data.textContent = atividade.dataHora
        ? new Date(atividade.dataHora).toLocaleString("pt-BR")
        : "Data indisponível";

      item.append(titulo, descricao, data);
      container.appendChild(item);
    });
  } catch (error) {
    container.textContent = "Não foi possível carregar o histórico de atividades.";
  }
}

function showNotification(message, type = "success", duration = 3000) {
  const notif = document.getElementById("notification");
  notif.className = `notification ${type}`;
  document.getElementById("notificationText").textContent = message;
  notif.classList.add("show");
  clearTimeout(notificationTimeout);
  notificationTimeout = setTimeout(() => notif.classList.remove("show"), duration);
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
    verificarNovasNotificacoes();
  }

  window.setInterval(verificarNovasNotificacoes, 3000);
  window.setInterval(async () => {
    if (!usuarioLogado?.id) return;

    try {
      await carregarDadosPersistidos();
      let conta = encontrarContaDoUsuario(usuarioLogado.id);
      if (!conta) {
        conta = await obterOuCriarContaDoUsuario(usuarioLogado.id);
      }
      if (!conta) return;

      document.getElementById("saldoDisplay").textContent =
        `R$ ${(conta.saldo || 0).toFixed(2).replace(".", ",")}`;
      document.getElementById("numeroContaDisplay").textContent = conta.numero || "-";
      carregarUltimasTransacoes();

      if (document.getElementById("historyPage").classList.contains("active")) {
        renderTransacoes(
          transacoesDatabase.filter(
            (transacao) =>
              transacao.contaOrigemId === conta.id || transacao.contaDestinoId === conta.id,
          ),
          "historicoTransacoes",
        );
      }
    } catch (error) {
      console.error("Erro ao atualizar saldo e transações:", error);
    }
  }, 30000);
});

document.querySelectorAll(".modal-overlay").forEach((m) =>
  m.addEventListener("click", (e) => {
    if (e.target === m) closeModal(m.id);
  }),
);
