export const desfechosOrcamento = {
    EM_NEGOCIACAO: 'Em negociação',
    GANHO: 'Ganho',
    PERDIDO: 'Perdido',
};

export const numeroDoOrcamento = (id) => 'ORC-' + String(id).padStart(3, '0');
