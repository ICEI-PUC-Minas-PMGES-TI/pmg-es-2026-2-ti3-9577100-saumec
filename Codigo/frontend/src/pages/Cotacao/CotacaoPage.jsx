import CotacaoForm from './CotacaoForm';
import CotacaoTable from '../../components/Table/TabelaCotacao';
import Cotacao from './Cotacao';

import '../../styles/cotacao.css';

function CotacaoPage() {

    function handleAttachFile() {
        document
            .getElementById('quote-attachment')
            .click();
    }

    function handleForward() {
        alert('Cotação encaminhada para aprovação!');
    }

    function handleBack() {
        window.history.back();
    }

    return (
        <section className="cotacao-page">

            <div className="quote-header">

                <div>

                    <span className="quote-page-label">
                        Orçamento
                    </span>

                    <h1>
                        Cotação da solicitação #023
                    </h1>

                </div>

            </div>

            {/* Resumo da solicitação */}
            <Cotacao />

            {/* Ações superiores */}
            <div className="quote-actions-top">

                <button
                    type="button"
                    className="quote-button"
                >
                    Adicionar cotação
                </button>

                <button
                    type="button"
                    className="quote-button quote-button-secondary"
                    onClick={handleAttachFile}
                >
                    Anexar arquivo
                </button>

                <input
                    id="quote-attachment"
                    type="file"
                    className="hidden-file-input"
                />

            </div>

            {/* Tabela de cotações */}
            <CotacaoTable />

            {/* Formulário */}
            <CotacaoForm />

            {/* Ações inferiores */}
            <div className="quote-bottom-actions">

                <button
                    type="button"
                    className="quote-button quote-button-secondary"
                    onClick={handleBack}
                >
                    Voltar
                </button>

                <button
                    type="button"
                    className="quote-button"
                    onClick={handleForward}
                >
                    Encaminhar
                </button>

            </div>

        </section>
    );
}

export default CotacaoPage;