// Lista única dos status da solicitação. Os textos são os mesmos gravados
// pela API (StatusSolicitacao.java); use sempre estas constantes.
export const STATUS = {
    PENDENTE: 'Pendente',
    EM_ANALISE: 'Em análise',
    COTADO: 'Cotado',
    AGUARDANDO_APROVACAO: 'Aguardando aprovação',
    APROVADO: 'Aprovado',
    COMPRA_REALIZADA: 'Compra realizada',
    RECEBIDO: 'Recebido',
    ENTREGUE: 'Entregue',
    FINALIZADO: 'Finalizado',
    CANCELADO: 'Cancelado',
};

// Ordem em que aparecem no filtro do painel.
export const listaStatus = [
    STATUS.PENDENTE,
    STATUS.EM_ANALISE,
    STATUS.COTADO,
    STATUS.AGUARDANDO_APROVACAO,
    STATUS.APROVADO,
    STATUS.COMPRA_REALIZADA,
    STATUS.ENTREGUE,
    STATUS.RECEBIDO,
    STATUS.FINALIZADO,
    STATUS.CANCELADO,
];

// Classe CSS de cada status (painelSolicitacoes.css).
export const classeDoStatus = {
    [STATUS.PENDENTE]: 'pendente',
    [STATUS.EM_ANALISE]: 'em-analise',
    [STATUS.COTADO]: 'cotado',
    [STATUS.AGUARDANDO_APROVACAO]: 'aguardando-aprovacao',
    [STATUS.APROVADO]: 'aprovado',
    [STATUS.COMPRA_REALIZADA]: 'compra-realizada',
    [STATUS.RECEBIDO]: 'recebido',
    [STATUS.ENTREGUE]: 'entregue',
    [STATUS.FINALIZADO]: 'finalizado',
    [STATUS.CANCELADO]: 'finalizado',
};

// Mesma regra da API: só aceita cotação antes da aprovação.
const statusCotaveis = [
    STATUS.PENDENTE,
    STATUS.EM_ANALISE,
    STATUS.COTADO,
    STATUS.AGUARDANDO_APROVACAO,
];

export function aceitaCotacao(status) {
    return statusCotaveis.includes(status);
}
