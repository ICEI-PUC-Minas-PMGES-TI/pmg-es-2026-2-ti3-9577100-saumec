import { useEffect, useState } from 'react';
import { buscarProjetosOs, buscarPrazosInternos, salvarPrazosInternos, mensagemDeErro } from '../services/solicitacoesApi';
import { hojeISO } from '../utils/formatacao';
import '../styles/solicitacaoMaterial.css';
import '../styles/formulariosProjeto.css';
import '../styles/prazosInternos.css';

const linhaVazia = () => ({ setor: '', prazo: '' });

export default function PrazosInternosPage() {
    const [projetos, setProjetos] = useState([]);
    const [projetoId, setProjetoId] = useState('');
    const [linhas, setLinhas] = useState([linhaVazia()]);
    const [originais, setOriginais] = useState([]);
    const [carregando, setCarregando] = useState(false);
    const [carregado, setCarregado] = useState(false);
    const [salvando, setSalvando] = useState(false);
    const [mensagem, setMensagem] = useState('');

    useEffect(() => {
        buscarProjetosOs().then(lista => setProjetos(lista.filter(p => p.ativo)))
            .catch(erro => setMensagem(mensagemDeErro(erro, 'Não foi possível carregar os projetos/OS.')));
    }, []);

    useEffect(() => {
        if (!projetoId) return;
        let ativo = true;
        buscarPrazosInternos(projetoId).then(lista => {
            if (!ativo) return;
            setLinhas(lista.length ? lista : [linhaVazia()]);
            setOriginais(lista.map(p => ({ ...p })));
            setCarregado(true);
        }).catch(erro => {
            if (ativo) setMensagem(mensagemDeErro(erro, 'Não foi possível carregar os prazos. Selecione novamente o projeto para tentar.'));
        }).finally(() => { if (ativo) setCarregando(false); });
        return () => { ativo = false; };
    }, [projetoId]);

    function selecionarProjeto(event) {
        setProjetoId(event.target.value);
        setLinhas([linhaVazia()]);
        setOriginais([]);
        setCarregando(Boolean(event.target.value));
        setCarregado(false);
        setMensagem('');
    }
    function atualizar(indice, campo, valor) {
        setLinhas(atual => atual.map((linha, i) => i === indice ? { ...linha, [campo]: valor } : linha));
        setMensagem('');
    }
    async function salvar(event) {
        event.preventDefault();
        const setores = linhas.map(l => l.setor.trim().toLocaleLowerCase('pt-BR'));
        if (new Set(setores).size !== setores.length) {
            setMensagem('Cada setor deve ter apenas um prazo por Projeto/OS.');
            return;
        }
        setSalvando(true);
        setMensagem('');
        try {
            const salvos = await salvarPrazosInternos(projetoId, linhas.map(l => ({ setor: l.setor.trim(), prazo: l.prazo })));
            setLinhas(salvos);
            setOriginais(salvos.map(p => ({ ...p })));
            setMensagem('Prazos internos salvos com sucesso.');
        } catch (erro) {
            setMensagem(mensagemDeErro(erro, 'Não foi possível salvar os prazos.'));
        } finally { setSalvando(false); }
    }

    return (
        <section className="solicitacao-material formulario-projeto-page prazos-internos">
            <div className="solicitacao-material-titulo">
                <span className="formulario-page-label">Planejamento de projetos</span>
                <h1>Prazos internos</h1>
                <p>Defina a data limite de cada setor envolvido no Projeto/OS.</p>
            </div>
            {mensagem && <p className="mensagem-formulario" role="status">{mensagem}</p>}
            <form className="formulario-solicitacao" onSubmit={salvar}>
                <div className="formulario-cabecalho">
                    <h2>Projeto e planejamento</h2>
                    <p>Selecione o projeto e organize os prazos dos setores. Campos com * são obrigatórios.</p>
                </div>
                <div className="campo-formulario prazo-projeto">
                    <label htmlFor="projeto-prazos">Projeto/OS *</label>
                    <select id="projeto-prazos" value={projetoId} onChange={selecionarProjeto} required disabled={salvando}>
                        <option value="">Selecione o Projeto/OS</option>
                        {projetos.map(p => <option key={p.id} value={p.id}>{p.codigo} — {p.nome}</option>)}
                    </select>
                    {!projetos.length && <small>Nenhum Projeto/OS ativo disponível. Verifique o cadastro de projetos.</small>}
                </div>
                {carregando && <p className="formulario-carregando" role="status">Carregando prazos...</p>}
                <fieldset disabled={!projetoId || !carregado || carregando || salvando}>
                    <legend>Setores envolvidos</legend>
                    {linhas.map((linha, indice) => (
                        <div className="prazo-linha" key={indice}>
                            <div className="campo-formulario">
                                <label htmlFor={`setor-${indice}`}>Setor *</label>
                                <input id={`setor-${indice}`} value={linha.setor} maxLength={100} required
                                    placeholder="Ex.: Engenharia, Compras, Produção" onChange={e => atualizar(indice, 'setor', e.target.value)} />
                            </div>
                            <div className="campo-formulario">
                                <label htmlFor={`prazo-${indice}`}>Prazo interno *</label>
                                <input id={`prazo-${indice}`} type="date" value={linha.prazo} required
                                    min={originais.some(p => p.id === linha.id && p.prazo === linha.prazo) && linha.prazo < hojeISO() ? linha.prazo : hojeISO()}
                                    onChange={e => atualizar(indice, 'prazo', e.target.value)} />
                                {linha.prazo && linha.prazo < hojeISO() && <small>Prazo vencido</small>}
                            </div>
                            <button type="button" className="btn-secundario" disabled={linhas.length === 1}
                                aria-label={`Remover setor ${linha.setor || indice + 1}`}
                                onClick={() => setLinhas(atual => atual.filter((_, i) => i !== indice))}>Remover</button>
                        </div>
                    ))}
                    <div className="formulario-acoes">
                        <button className="btn-secundario" type="button" onClick={() => setLinhas(atual => [...atual, linhaVazia()])}>Adicionar setor</button>
                        <button className="btn-confirmar" type="submit">{salvando ? 'Salvando...' : 'Salvar prazos'}</button>
                    </div>
                </fieldset>
            </form>
        </section>
    );
}
