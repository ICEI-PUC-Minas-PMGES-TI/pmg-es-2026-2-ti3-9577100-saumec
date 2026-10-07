import { formatarMoeda } from '../../utils/formatacao';

function CompraForm({
    dados,
    atualizarCampo,
    valorTotal,
    temDivergencia,
    diferencaTotal,
}) {
    return (
        <section className="quote-section">
            <div className="quote-section-title">
                Pedido de compra
            </div>

            <div className="quote-form">

                <div className="quote-form-row">

                    <div className="quote-field">
                        <label htmlFor="numeroPedido">
                            Nº do pedido
                        </label>

                        <input
                            id="numeroPedido"
                            type="text"
                            value="Gerado ao registrar"
                            readOnly
                        />
                    </div>

                    <div className="quote-field">
                        <label htmlFor="dataPedido">
                            Data do pedido *
                        </label>

                        <input
                            id="dataPedido"
                            name="dataPedido"
                            type="date"
                            value={dados.dataPedido}
                            onChange={atualizarCampo}
                            required
                        />
                    </div>

                    <div className="quote-field">
                        <label htmlFor="confirmacaoFornecedor">
                            Confirmação do fornecedor
                        </label>

                        <input
                            id="confirmacaoFornecedor"
                            name="confirmacaoFornecedor"
                            type="text"
                            placeholder="Ex.: Pedido nº 55871"
                            value={dados.confirmacaoFornecedor}
                            onChange={atualizarCampo}
                        />
                    </div>
                </div>

                <div className="quote-form-row">

                    <div className="quote-field">
                        <label htmlFor="valorUnitarioFinal">
                            Valor unitário final (R$) *
                        </label>

                        <input
                            id="valorUnitarioFinal"
                            name="valorUnitarioFinal"
                            type="number"
                            min="0.01"
                            step="0.01"
                            placeholder="0,00"
                            value={dados.valorUnitarioFinal}
                            onChange={atualizarCampo}
                            required
                        />
                    </div>

                    <div className="quote-field">
                        <label htmlFor="valorTotal">
                            Valor total
                        </label>

                        <input
                            id="valorTotal"
                            type="text"
                            value={formatarMoeda(valorTotal)}
                            readOnly
                        />
                    </div>

                    <div className="quote-field">
                        <label htmlFor="previsaoEntrega">
                            Previsão de entrega *
                        </label>

                        <input
                            id="previsaoEntrega"
                            name="previsaoEntrega"
                            type="date"
                            min={dados.dataPedido || undefined}
                            value={dados.previsaoEntrega}
                            onChange={atualizarCampo}
                            required
                        />
                    </div>
                </div>

                {temDivergencia && (
                    <div className="compra-divergencia">
                        <p>
                            Valor final {formatarMoeda(diferencaTotal)} acima
                            do aprovado no orçamento. Informe a justificativa.
                        </p>

                        <div className="quote-field">
                            <label htmlFor="justificativaDivergencia">
                                Justificativa da divergência *
                            </label>

                            <input
                                id="justificativaDivergencia"
                                name="justificativaDivergencia"
                                type="text"
                                value={dados.justificativaDivergencia}
                                onChange={atualizarCampo}
                                required
                            />
                        </div>
                    </div>
                )}

                <div className="quote-field">
                    <label htmlFor="observacao">
                        Observações
                    </label>

                    <textarea
                        id="observacao"
                        name="observacao"
                        rows="3"
                        placeholder="Informações adicionais sobre o pedido..."
                        value={dados.observacao}
                        onChange={atualizarCampo}
                    />
                </div>

                <p className="compra-obrigatorios">
                    * Campos obrigatórios
                </p>

            </div>
        </section>
    );
}

export default CompraForm;
