import { useEffect, useState } from 'react';
import { adicionarMaterialPrevistoProjeto, buscarMateriaisCatalogo, buscarMateriaisPrevistosProjeto, excluirMaterialPrevistoProjeto, mensagemDeErro } from '../services/solicitacoesApi';

export default function ListaMateriaisProjeto({ projeto, aoFechar }) {
    const [catalogo, setCatalogo] = useState([]);
    const [itens, setItens] = useState([]);
    const [materialId, setMaterialId] = useState('');
    const [quantidade, setQuantidade] = useState('1');
    const [observacao, setObservacao] = useState('');
    const [mensagem, setMensagem] = useState('');
    const [carregando, setCarregando] = useState(true);
    const [salvando, setSalvando] = useState(false);

    async function carregarLista() {
        setCarregando(true);
        try { setItens(await buscarMateriaisPrevistosProjeto(projeto.id)); }
        catch (erro) { setMensagem(mensagemDeErro(erro, 'Não foi possível carregar a lista de materiais.')); }
        finally { setCarregando(false); }
    }
    useEffect(() => {
        let ativo = true;
        Promise.all([buscarMateriaisPrevistosProjeto(projeto.id), buscarMateriaisCatalogo()])
            .then(([lista, materiais]) => { if (ativo) { setItens(lista); setCatalogo(materiais); } })
            .catch(erro => { if (ativo) setMensagem(mensagemDeErro(erro, 'Não foi possível carregar os materiais.')); })
            .finally(() => { if (ativo) setCarregando(false); });
        return () => { ativo = false; };
    }, [projeto.id]);

    async function adicionar(event) {
        event.preventDefault();
        if (salvando) return;
        setSalvando(true); setMensagem('');
        try {
            await adicionarMaterialPrevistoProjeto(projeto.id, { materialCatalogoId: Number(materialId), quantidadePrevista: Number(quantidade), observacao });
            setMaterialId(''); setQuantidade('1'); setObservacao('');
            await carregarLista(); setMensagem('Material adicionado à lista.');
        } catch (erro) { setMensagem(mensagemDeErro(erro, 'Não foi possível adicionar o material.')); }
        finally { setSalvando(false); }
    }
    async function remover(item) {
        if (!window.confirm(`Remover ${item.material} da lista prevista?`)) return;
        try { await excluirMaterialPrevistoProjeto(projeto.id, item.id); await carregarLista(); }
        catch (erro) { setMensagem(mensagemDeErro(erro, 'Não foi possível remover o material.')); }
    }
    const disponiveis = catalogo.filter(m => m.ativo && !itens.some(i => i.materialCatalogoId === m.id));
    return <section className="formulario-solicitacao lista-materiais-projeto" aria-labelledby="lista-materiais-titulo">
        <div className="formulario-cabecalho">
            <span className="formulario-page-label">Materiais previstos</span>
            <h2 id="lista-materiais-titulo">{projeto.codigo} — {projeto.nome}</h2>
            <p>Cadastre a previsão de materiais a partir do catálogo para este Projeto/OS.</p>
        </div>
        <button type="button" className="btn-secundario lista-materiais-voltar" onClick={aoFechar}>Voltar para Projetos e OS</button>
        {mensagem && <p className="mensagem-formulario" role="status">{mensagem}</p>}
        <form className="formulario-grid lista-materiais-form" onSubmit={adicionar}>
            <div className="campo-formulario"><label htmlFor="material-previsto">Material do catálogo *</label>
                <select id="material-previsto" value={materialId} onChange={e => setMaterialId(e.target.value)} required disabled={salvando || !disponiveis.length}>
                    <option value="">{disponiveis.length ? 'Selecione um material' : 'Todos os materiais ativos já foram adicionados'}</option>
                    {disponiveis.map(m => <option key={m.id} value={m.id}>{m.nome} ({m.unidadeMedida})</option>)}
                </select></div>
            <div className="campo-formulario"><label htmlFor="quantidade-prevista">Quantidade prevista *</label>
                <input id="quantidade-prevista" type="number" min="1" step="1" value={quantidade} onChange={e => setQuantidade(e.target.value)} required disabled={salvando} /></div>
            <div className="campo-formulario campo-completo"><label htmlFor="observacao-material">Observação</label>
                <input id="observacao-material" value={observacao} onChange={e => setObservacao(e.target.value)} maxLength={500} placeholder="Detalhes opcionais do material" disabled={salvando} /></div>
            <div className="campo-formulario campo-completo"><button type="submit" className="btn-confirmar" disabled={salvando || !disponiveis.length}>{salvando ? 'Salvando...' : 'Adicionar material'}</button></div>
        </form>
        <div className="lista-materiais-tabela-wrap">
            {carregando ? <p role="status">Carregando lista...</p> : !itens.length ? <p className="projeto-vazio">Nenhum material previsto cadastrado.</p> :
                <table className="lista-materiais-tabela"><thead><tr><th>Material</th><th>Quantidade</th><th>Observação</th><th>Ação</th></tr></thead>
                    <tbody>{itens.map(item => <tr key={item.id}><td>{item.material}</td><td>{item.quantidadePrevista} {item.unidadeMedida}</td><td>{item.observacao || '—'}</td>
                        <td><button className="btn-secundario" type="button" onClick={() => remover(item)}>Remover</button></td></tr>)}</tbody></table>}
        </div>
    </section>;
}
