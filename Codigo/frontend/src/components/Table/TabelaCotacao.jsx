import { useState } from "react";

function CotacaoTable() {
    const [selectedQuote, setSelectedQuote] = useState(null);

    const cotacoes = [
        {
            id: 1,
            fornecedor: "Fornecedor A",
            produto: "Cabo elétrico 10mm",
            quantidade: 10,
            valorUnitario: "R$ 18,50",
            valorTotal: "R$ 185,00",
            prazo: "5 dias",
            pagamento: "À vista",
            observacao: "Entrega inclusa",
        },
        {
            id: 2,
            fornecedor: "Fornecedor B",
            produto: "Cabo elétrico 10mm",
            quantidade: 10,
            valorUnitario: "R$ 17,90",
            valorTotal: "R$ 179,00",
            prazo: "7 dias",
            pagamento: "28 dias",
            observacao: "Frete separado",
        },
        {
            id: 3,
            fornecedor: "Fornecedor C",
            produto: "Cabo elétrico 10mm",
            quantidade: 10,
            valorUnitario: "R$ 19,20",
            valorTotal: "R$ 192,00",
            prazo: "3 dias",
            pagamento: "À vista",
            observacao: "Entrega inclusa",
        },
    ];

    return (
        <section className="quote-section">
            <div className="quote-section-title">
                Cotações registradas
            </div>

            <div className="quote-table-container">
                <table className="quote-table">
                    <thead>
                        <tr>
                            <th className="selection-column">Sel.</th>
                            <th>Fornecedor</th>
                            <th>Produto</th>
                            <th>Qtd.</th>
                            <th>Valor unit.</th>
                            <th>Valor total</th>
                            <th>Prazo</th>
                            <th>Pagamento</th>
                            <th>Observação</th>
                            <th>Ação</th>
                        </tr>
                    </thead>

                    <tbody>
                        {cotacoes.map((cotacao) => (
                            <tr key={cotacao.id}>
                                <td className="selection-column">
                                    <input
                                        type="radio"
                                        name="cotacao"
                                        checked={selectedQuote === cotacao.id}
                                        onChange={() =>
                                            setSelectedQuote(cotacao.id)
                                        }
                                    />
                                </td>

                                <td>{cotacao.fornecedor}</td>
                                <td>{cotacao.produto}</td>
                                <td>{cotacao.quantidade}</td>
                                <td>{cotacao.valorUnitario}</td>
                                <td>{cotacao.valorTotal}</td>
                                <td>{cotacao.prazo}</td>
                                <td>{cotacao.pagamento}</td>
                                <td>{cotacao.observacao}</td>

                                <td>
                                    <button
                                        type="button"
                                        className="quote-button quote-button-small"
                                    >
                                        Editar
                                    </button>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>

            {selectedQuote && (
                <div className="selected-quote">
                    Cotação selecionada:{" "}
                    <strong>
                        #{String(selectedQuote).padStart(2, "0")}
                    </strong>
                </div>
            )}
        </section>
    );
}

export default CotacaoTable;