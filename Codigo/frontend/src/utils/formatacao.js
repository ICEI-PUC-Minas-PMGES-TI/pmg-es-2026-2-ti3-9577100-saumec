// Formatação no padrão brasileiro (RNF13): R$ 1.234,56 e dd/mm/aaaa.

const moeda = new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL',
});

export function formatarMoeda(valor) {
    if (valor === null || valor === undefined || valor === '' || Number.isNaN(Number(valor))) {
        return '—';
    }

    return moeda.format(Number(valor));
}

// Recebe "2026-10-07" (formato da API) e devolve "07/10/2026".
export function formatarData(data) {
    if (!data) return '—';

    const [ano, mes, dia] = String(data).slice(0, 10).split('-');

    return `${dia}/${mes}/${ano}`;
}

export function formatarQuantidade(valor) {
    return Number(valor || 0).toLocaleString('pt-BR');
}

// Data de hoje no formato aceito por <input type="date">.
export function hojeISO() {
    const agora = new Date();
    agora.setMinutes(agora.getMinutes() - agora.getTimezoneOffset());
    return agora.toISOString().slice(0, 10);
}

// Horas apontadas: "186,5 h" (RF36/RF41).
export function formatarHoras(valor, unidade = true) {
    const texto = Number(valor || 0).toLocaleString('pt-BR', { minimumFractionDigits: 1, maximumFractionDigits: 2 });
    return unidade ? `${texto} h` : texto;
}
