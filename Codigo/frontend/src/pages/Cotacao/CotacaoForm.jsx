import { useState } from 'react';
import { formatarMoeda, hojeISO } from '../../utils/formatacao';

const condicoesPagamento = ['À vista', '7 dias', '14 dias', '28 dias', '30 dias'];

const formularioInicial = {
    fornecedorId: '',
    valorUnitario: '',
    prazoEntrega: '',
    condicaoPagamento: '',
    validade: '',
    observacao: '',
};

// Formulário de nova cotação. Os fornecedores vêm do cadastro (só os ativos).
function CotacaoForm({ fornecedores, quantidade, salvar }) {
    const [dados, setDados] = useState(formularioInicial);
    const [salvando, setSalvando] = useState(false);

    const valorTotal = Number(dados.valorUnitario || 0) * Number(quantidade || 0);

    function atualizarCampo(event) {
        const { name, value } = event.target;
        setDados((atuais) => ({ ...atuais, [name]: value }));
    }

    async function enviar(event) {
        event.preventDefault();
        setSalvando(true);

        const gravou = await salvar({
            fornecedor: { id: Number(dados.fornecedorId) },
            valorUnitario: Number(dados.valorUnitario),
            prazoEntrega: Number(dados.prazoEntrega),
            condicaoPagamento: dados.condicaoPagamento,
            validade: dados.validade || null,
            observacao: dados.observacao,
        });

        setSalvando(false);

        if (gravou) {
            setDados(formularioInicial);
        }
    }

    return (
        <section className="quote-section">
            <div className="quote-section-title">
                Nova cotação
            </div>

            <form onSubmit={enviar} className="quote-form">

                <div className="quote-form-row">

                    <div className="quote-field">
                        <label htmlFor="fornecedorId">Fornecedor *</label>
                        <select
                            id="fornecedorId"
                            name="fornecedorId"
                            value={dados.fornecedorId}
                            onChange={atualizarCampo}
                            required
                        >
                            <option value="">Selecione</option>
                            {fornecedores.map((fornecedor) => (
                                <option key={fornecedor.id} value={fornecedor.id}>
                                    {fornecedor.nome} — {fornecedor.categoria}
                                </option>
                            ))}
                        </select>
                    </div>

                    <div className="quote-field">
                        <label htmlFor="valorUnitario">Valor unitário (R$) *</label>
                        <input
                            id="valorUnitario"
                            name="valorUnitario"
                            type="number"
                            min="0.01"
                            step="0.01"
                            placeholder="0,00"
                            value={dados.valorUnitario}
                            onChange={atualizarCampo}
                            required
                        />
                    </div>

                    <div className="quote-field">
                        <label htmlFor="valorTotalCotacao">Valor total</label>
                        <input
                            id="valorTotalCotacao"
                            type="text"
                            value={formatarMoeda(valorTotal)}
                            readOnly
                        />
                    </div>
                </div>

                <div className="quote-form-row">

                    <div className="quote-field">
                        <label htmlFor="prazoEntrega">Prazo de entrega (dias) *</label>
                        <input
                            id="prazoEntrega"
                            name="prazoEntrega"
                            type="number"
                            min="0"
                            placeholder="Ex.: 5"
                            value={dados.prazoEntrega}
                            onChange={atualizarCampo}
                            required
                        />
                    </div>

                    <div className="quote-field">
                        <label htmlFor="condicaoPagamento">Condição de pagamento *</label>
                        <select
                            id="condicaoPagamento"
                            name="condicaoPagamento"
                            value={dados.condicaoPagamento}
                            onChange={atualizarCampo}
                            required
                        >
                            <option value="">Selecione</option>
                            {condicoesPagamento.map((condicao) => (
                                <option key={condicao} value={condicao}>{condicao}</option>
                            ))}
                        </select>
                    </div>

                    <div className="quote-field">
                        <label htmlFor="validade">Validade da proposta</label>
                        <input
                            id="validade"
                            name="validade"
                            type="date"
                            min={hojeISO()}
                            value={dados.validade}
                            onChange={atualizarCampo}
                        />
                    </div>
                </div>

                <div className="quote-field">
                    <label htmlFor="observacaoCotacao">Observação</label>
                    <textarea
                        id="observacaoCotacao"
                        name="observacao"
                        rows="3"
                        placeholder="Frete, garantia, condições da proposta..."
                        value={dados.observacao}
                        onChange={atualizarCampo}
                    />
                </div>

                <div className="quote-form-actions">
                    <button type="submit" className="quote-button" disabled={salvando}>
                        {salvando ? 'Salvando...' : 'Salvar cotação'}
                    </button>
                </div>

            </form>
        </section>
    );
}

export default CotacaoForm;
