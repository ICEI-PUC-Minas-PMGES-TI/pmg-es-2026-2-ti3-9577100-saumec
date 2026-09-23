function TabelaPainelSolicitacoes({
    solicitacoes,
    abrirModal,
    abrirPaginaCotacao,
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
            'Compra realizada': 'compra-realizada',
            Recebido: 'recebido',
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
                        <th>Data</th>
                        <th>Prioridade</th>
                        <th>Status</th>
                        <th>Ações</th>
                    </tr>
                </thead>

                <tbody>

                    {solicitacoes.length === 0 ? (

                        <tr>
                            <td
                                colSpan="8"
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
                                    {solicitacao.solicitante}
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
                                                    'Recebido'
                                            }
                                        >
                                            Cotar
                                        </button>

                                        <button
                                        type="button"
                                        className="btn-status"
                                        onClick={() =>
                                            abrirModal(
                                                solicitacao,
                                                'status'
                                            )
                                        }
                                        disabled={
                                            solicitacao.status ===
                                            'Finalizado'
                                        }
                                    >
                                        Status
                                    </button>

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