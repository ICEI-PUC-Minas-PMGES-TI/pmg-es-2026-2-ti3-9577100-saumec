import { useEffect, useState } from 'react';
import { buscarConsumoProjeto, buscarProjetosOs, mensagemDeErro } from '../services/solicitacoesApi';
import { formatarHoras, formatarQuantidade } from '../utils/formatacao';
import '../styles/consumoProjetos.css';

const classeSituacao = {
    'Dentro do previsto': '',
    'Acima do previsto': ' acima',
    'Fora da lista': ' fora',
};

// RF36 (T3): consumo por projeto. Tela só de consulta (Gestor e Administrador).
export default function ConsumoProjetoPage() {
    const [projetos, setProjetos] = useState([]);
    const [projetoId, setProjetoId] = useState('');
    const [consulta, setConsulta] = useState({ dados: null, erro: '', carregando: false });
    const [tentativa, setTentativa] = useState(0);

    useEffect(() => {
        buscarProjetosOs()
            .then((lista) => setProjetos(Array.isArray(lista) ? lista : []))
            .catch((erro) => setConsulta({
                dados: null, carregando: false,
                erro: mensagemDeErro(erro, 'Não foi possível carregar os projetos e OS.'),
            }));
    }, []);

    useEffect(() => {
        if (!projetoId) return undefined;
        let ativo = true;
        buscarConsumoProjeto(projetoId)
            .then((dados) => { if (ativo) setConsulta({ dados, erro: '', carregando: false }); })
            .catch((erro) => {
                if (ativo) setConsulta({
                    dados: null, carregando: false,
                    erro: mensagemDeErro(erro, 'Não foi possível carregar o consumo do projeto. Tente novamente.'),
                });
            });
        return () => { ativo = false; };
    }, [projetoId, tentativa]);

    function escolher(valor) {
        setConsulta({ dados: null, erro: '', carregando: Boolean(valor) });
        setProjetoId(valor);
    }

    function recarregar() {
        setConsulta({ dados: null, erro: '', carregando: true });
        setTentativa((valor) => valor + 1);
    }

    const { dados, erro, carregando } = consulta;
    const ehProjeto = dados?.tipo === 'PROJETO';

    return (
        <section className="consumo-page" aria-labelledby="consumo-titulo">
            <header className="consumo-topo">
                <span>Gestão</span>
                <h1 id="consumo-titulo">Consumo por projeto</h1>
                <p>Compare os materiais previstos com o que foi consumido e veja as horas apontadas.</p>
            </header>

            <div className="consumo-filtro">
                <label htmlFor="consumo-projeto">Projeto/OS *</label>
                <select id="consumo-projeto" value={projetoId} onChange={(e) => escolher(e.target.value)} required>
                    <option value="">Selecione o Projeto/OS</option>
                    {projetos.map((p) => (
                        <option key={p.id} value={p.id}>{p.codigo} — {p.nome}</option>
                    ))}
                </select>
            </div>

            {erro && (
                <div className="consumo-erro" role="alert">
                    <p>{erro}</p>
                    {projetoId && <button type="button" onClick={recarregar}>Tentar novamente</button>}
                </div>
            )}

            {!projetoId && !erro && (
                <p className="consumo-estado">Selecione um Projeto/OS para ver o consumo de materiais e as horas apontadas.</p>
            )}

            {carregando && <p className="consumo-estado" role="status">Carregando consumo...</p>}

            {dados && (
                <>
                    <div className="consumo-cards">
                        <div className="consumo-card">
                            <span>Materiais previstos</span>
                            <strong>{dados.materiaisPrevistos}</strong>
                            <small>itens na lista de materiais</small>
                        </div>
                        <div className="consumo-card alerta">
                            <span>Materiais fora do previsto</span>
                            <strong>{dados.materiaisForaDoPrevisto}</strong>
                            <small>acima do previsto ou fora da lista</small>
                        </div>
                        <div className="consumo-card positivo">
                            <span>Horas apontadas</span>
                            <strong>{formatarHoras(dados.horasApontadas)}</strong>
                            <small>{ehProjeto ? 'soma do projeto e das suas OS' : 'somente desta OS'}</small>
                        </div>
                    </div>

                    <h2 className="consumo-subtitulo">Materiais do {ehProjeto ? 'projeto' : 'Projeto/OS'}</h2>

                    {!dados.itens.length ? (
                        <p className="consumo-estado">
                            Nenhum material previsto ou baixado para {dados.codigo}. Cadastre a lista de materiais em Projetos e OS.
                        </p>
                    ) : (
                        <div className="consumo-tabela" role="region" aria-label="Materiais do projeto" tabIndex={0}>
                            <table>
                                <thead>
                                    <tr>
                                        <th>Material</th>
                                        <th>Unidade</th>
                                        <th className="num">Previsto</th>
                                        <th className="num">Baixado</th>
                                        <th className="num">Devolvido</th>
                                        <th className="num">Consumido</th>
                                        <th className="num">Diferença</th>
                                        <th>Situação</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {dados.itens.map((item) => (
                                        <tr key={item.materialId}>
                                            <td><strong>{item.material}</strong></td>
                                            <td>{item.unidade || '—'}</td>
                                            <td className="num">{item.previsto == null ? '—' : formatarQuantidade(item.previsto)}</td>
                                            <td className="num">{formatarQuantidade(item.baixado)}</td>
                                            <td className="num">{formatarQuantidade(item.devolvido)}</td>
                                            <td className="num">{formatarQuantidade(item.consumido)}</td>
                                            <td className={`num${item.diferenca < 0 ? ' negativo' : ''}`}>
                                                {item.diferenca == null ? '—' : item.diferenca.toLocaleString('pt-BR')}
                                            </td>
                                            <td>
                                                <span className={`consumo-situacao${classeSituacao[item.situacao] || ''}`}>
                                                    {item.situacao}
                                                </span>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                    <p className="consumo-nota">Consumido = baixado − devolvido. Diferença = previsto − consumido.</p>
                </>
            )}
        </section>
    );
}
