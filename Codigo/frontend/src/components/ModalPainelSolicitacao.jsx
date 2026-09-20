import { useState } from 'react';

function ModalPainelSolicitacao({
    solicitacao,
    tipo,
    fecharModal,
    salvarCotacao,
}) {
    const [fornecedor, setFornecedor] = useState('');
    const [valor, setValor] = useState('');
    const [prazoEntrega, setPrazoEntrega] = useState('');
    const [observacao, setObservacao] = useState('');

    function formatarData(data) {
        if (!data) return '-';

        const [ano, mes, dia] = data.split('-');

        return `${dia}/${mes}/${ano}`;
    }

    function enviarCotacao(event) {
        event.preventDefault();

        if (!fornecedor || !valor || !prazoEntrega) {
            alert('Preencha os campos obrigatórios.');
            return;
        }

        const novaCotacao = {
            fornecedor,
            valor: Number(valor),
            prazoEntrega,
            observacao,
        };

        salvarCotacao(solicitacao.id, novaCotacao);
    }

    return (
        <div className="modal-overlay" onClick={fecharModal}>
            <div
                className="modal"
                onClick={(event) => event.stopPropagation()}
            >
                <div className="modal-header">
                    <div>
                        <h2>
                            Solicitação #
                            {String(solicitacao.id).padStart(3, '0')}
                        </h2>

                        <p>{solicitacao.material}</p>
                    </div>

                    <button
                        className="btn-fechar"
                        onClick={fecharModal}
                    >
                        ×
                    </button>
                </div>

                {tipo === 'visualizar' ? (
                    <div className="detalhes-solicitacao">
                        <div className="detalhe">
                            <strong>Material</strong>
                            <span>{solicitacao.material}</span>
                        </div>

                        <div className="detalhe">
                            <strong>Descrição</strong>
                            <span>{solicitacao.descricao}</span>
                        </div>

                        <div className="detalhe">
                            <strong>Solicitante</strong>
                            <span>{solicitacao.solicitante}</span>
                        </div>

                        <div className="detalhe">
                            <strong>Setor / Projeto</strong>
                            <span>{solicitacao.setorProjeto}</span>
                        </div>

                        <div className="detalhe">
                            <strong>Data da solicitação</strong>
                            <span>
                                {formatarData(solicitacao.dataSolicitacao)}
                            </span>
                        </div>

                        <div className="detalhe">
                            <strong>Quantidade</strong>
                            <span>
                                {solicitacao.quantidade} {solicitacao.unidade}
                            </span>
                        </div>

                        <div className="detalhe">
                            <strong>Prioridade</strong>
                            <span>{solicitacao.prioridade}</span>
                        </div>

                        <div className="detalhe">
                            <strong>Status atual</strong>
                            <span>{solicitacao.status}</span>
                        </div>

                        <div className="detalhe detalhe-completo">
                            <strong>Observações</strong>
                            <span>
                                {solicitacao.observacao || 'Nenhuma observação.'}
                            </span>
                        </div>

                        {solicitacao.cotacao && (
                            <div className="cotacao-existente">
                                <h3>Dados da cotação</h3>

                                <p>
                                    <strong>Fornecedor:</strong>{' '}
                                    {solicitacao.cotacao.fornecedor}
                                </p>

                                <p>
                                    <strong>Valor:</strong> R${' '}
                                    {solicitacao.cotacao.valor.toFixed(2)}
                                </p>

                                <p>
                                    <strong>Prazo:</strong>{' '}
                                    {solicitacao.cotacao.prazoEntrega} dias
                                </p>
                            </div>
                        )}

                        <div className="modal-footer">
                            <button
                                className="btn-secundario"
                                onClick={fecharModal}
                            >
                                Fechar
                            </button>
                        </div>
                    </div>
                ) : (
                    <form onSubmit={enviarCotacao}>
                        <div className="informacao-cotacao">
                            <p>
                                Você está realizando a cotação do material:
                            </p>

                            <strong>{solicitacao.material}</strong>
                        </div>

                        <div className="formulario-cotacao">
                            <div className="campo-modal">
                                <label>Fornecedor *</label>

                                <input
                                    type="text"
                                    placeholder="Nome do fornecedor"
                                    value={fornecedor}
                                    onChange={(event) =>
                                        setFornecedor(event.target.value)
                                    }
                                />
                            </div>

                            <div className="campo-modal">
                                <label>Valor da cotação (R$) *</label>

                                <input
                                    type="number"
                                    min="0"
                                    step="0.01"
                                    placeholder="0,00"
                                    value={valor}
                                    onChange={(event) =>
                                        setValor(event.target.value)
                                    }
                                />
                            </div>

                            <div className="campo-modal">
                                <label>Prazo de entrega (dias) *</label>

                                <input
                                    type="number"
                                    min="0"
                                    placeholder="Ex.: 10"
                                    value={prazoEntrega}
                                    onChange={(event) =>
                                        setPrazoEntrega(event.target.value)
                                    }
                                />
                            </div>

                            <div className="campo-modal">
                                <label>Observação</label>

                                <textarea
                                    placeholder="Informações adicionais..."
                                    value={observacao}
                                    onChange={(event) =>
                                        setObservacao(event.target.value)
                                    }
                                />
                            </div>
                        </div>

                        <div className="modal-footer">
                            <button
                                type="button"
                                className="btn-secundario"
                                onClick={fecharModal}
                            >
                                Cancelar
                            </button>

                            <button
                                type="submit"
                                className="btn-confirmar"
                            >
                                Salvar cotação
                            </button>
                        </div>
                    </form>
                )}
            </div>
        </div>
    );
}

export default ModalPainelSolicitacao;