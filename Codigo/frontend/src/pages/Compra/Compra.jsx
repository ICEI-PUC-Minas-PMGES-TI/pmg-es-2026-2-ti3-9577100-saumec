function Compra({ orcamento }) {
    const numero = String(orcamento.id).padStart(3, '0');

    return (
        <section className="quote-section">
            <div className="quote-section-title">
                Orçamento ORC-{numero} - dados aprovados (somente leitura)
            </div>

            <div className="quote-summary compra-resumo">
                <div className="quote-summary-item">
                    <span>Solicitação</span>
                    <strong>
                        #{numero} · {orcamento.solicitante}
                    </strong>
                </div>

                <div className="quote-summary-item">
                    <span>Material</span>
                    <strong>{orcamento.material}</strong>
                </div>

                <div className="quote-summary-item">
                    <span>Quantidade</span>
                    <strong>
                        {orcamento.quantidade} {orcamento.unidade}
                    </strong>
                </div>

                <div className="quote-summary-item">
                    <span>Projeto / OS</span>
                    <strong>{orcamento.setorProjeto}</strong>
                </div>

                <div className="quote-summary-item">
                    <span>Fornecedor</span>
                    <strong>{orcamento.cotacao.fornecedor}</strong>
                </div>

                <div className="quote-summary-item">
                    <span>Valor unitário</span>
                    <strong>R$ {orcamento.cotacao.valor.toFixed(2)}</strong>
                </div>

                <div className="quote-summary-item">
                    <span>Pagamento</span>
                    <strong>{orcamento.cotacao.condicaoPagamento || '-'}</strong>
                </div>

                <div className="quote-summary-item">
                    <span>Prazo cotado</span>
                    <strong>{orcamento.cotacao.prazoEntrega} dias</strong>
                </div>
            </div>
        </section>
    );
}

export default Compra;
