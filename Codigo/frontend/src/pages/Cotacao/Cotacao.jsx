function Cotacao() {
    return (
        //    <section className="quote-section">
        //     <div className="quote-section-title">
        //         Resumo do registro
        //     </div>

        //     <div className="quote-summary">

        //         <div className="quote-summary-item">
        //             <span>Solicitação</span>

        //             <strong>
        //                 #
        //                 {String(solicitacao.id).padStart(3, '0')}
        //             </strong>
        //         </div>

        //         <div className="quote-summary-item">
        //             <span>Material</span>

        //             <strong>
        //                 {solicitacao.material}
        //             </strong>
        //         </div>

        //         <div className="quote-summary-item">
        //             <span>Solicitante</span>

        //             <strong>
        //                 {solicitacao.solicitante}
        //             </strong>
        //         </div>

        //         <div className="quote-summary-item">
        //             <span>Projeto / Setor</span>

        //             <strong>
        //                 {solicitacao.setorProjeto}
        //             </strong>
        //         </div>

        //         <div className="quote-summary-item">
        //             <span>Data</span>

        //             <strong>
        //                 {solicitacao.dataSolicitacao}
        //             </strong>
        //         </div>

        //     </div>
        // </section>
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