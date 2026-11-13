/**
 * PixFlow - Application Controller & Fintech SPA Logic
 */

// Application State
const state = {
    contas: [],
    usuarios: [],
    transacoes: [],
    notificacoes: [],
    contaAtiva: null,
    filtroStatus: 'TODAS',
    usuarioEmEdicao: null
};

// API Base Endpoints
const API = {
    usuarios: '/api/usuarios',
    contas: '/api/contas',
    pix: '/api/pix',
    relatorios: '/api/relatorios',
    notificacoes: '/api/notificacoes'
};

// DOM Elements Initialization
document.addEventListener('DOMContentLoaded', () => {
    setupNavigation();
    setupEventListeners();
    carregarDadosIniciais();
});

// Navigation & Tab Switching
function setupNavigation() {
    const navItems = document.querySelectorAll('.nav-item');
    const tabPanes = document.querySelectorAll('.tab-pane');
    const pageTitle = document.getElementById('page-title');
    const pageSubtitle = document.getElementById('page-subtitle');

    const titulos = {
        'tab-pix': {
            title: 'Área Pix & Transferências',
            subtitle: 'Inicie transferências instantâneas, cadastre chaves e acompanhe seu histórico.'
        },
        'tab-contas': {
            title: 'Gestão de Contas Bancárias',
            subtitle: 'Cadastre contas, consulte saldos e controle o bloqueio por fraude.'
        },
        'tab-usuarios': {
            title: 'Gerenciamento de Clientes',
            subtitle: 'Cadastre e atualize informações dos titulares do sistema PixFlow.'
        },
        'tab-relatorios': {
            title: 'Central de Relatórios Financeiros',
            subtitle: 'Consolide extratos analíticos por usuário ou períodos de datas.'
        },
        'tab-notificacoes': {
            title: 'Central de Notificações Push',
            subtitle: 'Acompanhe em tempo real todos os alertas emitidos pelo sistema.'
        }
    };

    navItems.forEach(item => {
        item.addEventListener('click', () => {
            const targetTab = item.getAttribute('data-tab');

            navItems.forEach(n => n.classList.remove('active'));
            tabPanes.forEach(p => p.classList.remove('active'));

            item.classList.add('active');
            const activePane = document.getElementById(targetTab);
            if (activePane) activePane.classList.add('active');

            if (titulos[targetTab]) {
                pageTitle.textContent = titulos[targetTab].title;
                pageSubtitle.textContent = titulos[targetTab].subtitle;
            }
        });
    });

    document.getElementById('btn-quick-notify').addEventListener('click', () => {
        document.getElementById('nav-notificacoes').click();
    });
}

// Event Listeners Setup
function setupEventListeners() {
    // Sincronizar Tudo
    document.getElementById('btn-refresh-all').addEventListener('click', () => {
        carregarDadosIniciais(true);
    });

    // Seletor de Conta Ativa
    const selectConta = document.getElementById('select-conta-ativa');
    selectConta.addEventListener('change', (e) => {
        const id = e.target.value;
        const encontrada = state.contas.find(c => c.id === id);
        if (encontrada) {
            setContaAtiva(encontrada);
            showToast(`Conta ${encontrada.numero} selecionada para operações.`, 'info');
        }
    });

    // Form Transferir Pix
    const formTransferir = document.getElementById('form-transferir-pix');
    formTransferir.addEventListener('submit', async (e) => {
        e.preventDefault();
        if (!state.contaAtiva) {
            showToast('Selecione uma conta de origem ativa primeiro!', 'error');
            return;
        }

        const chaveDestino = document.getElementById('input-pix-chave-destino').value.trim();
        const valor = parseFloat(document.getElementById('input-pix-valor').value);

        if (!chaveDestino || isNaN(valor) || valor <= 0) {
            showToast('Informe uma chave válida e um valor positivo!', 'error');
            return;
        }

        if (state.contaAtiva.saldo < valor) {
            showToast(`Saldo insuficiente! Saldo atual: R$ ${formatarDinheiro(state.contaAtiva.saldo)}`, 'error');
            return;
        }

        const limite = state.contaAtiva.limiteDiario ?? 2500;
        if (valor > limite) {
            showToast(`Valor acima do limite diário de R$ ${formatarDinheiro(limite)}`, 'error');
            return;
        }

        try {
            const res = await fetch(`${API.pix}/transferir`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    contaOrigemId: state.contaAtiva.id,
                    chaveDestino: chaveDestino,
                    valor: valor
                })
            });

            const data = await res.json();
            if (res.ok) {
                showToast(`Transferência Pix iniciada com sucesso (ID: ${data.id.substring(0, 8)}...)`, 'success');
                formTransferir.reset();
                await carregarTransacoes();
                await carregarNotificacoes();
            } else {
                showToast(data.erro || 'Erro ao iniciar transferência', 'error');
            }
        } catch (err) {
            showToast('Erro de comunicação com o servidor.', 'error');
        }
    });

    const formLimite = document.getElementById('form-limite-diario');
    formLimite.addEventListener('submit', async (e) => {
        e.preventDefault();
        if (!state.contaAtiva) {
            showToast('Selecione uma conta ativa primeiro!', 'error');
            return;
        }
        const limite = parseFloat(document.getElementById('input-limite-diario').value);
        if (isNaN(limite) || limite <= 0 || limite > 2500) {
            showToast('O limite diário deve ser maior que zero e no máximo R$ 2.500,00.', 'error');
            return;
        }
        try {
            const res = await fetch(`${API.contas}/${state.contaAtiva.id}/limite-diario`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ limite: limite })
            });
            const data = await res.json();
            if (res.ok) {
                state.contaAtiva.limiteDiario = data.limiteDiario;
                const conta = state.contas.find(c => c.id === state.contaAtiva.id);
                if (conta) conta.limiteDiario = data.limiteDiario;
                atualizarExibicaoSaldo();
                showToast(`Limite diário definido: R$ ${formatarDinheiro(data.limiteDiario)}`, 'success');
            } else {
                showToast(data.erro || 'Erro ao definir limite', 'error');
            }
        } catch (err) {
            showToast('Erro de comunicação com o servidor.', 'error');
        }
    });

    // Botões de valores rápidos
    document.querySelectorAll('.btn-chip').forEach(chip => {
        chip.addEventListener('click', () => {
            const val = chip.getAttribute('data-val');
            document.getElementById('input-pix-valor').value = val;
        });
    });

    // Sugerir chave destino para testes rápidos
    document.getElementById('btn-auto-fill-dest').addEventListener('click', () => {
        const outraConta = state.contas.find(c => c.id !== (state.contaAtiva ? state.contaAtiva.id : ''));
        if (outraConta && outraConta.chavePix) {
            document.getElementById('input-pix-chave-destino').value = outraConta.chavePix;
            showToast(`Chave sugerida: ${outraConta.chavePix}`, 'info');
        } else {
            showToast('Nenhuma outra chave disponível encontrada.', 'info');
        }
    });

    // Gerador de Chave Aleatória
    document.getElementById('btn-gerar-chave-aleatoria').addEventListener('click', async () => {
        try {
            const res = await fetch(`${API.pix}/chaves/gerar-aleatoria`, { method: 'POST' });
            const data = await res.json();
            if (res.ok) {
                document.getElementById('output-chave-aleatoria').value = data.chave;
                showToast('Chave aleatória gerada com sucesso!', 'success');
            }
        } catch (err) {
            showToast('Falha ao gerar chave.', 'error');
        }
    });

    // Copiar Chave Aleatória
    document.getElementById('btn-copiar-chave-aleatoria').addEventListener('click', () => {
        const chave = document.getElementById('output-chave-aleatoria').value;
        if (chave) {
            navigator.clipboard.writeText(chave);
            showToast('Chave copiada para a área de transferência!', 'info');
        }
    });

    // Form Associar Chave
    const formAssociarChave = document.getElementById('form-associar-chave');
    formAssociarChave.addEventListener('submit', async (e) => {
        e.preventDefault();
        if (!state.contaAtiva) {
            showToast('Selecione uma conta ativa primeiro.', 'error');
            return;
        }

        const tipo = document.getElementById('select-tipo-chave').value;
        const valor = document.getElementById('input-valor-chave').value.trim();

        try {
            const res = await fetch(`${API.pix}/chaves`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    contaId: state.contaAtiva.id,
                    tipo: tipo,
                    valor: valor
                })
            });

            const data = await res.json();
            if (res.ok) {
                showToast(`Chave ${tipo} associada com sucesso!`, 'success');
                formAssociarChave.reset();
                await carregarContas();
            } else {
                showToast(data.erro || 'Erro ao associar chave', 'error');
            }
        } catch (err) {
            showToast('Erro ao associar chave.', 'error');
        }
    });

    // Filtros de Transações
    document.querySelectorAll('.btn-filter').forEach(btn => {
        btn.addEventListener('click', () => {
            document.querySelectorAll('.btn-filter').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            state.filtroStatus = btn.getAttribute('data-filter');
            renderTransacoes();
        });
    });

    // Form Criar Conta
    const formCriarConta = document.getElementById('form-criar-conta');
    formCriarConta.addEventListener('submit', async (e) => {
        e.preventDefault();
        const usuarioId = document.getElementById('select-conta-usuario').value;
        const agencia = document.getElementById('input-conta-agencia').value.trim();
        const numero = document.getElementById('input-conta-numero').value.trim();
        const chavePix = document.getElementById('input-conta-chave-inicial').value.trim();

        if (!usuarioId) {
            showToast('Selecione um usuário para vincular a conta!', 'error');
            return;
        }

        try {
            const res = await fetch(API.contas, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ usuarioId, agencia, numero, chavePix })
            });

            const data = await res.json();
            if (res.ok) {
                showToast(`Conta ${data.numero} criada com sucesso!`, 'success');
                formCriarConta.reset();
                document.getElementById('input-conta-agencia').value = '0001';
                await carregarContas();
            } else {
                showToast(data.erro || 'Erro ao criar conta', 'error');
            }
        } catch (err) {
            showToast('Erro ao criar conta.', 'error');
        }
    });

    // Bloqueio por Fraude
    document.getElementById('btn-bloquear-fraude').addEventListener('click', async () => {
        if (!state.contaAtiva) {
            showToast('Selecione uma conta ativa primeiro.', 'error');
            return;
        }

        if (confirm(`Tem certeza que deseja bloquear a conta ${state.contaAtiva.numero} por suspeita de fraude?`)) {
            try {
                const res = await fetch(`${API.contas}/${state.contaAtiva.id}/bloquear`, { method: 'PATCH' });
                const data = await res.json();
                if (res.ok && data.sucesso) {
                    showToast(`Conta ${state.contaAtiva.numero} bloqueada com sucesso!`, 'error');
                    await carregarContas();
                } else {
                    showToast(data.erro || 'Não foi possível bloquear a conta', 'error');
                }
            } catch (err) {
                showToast('Erro ao bloquear conta.', 'error');
            }
        }
    });

    // Consultar Saldo Botão
    document.getElementById('btn-consultar-saldo-card').addEventListener('click', async () => {
        if (!state.contaAtiva) {
            showToast('Nenhuma conta ativa selecionada.', 'error');
            return;
        }
        try {
            const res = await fetch(`${API.contas}/${state.contaAtiva.id}/saldo`);
            const data = await res.json();
            if (res.ok) {
                showToast(`Saldo atual da conta ${state.contaAtiva.numero}: R$ ${formatarDinheiro(data.saldo)}`, 'info');
                state.contaAtiva.saldo = data.saldo;
                atualizarExibicaoSaldo();
            }
        } catch (err) {
            showToast('Erro ao consultar saldo.', 'error');
        }
    });

    // Form Cadastrar / Atualizar Usuário
    const formUsuario = document.getElementById('form-cadastrar-usuario');
    formUsuario.addEventListener('submit', async (e) => {
        e.preventDefault();
        const idEdicao = document.getElementById('input-usuario-id-edicao').value;
        const nome = document.getElementById('input-usuario-nome').value.trim();
        const documento = document.getElementById('input-usuario-documento').value.trim();
        const email = document.getElementById('input-usuario-email').value.trim();
        const telefone = document.getElementById('input-usuario-telefone').value.trim();

        try {
            let res;
            if (idEdicao) {
                res = await fetch(`${API.usuarios}/${idEdicao}`, {
                    method: 'PUT',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ nome, documento, email, telefone })
                });
            } else {
                res = await fetch(API.usuarios, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ nome, documento, email, telefone })
                });
            }

            const data = await res.json();
            if (res.ok) {
                showToast(`Usuário ${data.nome} ${idEdicao ? 'atualizado' : 'cadastrado'} com sucesso!`, 'success');
                cancelarEdicaoUsuario();
                await carregarUsuarios();
            } else {
                showToast(data.erro || 'Erro ao processar usuário', 'error');
            }
        } catch (err) {
            showToast('Erro ao salvar usuário.', 'error');
        }
    });

    document.getElementById('btn-cancelar-edicao-usuario').addEventListener('click', cancelarEdicaoUsuario);

    // Relatório por Usuário
    document.getElementById('btn-gerar-relatorio-usuario').addEventListener('click', async () => {
        const usuarioId = document.getElementById('select-relatorio-usuario').value;
        if (!usuarioId) {
            showToast('Selecione um usuário para gerar o relatório.', 'error');
            return;
        }

        try {
            const res = await fetch(`${API.relatorios}/usuario/${usuarioId}`);
            const data = await res.json();
            if (res.ok) {
                document.getElementById('output-relatorio').textContent = data.relatorio;
                showToast('Relatório do usuário gerado!', 'success');
            } else {
                showToast(data.erro || 'Erro ao gerar relatório', 'error');
            }
        } catch (err) {
            showToast('Erro ao buscar relatório.', 'error');
        }
    });

    // Relatório por Período
    document.getElementById('btn-gerar-relatorio-periodo').addEventListener('click', async () => {
        const inicio = document.getElementById('input-periodo-inicio').value;
        const fim = document.getElementById('input-periodo-fim').value;

        if (!inicio || !fim) {
            showToast('Informe as datas de início e fim.', 'error');
            return;
        }

        try {
            const res = await fetch(`${API.relatorios}/periodo?inicio=${encodeURIComponent(inicio)}&fim=${encodeURIComponent(fim)}`);
            const data = await res.json();
            if (res.ok) {
                document.getElementById('output-relatorio').textContent = data.relatorio;
                showToast('Relatório por período gerado!', 'success');
            } else {
                showToast(data.erro || 'Erro ao gerar relatório', 'error');
            }
        } catch (err) {
            showToast('Erro ao gerar relatório.', 'error');
        }
    });

    // Imprimir Relatório
    document.getElementById('btn-imprimir-relatorio').addEventListener('click', () => {
        const conteudo = document.getElementById('output-relatorio').textContent;
        const janela = window.open('', '_blank');
        janela.document.write(`<pre style="font-family: monospace; padding: 20px;">${conteudo}</pre>`);
        janela.document.close();
        janela.print();
    });

    // Limpar Notificações da Tela
    document.getElementById('btn-limpar-notificacoes').addEventListener('click', () => {
        document.getElementById('lista-notificacoes').innerHTML = '<div class="empty-state text-muted">Histórico de visualização limpo.</div>';
    });
}

// Data Fetching & Sync
async function carregarDadosIniciais(mostrarToast = false) {
    try {
        await Promise.all([
            carregarUsuarios(),
            carregarContas(),
            carregarTransacoes(),
            carregarNotificacoes()
        ]);
        if (mostrarToast) {
            showToast('Todos os dados foram sincronizados com o backend!', 'success');
        }
    } catch (err) {
        console.error(err);
        showToast('Falha na sincronização com a API.', 'error');
    }
}

async function carregarUsuarios() {
    try {
        const res = await fetch(API.usuarios);
        if (res.ok) {
            state.usuarios = await res.json();
            renderUsuarios();
            preencherSelectsUsuarios();
            document.getElementById('stat-total-usuarios').textContent = state.usuarios.length;
        }
    } catch (err) {
        console.error('Erro ao carregar usuários:', err);
    }
}

async function carregarContas() {
    try {
        const res = await fetch(API.contas);
        if (res.ok) {
            state.contas = await res.json();
            renderContas();
            preencherSelectContas();
            document.getElementById('stat-total-contas').textContent = state.contas.length;
        }
    } catch (err) {
        console.error('Erro ao carregar contas:', err);
    }
}

async function carregarTransacoes() {
    try {
        const res = await fetch(`${API.pix}/transacoes`);
        if (res.ok) {
            state.transacoes = await res.json();
            renderTransacoes();
        }
    } catch (err) {
        console.error('Erro ao carregar transações:', err);
    }
}

async function carregarNotificacoes() {
    try {
        const res = await fetch(API.notificacoes);
        if (res.ok) {
            state.notificacoes = await res.json();
            renderNotificacoes();
        }
    } catch (err) {
        console.error('Erro ao carregar notificações:', err);
    }
}

// Render Functions
function setContaAtiva(conta) {
    state.contaAtiva = conta;
    const select = document.getElementById('select-conta-ativa');
    if (select) select.value = conta.id;
    atualizarExibicaoSaldo();
    carregarLimiteDiario(conta.id);
}

async function carregarLimiteDiario(contaId) {
    try {
        const res = await fetch(`${API.contas}/${contaId}/limite-diario`);
        if (!res.ok) return;
        const data = await res.json();
        if (!state.contaAtiva || state.contaAtiva.id !== contaId) return;
        state.contaAtiva.limiteDiario = data.limiteDiario;
        const conta = state.contas.find(c => c.id === contaId);
        if (conta) conta.limiteDiario = data.limiteDiario;
        atualizarExibicaoSaldo();
    } catch (err) {
        console.error('Erro ao carregar limite diário:', err);
    }
}

function atualizarExibicaoSaldo() {
    const labelSaldo = document.getElementById('label-saldo-ativo');
    const labelStatus = document.getElementById('label-conta-status');

    const labelLimite = document.getElementById('label-limite-diario');
    const inputLimite = document.getElementById('input-limite-diario');
    if (state.contaAtiva) {
        const limite = state.contaAtiva.limiteDiario ?? 2500;
        labelSaldo.textContent = `R$ ${formatarDinheiro(state.contaAtiva.saldo)}`;
        if (labelLimite) labelLimite.textContent = `R$ ${formatarDinheiro(limite)}`;
        if (inputLimite && document.activeElement !== inputLimite) inputLimite.value = limite;
        labelStatus.textContent = state.contaAtiva.status || 'ATIVA';
        labelStatus.className = `status-pill status-${(state.contaAtiva.status || 'ATIVA').toLowerCase()}`;
    } else {
        labelSaldo.textContent = 'R$ 0,00';
        if (labelLimite) labelLimite.textContent = 'R$ 0,00';
        labelStatus.textContent = 'NENHUMA';
    }
}

function preencherSelectContas() {
    const select = document.getElementById('select-conta-ativa');
    select.innerHTML = '';

    if (state.contas.length === 0) {
        select.innerHTML = '<option value="">Nenhuma conta cadastrada</option>';
        return;
    }

    state.contas.forEach(c => {
        const opt = document.createElement('option');
        opt.value = c.id;
        opt.textContent = `Conta: ${c.numero} (Ag: ${c.agencia}) - R$ ${formatarDinheiro(c.saldo)}`;
        select.appendChild(opt);
    });

    if (!state.contaAtiva && state.contas.length > 0) {
        setContaAtiva(state.contas[0]);
    } else if (state.contaAtiva) {
        const atualizada = state.contas.find(c => c.id === state.contaAtiva.id);
        if (atualizada) setContaAtiva(atualizada);
    }
}

function preencherSelectsUsuarios() {
    const selectConta = document.getElementById('select-conta-usuario');
    const selectRelatorio = document.getElementById('select-relatorio-usuario');

    const options = state.usuarios.map(u => 
        `<option value="${u.id}">${u.nome} (Doc: ${u.documento})</option>`
    ).join('');

    selectConta.innerHTML = '<option value="">Selecione um Usuário...</option>' + options;
    selectRelatorio.innerHTML = '<option value="">Selecione um Usuário...</option>' + options;
}

function renderTransacoes() {
    const tbody = document.getElementById('tbody-transacoes');
    let lista = state.transacoes;

    if (state.filtroStatus !== 'TODAS') {
        lista = lista.filter(t => t.status === state.filtroStatus);
    }

    if (lista.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted">Nenhuma transação encontrada.</td></tr>';
        return;
    }

    tbody.innerHTML = lista.map(t => {
        const statusClass = `status-${(t.status || '').toLowerCase()}`;
        const dataFormatada = t.dataHora ? formatarData(t.dataHora) : 'N/D';
        const origemNum = t.origem ? t.origem.numero : 'N/D';
        const destinoNum = t.destino ? t.destino.numero : 'N/D';

        let acoesHtml = '-';
        if (t.status === 'PENDENTE') {
            acoesHtml = `
                <div class="btn-group-row" style="justify-content: flex-end;">
                    <button class="btn btn-sm btn-primary" onclick="executarTransacao('${t.id}')" title="Confirmar e Transferir Saldo">Executar</button>
                    <button class="btn btn-sm btn-danger" onclick="cancelarTransacao('${t.id}')" title="Cancelar Transação">Cancelar</button>
                </div>
            `;
        }

        return `
            <tr>
                <td><code style="color: #06B6D4;">${t.id ? t.id.substring(0, 8) : ''}...</code></td>
                <td>${dataFormatada}</td>
                <td>Conta ${origemNum}</td>
                <td>Conta ${destinoNum}</td>
                <td><strong style="color: #10B981;">R$ ${formatarDinheiro(t.valor)}</strong></td>
                <td><span class="status-badge ${statusClass}">${t.status}</span></td>
                <td class="text-right">${acoesHtml}</td>
            </tr>
        `;
    }).join('');
}

function renderContas() {
    const tbody = document.getElementById('tbody-contas');
    if (state.contas.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted">Nenhuma conta cadastrada.</td></tr>';
        return;
    }

    tbody.innerHTML = state.contas.map(c => {
        const statusClass = `status-${(c.status || 'ATIVA').toLowerCase()}`;
        return `
            <tr>
                <td><code>${c.id.substring(0, 8)}...</code></td>
                <td>${c.agencia}</td>
                <td><strong>${c.numero}</strong></td>
                <td>${c.chavePix || '<span class="text-muted">Nenhuma</span>'}</td>
                <td><strong style="color: #10B981;">R$ ${formatarDinheiro(c.saldo)}</strong></td>
                <td><span class="status-badge ${statusClass}">${c.status || 'ATIVA'}</span></td>
                <td class="text-right">
                    <div class="btn-group-row" style="justify-content: flex-end;">
                        <button class="btn btn-sm btn-secondary" onclick="selecionarComoAtiva('${c.id}')">Selecionar</button>
                        <button class="btn btn-sm btn-danger" onclick="removerConta('${c.id}')">Remover</button>
                    </div>
                </td>
            </tr>
        `;
    }).join('');
}

function renderUsuarios() {
    const tbody = document.getElementById('tbody-usuarios');
    if (state.usuarios.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted">Nenhum usuário cadastrado.</td></tr>';
        return;
    }

    tbody.innerHTML = state.usuarios.map(u => `
        <tr>
            <td><strong>${u.nome}</strong></td>
            <td>${u.documento}</td>
            <td>${u.email}</td>
            <td>${u.telefone || '-'}</td>
            <td><code>${u.id.substring(0, 8)}...</code></td>
            <td class="text-right">
                <div class="btn-group-row" style="justify-content: flex-end;">
                    <button class="btn btn-sm btn-secondary" onclick="iniciarEdicaoUsuario('${u.id}')">Editar</button>
                    <button class="btn btn-sm btn-danger" onclick="removerUsuario('${u.id}')">Excluir</button>
                </div>
            </td>
        </tr>
    `).join('');
}

function renderNotificacoes() {
    const container = document.getElementById('lista-notificacoes');
    const badgeCount = document.getElementById('badge-notif-count');
    badgeCount.textContent = state.notificacoes.length;

    if (state.notificacoes.length === 0) {
        container.innerHTML = '<div class="empty-state text-muted">Nenhuma notificação registrada.</div>';
        return;
    }

    container.innerHTML = state.notificacoes.slice().reverse().map(n => `
        <div class="notif-item">
            <div>
                <strong>${n.mensagem}</strong>
            </div>
            <span class="notif-time">${n.dataHora ? formatarData(n.dataHora) : 'Agora'}</span>
        </div>
    `).join('');
}

// Global Actions attached to window
window.executarTransacao = async function(id) {
    try {
        const res = await fetch(`${API.pix}/transacoes/${id}/executar`, { method: 'POST' });
        const data = await res.json();
        if (res.ok && data.sucesso) {
            showToast('Transação Pix executada com sucesso!', 'success');
            await carregarContas();
            await carregarTransacoes();
            await carregarNotificacoes();
        } else {
            showToast(data.erro || 'Falha ao executar transação', 'error');
        }
    } catch (err) {
        showToast('Erro ao executar transação.', 'error');
    }
};

window.cancelarTransacao = async function(id) {
    try {
        const res = await fetch(`${API.pix}/transacoes/${id}/cancelar`, { method: 'POST' });
        const data = await res.json();
        if (res.ok && data.sucesso) {
            showToast('Transação Pix cancelada com sucesso!', 'info');
            await carregarTransacoes();
        } else {
            showToast(data.erro || 'Falha ao cancelar transação', 'error');
        }
    } catch (err) {
        showToast('Erro ao cancelar transação.', 'error');
    }
};

window.selecionarComoAtiva = function(id) {
    const c = state.contas.find(item => item.id === id);
    if (c) {
        setContaAtiva(c);
        showToast(`Conta ${c.numero} definida como ativa!`, 'info');
    }
};

window.removerConta = async function(id) {
    if (confirm('Deseja realmente remover esta conta bancária?')) {
        try {
            const res = await fetch(`${API.contas}/${id}`, { method: 'DELETE' });
            const data = await res.json();
            if (res.ok && data.sucesso) {
                showToast('Conta removida com sucesso!', 'success');
                await carregarContas();
            } else {
                showToast(data.erro || 'Não foi possível remover a conta (verifique se possui saldo)', 'error');
            }
        } catch (err) {
            showToast('Erro ao remover conta.', 'error');
        }
    }
};

window.iniciarEdicaoUsuario = function(id) {
    const u = state.usuarios.find(item => item.id === id);
    if (!u) return;

    document.getElementById('input-usuario-id-edicao').value = u.id;
    document.getElementById('input-usuario-nome').value = u.nome;
    document.getElementById('input-usuario-documento').value = u.documento;
    document.getElementById('input-usuario-email').value = u.email;
    document.getElementById('input-usuario-telefone').value = u.telefone || '';

    document.getElementById('titulo-form-usuario').textContent = 'Editar Dados do Usuário';
    document.getElementById('btn-salvar-usuario').textContent = 'Atualizar Usuário';
    document.getElementById('btn-cancelar-edicao-usuario').classList.remove('hidden');

    document.getElementById('nav-usuarios').click();
};

function cancelarEdicaoUsuario() {
    document.getElementById('form-cadastrar-usuario').reset();
    document.getElementById('input-usuario-id-edicao').value = '';
    document.getElementById('titulo-form-usuario').textContent = 'Cadastrar Novo Usuário';
    document.getElementById('btn-salvar-usuario').textContent = 'Cadastrar Usuário';
    document.getElementById('btn-cancelar-edicao-usuario').classList.add('hidden');
}

window.removerUsuario = async function(id) {
    if (confirm('Deseja realmente excluir este usuário?')) {
        try {
            const res = await fetch(`${API.usuarios}/${id}`, { method: 'DELETE' });
            const data = await res.json();
            if (res.ok && data.sucesso) {
                showToast('Usuário removido com sucesso!', 'success');
                await carregarUsuarios();
            } else {
                showToast(data.erro || 'Erro ao remover usuário', 'error');
            }
        } catch (err) {
            showToast('Erro ao remover usuário.', 'error');
        }
    }
};

// UI Helper: Toasts
function showToast(mensagem, tipo = 'info') {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast toast-${tipo}`;

    let icon = 'ℹ️';
    if (tipo === 'success') icon = '✅';
    if (tipo === 'error') icon = '⚠️';

    toast.innerHTML = `<span>${icon}</span><span>${mensagem}</span>`;
    container.appendChild(toast);

    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateX(60px)';
        toast.style.transition = 'all 0.3s ease';
        setTimeout(() => toast.remove(), 300);
    }, 4000);
}

// Helpers
function formatarDinheiro(val) {
    return Number(val || 0).toLocaleString('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function formatarData(isoStr) {
    try {
        const d = new Date(isoStr);
        return d.toLocaleDateString('pt-BR') + ' ' + d.toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' });
    } catch {
        return isoStr;
    }
}
