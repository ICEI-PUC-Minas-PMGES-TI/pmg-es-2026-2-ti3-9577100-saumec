import { useEffect, useState } from 'react';
import { buscarComparativoProjetos, mensagemDeErro } from '../services/solicitacoesApi';
import { formatarHoras, formatarMoeda } from '../utils/formatacao';
import '../styles/consumoProjetos.css';

const semCompra = (n) => `${n} ${n === 1 ? 'material' : 'materiais'} sem compra`;

// RF41 (T4): comparativo do projeto. Tela só de consulta (Gestor e Administrador).
export default function ComparativoProjetoPage() {
    const [busca, setBusca] = useState('');
    const [termo, setTermo] = useState('');
    const [consulta, setConsulta] = useState({ dados: null, erro: '', carregando: true });
    const [tentativa, setTentativa] = useState(0);

    // Espera o usuário parar de digitar antes de consultar.
    useEffect(() => {
        const espera = setTimeout(() => setTermo(busca.trim()), 300);
        return () => clearTimeout(espera);
    }, [busca]);

    useEffect(() => {
        let ativo = true;
        buscarComparativoProjetos(termo)
            .then((dados) => { if (ativo) setConsulta({ dados, erro: '', carregando: false }); })
            .catch((erro) => {
                if (ativo) setConsulta({
                    dados: null, carregando: false,
                    erro: mensagemDeErro(erro, 'Não foi possível carregar o comparativo. Tente novamente.'),
                });
            });
        return () => { ativo = false; };
    }, [termo, tentativa]);

    function recarregar() {
        setConsulta({ dados: null, erro: '', carregando: true });
        setTentativa((valor) => valor + 1);
    }

    const { dados, erro, carregando } = consulta;
    const saldoNegativo = dados && Number(dados.saldo) < 0;

    return (
        <section className="consumo-page" aria-labelledby="comparativo-titulo">
            <header className="consumo-topo">
                <span>Gestão</span>
                <h1 id="comparativo-titulo">Comparativo do projeto</h1>
                <p>Compare o valor vendido com o custo dos materiais consumidos e as horas apontadas.</p>
            </header>

            {erro && (
                <div className="consumo-erro" role="alert">
                    <p>{erro}</p>
                    <button type="button" onClick={recarregar}>Tentar novamente</button>
                </div>
            )}

            {dados && (
                <div className="consumo-cards quatro">
                    <div className="consumo-card">
                        <span>Valor vendido</span>
                        <strong>{formatarMoeda(dados.valorVendido)}</strong>
                        <small>soma dos projetos exibidos</small>
                    </div>
                    <div className="consumo-card alerta">
                        <span>Custo dos materiais</span>
                        <strong>{formatarMoeda(dados.custoMateriais)}</strong>
                        <small>
                            consumo × última compra
                            {dados.materiaisSemCompra > 0 && ` · ${semCompra(dados.materiaisSemCompra)}`}
                        </small>
                    </div>
                    <div className={`consumo-card ${saldoNegativo ? 'negativo' : 'positivo'}`}>
                        <span>Saldo</span>
                        <strong>{formatarMoeda(dados.saldo)}</strong>
                        <small>vendido − materiais</small>
                    </div>
                    <div className="consumo-card">
                        <span>Horas apontadas</span>
                        <strong>{formatarHoras(dados.horasApontadas)}</strong>
                        <small>sem valor por hora</small>
                    </div>
                </div>
            )}

            <h2 className="consumo-subtitulo">Projetos</h2>
            <div className="consumo-filtro">
                <label htmlFor="comparativo-busca">Pesquisar</label>
                <input id="comparativo-busca" value={busca} onChange={(e) => setBusca(e.target.value)}
                    placeholder="Código, projeto ou cliente" />
            </div>

            {carregando && <p className="consumo-estado" role="status">Carregando comparativo...</p>}

            {dados && (!dados.projetos.length ? (
                <p className="consumo-estado">Nenhum projeto encontrado.</p>
            ) : (
                <>
                    <div className="consumo-tabela" role="region" aria-label="Comparativo por projeto" tabIndex={0}>
                        <table>
                            <thead>
                                <tr>
                                    <th>Projeto/OS</th>
                                    <th>Cliente</th>
                                    <th className="num">Valor vendido</th>
                                    <th className="num">Custo dos materiais</th>
                                    <th className="num">Saldo</th>
                                    <th className="num">Horas</th>
                                </tr>
                            </thead>
                            <tbody>
                                {dados.projetos.map((p) => (
                                    <tr key={p.projetoId}>
                                        <td><strong>{p.codigo}</strong><small>{p.nome}</small></td>
                                        <td>{p.cliente || '—'}</td>
                                        <td className="num">{formatarMoeda(p.valorVendido)}</td>
                                        <td className="num">
                                            {formatarMoeda(p.custoMateriais)}
                                            {p.materiaisSemCompra > 0 && <small className="aviso">{semCompra(p.materiaisSemCompra)}</small>}
                                        </td>
                                        <td className={`num${Number(p.saldo) < 0 ? ' negativo' : ''}`}>{formatarMoeda(p.saldo)}</td>
                                        <td className="num">{formatarHoras(p.horasApontadas, false)}</td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                    <p className="consumo-nota">
                        Exibindo {dados.projetos.length} {dados.projetos.length === 1 ? 'projeto' : 'projetos'}, cada um somado às suas OS.
                        O custo usa o valor unitário final da compra mais recente de cada material; material sem compra entra com custo zero.
                    </p>
                </>
            ))}
        </section>
    );
}
