import { formatarData, formatarMoeda } from '../../utils/formatacao';

// Cotações registradas para a solicitação, da mais barata para a mais cara.
function TabelaCotacao({ cotacoes, quantidade, selecionada, selecionar, podeEscolher }) {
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
                            <th>Valor unit.</th>
                            <th>Valor total</th>
                            <th>Prazo</th>
                            <th>Pagamento</th>
                            <th>Validade</th>
                            <th>Observação</th>
                            <th>Situação</th>
                        </tr>
                    </thead>

                    <tbody>
                        {cotacoes.length === 0 ? (
                            <tr>
                                <td colSpan="9" className="tela-vazio">
                                    Nenhuma cotação registrada. Use o formulário abaixo para registrar a primeira.
                                </td>
                            </tr>
                        ) : (
                            cotacoes.map((cotacao) => (
                                <tr key={cotacao.id}>
                                    <td className="selection-column">
                                        <input
                                            type="radio"
                                            name="cotacao"
                                            aria-label={`Escolher cotação de ${cotacao.fornecedor?.nome}`}
                                            checked={selecionada === cotacao.id}
                                            disabled={!podeEscolher}
                                            onChange={() => selecionar(cotacao.id)}
                                        />
                                    </td>

                                    <td>{cotacao.fornecedor?.nome}</td>
                                    <td>{formatarMoeda(cotacao.valorUnitario)}</td>
                                    <td>{formatarMoeda(cotacao.valorUnitario * quantidade)}</td>
                                    <td>{cotacao.prazoEntrega} dias</td>
                                    <td>{cotacao.condicaoPagamento}</td>
                                    <td>{formatarData(cotacao.validade)}</td>
                                    <td>{cotacao.observacao || '—'}</td>
                                    <td>{cotacao.aprovada
                                        ? <span className="tela-selo ativo">Aprovada</span>
                                        : <span className="tela-selo">Em análise</span>}</td>
                                </tr>
                            ))
                        )}
                    </tbody>
                </table>
            </div>
        </section>
    );
}

export default TabelaCotacao;
