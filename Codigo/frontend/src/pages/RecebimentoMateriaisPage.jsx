import { useEffect, useMemo, useRef, useState } from 'react';

import {
    buscarComprasPendentesRecebimento,
    buscarDivergenciasRecebimento,
    confirmarRecebimento,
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

const TIPOS_DIVERGENCIA = {
    QUANTIDADE_INCORRETA: 'Quantidade incorreta',
    ITEM_INCORRETO: 'Item incorreto',
    AVARIA: 'Avaria'
};

const TAMANHO_DESCRICAO = 1500;

function dataHora(valor) {
    if (!valor) return '—';
    const hora = String(valor).slice(11, 16);
    return hora ? `${formatarData(valor)} ${hora}` : formatarData(valor);
}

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
    const [enviando, setEnviando] = useState(false);
    const [modoDemonstracao, setModoDemonstracao] = useState(false);

    // Evita mostrar as divergências de uma compra depois de outra ter sido selecionada.
    const compraAtual = useRef(null);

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
    const temDivergencia = Boolean(compraSelecionada)
        && quantidadeRecebida !== ''
        && quantidadeInformada !== quantidadePedida;
    const tipoEfetivo = tipoDivergencia || (temDivergencia ? 'QUANTIDADE_INCORRETA' : '');
    const nadaRecebido = quantidadeRecebida !== '' && quantidadeInformada === 0;

    function carregarDivergencias(idCompra) {
        buscarDivergenciasRecebimento(idCompra)
            .then((lista) => {
                if (compraAtual.current === idCompra) setDivergenciasAnteriores(lista);
            })
            .catch(() => {
                if (compraAtual.current === idCompra) setDivergenciasAnteriores([]);
            });
    }

    function limparConferencia() {
        compraAtual.current = null;
        setCompraSelecionada(null);
        setQuantidadeRecebida('');
        setObservacao('');
        setTipoDivergencia('');
        setDivergenciasAnteriores([]);
    }

    function selecionarCompra(compra) {
        compraAtual.current = compra.id;
        setCompraSelecionada(compra);
        setQuantidadeRecebida(String(compra.solicitacao?.quantidade || ''));
        setObservacao('');
        setTipoDivergencia('');
        setDivergenciasAnteriores([]);
        setMensagem('');

        if (!modoDemonstracao) {
            carregarDivergencias(compra.id);
        }
    }

    function cancelarRecebimento() {
        limparConferencia();
        setMensagem('');
    }

    async function receberCompra(event) {
        event.preventDefault();

        if (!compraSelecionada) {
            setMensagem('Selecione uma compra pendente para receber.');
            return;
        }

        if (quantidadeRecebida === '' || Number.isNaN(quantidadeInformada)
            || quantidadeInformada < 0 || !Number.isInteger(quantidadeInformada)) {
            setMensagem('Informe uma quantidade recebida igual ou maior que zero.');
            return;
        }

        if (tipoEfetivo && !observacao.trim()) {
            setMensagem('Descreva a divergência informada no recebimento.');
            return;
        }

        if (tipoEfetivo === 'QUANTIDADE_INCORRETA' && !temDivergencia) {
            setMensagem('A quantidade recebida é igual à pedida. Corrija a quantidade ou escolha outro tipo de divergência.');
            return;
        }

        if (nadaRecebido && tipoEfetivo !== 'ITEM_INCORRETO') {
            setMensagem('Quantidade zero só pode ser registrada quando o item recebido está incorreto.');
            return;
        }

        const dados = {
            quantidadeRecebida: quantidadeInformada,
            tipo: tipoEfetivo || null,
            descricaoDivergencia: tipoEfetivo ? observacao.trim() : null,
            observacao: observacao.trim()
        };

        if (modoDemonstracao) {
            if (nadaRecebido) {
                setMensagem('Divergência registrada nos dados de exemplo. A compra continua pendente.');
                return;
            }
            removerDaLista(compraSelecionada.id);
            setMensagem('Recebimento confirmado nos dados de exemplo.');
            return;
        }

        setEnviando(true);

        try {
            await confirmarRecebimento(compraSelecionada.id, dados);

            if (nadaRecebido) {
                // A divergência foi gravada, mas a compra continua aguardando a reposição.
                setMensagem('Divergência registrada. A compra continua pendente de recebimento.');
                setObservacao('');
                setTipoDivergencia('');
                carregarDivergencias(compraSelecionada.id);
            } else {
                removerDaLista(compraSelecionada.id);
                setMensagem('Recebimento confirmado e estoque atualizado.');
            }
        } catch (erro) {
            setMensagem(
                mensagemDeErro(erro, 'Não foi possível confirmar o recebimento. Tente novamente.')
            );
        } finally {
            setEnviando(false);
        }
    }

    function removerDaLista(idCompra) {
        setCompras((listaAtual) => listaAtual.filter((compra) => compra.id !== idCompra));
        limparConferencia();
    }

    return (
        <section className="recebimento-page" aria-labelledby="recebimento-titulo">
            <header className="recebimento-topo">
                <div>
                    <span className="recebimento-sobretitulo">Almoxarifado</span>
                    <h1 id="recebimento-titulo">Recebimento de materiais</h1>
                    <p>Confira as compras que aguardam entrega, registre divergências e atualize o estoque.</p>
                </div>
            </header>

            {mensagem && <p className="recebimento-mensagem" role="status">{mensagem}</p>}

            <div className="recebimento-grid">
                <section className="recebimento-painel" aria-labelledby="recebimento-lista-titulo">
                    <h2 id="recebimento-lista-titulo">Compras pendentes de entrega</h2>

                    <div className="recebimento-filtro">
                        <label htmlFor="pesquisaRecebimento">Pesquisar</label>
                        <input
                            id="pesquisaRecebimento"
                            type="search"
                            placeholder="Pedido, material, categoria ou fornecedor"
                            value={pesquisa}
                            onChange={(event) => setPesquisa(event.target.value)}
                        />
                    </div>

                    <div className="recebimento-tabela" role="region" aria-label="Compras pendentes" tabIndex={0}>
                        <table>
                            <thead>
                                <tr>
                                    <th scope="col">Pedido</th>
                                    <th scope="col">Material</th>
                                    <th scope="col">Fornecedor</th>
                                    <th scope="col">Qtd. pedida</th>
                                    <th scope="col">Previsão</th>
                                    <th scope="col">Ações</th>
                                </tr>
                            </thead>

                            <tbody>
                                {carregando ? (
                                    <tr>
                                        <td colSpan="6" className="recebimento-vazio">
                                            Carregando compras pendentes...
                                        </td>
                                    </tr>
                                ) : comprasFiltradas.length === 0 ? (
                                    <tr>
                                        <td colSpan="6" className="recebimento-vazio">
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
                                            <td><strong>{compra.numeroPedido || `#${compra.id}`}</strong></td>
                                            <td>
                                                <strong>{compra.solicitacao?.material}</strong>
                                                {compra.solicitacao?.descricao && (
                                                    <small>{compra.solicitacao.descricao}</small>
                                                )}
                                            </td>
                                            <td>{compra.fornecedor?.nome || compra.solicitacao?.cotacao?.fornecedor || '—'}</td>
                                            <td>
                                                {compra.solicitacao?.quantidade}{' '}
                                                {compra.solicitacao?.unidade}
                                            </td>
                                            <td>{formatarData(compra.previsaoEntrega)}</td>
                                            <td>
                                                <button
                                                    type="button"
                                                    onClick={() => selecionarCompra(compra)}
                                                    aria-pressed={compraSelecionada?.id === compra.id}
                                                >
                                                    Receber
                                                </button>
                                            </td>
                                        </tr>
                                    ))
                                )}
                            </tbody>
                        </table>
                    </div>
                </section>

                <form className="recebimento-painel" onSubmit={receberCompra} aria-labelledby="recebimento-form-titulo">
                    <h2 id="recebimento-form-titulo">Conferência do recebimento</h2>

                    {compraSelecionada ? (
                        <>
                            <dl className="recebimento-resumo">
                                <dt>Pedido</dt>
                                <dd>{compraSelecionada.numeroPedido || `#${compraSelecionada.id}`}</dd>

                                <dt>Material</dt>
                                <dd>{compraSelecionada.solicitacao?.material}</dd>

                                <dt>Quantidade pedida</dt>
                                <dd>{quantidadePedida} {compraSelecionada.solicitacao?.unidade}</dd>
                            </dl>

                            <div className="recebimento-campo">
                                <label htmlFor="quantidadeRecebida">Quantidade recebida *</label>
                                <input
                                    id="quantidadeRecebida"
                                    type="number"
                                    min="0"
                                    step="1"
                                    value={quantidadeRecebida}
                                    onChange={(event) => setQuantidadeRecebida(event.target.value)}
                                />
                            </div>

                            {temDivergencia && (
                                <p className="recebimento-alerta">
                                    Quantidade recebida diferente da quantidade pedida.
                                </p>
                            )}

                            <div className="recebimento-campo">
                                <label htmlFor="tipoDivergencia">Tipo de divergência</label>
                                <select
                                    id="tipoDivergencia"
                                    value={tipoDivergencia}
                                    onChange={(event) => setTipoDivergencia(event.target.value)}
                                >
                                    <option value="">
                                        {temDivergencia ? 'Quantidade incorreta (automático)' : 'Sem divergência'}
                                    </option>
                                    {Object.entries(TIPOS_DIVERGENCIA).map(([valor, texto]) => (
                                        <option key={valor} value={valor}>{texto}</option>
                                    ))}
                                </select>
                            </div>

                            {tipoEfetivo && (
                                <p className="recebimento-alerta">
                                    {nadaRecebido && tipoEfetivo === 'ITEM_INCORRETO'
                                        ? 'Nenhuma unidade aproveitável. A divergência será registrada e a compra permanecerá pendente.'
                                        : 'Descreva a divergência para registrar a conferência.'}
                                </p>
                            )}

                            <div className="recebimento-campo">
                                <label htmlFor="observacaoRecebimento">
                                    {tipoEfetivo ? 'Descrição da divergência *' : 'Observação'}
                                </label>
                                <textarea
                                    id="observacaoRecebimento"
                                    rows="4"
                                    maxLength={TAMANHO_DESCRICAO}
                                    value={observacao}
                                    onChange={(event) => setObservacao(event.target.value)}
                                    placeholder={tipoEfetivo
                                        ? 'Descreva a quantidade, item incorreto ou avaria encontrada.'
                                        : 'Dados da nota fiscal ou outra informação da entrega.'}
                                />
                            </div>

                            {divergenciasAnteriores.length > 0 && (
                                <div className="recebimento-divergencias">
                                    <h3>Divergências já registradas</h3>
                                    <ul>
                                        {divergenciasAnteriores.map((divergencia) => (
                                            <li key={divergencia.id}>
                                                <strong>
                                                    {divergencia.tipoDescricao
                                                        || TIPOS_DIVERGENCIA[divergencia.tipo]
                                                        || divergencia.tipo}
                                                </strong>
                                                <span>{divergencia.descricao}</span>
                                                <small>
                                                    {divergencia.quantidadeRecebida} de {divergencia.quantidadePedida} ·{' '}
                                                    {dataHora(divergencia.dataHora)}
                                                    {divergencia.responsavelNome && ` · ${divergencia.responsavelNome}`}
                                                </small>
                                            </li>
                                        ))}
                                    </ul>
                                </div>
                            )}

                            <div className="recebimento-previa-status">
                                <span>{STATUS.COMPRA_REALIZADA}</span>
                                <span aria-hidden="true">→</span>
                                <strong className={nadaRecebido ? 'pendente' : ''}>
                                    {nadaRecebido ? STATUS.COMPRA_REALIZADA : STATUS.ENTREGUE}
                                </strong>
                            </div>

                            <div className="recebimento-acoes">
                                <button type="button" onClick={cancelarRecebimento} disabled={enviando}>
                                    Cancelar
                                </button>

                                <button type="submit" className="recebimento-botao-principal" disabled={enviando}>
                                    {enviando
                                        ? 'Enviando...'
                                        : nadaRecebido ? 'Registrar divergência' : 'Confirmar recebimento'}
                                </button>
                            </div>
                        </>
                    ) : (
                        <p className="recebimento-placeholder">
                            Selecione uma compra pendente para conferir o recebimento.
                        </p>
                    )}
                </form>
            </div>
        </section>
    );
}

export default RecebimentoMateriaisPage;
