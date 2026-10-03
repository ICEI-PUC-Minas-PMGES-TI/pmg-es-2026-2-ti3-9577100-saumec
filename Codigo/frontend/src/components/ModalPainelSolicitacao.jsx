import { useState } from 'react';
import Modal from './Modal';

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
        <Modal
            titulo={`Solicitação #${String(solicitacao.id).padStart(3, '0')}`}
            subtitulo={solicitacao.material}
            fecharModal={fecharModal}
        >
            {tipo === 'visualizar' ? (
                <>
                    <div className="lista-detalhes">

                        <div className="detalhe">
                            <strong>Material</strong>
                            <span>{solicitacao.material}</span>
                        </div>

                        <div className="detalhe">
                            <strong>Solicitante</strong>
                            <span>
                                {solicitacao.solicitante?.nome || '-'}
                            </span>
                        </div>

                        <div className="detalhe">
                            <strong>Setor / Projeto</strong>
                            <span>
                                {solicitacao.setorProjeto || '-'}
                            </span>
                        </div>

                        <div className="detalhe">
                            <strong>Solicitada em</strong>
                            <span>
                                {formatarData(
                                    solicitacao.dataSolicitacao
                                )}
                            </span>
                        </div>

                        <div className="detalhe">
                            <strong>Necessária para</strong>
                            <span>
                                {formatarData(
                                    solicitacao.dataNecessidade
                                )}
                            </span>
                        </div>

                        <div className="detalhe">
                            <strong>Quantidade</strong>
                            <span>
                                {solicitacao.quantidade}{' '}
                                {solicitacao.unidade}
                            </span>
                        </div>

                        <div className="detalhe">
                            <strong>Prioridade</strong>
                            <span>
                                {solicitacao.prioridade || '-'}
                            </span>
                        </div>

                        <div className="detalhe">
                            <strong>Status atual</strong>
                            <span>
                                {solicitacao.status || '-'}
                            </span>
                        </div>

                        <div className="detalhe detalhe-completo">
                            <strong>Descrição</strong>
                            <span>
                                {solicitacao.descricao || '-'}
                            </span>
                        </div>

                        <div className="detalhe detalhe-completo">
                            <strong>Observações</strong>
                            <span>
                                {solicitacao.observacao ||
                                    'Nenhuma observação.'}
                            </span>
                        </div>

                    </div>

                    {solicitacao.cotacao && (
                        <>
                            <p className="modal-aviso">
                                Dados da cotação
                            </p>

                            <div className="lista-detalhes">

                                <div className="detalhe">
                                    <strong>Fornecedor</strong>
                                    <span>
                                        {solicitacao.cotacao.fornecedor}
                                    </span>
                                </div>

                                <div className="detalhe">
                                    <strong>Valor</strong>
                                    <span>
                                        R${' '}
                                        {Number(
                                            solicitacao.cotacao.valor
                                        ).toFixed(2)}
                                    </span>
                                </div>

                                <div className="detalhe">
                                    <strong>Prazo de entrega</strong>
                                    <span>
                                        {solicitacao.cotacao.prazoEntrega}{' '}
                                        dias
                                    </span>
                                </div>

                                {solicitacao.cotacao.observacao && (
                                    <div className="detalhe detalhe-completo">
                                        <strong>
                                            Observação da cotação
                                        </strong>

                                        <span>
                                            {
                                                solicitacao.cotacao
                                                    .observacao
                                            }
                                        </span>
                                    </div>
                                )}

                            </div>
                        </>
                    )}

                    <div className="modal-rodape">
                        <button
                            type="button"
                            className="btn-secundario"
                            onClick={fecharModal}
                        >
                            Fechar
                        </button>
                    </div>
                </>
            ) : (
                <form onSubmit={enviarCotacao}>

                    <p className="modal-aviso">
                        Você está realizando a cotação do material:{' '}
                        <strong>
                            {solicitacao.material}
                        </strong>
                    </p>

                    <div className="formulario-coluna">

                        <div className="campo-formulario">
                            <label htmlFor="fornecedor">
                                Fornecedor *
                            </label>

                            <input
                                id="fornecedor"
                                type="text"
                                placeholder="Nome do fornecedor"
                                value={fornecedor}
                                onChange={(event) =>
                                    setFornecedor(
                                        event.target.value
                                    )
                                }
                            />
                        </div>

                        <div className="campo-formulario">
                            <label htmlFor="valor">
                                Valor da cotação (R$) *
                            </label>

                            <input
                                id="valor"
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

                        <div className="campo-formulario">
                            <label htmlFor="prazoEntrega">
                                Prazo de entrega (dias) *
                            </label>

                            <input
                                id="prazoEntrega"
                                type="number"
                                min="0"
                                placeholder="Ex.: 10"
                                value={prazoEntrega}
                                onChange={(event) =>
                                    setPrazoEntrega(
                                        event.target.value
                                    )
                                }
                            />
                        </div>

                        <div className="campo-formulario">
                            <label htmlFor="observacaoCotacao">
                                Observação
                            </label>

                            <textarea
                                id="observacaoCotacao"
                                rows="3"
                                placeholder="Informações adicionais..."
                                value={observacao}
                                onChange={(event) =>
                                    setObservacao(
                                        event.target.value
                                    )
                                }
                            />
                        </div>

                    </div>

                    <div className="modal-rodape">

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
        </Modal>
    );
}

export default ModalPainelSolicitacao;