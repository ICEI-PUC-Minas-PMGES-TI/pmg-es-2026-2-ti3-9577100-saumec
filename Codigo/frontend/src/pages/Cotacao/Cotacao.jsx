import { formatarData } from '../../utils/formatacao';

// Resumo da solicitação que está sendo cotada.
function Cotacao({ solicitacao }) {
    return (
        <section className="quote-section">
            <div className="quote-section-title">
                Resumo da solicitação
            </div>

            <div className="quote-summary">
                <div className="quote-summary-item">
                    <span>Solicitação</span>
                    <strong>#{String(solicitacao.id).padStart(3, '0')}</strong>
                </div>

                <div className="quote-summary-item">
                    <span>Material</span>
                    <strong>{solicitacao.material}</strong>
                </div>

                <div className="quote-summary-item">
                    <span>Quantidade</span>
                    <strong>{solicitacao.quantidade} {solicitacao.unidade}</strong>
                </div>

                <div className="quote-summary-item">
                    <span>Solicitante</span>
                    <strong>{solicitacao.solicitante?.nome || '-'}</strong>
                </div>

                <div className="quote-summary-item">
                    <span>Projeto / Setor</span>
                    <strong>{solicitacao.setorProjeto}</strong>
                </div>

                <div className="quote-summary-item">
                    <span>Necessária para</span>
                    <strong>{formatarData(solicitacao.dataNecessidade)}</strong>
                </div>

                <div className="quote-summary-item">
                    <span>Status</span>
                    <strong>{solicitacao.status}</strong>
                </div>
            </div>
        </section>
    );
}

export default Cotacao;
