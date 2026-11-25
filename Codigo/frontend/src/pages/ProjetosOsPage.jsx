import { useEffect, useState } from 'react';
import { buscarClientes, buscarProjetosOs, cadastrarProjetoOs, atualizarProjetoOs, mensagemDeErro } from '../services/solicitacoesApi';
import { formatarData } from '../utils/formatacao';
import ListaMateriaisProjeto from './ListaMateriaisProjeto';
import '../styles/solicitacaoMaterial.css';
import '../styles/formulariosProjeto.css';
import '../styles/projetosOs.css';

const vazio = { codigo: '', nome: '', tipo: 'PROJETO', projetoPaiId: '', clienteId: '', clienteNome: '',
    clienteDocumento: '', descricao: '', dataInicio: '', prazoEntrega: '', ativo: true };

export default function ProjetosOsPage() {
    const [registros, setRegistros] = useState([]);
    const [clientes, setClientes] = useState([]);
    const [dados, setDados] = useState(vazio);
    const [editandoId, setEditandoId] = useState(null);
    const [busca, setBusca] = useState('');
    const [tipoFiltro, setTipoFiltro] = useState('');
    const [projetoFiltro, setProjetoFiltro] = useState('');
    const [situacao, setSituacao] = useState('');
    const [carregando, setCarregando] = useState(true);
    const [salvando, setSalvando] = useState(false);
    const [mensagem, setMensagem] = useState('');
    // RF19 (T1): Projeto/OS com a lista de materiais aberta.
    const [projetoMateriais, setProjetoMateriais] = useState(null);

    async function carregar() {
        setCarregando(true);
        try { setRegistros(await buscarProjetosOs()); }
        catch (erro) { setMensagem(mensagemDeErro(erro, 'Não foi possível carregar os projetos e OS.')); }
        finally { setCarregando(false); }
    }
    useEffect(() => {
        let ativo = true;
        buscarProjetosOs().then(lista => { if (ativo) setRegistros(lista); })
            .catch(erro => { if (ativo) setMensagem(mensagemDeErro(erro, 'Não foi possível carregar os projetos e OS.')); })
            .finally(() => { if (ativo) setCarregando(false); });
        // O cliente do projeto vem do cadastro de clientes (T1).
        buscarClientes().then(lista => { if (ativo) setClientes(lista); })
            .catch(erro => { if (ativo) setMensagem(mensagemDeErro(erro, 'Não foi possível carregar os clientes.')); });
        return () => { ativo = false; };
    }, []);

    const projetos = registros.filter(p => p.tipo === 'PROJETO' || !p.tipo);
    const projetoPai = projetos.find(p => String(p.id) === String(dados.projetoPaiId));
    const clienteEscolhido = clientes.find(c => String(c.id) === String(dados.clienteId));
    const filtrados = registros.filter(p => {
        const texto = [p.codigo, p.nome, p.clienteNome, p.projetoPai?.codigo, p.projetoPai?.nome].join(' ').toLocaleLowerCase('pt-BR');
        return texto.includes(busca.trim().toLocaleLowerCase('pt-BR'))
            && (!tipoFiltro || p.tipo === tipoFiltro)
            && (!situacao || String(p.ativo) === situacao)
            && (!projetoFiltro || String(p.projetoPai?.id || p.id) === projetoFiltro);
    });
    function campo(event) {
        const { name, value, checked, type } = event.target;
        setDados(atual => ({ ...atual, [name]: type === 'checkbox' ? checked : value }));
        setMensagem('');
    }
    function limpar() { setDados({ ...vazio }); setEditandoId(null); }
    function editar(p) {
        setDados({ codigo: p.codigo, nome: p.nome, tipo: p.tipo || 'PROJETO', projetoPaiId: p.projetoPai?.id || '',
            clienteId: p.clienteId || '', clienteNome: p.clienteNome || '', clienteDocumento: p.clienteDocumento || '', descricao: p.descricao || '',
            dataInicio: p.dataInicio || '', prazoEntrega: p.prazoEntrega || '', ativo: p.ativo });
        setEditandoId(p.id);
        setMensagem('');
    }
    async function salvar(event) {
        event.preventDefault();
        if (salvando) return;
        if (!dados.codigo.trim() || !dados.nome.trim() || (dados.tipo === 'PROJETO' && !dados.clienteId)
                || (dados.tipo === 'OS' && !dados.projetoPaiId)) {
            setMensagem('Preencha os campos obrigatórios do projeto ou da OS.'); return;
        }
        if (dados.dataInicio && dados.prazoEntrega && dados.prazoEntrega < dados.dataInicio) {
            setMensagem('O prazo de entrega não pode ser anterior à data de início.'); return;
        }
        setSalvando(true);
        const payload = { ...dados, codigo: dados.codigo.trim(), nome: dados.nome.trim(),
            projetoPaiId: dados.tipo === 'OS' ? Number(dados.projetoPaiId) : null,
            clienteId: dados.tipo === 'PROJETO' ? Number(dados.clienteId) : null,
            dataInicio: dados.dataInicio || null, prazoEntrega: dados.prazoEntrega || null };
        try {
            const salvo = editandoId ? await atualizarProjetoOs(editandoId, payload) : await cadastrarProjetoOs(payload);
            // Recarrega também os dados do cliente que foram propagados às OS.
            try { setRegistros(await buscarProjetosOs()); }
            catch { setRegistros(atual => [...atual.filter(p => p.id !== salvo.id), salvo]); }
            limpar();
            setMensagem(`${salvo.tipo === 'OS' ? 'Ordem de serviço' : 'Projeto'} ${salvo.codigo} salvo com sucesso.`);
        } catch (erro) { setMensagem(mensagemDeErro(erro, 'Não foi possível salvar o registro.')); }
        finally { setSalvando(false); }
    }

    if (projetoMateriais) {
        return (
            <section className="solicitacao-material formulario-projeto-page projetos-os-page">
                <ListaMateriaisProjeto projeto={projetoMateriais} aoFechar={() => setProjetoMateriais(null)} />
            </section>
        );
    }

    return (
        <section className="solicitacao-material formulario-projeto-page projetos-os-page">
            <header className="solicitacao-material-titulo">
                <span className="formulario-page-label">Gestão de projetos</span>
                <h1>Projetos e OS</h1>
                <p>Cadastre o projeto do cliente e organize suas ordens de serviço.</p>
            </header>
            {mensagem && <p className="mensagem-formulario" role="status">{mensagem}</p>}
            <div className="projetos-os-grid">
                <form className="formulario-solicitacao" onSubmit={salvar}>
                    <div className="formulario-cabecalho">
                        <h2>{editandoId ? 'Editar cadastro' : 'Novo cadastro'}</h2>
                        <p>Campos com * são obrigatórios.</p>
                    </div>
                    <fieldset className="projeto-campos" disabled={salvando}>
                        <legend className="projeto-sr-only">Dados do projeto ou ordem de serviço</legend>
                        <div className="formulario-grid">
                            <div className="campo-formulario campo-completo">
                                <label htmlFor="projeto-tipo">Tipo *</label>
                                <select id="projeto-tipo" name="tipo" value={dados.tipo} onChange={campo} disabled={Boolean(editandoId)}>
                                    <option value="PROJETO">Projeto do cliente</option><option value="OS">Ordem de serviço</option>
                                </select>
                            </div>
                            {dados.tipo === 'OS' && <div className="campo-formulario campo-completo">
                                <label htmlFor="projeto-pai">Projeto relacionado *</label>
                                <select id="projeto-pai" name="projetoPaiId" value={dados.projetoPaiId} onChange={campo} required disabled={Boolean(editandoId)}>
                                    <option value="">Selecione o projeto</option>
                                    {projetos.filter(p => p.ativo || String(p.id) === String(dados.projetoPaiId)).map(p =>
                                        <option key={p.id} value={p.id}>{p.codigo} — {p.nome}{!p.ativo ? ' (inativo)' : ''}</option>)}
                                </select>
                                <small>{projetoPai ? `Cliente: ${projetoPai.clienteNome || 'Não informado'}` : 'Cadastre um projeto ativo antes de criar sua OS.'}</small>
                                {editandoId && <small>O vínculo com o projeto é mantido após o cadastro.</small>}
                            </div>}
                            <div className="campo-formulario">
                                <label htmlFor="projeto-codigo">Código *</label>
                                <input id="projeto-codigo" name="codigo" value={dados.codigo} onChange={campo} maxLength={60} placeholder={dados.tipo === 'OS' ? 'OS-004' : 'PROJ-004'} required />
                            </div>
                            <div className="campo-formulario">
                                <label htmlFor="projeto-nome">Nome *</label>
                                <input id="projeto-nome" name="nome" value={dados.nome} onChange={campo} maxLength={150} required />
                            </div>
                            {dados.tipo === 'PROJETO' && <>
                                <div className="campo-formulario campo-completo">
                                    <label htmlFor="projeto-cliente">Cliente *</label>
                                    <select id="projeto-cliente" name="clienteId" value={dados.clienteId} onChange={campo} required>
                                        <option value="">Selecione o cliente</option>
                                        {clientes.filter(c => c.ativo || String(c.id) === String(dados.clienteId)).map(c =>
                                            <option key={c.id} value={c.id}>{c.nome}{!c.ativo ? ' (inativo)' : ''}</option>)}
                                    </select>
                                    {editandoId && !dados.clienteId && dados.clienteNome &&
                                        <small>Cadastro antigo com o cliente “{dados.clienteNome}” digitado. Selecione o cliente cadastrado.</small>}
                                    {!clientes.length && <small>Nenhum cliente cadastrado. O Comercial cadastra os clientes na tela Clientes.</small>}
                                </div>
                                <div className="campo-formulario campo-completo">
                                    <label htmlFor="projeto-documento">Documento do cliente</label>
                                    <input id="projeto-documento" value={clienteEscolhido?.cpfCnpj || ''} readOnly placeholder="Preenchido pelo cadastro do cliente" />
                                </div>
                            </>}
                            <div className="campo-formulario">
                                <label htmlFor="projeto-inicio">Data de início</label>
                                <input id="projeto-inicio" name="dataInicio" type="date" value={dados.dataInicio} onChange={campo} />
                            </div>
                            <div className="campo-formulario">
                                <label htmlFor="projeto-entrega">Prazo de entrega</label>
                                <input id="projeto-entrega" name="prazoEntrega" type="date" min={dados.dataInicio || undefined} value={dados.prazoEntrega} onChange={campo} />
                            </div>
                            <div className="campo-formulario campo-completo">
                                <label htmlFor="projeto-descricao">Descrição do escopo</label>
                                <textarea id="projeto-descricao" name="descricao" value={dados.descricao} onChange={campo} maxLength={2000} rows={4} placeholder="Descreva o serviço e as entregas previstas" />
                            </div>
                            <label className="projeto-ativo campo-completo">
                                <input type="checkbox" name="ativo" checked={dados.ativo} onChange={campo} /> Registro ativo
                            </label>
                        </div>
                        <div className="formulario-acoes">
                            <button type="button" className="btn-secundario" onClick={limpar}>{editandoId ? 'Cancelar edição' : 'Limpar'}</button>
                            <button type="submit" className="btn-confirmar">{salvando ? 'Salvando...' : editandoId ? 'Salvar alterações' : 'Cadastrar'}</button>
                        </div>
                    </fieldset>
                </form>

                <section className="formulario-solicitacao projeto-lista" aria-labelledby="projeto-lista-titulo">
                    <div className="formulario-cabecalho"><h2 id="projeto-lista-titulo">Cadastros e vínculos</h2><p>Localize projetos por código, nome ou cliente e consulte suas OS.</p></div>
                    <div className="formulario-grid projeto-filtros">
                        <div className="campo-formulario campo-completo"><label htmlFor="projeto-busca">Pesquisar</label>
                            <input id="projeto-busca" value={busca} onChange={e => setBusca(e.target.value)} placeholder="Código, nome, cliente ou projeto..." /></div>
                        <div className="campo-formulario"><label htmlFor="projeto-filtro-tipo">Tipo</label>
                            <select id="projeto-filtro-tipo" value={tipoFiltro} onChange={e => setTipoFiltro(e.target.value)}>
                                <option value="">Todos</option><option value="PROJETO">Projetos</option><option value="OS">Ordens de serviço</option>
                            </select></div>
                        <div className="campo-formulario"><label htmlFor="projeto-filtro-status">Situação</label>
                            <select id="projeto-filtro-status" value={situacao} onChange={e => setSituacao(e.target.value)}>
                                <option value="">Todas</option><option value="true">Ativos</option><option value="false">Inativos</option>
                            </select></div>
                        <div className="campo-formulario campo-completo"><label htmlFor="projeto-filtro-pai">Projeto e suas OS</label>
                            <select id="projeto-filtro-pai" value={projetoFiltro} onChange={e => setProjetoFiltro(e.target.value)}>
                                <option value="">Todos os projetos</option>{projetos.map(p => <option key={p.id} value={p.id}>{p.codigo} — {p.nome}</option>)}
                            </select></div>
                    </div>
                    <div className="projeto-lista-topo"><span>{filtrados.length} registro(s)</span>
                        <button type="button" className="btn-secundario" disabled={carregando || salvando} onClick={carregar}>Atualizar lista</button></div>
                    {carregando ? <p className="formulario-carregando" role="status">Carregando cadastros...</p>
                        : !filtrados.length ? <p className="projeto-vazio">Nenhum projeto ou OS encontrado.</p>
                        : <div className="projeto-cartoes">{filtrados.map(p => <article className="projeto-cartao" key={p.id}>
                            <div className="projeto-cartao-topo"><span className="projeto-codigo">{p.tipo === 'OS' ? 'OS' : 'PROJETO'} · {p.codigo}</span>
                                <span className={`projeto-status${p.ativo ? ' ativo' : ''}`}>{p.ativo ? 'Ativo' : 'Inativo'}</span></div>
                            <h3>{p.nome}</h3><p>Cliente: {p.clienteNome || 'Não informado'}</p>
                            {p.projetoPai && <p>Projeto: {p.projetoPai.codigo} — {p.projetoPai.nome}</p>}
                            {p.tipo !== 'OS' && <p>{registros.filter(os => os.projetoPai?.id === p.id).length} ordem(ns) de serviço vinculada(s)</p>}
                            {p.prazoEntrega && <p>Entrega: {formatarData(p.prazoEntrega)}</p>}
                            {p.descricao && <p className="projeto-escopo">{p.descricao}</p>}
                            <div className="projeto-cartao-acoes">
                                <button type="button" className="btn-secundario" disabled={salvando} aria-label={`Editar ${p.codigo}`} onClick={() => editar(p)}>Editar</button>
                                {p.tipo !== 'OS' && <button type="button" className="btn-secundario" onClick={() => setProjetoFiltro(String(p.id))}>Ver projeto e OS</button>}
                                <button type="button" className="btn-secundario" disabled={salvando} aria-label={`Materiais previstos de ${p.codigo}`} onClick={() => setProjetoMateriais(p)}>Materiais previstos</button>
                            </div>
                        </article>)}</div>}
                </section>
            </div>
        </section>
    );
}
