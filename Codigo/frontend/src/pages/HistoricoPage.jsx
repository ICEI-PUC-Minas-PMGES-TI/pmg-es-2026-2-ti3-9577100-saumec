import { useEffect, useState } from 'react';
import { buscarHistorico, mensagemDeErro } from '../services/solicitacoesApi';
import '../styles/historico.css';

const TIPOS = [
    { valor: 'MATERIAL', texto: 'Material' },
    { valor: 'SOLICITACAO', texto: 'Solicitação' },
    { valor: 'COMPRA', texto: 'Compra' },
    { valor: 'ETAPA_KANBAN', texto: 'Etapa do Kanban' },
];

const ACOES = [
    { valor: 'CRIACAO', texto: 'Criação' },
    { valor: 'EDICAO', texto: 'Edição' },
    { valor: 'EXCLUSAO', texto: 'Exclusão' },
    { valor: 'MUDANCA_ETAPA', texto: 'Mudança de etapa' },
];

const FILTROS_INICIAIS = {
    pesquisa: '', tipo: '', acao: '', responsavelId: '', dataInicial: '', dataFinal: '', pagina: 1,
};

const TAMANHO_PAGINA = 10;

// "2026-11-04T14:32:10" -> "04/11/2026 14:32"
function dataHora(valor) {
    if (!valor) return '—';
    const [dia, hora = ''] = valor.split('T');
    return `${dia.split('-').reverse().join('/')} ${hora.slice(0, 5)}`.trim();
}

// RF12 e RF43 (T5): histórico de alterações, consultado pelo Gestor e pelo Administrador.
export default function HistoricoPage() {
    const [filtros, setFiltros] = useState(FILTROS_INICIAIS);
    const [consulta, setConsulta] = useState({ dados: null, erro: '', carregando: true });
    const [responsaveis, setResponsaveis] = useState([]);
    const [tentativa, setTentativa] = useState(0);

    const periodoInvertido = Boolean(filtros.dataInicial && filtros.dataFinal
        && filtros.dataInicial > filtros.dataFinal);

    useEffect(() => {
        if (periodoInvertido) {
            return undefined;
        }

        const controller = new AbortController();
        const parametros = Object.fromEntries(Object.entries(filtros).filter(([, valor]) => valor !== ''));

        // Espera o usuário parar de digitar antes de consultar.
        const timer = setTimeout(() => {
            buscarHistorico({ ...parametros, tamanho: TAMANHO_PAGINA }, controller.signal)
                .then((dados) => {
                    setConsulta({ dados, erro: '', carregando: false });
                    setResponsaveis(Array.isArray(dados.responsaveis) ? dados.responsaveis : []);
                })
                .catch((erro) => {
                    if (!controller.signal.aborted) {
                        setConsulta({
                            dados: null,
                            erro: mensagemDeErro(erro, 'Não foi possível carregar o histórico. Tente novamente.'),
                            carregando: false,
                        });
                    }
                });
        }, 250);

        return () => {
            clearTimeout(timer);
            controller.abort();
        };
    }, [filtros, tentativa, periodoInvertido]);

    function filtrar(campo, valor) {
        setConsulta({ dados: null, erro: '', carregando: true });
        setFiltros((anterior) => ({ ...anterior, [campo]: valor, pagina: campo === 'pagina' ? valor : 1 }));
    }

    function limpar() {
        setConsulta({ dados: null, erro: '', carregando: true });
        setFiltros(FILTROS_INICIAIS);
    }

    function recarregar() {
        setConsulta({ dados: null, erro: '', carregando: true });
        setTentativa((valor) => valor + 1);
    }

    const { dados, erro, carregando } = periodoInvertido
        ? { dados: null, erro: 'A data inicial não pode ser posterior à data final.', carregando: false }
        : consulta;

    const temFiltro = Object.entries(filtros).some(([campo, valor]) => campo !== 'pagina' && valor !== '');

    return (
        <section className="historico-page" aria-labelledby="historico-titulo">
            <header className="historico-topo">
                <div>
                    <span className="historico-sobretitulo">AUDITORIA</span>
                    <h1 id="historico-titulo">Histórico de Alterações</h1>
                    <p>Consulte quem alterou, quando e o que mudou em materiais, solicitações, compras e etapas do Kanban.</p>
                </div>
                <button type="button" onClick={recarregar} disabled={carregando}>Atualizar</button>
            </header>

            <div className="historico-painel">
                <div className="historico-painel-titulo">
                    <h2>Alterações registradas</h2>
                    {temFiltro && (
                        <button type="button" className="historico-limpar" onClick={limpar}>Limpar filtros</button>
                    )}
                </div>

                <div className="historico-filtros">
                    <div>
                        <label htmlFor="hist-pesquisa">Pesquisar</label>
                        <input id="hist-pesquisa" type="search" placeholder="Registro ou o que mudou..."
                            value={filtros.pesquisa} onChange={(e) => filtrar('pesquisa', e.target.value)} />
                    </div>
                    <div>
                        <label htmlFor="hist-tipo">Tipo</label>
                        <select id="hist-tipo" value={filtros.tipo} onChange={(e) => filtrar('tipo', e.target.value)}>
                            <option value="">Todos</option>
                            {TIPOS.map((t) => <option key={t.valor} value={t.valor}>{t.texto}</option>)}
                        </select>
                    </div>
                    <div>
                        <label htmlFor="hist-acao">Ação</label>
                        <select id="hist-acao" value={filtros.acao} onChange={(e) => filtrar('acao', e.target.value)}>
                            <option value="">Todas</option>
                            {ACOES.map((a) => <option key={a.valor} value={a.valor}>{a.texto}</option>)}
                        </select>
                    </div>
                    <div>
                        <label htmlFor="hist-responsavel">Responsável</label>
                        <select id="hist-responsavel" value={filtros.responsavelId}
                            onChange={(e) => filtrar('responsavelId', e.target.value)}>
                            <option value="">Todos</option>
                            {responsaveis.map((r) => <option key={r.id} value={r.id}>{r.nome}</option>)}
                        </select>
                    </div>
                    <div>
                        <label htmlFor="hist-inicio">Data inicial</label>
                        <input id="hist-inicio" type="date" value={filtros.dataInicial}
                            onChange={(e) => filtrar('dataInicial', e.target.value)} />
                    </div>
                    <div>
                        <label htmlFor="hist-fim">Data final</label>
                        <input id="hist-fim" type="date" value={filtros.dataFinal}
                            onChange={(e) => filtrar('dataFinal', e.target.value)} />
                    </div>
                </div>

                {erro && (
                    <div className="historico-erro" role="alert">
                        <p>{erro}</p>
                        {!periodoInvertido && <button type="button" onClick={recarregar}>Tentar novamente</button>}
                    </div>
                )}

                {carregando && <p className="historico-estado" role="status">Carregando histórico...</p>}

                {dados && (
                    !dados.registros.length ? (
                        <p className="historico-estado">
                            {temFiltro
                                ? 'Nenhuma alteração encontrada. Revise os filtros.'
                                : 'Nenhuma alteração registrada até o momento.'}
                        </p>
                    ) : (
                        <div className="historico-tabela" role="region" aria-label="Alterações registradas" tabIndex={0}>
                            <table>
                                <thead>
                                    <tr>
                                        <th scope="col">Data e hora</th>
                                        <th scope="col">Tipo</th>
                                        <th scope="col">Registro</th>
                                        <th scope="col">Ação</th>
                                        <th scope="col">O que mudou</th>
                                        <th scope="col">Responsável</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {dados.registros.map((item) => (
                                        <tr key={item.id}>
                                            <td className="historico-data">{dataHora(item.dataHora)}</td>
                                            <td>{item.tipo}</td>
                                            <td>{item.registro}</td>
                                            <td>
                                                <span className={`historico-acao ${item.acaoCodigo.toLowerCase()}`}>
                                                    {item.acao}
                                                </span>
                                            </td>
                                            <td>{item.descricao}</td>
                                            <td>{item.responsavel}</td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )
                )}

                {dados && (
                    <footer className="historico-rodape">
                        <span role="status">
                            {dados.registros.length === dados.total
                                ? `Exibindo ${dados.total} ${dados.total === 1 ? 'alteração' : 'alterações'}`
                                : `Exibindo ${dados.registros.length} de ${dados.total} alterações`}
                        </span>
                        <nav className="historico-paginacao" aria-label="Páginas do histórico">
                            <button type="button" disabled={dados.pagina <= 1}
                                onClick={() => filtrar('pagina', dados.pagina - 1)}>Anterior</button>
                            <span>{dados.pagina} / {Math.max(1, dados.totalPaginas)}</span>
                            <button type="button" disabled={dados.pagina >= dados.totalPaginas}
                                onClick={() => filtrar('pagina', dados.pagina + 1)}>Próxima</button>
                        </nav>
                    </footer>
                )}
            </div>
        </section>
    );
}
