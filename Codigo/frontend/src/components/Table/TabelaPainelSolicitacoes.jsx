function TabelaPainelSolicitacoes({
    solicitacoes,
    abrirModal,
    abrirPaginaCotacao,
    abrirPaginaCompra,
    podeCotar,
    podeRegistrarCompra,
}) {
    function formatarData(data) {
        if (!data) return '-';

        const [ano, mes, dia] = data.split('-');

        return `${dia}/${mes}/${ano}`;
    }

    function obterClasseStatus(status) {
        const classes = {
            Pendente: 'pendente',
            'Em análise': 'em-analise',
            Cotado: 'cotado',
            'Aguardando aprovação': 'aguardando-aprovacao',
            Aprovado: 'aprovado',
            'Compra realizada': 'compra-realizada',
            Recebido: 'recebido',
            Entregue: 'entregue',
            Finalizado: 'finalizado',
        };

        return classes[status] || '';
    }

    function obterClassePrioridade(prioridade) {
        if (!prioridade) return '';

        return prioridade
            .toLowerCase()
            .replace('é', 'e');
    }

    return (
        <div className="table-container">

            <table>

                <thead>
                    <tr>
                        <th>Nº</th>
                        <th>Material</th>
                        <th>Solicitante</th>
                        <th>Projeto / Setor</th>
                        <th>Solicitada em</th>
                        <th>Necessária para</th>
                        <th>Prioridade</th>
                        <th>Status</th>
                        <th>Ações</th>
                    </tr>
                </thead>

                <tbody>

                    {solicitacoes.length === 0 ? (

                        <tr>
                            <td
                                colSpan="9"
                                className="sem-resultados"
                            >
                                Nenhuma solicitação encontrada.
                            </td>
                        </tr>

                    ) : (

                        solicitacoes.map((solicitacao) => (

                            <tr key={solicitacao.id}>

                                <td>
                                    #
                                    {String(
                                        solicitacao.id
                                    ).padStart(3, '0')}
                                </td>

                                <td>
                                    <strong>
                                        {solicitacao.material}
                                    </strong>
                                </td>

                                <td>
                                    {solicitacao.solicitante?.nome}
                                </td>

                                <td>
                                    {solicitacao.setorProjeto}
                                </td>

                                <td>
                                    {formatarData(
                                        solicitacao.dataSolicitacao
                                    )}
                                </td>

                                <td>
                                    {formatarData(
                                        solicitacao.dataNecessidade
                                    )}
                                </td>

                                <td>
                                    <span
                                        className={`prioridade ${obterClassePrioridade(
                                            solicitacao.prioridade
                                        )}`}
                                    >
                                        {
                                            solicitacao.prioridade
                                        }
                                    </span>
                                </td>

                                <td>
                                    <span
                                        className={`status ${obterClasseStatus(
                                            solicitacao.status
                                        )}`}
                                    >
                                        {
                                            solicitacao.status
                                        }
                                    </span>
                                </td>

                                <td>

                                    <div className="acoes">

                                        {/* Ver solicitação */}
                                        <button
                                            type="button"
                                            className="btn-view"
                                            onClick={() =>
                                                abrirModal(
                                                    solicitacao,
                                                    'visualizar'
                                                )
                                            }
                                        >
                                            Ver
                                        </button>

                                        {/* Abrir CotacaoPage */}
                                        {podeCotar && (
                                            <button
                                                type="button"
                                                className="btn-quote"
                                                onClick={() =>
                                                    abrirPaginaCotacao(
                                                        solicitacao
                                                    )
                                                }
                                                disabled={
                                                    solicitacao.status ===
                                                        'Finalizado' ||
                                                    solicitacao.status ===
                                                        'Recebido' ||
                                                    solicitacao.status ===
                                                        'Entregue'
                                                }
                                            >
                                                Cotar
                                            </button>
                                        )}

                                        {podeRegistrarCompra &&
                                            solicitacao.status === 'Aprovado' && (
                                                <button
                                                    type="button"
                                                    className="btn-purchase"
                                                    onClick={() =>
                                                        abrirPaginaCompra?.(
                                                            solicitacao
                                                        )
                                                    }
                                                >
                                                    Registrar Compra
                                                </button>
                                            )}

                                    </div>

                                </td>

                            </tr>

                        ))

                    )}

                </tbody>

            </table>

        </div>
    );
}

export default TabelaPainelSolicitacoes;