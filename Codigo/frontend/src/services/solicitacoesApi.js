import axios from 'axios';

// Endereço da API Java.
const api = axios.create({
    baseURL: 'http://localhost:8080/api',

    timeout: 3000,
    headers: {
        'Content-Type': 'application/json',
    },
});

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

export async function logarUsuario(email, senha) {
    const response = await api.post('/usuarios/login', {
        email,
        senha,
    });

    return response.data;
}

export async function cadastrarUsuario(dados) {
    const response = await api.post('/usuarios/cadastro', {
        nome: dados.nomeCompleto,
        email: dados.email,
        senha: dados.senha,
        perfil: dados.perfil,
    });

    return response.data;
}

export async function buscarUsuarioPorId(id) {
    const response = await api.get(`/usuarios/${id}`);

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