import axios from 'axios';
import { desfechosOrcamento } from '../data/desfechosOrcamento';

// ---------- Configuração da API ----------

const api = axios.create({
    baseURL: '/api',
    timeout: 3000,
    headers: {
        'Content-Type': 'application/json',
    },
});

// Envia o token do usuário logado em todas as chamadas.
api.interceptors.request.use((config) => {
    const token = localStorage.getItem('token');

    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
});

// Trata sessões expiradas ou tokens inválidos.
api.interceptors.response.use(
    (resposta) => resposta,
    (erro) => {
        const url = erro.config?.url;
        const ehLogin = url?.replace(/\/+$/, '') === '/usuarios/login';

        if (erro.response?.status === 401 && !ehLogin) {
            localStorage.removeItem('usuario');
            localStorage.removeItem('token');
            window.location.reload();
        }

        return Promise.reject(erro);
    }
);

// ---------- Chamados de garantia ----------

const rotaGarantia = '/chamados-garantia';

export async function buscarChamadosGarantia(signal) {
    return (await api.get(rotaGarantia, { signal })).data;
}

export async function buscarProjetosEntregues(signal) {
    return (await api.get(rotaGarantia + '/projetos-entregues', { signal })).data;
}

export async function abrirChamadoGarantia(dados) {
    return (await api.post(rotaGarantia, dados)).data;
}

export async function assumirChamadoGarantia(id) {
    return (await api.post(`${rotaGarantia}/${id}/assumir`)).data;
}

export async function encerrarChamadoGarantia(id, solucao) {
    return (await api.post(`${rotaGarantia}/${id}/encerrar`, { solucao })).data;
}

// ---------- Tratamento de erros ----------

export function semResposta(erro) {
    return !erro?.response;
}

export function mensagemDeErro(erro, padrao) {
    if (semResposta(erro)) {
        return 'Não foi possível conectar ao servidor. Verifique se o backend está ligado.';
    }

    return erro.response?.data?.erro || padrao;
}

// ---------- Solicitações ----------

export async function buscarAcompanhamentoProjetos(filtros = {}, signal) {
    const response = await api.get('/acompanhamento-projetos', { params: filtros, signal });
    return response.data;
}

// RF42 (T7): indicadores de compras do gestor.
export async function buscarIndicadoresCompras(filtros = {}) {
    const response = await api.get('/indicadores-compras', { params: filtros });
    return response.data;
}

export async function buscarSolicitacoes(filtros = {}) {
    const response = await api.get('/solicitacoes', {
        params: filtros,
    });

    return response.data;
}

export async function criarSolicitacao(dados) {
    const response = await api.post('/solicitacoes', dados);
    return response.data;
}

// RF12 e RF43 (T5): histórico de alterações, do Gestor e do Administrador.
export async function buscarHistorico(filtros = {}, signal) {
    const response = await api.get('/historico', { params: filtros, signal });
    return response.data;
}

// ---------- Cotações ----------

export async function buscarCotacoes(idSolicitacao) {
    const response = await api.get(
        `/solicitacoes/${idSolicitacao}/cotacoes`
    );

    return response.data;
}

export async function registrarCotacao(idSolicitacao, dados) {
    const response = await api.post(
        `/solicitacoes/${idSolicitacao}/cotacoes`,
        dados
    );

    return response.data;
}

export async function aprovarCotacao(idSolicitacao, idCotacao) {
    const response = await api.post(
        `/solicitacoes/${idSolicitacao}/cotacoes/${idCotacao}/aprovar`
    );

    return response.data;
}

// ---------- Compras ----------

export async function buscarOrcamentosAprovados() {
    const response = await api.get('/compras/orcamentos-aprovados');
    return response.data;
}

export async function registrarCompra(dados) {
    const response = await api.post('/compras', dados);
    return response.data;
}

// ---------- Fornecedores ----------

export async function buscarFornecedores() {
    const response = await api.get('/fornecedores');
    return response.data;
}

export async function cadastrarFornecedor(dados) {
    const response = await api.post('/fornecedores', dados);
    return response.data;
}

export async function atualizarFornecedor(id, dados) {
    const response = await api.put(`/fornecedores/${id}`, dados);
    return response.data;
}

export async function excluirFornecedor(id) {
    await api.delete(`/fornecedores/${id}`);
}

// ---------- Clientes ----------

export async function buscarClientes() {
    const response = await api.get('/clientes');
    return response.data;
}

export async function cadastrarCliente(dados) {
    const response = await api.post('/clientes', dados);
    return response.data;
}

export async function atualizarCliente(id, dados) {
    const response = await api.put(`/clientes/${id}`, dados);
    return response.data;
}

export async function excluirCliente(id) {
    await api.delete(`/clientes/${id}`);
}

// ---------- Orçamentos comerciais ----------

function normalizarOrcamento(orcamento) {
    const desfechoAnterior = orcamento.etapa === 'Orçamento' ? 'EM_NEGOCIACAO' : 'GANHO';
    const desfecho = Object.hasOwn(desfechosOrcamento, orcamento.desfecho)
        ? orcamento.desfecho
        : desfechoAnterior;

    return { ...orcamento, desfecho, motivoPerda: orcamento.motivoPerda ?? null };
}

function normalizarCartaoKanban(cartao) {
    const orcamento = normalizarOrcamento(cartao.orcamento);
    const faltaDesfecho = orcamento.etapa === 'Orçamento'
        && orcamento.desfecho === 'EM_NEGOCIACAO'
        && !cartao.pendencias.includes('Desfecho Ganho');
    const pendencias = faltaDesfecho
        ? [...cartao.pendencias, 'Desfecho Ganho']
        : cartao.pendencias;

    return { ...cartao, orcamento, pendencias };
}

export async function buscarOrcamentosComerciais() {
    const response = await api.get('/orcamentos');
    return response.data.map(normalizarOrcamento);
}

export async function cadastrarOrcamentoComercial(dados) {
    const response = await api.post('/orcamentos', dados);
    return normalizarOrcamento(response.data);
}

export async function salvarDesfechoOrcamento(id, dados) {
    const response = await api.put('/orcamentos/' + id + '/desfecho', dados);
    return normalizarOrcamento(response.data);
}

// ---------- Painel Kanban ----------

export async function salvarDesfechoKanban(id, dados) {
    const response = await api.put('/kanban/' + id + '/desfecho', dados);
    return normalizarCartaoKanban(response.data);
}

export async function buscarEtapasKanban() {
    const response = await api.get('/kanban/etapas');
    return response.data;
}

export async function buscarKanban() {
    const response = await api.get('/kanban');
    return response.data.map(normalizarCartaoKanban);
}

export async function buscarHistoricoKanban(id) {
    const response = await api.get(`/kanban/${id}/historico`);
    return response.data;
}

export async function salvarDadosKanban(id, dados) {
    const response = await api.put(`/kanban/${id}/dados`, dados);
    return normalizarCartaoKanban(response.data);
}

export async function avancarCardKanban(id) {
    const response = await api.post(`/kanban/${id}/avancar`);
    return normalizarCartaoKanban(response.data);
}

// ---------- Catálogo de materiais ----------

export async function buscarMateriaisCatalogo() {
    const response = await api.get('/materiais');
    return response.data;
}

export async function cadastrarMaterialCatalogo(dados) {
    const response = await api.post('/materiais', dados);
    return response.data;
}

export async function atualizarMaterialCatalogo(id, dados) {
    const response = await api.put(`/materiais/${id}`, dados);
    return response.data;
}

export async function excluirMaterialCatalogo(id) {
    await api.delete(`/materiais/${id}`);
}

// ---------- Estoque e recebimento ----------

export async function buscarEstoque(parametros = {}) {
    const response = await api.get('/estoque', {
        params: parametros,
    });

    return response.data;
}

export async function buscarSaldoEstoque(materialId) {
    const response = await api.get(`/estoque/${materialId}/saldo`);
    return response.data;
}

export async function registrarBaixaMaterial(dados) {
    const response = await api.post('/estoque/baixas', dados);
    return response.data;
}

// RF30 (T4): solicitações antes da compra cujo material já tem saldo.
export async function buscarAlertasSaldo() {
    const response = await api.get('/estoque/alertas-saldo');
    return response.data;
}

export async function buscarComprasPendentesRecebimento() {
    const response = await api.get('/recebimentos/pendentes');
    return response.data;
}

export async function confirmarRecebimento(idCompra, dados) {
    const response = await api.post(
        `/recebimentos/${idCompra}/confirmar`,
        dados
    );

    return response.data;
}

export async function buscarDivergenciasRecebimento(idCompra) {
    const response = await api.get(`/recebimentos/${idCompra}/divergencias`);
    return response.data;
}

export async function buscarSobras() {
    const response = await api.get('/sobras');
    return response.data;
}

export async function registrarSobra(dados) {
    const response = await api.post('/sobras', dados);
    return response.data;
}

export async function devolverSobra(id) {
    const response = await api.post(`/sobras/${id}/devolver`);
    return response.data;
}

// ---------- Usuários ----------

export async function logarUsuario(dadosLogin) {
    const response = await api.post('/usuarios/login', {
        email: dadosLogin.email,
        senha: dadosLogin.senha,
    });

    return response.data;
}

export async function sairDoSistema() {
    await api.post('/usuarios/logout');
}

export async function cadastrarUsuario(dados) {
    const response = await api.post('/usuarios/cadastro', dados);
    return response.data;
}

export async function buscarTodosUsuarios() {
    const response = await api.get('/usuarios');
    return response.data;
}

export async function atualizarUsuario(id, dadosUsuario) {
    const response = await api.put(`/usuarios/${id}`, dadosUsuario);
    return response.data;
}

export async function alterarSenhaUsuario(
    id,
    senhaAtual,
    novaSenha
) {
    const response = await api.put(`/usuarios/${id}/senha`, {
        senhaAtual,
        novaSenha,
    });

    return response.data;
}

// ---------- Grupos ----------

export async function buscarTodosGrupos() {
    const response = await api.get('/grupos');
    return response.data;
}

export async function cadastrarGrupo(dados) {
    const response = await api.post('/grupos', dados);
    return response.data;
}

export async function atualizarGrupo(id, dados) {
    const response = await api.put(`/grupos/${id}`, dados);
    return response.data;
}

export async function excluirGrupo(id) {
    await api.delete(`/grupos/${id}`);
}
// ---------- Projetos e ordens de serviço ----------

export async function buscarProjetosOs() {
    const response = await api.get('/projetos-os');
    return response.data;
}

export async function cadastrarProjetoOs(dados) {
    const response = await api.post('/projetos-os', dados);
    return response.data;
}

export async function atualizarProjetoOs(id, dados) {
    const response = await api.put(`/projetos-os/${id}`, dados);
    return response.data;
}

// ---------- Prazos internos ----------

export async function buscarPrazosInternos(projetoId) {
    const response = await api.get(
        `/projetos-os/${projetoId}/prazos`
    );

    return response.data;
}

export async function salvarPrazosInternos(projetoId, dados) {
    const response = await api.put(
        `/projetos-os/${projetoId}/prazos`,
        dados
    );

    return response.data;
}

// RF35 (T2): lançamentos pessoais de mão de obra por Projeto/OS.
export async function buscarApontamentosHoras() {
    const response = await api.get('/apontamentos-horas');
    return response.data;
}

export async function criarApontamentoHoras(dados) {
    const response = await api.post('/apontamentos-horas', dados);
    return response.data;
}

export default api;

// RF19 (T1): lista de materiais previstos para um Projeto/OS.
export async function buscarMateriaisPrevistosProjeto(projetoId) {
    const response = await api.get(`/projetos-os/${projetoId}/materiais`);
    return response.data;
}

export async function adicionarMaterialPrevistoProjeto(projetoId, dados) {
    const response = await api.post(`/projetos-os/${projetoId}/materiais`, dados);
    return response.data;
}

export async function excluirMaterialPrevistoProjeto(projetoId, itemId) {
    await api.delete(`/projetos-os/${projetoId}/materiais/${itemId}`);
}

// RF36 (T3): consumo de materiais e horas de um Projeto/OS.
export async function buscarConsumoProjeto(projetoOsId) {
    const response = await api.get(`/consumo-projetos/${projetoOsId}`);
    return response.data;
}

// RF41 (T4): comparativo entre valor vendido, custo dos materiais e horas.
export async function buscarComparativoProjetos(busca = '') {
    const response = await api.get('/comparativo-projetos', { params: busca ? { busca } : {} });
    return response.data;
}

export async function buscarSolicitacaoPorId(id) {
    const response = await api.get(`/solicitacoes/${id}`);
    return response.data;
}

// RF23 (T7): notificações de novas solicitações para o comprador.
export async function buscarNotificacoes() {
    const response = await api.get('/notificacoes');
    return response.data;
}

export async function marcarNotificacaoComoLida(id) {
    const response = await api.put(`/notificacoes/${id}/lida`);
    return response.data;
}

export async function marcarTodasNotificacoesComoLidas() {
    const response = await api.put('/notificacoes/lidas');
    return response.data;
}
