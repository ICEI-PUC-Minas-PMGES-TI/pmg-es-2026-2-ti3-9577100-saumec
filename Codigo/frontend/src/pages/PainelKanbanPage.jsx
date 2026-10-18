import { useCallback, useEffect, useMemo, useState } from 'react';

import Modal from '../components/Modal';
import { usuarioPodeAcessar } from '../auth/permissoes';
import {
    avancarCardKanban,
    buscarEtapasKanban,
    buscarHistoricoKanban,
    buscarKanban,
    buscarProjetosOs,
    mensagemDeErro,
    salvarDadosKanban
} from '../services/solicitacoesApi';
import { formatarData, formatarMoeda, hojeISO } from '../utils/formatacao';

import '../styles/painelKanban.css';

const numeroDoCard = (orcamento) => `ORC-${String(orcamento.id).padStart(3, '0')}`;

function formatarDataHora(valor) {
    if (!valor) return '—';
    return `${formatarData(valor)} ${String(valor).slice(11, 16)}`;
}

// Campos que o card pode preencher em cada etapa (os mesmos que a API grava).
function dadosDaEtapa(orcamento) {
    return {
        numeroContrato: orcamento.numeroContrato || '',
        valorVenda: orcamento.valorVenda == null ? '' : String(orcamento.valorVenda),
        dataEntregaAcordada: orcamento.dataEntregaAcordada || '',
        projetoOsId: orcamento.projetoOs?.id ? String(orcamento.projetoOs.id) : '',
        dataEntregaEfetiva: orcamento.dataEntregaEfetiva || ''
    };
}

// "84500" e "84500.00" são o mesmo valor.
function mesmosDados(um, outro) {
    return Object.keys(um).every((campo) => campo === 'valorVenda'
        ? Number(um.valorVenda || 0) === Number(outro.valorVenda || 0)
        : um[campo] === outro[campo]);
}

function PainelKanbanPage({ usuario, abrirFormulario }) {
    const [etapas, setEtapas] = useState([]);
    const [cartoes, setCartoes] = useState([]);
    const [projetos, setProjetos] = useState([]);
    const [pesquisa, setPesquisa] = useState('');
    const [erro, setErro] = useState('');
    const [carregando, setCarregando] = useState(true);
    const [aberto, setAberto] = useState(null);
    // Mensagem que sobrevive à troca de etapa (o detalhe é montado de novo).
    const [avisoCard, setAvisoCard] = useState('');

    const podeCriarOrcamento = usuarioPodeAcessar(usuario, 'orcamento-comercial');

    useEffect(() => {
        Promise.all([buscarEtapasKanban(), buscarKanban(), buscarProjetosOs()])
            .then(([listaEtapas, listaCartoes, listaProjetos]) => {
                setEtapas(listaEtapas);
                setCartoes(listaCartoes);
                setProjetos(listaProjetos.filter((projeto) => projeto.ativo));
            })
            .catch((falha) => setErro(mensagemDeErro(falha, 'Não foi possível carregar o painel Kanban.')))
            .finally(() => setCarregando(false));
    }, []);

    const atualizarCartao = useCallback((cartao, aviso = '') => {
        setAvisoCard(aviso);
        setCartoes((lista) => lista.map((item) =>
            item.orcamento.id === cartao.orcamento.id ? cartao : item));
        setAberto((atual) => (atual && atual.orcamento.id === cartao.orcamento.id ? cartao : atual));
    }, []);

    const cartoesFiltrados = useMemo(() => {
        const termo = pesquisa.trim().toLocaleLowerCase('pt-BR');
        if (!termo) return cartoes;

        return cartoes.filter(({ orcamento }) =>
            [numeroDoCard(orcamento), orcamento.clienteNome, orcamento.projetoOs?.codigo, orcamento.numeroContrato]
                .join(' ')
                .toLocaleLowerCase('pt-BR')
                .includes(termo));
    }, [cartoes, pesquisa]);

    return (
        <section className="kanban-page">
            <header className="kanban-cabecalho">
                <div>
                    <span className="kanban-rotulo">Painel Kanban</span>
                    <h1>Projetos por etapa</h1>
                    <p>Do orçamento à garantia. O card só avança com os campos da etapa preenchidos.</p>
                </div>
                {podeCriarOrcamento && (
                    <button type="button" className="kanban-botao principal" onClick={abrirFormulario}>
                        Novo orçamento
                    </button>
                )}
            </header>

            {erro && <p className="kanban-mensagem erro" role="alert">{erro}</p>}

            <div className="kanban-barra">
                <div className="kanban-busca">
                    <label htmlFor="kanban-pesquisa">Pesquisar</label>
                    <input
                        id="kanban-pesquisa"
                        value={pesquisa}
                        onChange={(event) => setPesquisa(event.target.value)}
                        placeholder="Cliente, ORC, contrato ou Projeto/OS..."
                    />
                </div>
                <span className="kanban-total">{cartoesFiltrados.length} card(s)</span>
            </div>

            {carregando ? (
                <p className="kanban-vazio">Carregando o painel...</p>
            ) : (
                <div className="kanban-quadro">
                    {etapas.map((etapa) => {
                        const daEtapa = cartoesFiltrados.filter(({ orcamento }) => orcamento.etapa === etapa.nome);

                        return (
                            <section className="kanban-coluna" key={etapa.nome} aria-label={`Etapa ${etapa.nome}`}>
                                <div className="kanban-coluna-topo">
                                    <h2>{etapa.nome}</h2>
                                    <span>{daEtapa.length}</span>
                                </div>
                                <p className="kanban-coluna-regra">
                                    {etapa.camposObrigatorios.length
                                        ? `Para avançar: ${etapa.camposObrigatorios.join(', ')}.`
                                        : 'Etapa final do fluxo.'}
                                </p>

                                {daEtapa.length === 0 && <p className="kanban-vazio">Nenhum card nesta etapa.</p>}

                                {daEtapa.map((cartao) => (
                                    <button
                                        type="button"
                                        className="kanban-cartao"
                                        key={cartao.orcamento.id}
                                        onClick={() => { setAvisoCard(''); setAberto(cartao); }}
                                    >
                                        <span className="kanban-cartao-numero">{numeroDoCard(cartao.orcamento)}</span>
                                        <strong>{cartao.orcamento.clienteNome}</strong>
                                        <span className="kanban-cartao-valor">
                                            {formatarMoeda(cartao.orcamento.valorVenda ?? cartao.orcamento.precoEstimado)}
                                        </span>
                                        {cartao.orcamento.projetoOs && (
                                            <span className="kanban-cartao-info">
                                                {cartao.orcamento.projetoOs.codigo} — {cartao.orcamento.projetoOs.nome}
                                            </span>
                                        )}
                                        {cartao.orcamento.dataEntregaAcordada && (
                                            <span className="kanban-cartao-info">
                                                Entrega acordada: {formatarData(cartao.orcamento.dataEntregaAcordada)}
                                            </span>
                                        )}
                                        <span className={`kanban-situacao${cartao.pendencias.length ? ' pendente' : ' pronto'}`}>
                                            {cartao.pendencias.length
                                                ? `Falta: ${cartao.pendencias.join(', ')}`
                                                : cartao.proximaEtapa ? `Pronto para ${cartao.proximaEtapa}` : 'Concluído'}
                                        </span>
                                    </button>
                                ))}
                            </section>
                        );
                    })}
                </div>
            )}

            {aberto && (
                <DetalheCartao
                    // Ao mudar de etapa o detalhe é montado de novo (formulário e histórico da nova etapa).
                    key={`${aberto.orcamento.id}-${aberto.orcamento.etapa}`}
                    cartao={aberto}
                    avisoInicial={avisoCard}
                    projetos={projetos}
                    fechar={() => setAberto(null)}
                    atualizarCartao={atualizarCartao}
                />
            )}
        </section>
    );
}

function DetalheCartao({ cartao, avisoInicial, projetos, fechar, atualizarCartao }) {
    const { orcamento, pendencias, proximaEtapa } = cartao;
    const [dados, setDados] = useState(() => dadosDaEtapa(orcamento));
    const [historico, setHistorico] = useState([]);
    const [mensagem, setMensagem] = useState(avisoInicial);
    const [ocupado, setOcupado] = useState(false);

    useEffect(() => {
        buscarHistoricoKanban(orcamento.id)
            .then(setHistorico)
            .catch(() => setHistorico([]));
    }, [orcamento.id]);

    const etapa = orcamento.etapa;
    const temCampos = ['Venda', 'Projeto', 'Entrega'].includes(etapa);
    const alterado = !mesmosDados(dados, dadosDaEtapa(orcamento));

    function campo(event) {
        const { name, value } = event.target;
        setDados((atual) => ({ ...atual, [name]: value }));
        setMensagem('');
    }

    async function salvar() {
        setOcupado(true);
        setMensagem('');
        try {
            const atualizado = await salvarDadosKanban(orcamento.id, {
                numeroContrato: dados.numeroContrato,
                valorVenda: dados.valorVenda === '' ? null : Number(dados.valorVenda),
                dataEntregaAcordada: dados.dataEntregaAcordada || null,
                projetoOsId: dados.projetoOsId ? Number(dados.projetoOsId) : null,
                dataEntregaEfetiva: dados.dataEntregaEfetiva || null
            });
            atualizarCartao(atualizado);
            setMensagem('Dados da etapa salvos.');
        } catch (falha) {
            setMensagem(mensagemDeErro(falha, 'Não foi possível salvar os dados da etapa.'));
        } finally {
            setOcupado(false);
        }
    }

    async function avancar() {
        setOcupado(true);
        setMensagem('');
        try {
            const atualizado = await avancarCardKanban(orcamento.id);
            atualizarCartao(atualizado, `Card movido para ${atualizado.orcamento.etapa}.`);
        } catch (falha) {
            setMensagem(mensagemDeErro(falha, 'Não foi possível avançar o card.'));
        } finally {
            setOcupado(false);
        }
    }

    return (
        <Modal
            titulo={`${numeroDoCard(orcamento)} · ${orcamento.clienteNome}`}
            subtitulo={`Etapa atual: ${etapa}`}
            fecharModal={fechar}
            className="kanban-modal"
        >
            {mensagem && <p className="kanban-mensagem" role="status">{mensagem}</p>}

            <div className="kanban-resumo">
                <div><span>Cliente</span>{orcamento.clienteNome}</div>
                <div><span>CPF/CNPJ</span>{orcamento.clienteDocumento || '—'}</div>
                <div><span>Preço estimado</span>{formatarMoeda(orcamento.precoEstimado)}</div>
                <div><span>Prazo estimado</span>{orcamento.prazoEstimadoDias} dias</div>
                <div><span>Contrato</span>{orcamento.numeroContrato || '—'}</div>
                <div><span>Valor da venda</span>{formatarMoeda(orcamento.valorVenda)}</div>
                <div><span>Entrega acordada</span>{formatarData(orcamento.dataEntregaAcordada)}</div>
                <div><span>Projeto/OS</span>{orcamento.projetoOs ? `${orcamento.projetoOs.codigo} — ${orcamento.projetoOs.nome}` : '—'}</div>
                <div><span>Entregue em</span>{formatarData(orcamento.dataEntregaEfetiva)}</div>
                <div className="largo">
                    <span>Materiais previstos</span>
                    {(orcamento.materiaisPrevistos || []).map((item) =>
                        `${item.materialCatalogo?.nome} (${item.quantidade} ${item.materialCatalogo?.unidadeMedida || ''})`)
                        .join('; ') || '—'}
                </div>
                <div className="largo"><span>Levantamento técnico</span>{orcamento.levantamentoTecnico}</div>
            </div>

            <fieldset className="kanban-etapa" disabled={ocupado}>
                <legend>Dados da etapa {etapa}</legend>

                {etapa === 'Orçamento' && (
                    <p>Os dados desta etapa vêm do orçamento comercial. Avance quando a venda for fechada.</p>
                )}

                {etapa === 'Venda' && (
                    <div className="kanban-campos">
                        <label>
                            Número do contrato *
                            <input name="numeroContrato" maxLength={60} value={dados.numeroContrato} onChange={campo} />
                        </label>
                        <label>
                            Valor da venda (R$) *
                            <input name="valorVenda" type="number" min="0.01" step="0.01" value={dados.valorVenda} onChange={campo} />
                        </label>
                        <label>
                            Data de entrega acordada *
                            <input name="dataEntregaAcordada" type="date" value={dados.dataEntregaAcordada} onChange={campo} />
                        </label>
                    </div>
                )}

                {etapa === 'Projeto' && (
                    <div className="kanban-campos">
                        <label className="largo">
                            Projeto/OS vinculado *
                            <select name="projetoOsId" value={dados.projetoOsId} onChange={campo}>
                                <option value="">Selecione o Projeto/OS</option>
                                {projetos.map((projeto) => (
                                    <option key={projeto.id} value={projeto.id}>
                                        {projeto.codigo} — {projeto.nome} ({projeto.clienteNome || 'sem cliente'})
                                    </option>
                                ))}
                            </select>
                        </label>
                    </div>
                )}

                {etapa === 'Produção' && (
                    <p>
                        Para sair da produção, o Projeto/OS {orcamento.projetoOs?.codigo || ''} precisa ter os prazos
                        internos dos setores definidos na tela Prazos internos.
                    </p>
                )}

                {etapa === 'Entrega' && (
                    <div className="kanban-campos">
                        <label>
                            Data da entrega ao cliente *
                            <input name="dataEntregaEfetiva" type="date" max={hojeISO()} value={dados.dataEntregaEfetiva} onChange={campo} />
                        </label>
                    </div>
                )}

                {etapa === 'Garantia' && <p>Etapa final: o card fica aqui durante a garantia.</p>}

                {pendencias.length > 0 && (
                    <p className="kanban-pendencias">Falta preencher: {pendencias.join(', ')}.</p>
                )}

                <div className="kanban-acoes">
                    {temCampos && (
                        <button type="button" className="kanban-botao" onClick={salvar} disabled={!alterado}>
                            Salvar dados
                        </button>
                    )}
                    {proximaEtapa && (
                        <button
                            type="button"
                            className="kanban-botao principal"
                            onClick={avancar}
                            disabled={pendencias.length > 0 || alterado}
                            title={alterado ? 'Salve os dados antes de avançar.' : undefined}
                        >
                            Avançar para {proximaEtapa}
                        </button>
                    )}
                </div>
            </fieldset>

            <div className="kanban-historico">
                <h3>Histórico de etapas</h3>
                {historico.length === 0 ? (
                    <p>O card ainda não mudou de etapa.</p>
                ) : (
                    <ol>
                        {historico.map((mudanca) => (
                            <li key={mudanca.id}>
                                <strong>{mudanca.etapaAnterior} → {mudanca.etapaNova}</strong>
                                <span>{formatarDataHora(mudanca.dataHora)} · {mudanca.responsavelNome}</span>
                            </li>
                        ))}
                    </ol>
                )}
            </div>
        </Modal>
    );
}

export default PainelKanbanPage;
