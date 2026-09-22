import { useState } from "react";

function CotacaoForm() {
    const [formData, setFormData] = useState({
        fornecedor: "",
        produto: "",
        quantidade: "",
        valorUnitario: "",
        data: "",
        prazo: "",
        pagamento: "",
        observacao: "",
        arquivo: null,
    });

    function handleChange(event) {
        const { name, value } = event.target;

        setFormData((prev) => ({
            ...prev,
            [name]: value,
        }));
    }

    function handleFileChange(event) {
        setFormData((prev) => ({
            ...prev,
            arquivo: event.target.files[0],
        }));
    }

    function handleSubmit(event) {
        event.preventDefault();

        console.log("Nova cotação:", formData);

        alert("Cotação cadastrada com sucesso!");
    }

    return (
        <section className="quote-section">
            <div className="quote-section-title">
                Formulário de nova cotação
            </div>

            <form onSubmit={handleSubmit} className="quote-form">

                <div className="quote-form-row">

                    <div className="quote-field">
                        <label htmlFor="fornecedor">
                            Fornecedor
                        </label>

                        <input
                            id="fornecedor"
                            name="fornecedor"
                            type="text"
                            placeholder="Nome do fornecedor"
                            value={formData.fornecedor}
                            onChange={handleChange}
                        />
                    </div>

                    <div className="quote-field">
                        <label htmlFor="produto">
                            Produto / Material
                        </label>

                        <input
                            id="produto"
                            name="produto"
                            type="text"
                            placeholder="Produto"
                            value={formData.produto}
                            onChange={handleChange}
                        />
                    </div>

                    <div className="quote-field">
                        <label htmlFor="quantidade">
                            Quantidade
                        </label>

                        <input
                            id="quantidade"
                            name="quantidade"
                            type="number"
                            min="1"
                            placeholder="Quantidade"
                            value={formData.quantidade}
                            onChange={handleChange}
                        />
                    </div>
                </div>

                <div className="quote-form-row">

                    <div className="quote-field">
                        <label htmlFor="valorUnitario">
                            Valor unitário
                        </label>

                        <input
                            id="valorUnitario"
                            name="valorUnitario"
                            type="text"
                            placeholder="R$ 0,00"
                            value={formData.valorUnitario}
                            onChange={handleChange}
                        />
                    </div>

                    <div className="quote-field">
                        <label htmlFor="data">
                            Data da cotação
                        </label>

                        <input
                            id="data"
                            name="data"
                            type="date"
                            value={formData.data}
                            onChange={handleChange}
                        />
                    </div>

                    <div className="quote-field">
                        <label htmlFor="prazo">
                            Prazo de entrega
                        </label>

                        <input
                            id="prazo"
                            name="prazo"
                            type="text"
                            placeholder="Ex.: 5 dias"
                            value={formData.prazo}
                            onChange={handleChange}
                        />
                    </div>
                </div>

                <div className="quote-form-row">

                    <div className="quote-field">
                        <label htmlFor="pagamento">
                            Condição de pagamento
                        </label>

                        <select
                            id="pagamento"
                            name="pagamento"
                            value={formData.pagamento}
                            onChange={handleChange}
                        >
                            <option value="">
                                Selecione
                            </option>

                            <option value="avista">
                                À vista
                            </option>

                            <option value="7dias">
                                7 dias
                            </option>

                            <option value="14dias">
                                14 dias
                            </option>

                            <option value="28dias">
                                28 dias
                            </option>

                            <option value="30dias">
                                30 dias
                            </option>
                        </select>
                    </div>

                    <div className="quote-field quote-file-field">
                        <label htmlFor="arquivo">
                            Anexar arquivo
                        </label>

                        <input
                            id="arquivo"
                            name="arquivo"
                            type="file"
                            onChange={handleFileChange}
                        />
                    </div>
                </div>

                <div className="quote-field">
                    <label htmlFor="observacao">
                        Observação
                    </label>

                    <textarea
                        id="observacao"
                        name="observacao"
                        rows="4"
                        placeholder="Digite informações adicionais sobre a cotação..."
                        value={formData.observacao}
                        onChange={handleChange}
                    />
                </div>

                <div className="quote-form-actions">
                    <button
                        type="submit"
                        className="quote-button"
                    >
                        Salvar cotação
                    </button>
                </div>

            </form>
        </section>
    );
}

export default CotacaoForm;