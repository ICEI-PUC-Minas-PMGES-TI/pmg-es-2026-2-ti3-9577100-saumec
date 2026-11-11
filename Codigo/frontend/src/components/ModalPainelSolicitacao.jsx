import Modal from './Modal';
import { formatarData, formatarMoeda } from '../utils/formatacao';

// Detalhes da solicitação (botão "Ver" do painel), somente leitura.
function ModalPainelSolicitacao({ solicitacao, fecharModal }) {
    const cotacao = solicitacao.cotacao;

    return (
        <Modal
            titulo={`Solicitação #${String(solicitacao.id).padStart(3, '0')}`}
            subtitulo={solicitacao.material}
            fecharModal={fecharModal}
            className="modal-padrao"
        >
            <div className="lista-detalhes">

                <div className="detalhe">
                    <strong>Material</strong>
                    <span>{solicitacao.material}</span>
                </div>

                <div className="detalhe">
                    <strong>Solicitante</strong>
                    <span>{solicitacao.solicitante?.nome || '-'}</span>
                </div>

                <div className="detalhe">
                    <strong>Projeto/OS</strong>
                    <span>{solicitacao.projetoOs ? `${solicitacao.projetoOs.codigo} — ${solicitacao.projetoOs.nome}` : solicitacao.setorProjeto || '-'}</span>
                </div>

                <div className="detalhe">
                    <strong>Solicitada em</strong>
                    <span>{formatarData(solicitacao.dataSolicitacao)}</span>
                </div>

                <div className="detalhe">
                    <strong>Prazo desejado</strong>
                    <span>{formatarData(solicitacao.dataNecessidade)}</span>
                </div>

                <div className="detalhe">
                    <strong>Quantidade</strong>
                    <span>{solicitacao.quantidade} {solicitacao.unidade}</span>
                </div>

                <div className="detalhe">
                    <strong>Prioridade</strong>
                    <span>{solicitacao.prioridade || '-'}</span>
                </div>

                <div className="detalhe">
                    <strong>Status atual</strong>
                    <span>{solicitacao.status || '-'}</span>
                </div>

                <div className="detalhe detalhe-completo">
                    <strong>Descrição</strong>
                    <span>{solicitacao.descricao || '-'}</span>
                </div>

                <div className="detalhe detalhe-completo">
                    <strong>Observações</strong>
                    <span>{solicitacao.observacao || 'Nenhuma observação.'}</span>
                </div>

            </div>

            {cotacao && (
                <>
                    <p className="modal-aviso">
                        Cotação aprovada
                    </p>

                    <div className="lista-detalhes">

                        <div className="detalhe">
                            <strong>Fornecedor</strong>
                            <span>{cotacao.fornecedor}</span>
                        </div>

                        <div className="detalhe">
                            <strong>Valor unitário</strong>
                            <span>{formatarMoeda(cotacao.valor)}</span>
                        </div>

                        <div className="detalhe">
                            <strong>Prazo de entrega</strong>
                            <span>{cotacao.prazoEntrega} dias</span>
                        </div>

                        <div className="detalhe">
                            <strong>Condição de pagamento</strong>
                            <span>{cotacao.condicaoPagamento || '-'}</span>
                        </div>

                        <div className="detalhe">
                            <strong>Aprovada em</strong>
                            <span>{formatarData(cotacao.dataAprovacao)}</span>
                        </div>

                        {cotacao.observacao && (
                            <div className="detalhe detalhe-completo">
                                <strong>Observação da cotação</strong>
                                <span>{cotacao.observacao}</span>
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
        </Modal>
    );
}

export default ModalPainelSolicitacao;
