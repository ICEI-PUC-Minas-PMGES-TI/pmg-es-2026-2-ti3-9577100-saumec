import { useEffect, useMemo, useState } from 'react';

import {
    buscarComprasPendentesRecebimento,
    confirmarRecebimento,
    buscarDivergenciasRecebimento,
    mensagemDeErro,
    semResposta
} from '../services/solicitacoesApi';

import { STATUS } from '../data/statusSolicitacao';
import { formatarData } from '../utils/formatacao';

import '../styles/recebimentoMateriaisPage.css';

const comprasDemonstracao = [
    {
        id: 1,
        numeroPedido: 'PC-2026-0001',
        dataPedido: '2026-09-26',
        previsaoEntrega: '2026-10-03',
        valorTotal: 930,
        solicitacao: {
            id: 19,
            material: 'Cimento CP-II',
            descricao: 'Cimento Portland CP-II',
            categoria: 'Construção',
            quantidade: 30,
            unidade: 'sacos',
            status: 'Compra realizada',
            cotacao: {
                fornecedor: 'Fornecedor B'
            }
        }
    },
    {
        id: 2,
        numeroPedido: 'PC-2026-0002',
        dataPedido: '2026-09-28',
        previsaoEntrega: '2026-10-04',
        valorTotal: 850,
        solicitacao: {
            id: 24,
            material: 'Cabo elétrico',
            descricao: 'Cabo elétrico flexível 10 mm²',
            categoria: 'Elétrica',
            quantidade: 100,
            unidade: 'metros',
            status: 'Compra realizada',
            cotacao: {
                fornecedor: 'Fornecedor A'
            }
        }
    }
];

function RecebimentoMateriaisPage() {
    const [compras, setCompras] = useState([]);
    const [compraSelecionada, setCompraSelecionada] = useState(null);
    const [quantidadeRecebida, setQuantidadeRecebida] = useState('');
    const [observacao, setObservacao] = useState('');
    const [tipoDivergencia, setTipoDivergencia] = useState('');
    const [divergenciasAnteriores, setDivergenciasAnteriores] = useState([]);
    const [pesquisa, setPesquisa] = useState('');
    const [mensagem, setMensagem] = useState('');
    const [carregando, setCarregando] = useState(true);
    const [modoDemonstracao, setModoDemonstracao] = useState(false);

    useEffect(() => {
        buscarComprasPendentesRecebimento()
            .then((dados) => {
                setCompras(dados);
                setModoDemonstracao(false);
            })
            .catch((erro) => {
                if (!semResposta(erro)) {
                    setMensagem(mensagemDeErro(erro, 'Não foi possível carregar as compras pendentes.'));
                    return;
                }

                setCompras(comprasDemonstracao);
                setModoDemonstracao(true);
                setMensagem('Backend desligado: recebimento usando dados de exemplo.');
            })
            .finally(() => {
                setCarregando(false);
            });
    }, []);

    const comprasFiltradas = useMemo(() => {
        const termo = pesquisa.toLowerCase().trim();

        if (!termo) {
            return compras;
        }

        return compras.filter((compra) =>
            compra.numeroPedido?.toLowerCase().includes(termo) ||
            compra.solicitacao?.material?.toLowerCase().includes(termo) ||
            compra.solicitacao?.categoria?.toLowerCase().includes(termo) ||
            (compra.fornecedor?.nome || compra.solicitacao?.cotacao?.fornecedor || '').toLowerCase().includes(termo)
        );
    }, [compras, pesquisa]);

    const quantidadePedida = compraSelecionada?.solicitacao?.quantidade || 0;
    const quantidadeInformada = Number(quantidadeRecebida);
    const temDivergencia = compraSelecionada
        && quantidadeRecebida !== ''
        && quantidadeInformada !== quantidadePedida;

    function selecionarCompra(compra) {
        setCompraSelecionada(compra);
        setQuantidadeRecebida(String(compra.solicitacao?.quantidade || ''));
        setObservacao('');
        setTipoDivergencia('');
        setMensagem('');
        if (!modoDemonstracao) {
            buscarDivergenciasRecebimento(compra.id).then(setDivergenciasAnteriores).catch(() => setDivergenciasAnteriores([]));
        } else {
            setDivergenciasAnteriores([]);
        }
    }

    function cancelarRecebimento() {
        setCompraSelecionada(null);
        setQuantidadeRecebida('');
        setObservacao('');
        setTipoDivergencia('');
        setDivergenciasAnteriores([]);
        setMensagem('');
    }

    async function receberCompra(event) {
        event.preventDefault();

        if (!compraSelecionada) {
            setMensagem('Selecione uma compra pendente para receber.');
            return;
        }

        if (quantidadeRecebida === '' || Number.isNaN(quantidadeInformada) || quantidadeInformada < 0) {
            setMensagem('Informe uma quantidade recebida igual ou maior que zero.');
            return;
        }

        const tipo = tipoDivergencia || (temDivergencia ? 'QUANTIDADE_INCORRETA' : '');
        if ((temDivergencia || tipo) && !observacao.trim()) {
            setMensagem('Descreva a divergência informada no recebimento.');
            return;
        }
        if (quantidadeInformada === 0 && tipo !== 'ITEM_INCORRETO') {
            setMensagem('Quantidade zero só pode ser registrada quando o item recebido está incorreto.');
            return;
        }

        const dados = {
            quantidadeRecebida: quantidadeInformada,
            tipo: tipo || null,
            descricaoDivergencia: tipo ? observacao : null,
            observacao
        };

        if (modoDemonstracao) {
            finalizarRecebimentoLocal();
            return;
        }

        try {
            await confirmarRecebimento(compraSelecionada.id, dados);
            if (quantidadeInformada > 0) finalizarRecebimentoLocal();
            setMensagem(quantidadeInformada === 0
                ? 'Divergência registrada. A compra continua pendente de recebimento.'
                : 'Recebimento confirmado e estoque atualizado.');
            if (quantidadeInformada === 0) {
                const novasDivergencias = await buscarDivergenciasRecebimento(compraSelecionada.id).catch(() => []);
                setDivergenciasAnteriores(novasDivergencias);
                setQuantidadeRecebida('0');
                setObservacao('');
                setTipoDivergencia('');
            }
        } catch (erro) {
            setMensagem(
                mensagemDeErro(erro, 'Não foi possível confirmar o recebimento. Tente novamente.')
            );
        }
    }

    function finalizarRecebimentoLocal() {
        setCompras((listaAtual) =>
            listaAtual.filter((compra) => compra.id !== compraSelecionada.id)
        );
        setCompraSelecionada(null);
        setQuantidadeRecebida('');
        setObservacao('');

        if (modoDemonstracao) {
            setMensagem('Recebimento confirmado nos dados de exemplo.');
        }
    }

    return (
        <section className="recebimento-page">
            <div className="quote-header">
                <div>
                    <span className="quote-page-label">
                        Recebimento de materiais
                    </span>

                    <h1>
                        Compras Pendentes de Entrega
                    </h1>
                </div>
            </div>

            {mensagem && <p className="mensagem-formulario">{mensagem}</p>}

            <div className="recebimento-grid">
                <div className="quote-section">
                    <div className="quote-section-title">
                        Compras pendentes
                    </div>

                    <div className="recebimento-lista-topo">
                        <div className="busca-box">
                            <label htmlFor="pesquisaRecebimento">BUSCA RÁPIDA</label>
                            <input
                                id="pesquisaRecebimento"
                                type="text"
                                placeholder="Buscar por pedido, material, categoria ou fornecedor..."
                                value={pesquisa}
                                onChange={(event) => setPesquisa(event.target.value)}
                            />
                        </div>
                    </div>

                    <div className="quote-table-container">
                        <table className="quote-table recebimento-table">
                            <thead>
                                <tr>
                                    <th>Ações</th>
                                    <th>Pedido</th>
                                    <th>Material</th>
                                    <th>Fornecedor</th>
                                    <th>Quantidade pedida</th>
                                    <th>Previsão</th>
                                </tr>
                            </thead>

                            <tbody>
                                {carregando ? (
                                    <tr>
                                        <td colSpan="6" className="recebimento-empty">
                                            Carregando compras pendentes...
                                        </td>
                                    </tr>
                                ) : comprasFiltradas.length === 0 ? (
                                    <tr>
                                        <td colSpan="6" className="recebimento-empty">
                                            Nenhuma compra pendente de entrega.
                                        </td>
                                    </tr>
                                ) : (
                                    comprasFiltradas.map((compra) => (
                                        <tr
                                            key={compra.id}
                                            className={compraSelecionada?.id === compra.id
                                                ? 'recebimento-linha-selecionada'
                                                : ''}
                                        >
                                            <td>
                                                <button
                                                    type="button"
                                                    className="quote-button quote-button-small"
                                                    onClick={() => selecionarCompra(compra)}
                                                >
                                                    Receber
                                                </button>
                                            </td>
                                            <td>{compra.numeroPedido || `#${compra.id}`}</td>
                                            <td>
                                                <strong>{compra.solicitacao?.material}</strong>
                                                <span className="recebimento-descricao">
                                                    {compra.solicitacao?.descricao}
                                                </span>
                                            </td>
                                            <td>{compra.fornecedor?.nome || compra.solicitacao?.cotacao?.fornecedor || '-'}</td>
                                            <td>
                                                {compra.solicitacao?.quantidade}{' '}
                                                {compra.solicitacao?.unidade}
                                            </td>
                                            <td>{formatarData(compra.previsaoEntrega)}</td>
                                        </tr>
                                    ))
                                )}
                            </tbody>
                        </table>
                    </div>
                </div>

                <form className="quote-section" onSubmit={receberCompra}>
                    <div className="quote-section-title">
                        Conferência do recebimento
                    </div>

                    {compraSelecionada ? (
                        <div className="quote-form">
                            <div className="recebimento-resumo">
                                <span>Pedido</span>
                                <strong>
                                    {compraSelecionada.numeroPedido || `#${compraSelecionada.id}`}
                                </strong>

                                <span>Material</span>
                                <strong>{compraSelecionada.solicitacao?.material}</strong>

                                <span>Quantidade pedida</span>
                                <strong>
                                    {quantidadePedida} {compraSelecionada.solicitacao?.unidade}
                                </strong>
                            </div>

                            <div className="quote-field recebimento-spaced-field">
                                <label htmlFor="quantidadeRecebida">
                                    Quantidade recebida *
                                </label>
                                <input
                                    id="quantidadeRecebida"
                                    type="number"
                                    min="1"
                                    value={quantidadeRecebida}
                                    onChange={(event) =>
                                        setQuantidadeRecebida(event.target.value)
                                    }
                                />
                            </div>

                            {temDivergencia && (
                                <p className="recebimento-alerta">
                                    Quantidade recebida diferente da quantidade pedida.
                                </p>
                            )}

                            <div className="quote-field recebimento-spaced-field">
                                <label htmlFor="tipoDivergencia">Tipo de divergência</label>
                                <select
                                    id="tipoDivergencia"
                                    value={tipoDivergencia}
                                    onChange={(event) => setTipoDivergencia(event.target.value)}
                                >
                                    <option value="">Sem divergência</option>
                                    <option value="QUANTIDADE_INCORRETA">Quantidade incorreta</option>
                                    <option value="ITEM_INCORRETO">Item incorreto</option>
                                    <option value="AVARIA">Avaria</option>
                                </select>
                            </div>

                            {(temDivergencia || tipoDivergencia) && (
                                <p className="recebimento-alerta">
                                    {quantidadeInformada === 0 && tipoDivergencia === 'ITEM_INCORRETO'
                                        ? 'Nenhuma unidade aproveitável. A compra permanecerá pendente.'
                                        : 'Descreva a divergência para registrar a conferência.'}
                                </p>
                            )}

                            {(temDivergencia || tipoDivergencia) && <div className="quote-field recebimento-spaced-field">
                                <label htmlFor="observacaoRecebimento">
                                    Descrição da divergência *
                                </label>
                                <textarea
                                    id="observacaoRecebimento"
                                    rows="4"
                                    value={observacao}
                                    onChange={(event) =>
                                        setObservacao(event.target.value)
                                    }
                                    placeholder="Descreva a quantidade, item incorreto ou avaria encontrada."
                                />
                            </div>}

                            {divergenciasAnteriores.length > 0 && <div className="recebimento-historico-divergencias">
                                <strong>Divergências já registradas</strong>
                                {divergenciasAnteriores.map((divergencia) => <p key={divergencia.id}>
                                    {divergencia.tipo?.descricao || divergencia.tipo} — {divergencia.descricao}
                                </p>)}
                            </div>}

                            <div className="recebimento-previa-status">
                                <span>{STATUS.COMPRA_REALIZADA}</span>
                                <span>→</span>
                                <strong>{STATUS.ENTREGUE}</strong>
                            </div>

                            <div className="quote-form-actions recebimento-actions">
                                <button
                                    type="button"
                                    className="quote-button quote-button-secondary"
                                    onClick={cancelarRecebimento}
                                >
                                    Cancelar
                                </button>

                                <button type="submit" className="quote-button">
                                    Confirmar recebimento
                                </button>
                            </div>
                        </div>
                    ) : (
                        <div className="recebimento-placeholder">
                            Selecione uma compra pendente para conferir o recebimento.
                        </div>
                    )}
                </form>
            </div>
        </section>
    );
}

export default RecebimentoMateriaisPage;
