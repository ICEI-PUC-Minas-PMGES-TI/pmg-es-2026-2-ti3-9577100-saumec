
import CotacaoForm from "../Cotacao/CotacaoForm";
import CotacaoTable from "../Cotacao/CotacaoTable";
import Cotacao from "../Cotacao/Cotacao";

import "../../styles/cotacao.css"

function CotacaoPage() {
    function handleAttachFile() {
        document.getElementById("quote-attachment").click();
    }

    function handleForward() {
        alert("Cotação encaminhada para aprovação!");
    }

    function handleBack() {
        window.history.back();
    }

    return (
        <div className="quote-page">


            <div className="quote-layout">


                <main className="quote-content">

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

                    <Cotacao />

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

                    <CotacaoTable />

                    <CotacaoForm />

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

                </main>

            </div>

        </div>
    );
}

export default CotacaoPage;