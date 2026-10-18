import axios from 'axios';

// Endereço da API Java.
const api = axios.create({
    baseURL: '/api',
    timeout: 3000,
    headers: {
        'Content-Type': 'application/json',
    },
});

// Manda o token do usuário logado em toda chamada. Sem ele a API responde 401.
api.interceptors.request.use((config) => {
    const token = localStorage.getItem('token');

    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
});

// Se a API não reconhecer mais o token (sessão expirada ou backend reiniciado),
// limpa o login salvo e recarrega, voltando para a tela de login.
api.interceptors.response.use(
    (resposta) => resposta,
    (erro) => {
        const ehLogin = erro.config?.url === '/usuarios/login';

        if (erro.response?.status === 401 && !ehLogin) {
            localStorage.removeItem('usuario');
            localStorage.removeItem('token');
            window.location.reload();
        }

        return Promise.reject(erro);
    }
);

// true quando a API nem respondeu (desligada ou sem rede). Só nesse caso as
// telas podem usar dados de exemplo; erro de validação ou de permissão
// sempre vira mensagem.
export function semResposta(erro) {
    return !erro?.response;
}

// Mensagem para mostrar ao usuário: a da API, quando houver.
export function mensagemDeErro(erro, padrao) {
    if (semResposta(erro)) {
        return 'Não foi possível conectar ao servidor. Verifique se o backend está ligado.';
    }

    return erro.response?.data?.erro || padrao;
}

// ---------- Solicitações ----------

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

// ---------- Cotações ----------

export async function buscarCotacoes(idSolicitacao) {
    const response = await api.get(`/solicitacoes/${idSolicitacao}/cotacoes`);
    return response.data;
}

export async function registrarCotacao(idSolicitacao, dados) {
    const response = await api.post(`/solicitacoes/${idSolicitacao}/cotacoes`, dados);
    return response.data;
}

// Devolve a solicitação já com a cotação aprovada e o status "Aprovado".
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

// ---------- Painel Kanban ----------

export async function buscarEtapasKanban() {
    return (await api.get('/kanban/etapas')).data;
}

// Cada card vem como { orcamento, pendencias, proximaEtapa }.
export async function buscarKanban() {
    return (await api.get('/kanban')).data;
}

export async function buscarHistoricoKanban(id) {
    return (await api.get(`/kanban/${id}/historico`)).data;
}

export async function salvarDadosKanban(id, dados) {
    return (await api.put(`/kanban/${id}/dados`, dados)).data;
}

export async function avancarCardKanban(id) {
    return (await api.post(`/kanban/${id}/avancar`)).data;
}

// ---------- Catálogo de materiais ----------

export async function buscarMateriaisCatalogo() {
    const response = await api.get('/materiais');
    return response.data;
}

export async function buscarOrcamentosComerciais() {
    const response = await api.get('/orcamentos');
    return response.data;
}

export async function cadastrarOrcamentoComercial(dados) {
    const response = await api.post('/orcamentos', dados);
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

// Devolve só uma página: { itens, total, pagina, totalPaginas }.
export async function buscarEstoque(parametros) {
    const response = await api.get('/estoque', {
        params: parametros,
    });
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

// ---------- Usuários e grupos ----------

export async function logarUsuario(dadosLogin) {
    const resposta = await api.post('/usuarios/login', {
        email: dadosLogin.email,
        senha: dadosLogin.senha
    });
    return resposta.data;
}

export async function sairDoSistema() {
    await api.post('/usuarios/logout');
}

// Só o Administrador cadastra usuários (envia nome, email, senha e grupo).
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

// Troca a senha do próprio usuário logado.
export async function alterarSenhaUsuario(id, senhaAtual, novaSenha) {
    const response = await api.put(`/usuarios/${id}/senha`, {
        senhaAtual,
        novaSenha,
    });
    return response.data;
}

export async function buscarTodosGrupos() {
    const resposta = await api.get('/grupos');
    return resposta.data;
}

// ---------- Projetos/OS e prazos internos ----------
export async function buscarProjetosOs() {
    return (await api.get('/projetos-os')).data;
}
export async function buscarPrazosInternos(projetoId) {
    return (await api.get(`/projetos-os/${projetoId}/prazos`)).data;
}
export async function salvarPrazosInternos(projetoId, dados) {
    return (await api.put(`/projetos-os/${projetoId}/prazos`, dados)).data;
}

export async function cadastrarProjetoOs(dados) {
    return (await api.post('/projetos-os', dados)).data;
}
export async function atualizarProjetoOs(id, dados) {
    return (await api.put(`/projetos-os/${id}`, dados)).data;
}

export default api;
