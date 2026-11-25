import { useEffect, useMemo, useState } from 'react';
import {
    buscarApontamentosHoras,
    buscarProjetosOs,
    criarApontamentoHoras,
    mensagemDeErro,
} from '../services/solicitacoesApi';
import { formatarData, hojeISO } from '../utils/formatacao';
import '../styles/solicitacaoMaterial.css';
import '../styles/formulariosProjeto.css';
import '../styles/apontamentoHoras.css';

const novoApontamento = () => ({
    projetoOsId: '',
    data: hojeISO(),
    horas: '',
    atividade: '',
});

export default function ApontamentoHorasPage({ usuario }) {
    const [projetos, setProjetos] = useState([]);
    const [apontamentos, setApontamentos] = useState([]);
    const [dados, setDados] = useState(novoApontamento);
    const [carregando, setCarregando] = useState(true);
    const [salvando, setSalvando] = useState(false);
    const [mensagem, setMensagem] = useState('');

    async function carregar() {
        setCarregando(true);
        try {
            const [listaProjetos, listaApontamentos] = await Promise.all([
                buscarProjetosOs(),
                buscarApontamentosHoras(),
            ]);
            setProjetos(listaProjetos.filter((projeto) => projeto.ativo));
            setApontamentos(listaApontamentos);
            setMensagem('');
        } catch (erro) {
            setMensagem(mensagemDeErro(erro, 'Não foi possível carregar os apontamentos de horas.'));
        } finally {
            setCarregando(false);
        }
    }

    useEffect(() => {
        let ativo = true;
        Promise.all([buscarProjetosOs(), buscarApontamentosHoras()])
            .then(([listaProjetos, listaApontamentos]) => {
                if (!ativo) return;
                setProjetos(listaProjetos.filter((projeto) => projeto.ativo));
                setApontamentos(listaApontamentos);
            })
            .catch((erro) => {
                if (ativo) setMensagem(mensagemDeErro(erro, 'Não foi possível carregar os apontamentos de horas.'));
            })
            .finally(() => {
                if (ativo) setCarregando(false);
            });
        return () => { ativo = false; };
    }, []);

    const totalHoras = useMemo(
        () => apontamentos.reduce((total, item) => total + Number(item.horas), 0),
        [apontamentos]
    );

    function atualizarCampo(event) {
        const { name, value } = event.target;
        setDados((atual) => ({ ...atual, [name]: value }));
        setMensagem('');
    }

    async function salvar(event) {
        event.preventDefault();
        if (salvando) return;
        setSalvando(true);
        setMensagem('');
        try {
            const criado = await criarApontamentoHoras({
                ...dados,
                projetoOsId: Number(dados.projetoOsId),
                horas: Number(dados.horas),
            });
            setApontamentos((atuais) => [criado, ...atuais]);
            setDados(novoApontamento());
            setMensagem('Apontamento registrado com sucesso.');
        } catch (erro) {
            setMensagem(mensagemDeErro(erro, 'Não foi possível registrar o apontamento.'));
        } finally {
            setSalvando(false);
        }
    }

    return (
        <section className="solicitacao-material formulario-projeto-page apontamento-horas-page">
            <header className="solicitacao-material-titulo">
                <span className="formulario-page-label">Registro de mão de obra</span>
                <h1>Apontamento de horas</h1>
                <p>Registre as horas trabalhadas em um Projeto/OS e consulte seu histórico.</p>
            </header>

            {mensagem && <p className="mensagem-formulario" role="status">{mensagem}</p>}

            <div className="apontamento-horas-grade">
                <form className="formulario-solicitacao" onSubmit={salvar}>
                    <div className="formulario-cabecalho">
                        <h2>Novo apontamento</h2>
                        <p>Informe o Projeto/OS, a data, o tempo dedicado e a atividade realizada.</p>
                    </div>
                    <fieldset disabled={salvando || carregando}>
                        <legend className="apontamento-horas-sr-only">Dados do apontamento</legend>
                        <div className="formulario-grid">
                            <div className="campo-formulario campo-completo">
                                <label htmlFor="apontamento-projeto">Projeto/OS *</label>
                                <select id="apontamento-projeto" name="projetoOsId" value={dados.projetoOsId}
                                    onChange={atualizarCampo} required>
                                    <option value="">Selecione o Projeto/OS</option>
                                    {projetos.map((projeto) => (
                                        <option key={projeto.id} value={projeto.id}>
                                            {projeto.tipo === 'OS' ? 'OS' : 'Projeto'} · {projeto.codigo} — {projeto.nome}
                                        </option>
                                    ))}
                                </select>
                                {!projetos.length && !carregando && (
                                    <small>Nenhum Projeto/OS ativo disponível para apontamento.</small>
                                )}
                            </div>
                            <div className="campo-formulario">
                                <label htmlFor="apontamento-data">Data *</label>
                                <input id="apontamento-data" name="data" type="date" max={hojeISO()}
                                    value={dados.data} onChange={atualizarCampo} required />
                            </div>
                            <div className="campo-formulario">
                                <label htmlFor="apontamento-horas">Horas *</label>
                                <input id="apontamento-horas" name="horas" type="number" min="0.01"
                                    max="24" step="0.01" value={dados.horas} onChange={atualizarCampo}
                                    placeholder="Ex.: 2,5" required />
                                <small>De 0,01 a 24 horas, com até duas casas decimais.</small>
                            </div>
                            <div className="campo-formulario campo-completo">
                                <label htmlFor="apontamento-atividade">Atividade realizada *</label>
                                <textarea id="apontamento-atividade" name="atividade" value={dados.atividade}
                                    onChange={atualizarCampo} maxLength={500} rows={4}
                                    placeholder="Descreva brevemente o trabalho realizado" required />
                            </div>
                        </div>
                        <div className="formulario-acoes">
                            <button type="submit" className="btn-confirmar" disabled={salvando || carregando || !projetos.length}>
                                {salvando ? 'Registrando...' : 'Registrar horas'}
                            </button>
                        </div>
                    </fieldset>
                </form>

                <section className="formulario-solicitacao apontamento-horas-historico"
                    aria-labelledby="apontamentos-historico-titulo">
                    <div className="formulario-cabecalho">
                        <h2 id="apontamentos-historico-titulo">Meus apontamentos</h2>
                        <p>Exibindo os lançamentos de {usuario?.nome || 'seu usuário'}.</p>
                    </div>
                    <div className="apontamento-horas-resumo">
                        <span><strong>{apontamentos.length}</strong> lançamento(s)</span>
                        <span><strong>{totalHoras.toLocaleString('pt-BR', { maximumFractionDigits: 2 })}</strong> horas</span>
                        <button type="button" className="btn-secundario" disabled={carregando || salvando}
                            onClick={carregar}>Atualizar</button>
                    </div>
                    {carregando ? (
                        <p className="formulario-carregando" role="status">Carregando seus apontamentos...</p>
                    ) : !apontamentos.length ? (
                        <p className="apontamento-horas-vazio">Você ainda não registrou horas trabalhadas.</p>
                    ) : (
                        <div className="apontamento-horas-tabela-wrap">
                            <table className="apontamento-horas-tabela">
                                <thead>
                                    <tr>
                                        <th scope="col">Data</th>
                                        <th scope="col">Projeto/OS</th>
                                        <th scope="col">Horas</th>
                                        <th scope="col">Atividade</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {apontamentos.map((item) => (
                                        <tr key={item.id}>
                                            <td>{formatarData(item.data)}</td>
                                            <td>
                                                <strong>{item.tipoProjetoOs === 'OS' ? 'OS' : 'Projeto'} · {item.codigoProjetoOs}</strong>
                                                <span>{item.nomeProjetoOs}</span>
                                            </td>
                                            <td>{Number(item.horas).toLocaleString('pt-BR', { maximumFractionDigits: 2 })}</td>
                                            <td className="apontamento-horas-atividade">{item.atividade}</td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                </section>
            </div>
        </section>
    );
}
