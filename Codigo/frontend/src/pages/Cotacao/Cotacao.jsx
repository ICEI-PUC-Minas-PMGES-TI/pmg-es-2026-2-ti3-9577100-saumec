function Cotacao() {
    return (
        <section className="quote-section">
            <div className="quote-section-title">
                Resumo do registro
            </div>

            <div className="quote-summary">
                <div className="quote-summary-item">
                    <span>Solicitação</span>
                    <strong>#023</strong>
                </div>

                <div className="quote-summary-item">
                    <span>Material</span>
                    <strong>Cabo elétrico</strong>
                </div>

                <div className="quote-summary-item">
                    <span>Solicitante</span>
                    <strong>João Silva</strong>
                </div>

                <div className="quote-summary-item">
                    <span>Projeto / Setor</span>
                    <strong>Reforma Galpão A</strong>
                </div>

                <div className="quote-summary-item">
                    <span>Data</span>
                    <strong>12/09/2026</strong>
                </div>
            </div>
        </section>
    );
}

export default Cotacao;