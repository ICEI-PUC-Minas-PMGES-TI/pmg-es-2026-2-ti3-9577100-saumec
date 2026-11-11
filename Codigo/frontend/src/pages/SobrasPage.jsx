import { useEffect, useMemo, useState } from 'react';
import { buscarMateriaisCatalogo, buscarProjetosOs, buscarSobras, registrarSobra, devolverSobra, mensagemDeErro } from '../services/solicitacoesApi';
import '../styles/sobrasPage.css';

function SobrasPage() {
    const [materiais, setMateriais] = useState([]);
    const [projetos, setProjetos] = useState([]);
    const [sobras, setSobras] = useState([]);
    const [form, setForm] = useState({ materialId: '', projetoOsId: '', quantidade: '', observacao: '' });
    const [busca, setBusca] = useState('');
    const [situacao, setSituacao] = useState('todas');
    const [mensagem, setMensagem] = useState('Carregando dados...');
    const [carregando, setCarregando] = useState(true);
    const [salvando, setSalvando] = useState(false);

    async function carregar() {
        setCarregando(true);
        try {
            const [listaMateriais, listaProjetos, listaSobras] = await Promise.all([
                buscarMateriaisCatalogo(), buscarProjetosOs(), buscarSobras()
            ]);
            setMateriais(listaMateriais.filter((material) => material.ativo !== false));
            setProjetos(listaProjetos.filter((projeto) => projeto.ativo !== false));
            setSobras(listaSobras);
            setMensagem('');
        } catch (erro) {
            setMensagem(mensagemDeErro(erro, 'Não foi possível carregar as sobras.'));
        } finally {
            setCarregando(false);
        }
    }

    useEffect(() => { carregar(); }, []);

    const filtradas = useMemo(() => sobras.filter((sobra) => {
        const termo = busca.toLocaleLowerCase('pt-BR').trim();
        const texto = `${sobra.material?.nome || ''} ${sobra.projetoOs?.codigo || ''} ${sobra.projetoOs?.nome || ''}`.toLocaleLowerCase('pt-BR');
        return (!termo || texto.includes(termo))
            && (situacao === 'todas' || (situacao === 'devolvidas' ? sobra.devolvida : !sobra.devolvida));
    }), [sobras, busca, situacao]);

    async function registrar(event) {
        event.preventDefault();
        setSalvando(true);
        try {
            await registrarSobra({ ...form, materialId: Number(form.materialId), projetoOsId: Number(form.projetoOsId), quantidade: Number(form.quantidade) });
            setForm({ materialId: '', projetoOsId: '', quantidade: '', observacao: '' });
            setMensagem('Sobra registrada. O saldo só aumenta quando ela for devolvida.');
            await carregar();
        } catch (erro) {
            setMensagem(mensagemDeErro(erro, 'Não foi possível registrar a sobra.'));
        } finally { setSalvando(false); }
    }

    async function devolver(sobra) {
        try {
            await devolverSobra(sobra.id);
            setMensagem('Sobra devolvida ao estoque; o saldo foi atualizado.');
            await carregar();
        } catch (erro) {
            setMensagem(mensagemDeErro(erro, 'Não foi possível devolver a sobra.'));
        }
    }

    return (
        <section className="sobras-page">
            <header className="sobras-header"><span>ALMOXARIFADO</span><h1>Sobras de Material</h1></header>
            {mensagem && <p className="sobras-mensagem" role="status">{mensagem}</p>}
            <div className="sobras-grid">
                <form className="sobras-card" onSubmit={registrar}>
                    <h2>Registrar sobra</h2>
                    <label htmlFor="sobra-material">Material *</label>
                    <select id="sobra-material" required value={form.materialId} onChange={(e) => setForm({ ...form, materialId: e.target.value })}>
                        <option value="">Selecione um material</option>
                        {materiais.map((material) => <option key={material.id} value={material.id}>{material.nome} ({material.unidadeMedida || material.unidade || 'un.'})</option>)}
                    </select>
                    <label htmlFor="sobra-quantidade">Quantidade *</label>
                    <input id="sobra-quantidade" required type="number" min="1" step="1" value={form.quantidade} onChange={(e) => setForm({ ...form, quantidade: e.target.value })} />
                    <label htmlFor="sobra-projeto">Projeto/OS de origem *</label>
                    <select id="sobra-projeto" required value={form.projetoOsId} onChange={(e) => setForm({ ...form, projetoOsId: e.target.value })}>
                        <option value="">Selecione um Projeto/OS</option>
                        {projetos.map((projeto) => <option key={projeto.id} value={projeto.id}>{projeto.codigo} — {projeto.nome}</option>)}
                    </select>
                    <label htmlFor="sobra-observacao">Observação</label>
                    <textarea id="sobra-observacao" rows="3" maxLength="1000" placeholder="Estado do material ou local de guarda." value={form.observacao} onChange={(e) => setForm({ ...form, observacao: e.target.value })} />
                    <p className="sobras-ajuda">Registrar a sobra não altera o estoque. A devolução abaixo adiciona a quantidade ao saldo.</p>
                    <button className="sobras-botao" disabled={salvando || carregando || !materiais.length || !projetos.length}>{salvando ? 'Registrando...' : 'Registrar sobra'}</button>
                </form>
                <section className="sobras-card">
                    <h2>Sobras registradas</h2>
                    <div className="sobras-filtros">
                        <label>Busca rápida<input value={busca} onChange={(e) => setBusca(e.target.value)} placeholder="Material ou Projeto/OS..." /></label>
                        <label>Situação<select value={situacao} onChange={(e) => setSituacao(e.target.value)}><option value="todas">Todas</option><option value="disponiveis">Disponíveis</option><option value="devolvidas">Devolvidas</option></select></label>
                    </div>
                    <div className="sobras-tabela-wrap"><table className="sobras-tabela"><thead><tr><th>Data</th><th>Material</th><th>Qtd.</th><th>Projeto/OS</th><th>Situação</th><th>Ações</th></tr></thead>
                        <tbody>{carregando ? <tr><td colSpan="6">Carregando...</td></tr> : filtradas.length === 0 ? <tr><td colSpan="6">Nenhuma sobra encontrada.</td></tr> : filtradas.map((sobra) => <tr key={sobra.id}>
                            <td>{sobra.dataRegistro ? new Date(`${sobra.dataRegistro}T00:00:00`).toLocaleDateString('pt-BR') : '—'}</td>
                            <td><strong>{sobra.material?.nome || 'Material'}</strong>{sobra.observacao && <small>{sobra.observacao}</small>}</td>
                            <td>{sobra.quantidade} {sobra.material?.unidadeMedida || ''}</td>
                            <td>{sobra.projetoOs?.codigo || '—'}</td>
                            <td><span className={sobra.devolvida ? 'sobra-status devolvida' : 'sobra-status'}>{sobra.devolvida ? 'Devolvida' : 'Disponível'}</span></td>
                            <td>{sobra.devolvida ? '—' : <button type="button" className="sobras-botao pequeno" onClick={() => devolver(sobra)}>Devolver</button>}</td>
                        </tr>)}</tbody></table></div>
                    <p className="sobras-total">Exibindo {filtradas.length} de {sobras.length} sobras</p>
                </section>
            </div>
        </section>
    );
}

export default SobrasPage;
