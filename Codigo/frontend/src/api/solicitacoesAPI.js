import axios from 'axios';

// Endereço futuro da API Java.
const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Buscar solicitações
export async function buscarSolicitacoes(filtros = {}) {
  const response = await api.get('/solicitacoes', {
    params: filtros,
  });

  return response.data;
}

// Buscar uma solicitação pelo ID
export async function buscarSolicitacaoPorId(id) {
  const response = await api.get(`/solicitacoes/${id}`);

  return response.data;
}

// Criar uma nova solicitação
export async function criarSolicitacao(dados) {
  const response = await api.post('/solicitacoes', dados);

  return response.data;
}

// Atualizar uma solicitação
export async function atualizarSolicitacao(id, dados) {
  const response = await api.put(`/solicitacoes/${id}`, dados);

  return response.data;
}

// Registrar uma cotação
export async function criarCotacao(idSolicitacao, dados) {
  const response = await api.post(
    `/solicitacoes/${idSolicitacao}/cotacoes`,
    dados
  );

  return response.data;
}

export default api;