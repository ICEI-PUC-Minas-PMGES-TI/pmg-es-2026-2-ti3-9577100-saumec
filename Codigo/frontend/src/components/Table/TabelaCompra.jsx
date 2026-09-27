function TabelaCompra({
    orcamentos,
    orcamentoSelecionado,
    selecionarOrcamento,
}) {
    function formatarData(data) {
        if (!data) return '-';

        const [ano, mes, dia] = data.split('-');

        return `${dia}/${mes}/${ano}`;
    }

    return (
        <section className="quote-section">
            <div className="quote-section-title">
                Orçamentos aprovados aguardando compra
            </div>

            <div className="quote-table-container">
                <table className="quote-table">
                    <thead>
                        <tr>
                            <th className="selection-column">Sel.</th>
                            <th>Orçamento</th>
                            <th>Solicitação</th>
                            <th>Material</th>
                            <th>Fornecedor</th>
                            <th>Valor aprovado</th>
                            <th>Prazo</th>
                            <th>Aprovado em</th>
                        </tr>
                    </thead>

                    <tbody>
                        {orcamentos.length === 0 ? (
                            <tr>
                                <td colSpan="8">
                                    Nenhum orçamento aprovado aguardando compra.
                                </td>
                            </tr>
                        ) : (
                            orcamentos.map((orcamento) => (
                                <tr key={orcamento.id}>
                                    <td className="selection-column">
                                        <input
                                            type="radio"
                                            name="orcamento"
                                            checked={
                                                orcamentoSelecionado?.id ===
                                                orcamento.id
                                            }
                                            onChange={() =>
                                                selecionarOrcamento(orcamento)
                                            }
                                        />
                                    </td>

                                    <td>
                                        ORC-{String(orcamento.id).padStart(3, '0')}
                                    </td>
                                    <td>
                                        #{String(orcamento.id).padStart(3, '0')}
                                    </td>
                                    <td>{orcamento.material}</td>
                                    <td>{orcamento.cotacao.fornecedor}</td>
                                    <td>
                                        R${' '}
                                        {(
                                            orcamento.cotacao.valor *
                                            orcamento.quantidade
                                        ).toFixed(2)}
                                    </td>
                                    <td>{orcamento.cotacao.prazoEntrega} dias</td>
                                    <td>
                                        {formatarData(
                                            orcamento.cotacao.dataAprovacao
                                        )}
                                    </td>
                                </tr>
                            ))
                        )}
                    </tbody>
                </table>
            </div>
        </section>
    );
}

export default TabelaCompra;
