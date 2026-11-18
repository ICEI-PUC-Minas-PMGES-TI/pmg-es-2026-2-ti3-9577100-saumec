import { STATUS, aceitaCotacao, classeDoStatus } from '../../data/statusSolicitacao';
import { formatarData } from '../../utils/formatacao';

function TabelaPainelSolicitacoes({
    solicitacoes,
    alertasSaldo = {},
    abrirDetalhes,
    abrirPaginaCotacao,
    abrirPaginaCompra,
    podeCotar,
    podeRegistrarCompra,
}) {
    function obterClassePrioridade(prioridade) {
        if (!prioridade) return '';

        return prioridade
            .toLowerCase()
            .replace('é', 'e');
    }

    return (
        <div className="tela-tabela" role="region" aria-label="Solicitações" tabIndex={0}>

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
                            <td colSpan="9" className="sem-resultados">
                                Nenhuma solicitação encontrada.
                            </td>
                        </tr>

                    ) : (

                        solicitacoes.map((solicitacao) => (

                            <tr key={solicitacao.id}>

                                <td>
                                    #{String(solicitacao.id).padStart(3, '0')}
                                </td>

                                <td>
                                    <strong>{solicitacao.material}</strong>

                                    {alertasSaldo[solicitacao.id] && (
                                        <div
                                            className="alerta-saldo"
                                            title={alertasSaldo[solicitacao.id].saldoSuficiente
                                                ? 'O saldo em estoque cobre a quantidade pedida. Verifique antes de cotar.'
                                                : 'Há saldo em estoque, mas menor que a quantidade pedida.'}
                                        >
                                            ⚠ Saldo: {alertasSaldo[solicitacao.id].saldo}{' '}
                                            {alertasSaldo[solicitacao.id].unidade}
                                        </div>
                                    )}
                                </td>

                                <td>{solicitacao.solicitante?.nome}</td>

                                <td>{solicitacao.setorProjeto}</td>

                                <td>{formatarData(solicitacao.dataSolicitacao)}</td>

                                <td>{formatarData(solicitacao.dataNecessidade)}</td>

                                <td>
                                    <span className={`prioridade ${obterClassePrioridade(solicitacao.prioridade)}`}>
                                        {solicitacao.prioridade}
                                    </span>
                                </td>

                                <td>
                                    <span className={`status ${classeDoStatus[solicitacao.status] || ''}`}>
                                        {solicitacao.status}
                                    </span>
                                </td>

                                <td>

                                    <div className="acoes">

                                        <button
                                            type="button"
                                            className="btn-view"
                                            onClick={() => abrirDetalhes(solicitacao)}
                                        >
                                            Ver
                                        </button>

                                        {/* Cotar só antes da aprovação (mesma regra da API). */}
                                        {podeCotar && (
                                            <button
                                                type="button"
                                                className="btn-quote"
                                                onClick={() => abrirPaginaCotacao(solicitacao)}
                                                disabled={!aceitaCotacao(solicitacao.status)}
                                                title={aceitaCotacao(solicitacao.status)
                                                    ? 'Registrar ou aprovar cotações'
                                                    : 'A solicitação já passou da etapa de cotação'}
                                            >
                                                Cotar
                                            </button>
                                        )}

                                        {podeRegistrarCompra &&
                                            solicitacao.status === STATUS.APROVADO && (
                                                <button
                                                    type="button"
                                                    className="btn-purchase"
                                                    onClick={() => abrirPaginaCompra(solicitacao)}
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
