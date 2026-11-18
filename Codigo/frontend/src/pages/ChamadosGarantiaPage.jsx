import { useEffect, useRef, useState } from 'react';
import {
    abrirChamadoGarantia,
    assumirChamadoGarantia,
    buscarChamadosGarantia,
    buscarProjetosEntregues,
    encerrarChamadoGarantia,
    mensagemDeErro,
} from '../services/solicitacoesApi';
import '../styles/acompanhamentoProjetos.css';
import '../styles/chamadosGarantia.css';

const situacoes = {
    ABERTO: 'Aberto',
    EM_ATENDIMENTO: 'Em atendimento',
    ENCERRADO: 'Encerrado',
};

function formatarData(valor) {
    return new Date(valor).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
}

function DialogoEncerramento({ chamado, ocupado, erro, cancelar, encerrar }) {
    const dialogo = useRef(null);
    const [solucao, setSolucao] = useState('');

    useEffect(() => {
        const elemento = dialogo.current;
        elemento.showModal();
        return () => elemento.close();
    }, []);

    return (
        <dialog ref={dialogo} className="garantia-dialogo" aria-labelledby="garantia-dialogo-titulo"
            onCancel={evento => { evento.preventDefault(); if (!ocupado) cancelar(); }}>
            <form onSubmit={evento => { evento.preventDefault(); encerrar(solucao.trim()); }}>
                <h2 id="garantia-dialogo-titulo">Encerrar chamado #{chamado.id}</h2>
                <label htmlFor="garantia-solucao">Solução aplicada</label>
                <textarea id="garantia-solucao" required rows={4} maxLength={2000}
                    value={solucao} onChange={evento => setSolucao(evento.target.value)} />
                {erro && <p className="garantia-erro" role="alert">{erro}</p>}
                <div className="garantia-acoes">
                    <button type="button" disabled={ocupado} onClick={cancelar}>Cancelar</button>
                    <button className="garantia-primario" type="submit" disabled={ocupado || !solucao.trim()}>
                        Encerrar chamado
                    </button>
                </div>
            </form>
        </dialog>
    );
}

export default function ChamadosGarantiaPage({ usuario }) {
    const [dados, setDados] = useState(null);
    const [erro, setErro] = useState('');
    const [aviso, setAviso] = useState('');
    const [ocupado, setOcupado] = useState(false);
    const [atualizacao, setAtualizacao] = useState(0);
    const [projetoId, setProjetoId] = useState('');
    const [descricao, setDescricao] = useState('');
    const [busca, setBusca] = useState('');
    const [situacao, setSituacao] = useState('');
    const [emEncerramento, setEmEncerramento] = useState(null);

    useEffect(() => {
        const controller = new AbortController();
        Promise.all([
            buscarChamadosGarantia(controller.signal),
            buscarProjetosEntregues(controller.signal),
        ]).then(([chamados, projetos]) => {
            setDados({ chamados, projetos });
            setProjetoId(id => projetos.some(projeto => String(projeto.id) === id) ? id : '');
        }).catch(falha => {
            if (!controller.signal.aborted) {
                setErro(mensagemDeErro(falha, 'Não foi possível carregar os chamados.'));
            }
        });
        return () => controller.abort();
    }, [atualizacao]);

    function atualizar() {
        setDados(null);
        setErro('');
        setAviso('');
        setAtualizacao(valor => valor + 1);
    }

    async function gravar(operacao, mensagem) {
        setOcupado(true);
        setErro('');
        setAviso('');
        try {
            const chamado = await operacao();
            setDados(anterior => ({
                ...anterior,
                chamados: [chamado, ...anterior.chamados.filter(item => item.id !== chamado.id)]
                    .sort((a, b) => b.id - a.id),
            }));
            setAviso(mensagem);
            return true;
        } catch (falha) {
            setErro(mensagemDeErro(falha, 'Não foi possível salvar. Atualize a página e tente novamente.'));
            return false;
        } finally {
            setOcupado(false);
        }
    }

    async function abrir(evento) {
        evento.preventDefault();
        const sucesso = await gravar(
            () => abrirChamadoGarantia({ projetoId: Number(projetoId), descricao: descricao.trim() }),
            'Chamado aberto.',
        );
        if (sucesso) {
            setProjetoId('');
            setDescricao('');
            setBusca('');
            setSituacao('');
        }
    }

    async function encerrar(solucao) {
        const sucesso = await gravar(
            () => encerrarChamadoGarantia(emEncerramento.id, solucao),
            'Chamado encerrado.',
        );
        if (sucesso) setEmEncerramento(null);
    }

    const chamados = dados?.chamados ?? [];
    const texto = busca.trim().toLocaleLowerCase('pt-BR');
    const resultados = chamados.filter(chamado =>
        (!situacao || chamado.situacao === situacao) &&
        [chamado.id, chamado.projetoCodigo, chamado.projetoNome, chamado.descricao]
            .some(valor => String(valor).toLocaleLowerCase('pt-BR').includes(texto))
    );

    return (
        <section className="acompanhamento-page garantia-page" aria-labelledby="garantia-titulo">
            <header className="acompanhamento-topo">
                <h1 id="garantia-titulo">Chamados de garantia</h1>
                <button type="button" onClick={atualizar} disabled={ocupado || (!dados && !erro)}>
                    Atualizar
                </button>
            </header>

            {!emEncerramento && erro && <p className="garantia-erro" role="alert">{erro}</p>}
            {!dados && !erro && <p className="acompanhamento-estado" role="status">Carregando chamados…</p>}
            {aviso && <p role="status">{aviso}</p>}

            {dados && <>
                <div className="acompanhamento-resumo garantia-resumo" aria-label="Totais por situação">
                    {Object.entries(situacoes).map(([valor, rotulo]) => (
                        <button key={valor} type="button" aria-pressed={situacao === valor}
                            onClick={() => setSituacao(situacao === valor ? '' : valor)}>
                            <span>{rotulo}</span>
                            <strong>{chamados.filter(chamado => chamado.situacao === valor).length}</strong>
                        </button>
                    ))}
                </div>

                <div className="garantia-grade">
                    <form className="garantia-painel garantia-formulario" onSubmit={abrir}>
                        <h2>Abrir chamado</h2>
                        <label htmlFor="garantia-projeto">Projeto/OS entregue</label>
                        <select id="garantia-projeto" required value={projetoId}
                            disabled={ocupado || !dados.projetos.length}
                            onChange={evento => setProjetoId(evento.target.value)}>
                            <option value="">Selecione um Projeto/OS</option>
                            {dados.projetos.map(projeto => (
                                <option key={projeto.id} value={projeto.id}>{projeto.codigo} · {projeto.nome}</option>
                            ))}
                        </select>
                        {!dados.projetos.length && <small>Registre a data efetiva de entrega no Kanban para liberar o Projeto/OS.</small>}
                        <label htmlFor="garantia-descricao">Descrição do problema</label>
                        <textarea id="garantia-descricao" required rows={4} maxLength={2000}
                            value={descricao} disabled={ocupado}
                            onChange={evento => setDescricao(evento.target.value)} />
                        <button className="garantia-primario" type="submit"
                            disabled={ocupado || !projetoId || !descricao.trim()}>Abrir chamado</button>
                    </form>

                    <section className="garantia-painel" aria-labelledby="garantia-lista-titulo">
                        <h2 id="garantia-lista-titulo">Chamados registrados</h2>
                        <div className="acompanhamento-filtros garantia-filtros">
                            <div>
                                <label htmlFor="garantia-busca">Pesquisar</label>
                                <input id="garantia-busca" type="search" placeholder="Projeto/OS ou descrição"
                                    value={busca} onChange={evento => setBusca(evento.target.value)} />
                            </div>
                            <div>
                                <label htmlFor="garantia-situacao">Situação</label>
                                <select id="garantia-situacao" value={situacao}
                                    onChange={evento => setSituacao(evento.target.value)}>
                                    <option value="">Todas</option>
                                    {Object.entries(situacoes).map(([valor, rotulo]) =>
                                        <option key={valor} value={valor}>{rotulo}</option>
                                    )}
                                </select>
                            </div>
                        </div>

                        {!resultados.length ? (
                            <p role="status">{chamados.length ? 'Nenhum chamado encontrado.' : 'Nenhum chamado registrado.'}</p>
                        ) : (
                            <div className="acompanhamento-tabela garantia-tabela" role="region"
                                aria-label="Lista de chamados" tabIndex={0}>
                                <table>
                                    <thead><tr>
                                        <th scope="col">Chamado</th>
                                        <th scope="col">Problema</th>
                                        <th scope="col">Abertura</th>
                                        <th scope="col">Atendimento</th>
                                    </tr></thead>
                                    <tbody>{resultados.map(chamado => (
                                        <tr key={chamado.id}>
                                            <td>
                                                <strong>#{chamado.id} · {chamado.projetoCodigo}</strong>
                                                <span>{chamado.projetoNome}</span>
                                            </td>
                                            <td className="garantia-texto">{chamado.descricao}</td>
                                            <td><span>{formatarData(chamado.abertoEm)}</span><small>{chamado.abertoPorNome}</small></td>
                                            <td>
                                                <strong>{situacoes[chamado.situacao]}</strong>
                                                {chamado.responsavelNome && <small>{chamado.responsavelNome}</small>}
                                                {chamado.situacao === 'ABERTO' && (
                                                    <button type="button" disabled={ocupado}
                                                        aria-label={'Assumir chamado #' + chamado.id}
                                                        onClick={() => gravar(
                                                            () => assumirChamadoGarantia(chamado.id), 'Chamado assumido.'
                                                        )}>Assumir</button>
                                                )}
                                                {chamado.situacao === 'EM_ATENDIMENTO' && chamado.responsavelId === usuario.id && (
                                                    <button type="button" disabled={ocupado}
                                                        aria-label={'Encerrar chamado #' + chamado.id}
                                                        onClick={() => { setErro(''); setEmEncerramento(chamado); }}>
                                                        Encerrar
                                                    </button>
                                                )}
                                                {chamado.situacao === 'ENCERRADO' && (
                                                    <details>
                                                        <summary>Ver solução</summary>
                                                        <small>{formatarData(chamado.encerradoEm)}</small>
                                                        <p className="garantia-texto">{chamado.solucao}</p>
                                                    </details>
                                                )}
                                            </td>
                                        </tr>
                                    ))}</tbody>
                                </table>
                            </div>
                        )}
                    </section>
                </div>
            </>}

            {emEncerramento && <DialogoEncerramento chamado={emEncerramento} ocupado={ocupado} erro={erro}
                cancelar={() => { setErro(''); setEmEncerramento(null); }} encerrar={encerrar} />}
        </section>
    );
}
