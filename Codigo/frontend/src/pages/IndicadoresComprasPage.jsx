import { useEffect, useState } from 'react';
import {
    buscarIndicadoresCompras,
    buscarProjetosOs,
    mensagemDeErro,
} from '../services/solicitacoesApi';
import { baixarCsv, imprimirTela } from '../utils/exportacao';
import '../styles/indicadoresCompras.css';

const data = (valor) => (valor ? valor.split('-').reverse().join('/') : '—');
const dias = (valor) => `${String(valor).replace('.', ',')} ${valor === 1 ? 'dia' : 'dias'}`;

// RF42 (T7): indicadores de compras do gestor. Tela só de leitura.
export default function IndicadoresComprasPage() {
    const [filtros, setFiltros] = useState({ dataInicial: '', dataFinal: '', projetoOsId: '' });
    const [projetos, setProjetos] = useState([]);
    const [consulta, setConsulta] = useState({ dados: null, erro: '', carregando: true });
    const [tentativa, setTentativa] = useState(0);

    useEffect(() => {
        buscarProjetosOs()
            .then((lista) => setProjetos(Array.isArray(lista) ? lista : []))
            .catch(() => setProjetos([]));
    }, []);

    const periodoInvertido = Boolean(filtros.dataInicial && filtros.dataFinal
        && filtros.dataInicial > filtros.dataFinal);

    useEffect(() => {
        if (periodoInvertido) {
            return undefined;
        }

        let ativo = true;
        const parametros = Object.fromEntries(Object.entries(filtros).filter(([, valor]) => valor !== ''));

        buscarIndicadoresCompras(parametros)
            .then((dados) => {
                if (ativo) setConsulta({ dados, erro: '', carregando: false });
            })
            .catch((erro) => {
                if (ativo) {
                    setConsulta({
                        dados: null,
                        erro: mensagemDeErro(erro, 'Não foi possível carregar os indicadores. Tente novamente.'),
                        carregando: false,
                    });
                }
            });

        return () => {
            ativo = false;
        };
    }, [filtros, tentativa, periodoInvertido]);

    function filtrar(campo, valor) {
        setConsulta({ dados: null, erro: '', carregando: true });
        setFiltros((anterior) => ({ ...anterior, [campo]: valor }));
    }

    function limpar() {
        setConsulta({ dados: null, erro: '', carregando: true });
        setFiltros({ dataInicial: '', dataFinal: '', projetoOsId: '' });
    }

    function recarregar() {
        setConsulta({ dados: null, erro: '', carregando: true });
        setTentativa((valor) => valor + 1);
    }

    const { dados, erro, carregando } = periodoInvertido
        ? { dados: null, erro: 'A data inicial não pode ser posterior à data final.', carregando: false }
        : consulta;

    // RF44 (T8): os três indicadores e os itens atrasados, com os filtros aplicados.
    function exportarCsv() {
        const prazo = dados.prazoMedioDias == null ? '—' : dias(dados.prazoMedioDias);
        baixarCsv('indicadores-compras.csv', ['Indicador', 'Valor'], [
            ['Itens pendentes', dados.itensPendentes],
            ['Itens atrasados', dados.itensAtrasados],
            ['Prazo médio de atendimento', prazo],
            [],
            ['Nº', 'Material', 'Projeto/OS', 'Prazo desejado', 'Atraso', 'Status'],
            ...dados.atrasados.map((item) => [
                `#${String(item.solicitacaoId).padStart(3, '0')}`,
                item.material,
                item.projetoOs || '—',
                data(item.prazoDesejado),
                dias(item.diasAtraso),
                item.status,
            ]),
        ]);
    }

    return (
        <section className="indicadores-page" aria-labelledby="indicadores-titulo">
            <header className="indicadores-topo">
                <div>
                    <h1 id="indicadores-titulo">Indicadores de compras</h1>
                    <p>Itens pendentes, itens atrasados e prazo médio de atendimento das solicitações de compra.</p>
                </div>
                <div className="indicadores-topo-acoes nao-imprimir">
                    <button type="button" onClick={recarregar} disabled={carregando}>Atualizar</button>
                    <button type="button" onClick={exportarCsv} disabled={!dados}>Exportar CSV</button>
                    <button type="button" onClick={imprimirTela} disabled={!dados}>Imprimir PDF</button>
                </div>
            </header>

            <div className="indicadores-filtros">
                <div>
                    <label htmlFor="ind-inicio">Data inicial</label>
                    <input id="ind-inicio" type="date" value={filtros.dataInicial}
                        onChange={(e) => filtrar('dataInicial', e.target.value)} />
                </div>
                <div>
                    <label htmlFor="ind-fim">Data final</label>
                    <input id="ind-fim" type="date" value={filtros.dataFinal}
                        onChange={(e) => filtrar('dataFinal', e.target.value)} />
                </div>
                <div>
                    <label htmlFor="ind-projeto">Projeto/OS</label>
                    <select id="ind-projeto" value={filtros.projetoOsId}
                        onChange={(e) => filtrar('projetoOsId', e.target.value)}>
                        <option value="">Todos</option>
                        {projetos.map((p) => (
                            <option key={p.id} value={p.id}>{p.codigo} — {p.nome}</option>
                        ))}
                    </select>
                </div>
                <button type="button" className="indicadores-limpar" onClick={limpar}>Limpar filtros</button>
            </div>
            <p className="indicadores-nota">O período considera a data em que a solicitação foi feita.</p>

            {erro && (
                <div className="indicadores-erro" role="alert">
                    <p>{erro}</p>
                    <button type="button" onClick={recarregar}>Tentar novamente</button>
                </div>
            )}

            {carregando && <p className="indicadores-estado" role="status">Carregando indicadores...</p>}

            {dados && (
                <>
                    <div className="indicadores-cards">
                        <div className="indicadores-card pendentes">
                            <span>Itens pendentes</span>
                            <strong>{dados.itensPendentes}</strong>
                            <small>solicitações ainda não entregues</small>
                        </div>
                        <div className="indicadores-card atrasados">
                            <span>Itens atrasados</span>
                            <strong>{dados.itensAtrasados}</strong>
                            <small>prazo desejado já vencido</small>
                        </div>
                        <div className="indicadores-card prazo">
                            <span>Prazo médio de atendimento</span>
                            <strong>{dados.prazoMedioDias == null ? '—' : dias(dados.prazoMedioDias)}</strong>
                            <small>
                                {dados.comprasRecebidas
                                    ? `da solicitação ao recebimento (${dados.comprasRecebidas} compra(s) recebida(s))`
                                    : 'nenhuma compra recebida no período'}
                            </small>
                        </div>
                    </div>

                    <h2 className="indicadores-subtitulo">Itens atrasados</h2>

                    {!dados.atrasados.length ? (
                        <p className="indicadores-estado">Nenhum item atrasado. Referência: {data(dados.dataReferencia)}.</p>
                    ) : (
                        <div className="indicadores-tabela" role="region" aria-label="Itens atrasados" tabIndex={0}>
                            <table>
                                <thead>
                                    <tr>
                                        <th scope="col">Nº</th>
                                        <th scope="col">Material</th>
                                        <th scope="col">Projeto/OS</th>
                                        <th scope="col">Prazo desejado</th>
                                        <th scope="col">Atraso</th>
                                        <th scope="col">Status</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {dados.atrasados.map((item) => (
                                        <tr key={item.solicitacaoId}>
                                            <td>#{String(item.solicitacaoId).padStart(3, '0')}</td>
                                            <td><strong>{item.material}</strong></td>
                                            <td>{item.projetoOs || '—'}</td>
                                            <td>{data(item.prazoDesejado)}</td>
                                            <td><span className="indicadores-atraso">{dias(item.diasAtraso)}</span></td>
                                            <td>{item.status}</td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                </>
            )}
        </section>
    );
}
