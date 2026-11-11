import { useEffect, useState } from 'react';
import { buscarAcompanhamentoProjetos, mensagemDeErro } from '../services/solicitacoesApi';
import '../styles/acompanhamentoProjetos.css';

const etapas = ['Orçamento', 'Venda', 'Projeto', 'Produção', 'Entrega', 'Garantia'];
const data = valor => valor ? valor.split('-').reverse().join('/') : 'Sem prazo';

export default function AcompanhamentoProjetosPage() {
    const [filtros, setFiltros] = useState({ busca: '', etapa: '', situacao: '', pagina: 0, tamanho: 10 });
    const [consulta, setConsulta] = useState({ dados: null, erro: '', carregando: true });
    const [tentativa, setTentativa] = useState(0);
    useEffect(() => {
        const controller = new AbortController();
        const timer = setTimeout(() => {
            buscarAcompanhamentoProjetos(filtros, controller.signal)
                .then(dados => setConsulta({ dados, erro: '', carregando: false }))
                .catch(erro => {
                    if (!controller.signal.aborted) setConsulta({ dados: null,
                        erro: mensagemDeErro(erro, 'Não foi possível carregar o acompanhamento. Tente novamente.'), carregando: false });
                });
        }, 250);
        return () => { clearTimeout(timer); controller.abort(); };
    }, [filtros, tentativa]);

    function filtrar(campo, valor) {
        setConsulta({ dados: null, erro: '', carregando: true });
        setFiltros(anterior => ({ ...anterior, [campo]: valor, pagina: campo === 'pagina' ? valor : 0 }));
    }
    function recarregar() {
        setConsulta({ dados: null, erro: '', carregando: true });
        setTentativa(valor => valor + 1);
    }
    const { dados, erro, carregando } = consulta;
    return (
        <section className="acompanhamento-page" aria-labelledby="acompanhamento-titulo">
            <header className="acompanhamento-topo">
                <div>
                    <h1 id="acompanhamento-titulo">Acompanhamento de projetos</h1>
                    <p>Consulte o andamento, os prazos previstos e os atrasos dos projetos e ordens de serviço.</p>
                </div>
                <button type="button" onClick={recarregar} disabled={carregando}>Atualizar</button>
            </header>
            <div className="acompanhamento-resumo" aria-label="Registros por etapa">
                {etapas.map(etapa => <button key={etapa} type="button" aria-pressed={filtros.etapa === etapa}
                    onClick={() => filtrar('etapa', filtros.etapa === etapa ? '' : etapa)}>
                    <span>{etapa}</span><strong>{dados?.resumoPorEtapa[etapa] ?? '—'}</strong>
                </button>)}
            </div>
            <p className="acompanhamento-nota">O resumo considera a busca e a situação, em todas as páginas.
                {dados?.semEtapa > 0 && <> Há {dados.semEtapa} registro(s) sem etapa vinculada.</>}</p>
            <div className="acompanhamento-filtros">
                <div><label htmlFor="acomp-busca">Pesquisar</label>
                    <input id="acomp-busca" type="search" placeholder="Código, projeto ou cliente" value={filtros.busca}
                        onChange={e => filtrar('busca', e.target.value)} />
                </div>
                <div><label htmlFor="acomp-etapa">Etapa</label>
                    <select id="acomp-etapa" value={filtros.etapa} onChange={e => filtrar('etapa', e.target.value)}>
                        <option value="">Todas as etapas</option>
                        {[...etapas, 'Sem etapa'].map(etapa => <option key={etapa}>{etapa}</option>)}
                    </select>
                </div>
                <div><label htmlFor="acomp-situacao">Situação</label>
                    <select id="acomp-situacao" value={filtros.situacao} onChange={e => filtrar('situacao', e.target.value)}>
                        <option value="">Todas as situações</option>
                        {['No prazo', 'Atrasado', 'Sem prazo'].map(s => <option key={s}>{s}</option>)}
                    </select>
                </div>
            </div>
            {erro && <div className="acompanhamento-erro" role="alert"><p>{erro}</p>
                <button type="button" onClick={recarregar}>Tentar novamente</button></div>}
            {carregando && <p className="acompanhamento-estado" role="status">Carregando projetos...</p>}
            {dados && <>
                <div className="acompanhamento-resultado" role="status">{dados.total} registro(s) encontrado(s).
                    Referência: {data(dados.dataReferencia)}.</div>
                {!dados.registros.length ? <p className="acompanhamento-estado">Nenhum projeto encontrado. Revise os filtros ou cadastre projetos e vincule os cartões no Kanban.</p>
                    : <div className="acompanhamento-tabela" role="region" aria-label="Projetos e prazos" tabIndex={0}>
                        <table>
                            <caption>Projetos, OS e cartões sem vínculo. A OS herda a etapa do projeto; o prazo é o do próprio cadastro.</caption>
                            <thead><tr><th scope="col">Projeto / OS</th><th scope="col">Cliente</th><th scope="col">Etapa</th>
                                <th scope="col">Prazo previsto</th><th scope="col">Situação</th><th scope="col">Atraso</th></tr></thead>
                            <tbody>{dados.registros.map(r => <tr key={r.chave}>
                                <td><strong>{r.codigo}</strong><span>{r.nome}</span>
                                    <small>{r.tipo === 'OS' ? 'Ordem de serviço' : r.tipo === 'ORCAMENTO' ? 'Orçamento' : 'Projeto'}
                                        {!r.ativo && ' · Inativo'}{r.orcamentoId && ` · Cartão #${r.orcamentoId}`}</small></td>
                                <td>{r.cliente || 'Não informado'}</td>
                                <td>{r.etapa}{r.etapaHerdada && <small>Etapa do projeto pai</small>}</td>
                                <td>{data(r.prazoPrevisto)}{r.entregaEfetiva && <small>Entregue em {data(r.entregaEfetiva)}</small>}</td>
                                <td><span className={`acompanhamento-situacao ${r.situacao === 'Atrasado' ? 'atrasado' : r.situacao === 'No prazo' ? 'no-prazo' : 'sem-prazo'}`}>{r.situacao}</span></td>
                                <td>{r.diasAtraso > 0 ? `${r.diasAtraso} dia(s)` : '—'}</td>
                            </tr>)}</tbody>
                        </table>
                    </div>}
                <nav className="acompanhamento-paginacao" aria-label="Páginas do acompanhamento">
                    <button type="button" disabled={dados.pagina === 0} onClick={() => filtrar('pagina', dados.pagina - 1)}>Anterior</button>
                    <span>Página {dados.pagina + 1} de {Math.max(1, dados.totalPaginas)}</span>
                    <button type="button" disabled={dados.pagina + 1 >= dados.totalPaginas} onClick={() => filtrar('pagina', dados.pagina + 1)}>Próxima</button>
                </nav>
            </>}
        </section>
    );
}
