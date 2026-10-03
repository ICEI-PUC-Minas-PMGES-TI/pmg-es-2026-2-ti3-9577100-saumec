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

// Se a API não reconhecer mais o token (por exemplo, depois de reiniciar o
// backend), limpa o login salvo e recarrega, voltando para a tela de login.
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

export async function buscarSolicitacoes(filtros = {}) {
    const response = await api.get('/solicitacoes', {
        params: filtros,
    });
    return response.data;
}

export async function buscarSolicitacaoPorId(id) {
    const response = await api.get(`/solicitacoes/${id}`);
    return response.data;
}

export async function criarSolicitacao(dados) {
    const response = await api.post('/solicitacoes', dados);
    return response.data;
}

export async function atualizarSolicitacao(id, dados) {
    const response = await api.put(`/solicitacoes/${id}`, dados);
    return response.data;
}

export async function criarCotacao(idSolicitacao, dados) {
    const response = await api.post(
        `/solicitacoes/${idSolicitacao}/cotacoes`,
        dados
    );
    return response.data;
}

export async function buscarTodosGrupos() {
    const resposta = await api.get('/grupos');
    return resposta.data;
}

export async function buscarOrcamentosAprovados() {
    const response = await api.get('/compras/orcamentos-aprovados');
    return response.data;
}

export async function registrarCompra(dados) {
    const response = await api.post('/compras', dados);
    return response.data;
}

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

export async function logarUsuario(dadosLogin) {
    const resposta = await api.post('/usuarios/login', {
        email: dadosLogin.email,
        senha: dadosLogin.senha
    });
    return resposta.data;
}

// CORRIGIDO: Envia o objeto diretamente (com nome, email, senha e objeto grupo)
export async function cadastrarUsuario(dados) {
    const response = await api.post('/usuarios/cadastro', dados);
    return response.data;
}

export async function buscarUsuarioPorId(id) {
    const response = await api.get(`/usuarios/${id}`);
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

export async function alterarSenhaUsuario(id, senhaAtual, novaSenha) {
    const response = await api.put(`/usuarios/${id}/senha`, {
        senhaAtual,
        novaSenha,
    });
    return response.data;
}

export default api;