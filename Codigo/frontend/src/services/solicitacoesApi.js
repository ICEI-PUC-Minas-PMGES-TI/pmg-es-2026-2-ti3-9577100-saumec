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

export async function atualizarStatusSolicitacao(idSolicitacao, status) {
    const response = await api.put(
        `/solicitacoes/${idSolicitacao}/status`,
        { status }
    );

    return response.data;
}

export default api;