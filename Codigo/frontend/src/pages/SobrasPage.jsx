import { useEffect, useMemo, useState } from 'react';
import {
    buscarMateriaisCatalogo,
    buscarProjetosOs,
    buscarSobras,
    devolverSobra,
    mensagemDeErro,
    registrarSobra,
} from '../services/solicitacoesApi';
import { formatarData } from '../utils/formatacao';
import '../styles/sobrasPage.css';

const formularioVazio = { materialId: '', projetoOsId: '', quantidade: '', observacao: '' };

const situacoes = [
    { valor: 'disponiveis', titulo: 'Disponíveis', ajuda: 'aguardando devolução ao estoque' },
    { valor: 'devolvidas', titulo: 'Devolvidas', ajuda: 'já somadas ao saldo do estoque' },
];

// Sobras de material de Projeto/OS (Sprint 4). Registrar não mexe no estoque;
// só a devolução soma a quantidade ao saldo.
function SobrasPage() {
    const [dados, setDados] = useState({ materiais: [], projetos: [], sobras: [] });
    const [carga, setCarga] = useState({ carregando: true, erro: '' });
    const [tentativa, setTentativa] = useState(0);
    const [form, setForm] = useState(formularioVazio);
    const [busca, setBusca] = useState('');
    const [situacao, setSituacao] = useState('todas');
    const [aviso, setAviso] = useState(null);
    const [salvando, setSalvando] = useState(false);
    const [devolvendoId, setDevolvendoId] = useState(null);

    useEffect(() => {
        let ativo = true;

        Promise.all([buscarMateriaisCatalogo(), buscarProjetosOs(), buscarSobras()])
            .then(([materiais, projetos, sobras]) => {
                if (!ativo) return;
                setDados({
                    materiais: materiais.filter((material) => material.ativo !== false),
                    projetos: projetos.filter((projeto) => projeto.ativo !== false),
                    sobras,
                });
                setCarga({ carregando: false, erro: '' });
            })
            .catch((erro) => {
                if (ativo) {
                    setCarga({ carregando: false, erro: mensagemDeErro(erro, 'Não foi possível carregar as sobras.') });
                }
            });

        return () => {
            ativo = false;
        };
    }, [tentativa]);

    function recarregar() {
        setCarga((anterior) => ({ ...anterior, carregando: true }));
        setTentativa((valor) => valor + 1);
    }

    const { materiais, projetos, sobras } = dados;
    const { carregando, erro } = carga;

    const totais = useMemo(() => ({
        disponiveis: sobras.filter((sobra) => !sobra.devolvida).length,
        devolvidas: sobras.filter((sobra) => sobra.devolvida).length,
    }), [sobras]);

    const filtradas = useMemo(() => {
        const termo = busca.toLocaleLowerCase('pt-BR').trim();

        return sobras.filter((sobra) => {
            const texto = `${sobra.material?.nome || ''} ${sobra.projetoOs?.codigo || ''} ${sobra.projetoOs?.nome || ''}`
                .toLocaleLowerCase('pt-BR');

            return (!termo || texto.includes(termo))
                && (situacao === 'todas' || (situacao === 'devolvidas' ? sobra.devolvida : !sobra.devolvida));
        });
    }, [sobras, busca, situacao]);

    function alterar(campo, valor) {
        setForm((anterior) => ({ ...anterior, [campo]: valor }));
    }

    async function registrar(event) {
        event.preventDefault();
        setSalvando(true);
        setAviso(null);

        try {
            await registrarSobra({
                ...form,
                materialId: Number(form.materialId),
                projetoOsId: Number(form.projetoOsId),
                quantidade: Number(form.quantidade),
            });
            setForm(formularioVazio);
            setAviso({ tipo: 'sucesso', texto: 'Sobra registrada. O saldo só aumenta quando ela for devolvida.' });
            recarregar();
        } catch (erroRegistro) {
            setAviso({ tipo: 'erro', texto: mensagemDeErro(erroRegistro, 'Não foi possível registrar a sobra.') });
        } finally {
            setSalvando(false);
        }
    }

    async function devolver(sobra) {
        setDevolvendoId(sobra.id);
        setAviso(null);

        try {
            await devolverSobra(sobra.id);
            setAviso({ tipo: 'sucesso', texto: 'Sobra devolvida ao estoque; o saldo foi atualizado.' });
            recarregar();
        } catch (erroDevolucao) {
            setAviso({ tipo: 'erro', texto: mensagemDeErro(erroDevolucao, 'Não foi possível devolver a sobra.') });
        } finally {
            setDevolvendoId(null);
        }
    }

    return (
        <section className="sobras-page" aria-labelledby="sobras-titulo">
            <header className="sobras-topo">
                <div>
                    <span className="sobras-sobretitulo">Almoxarifado</span>
                    <h1 id="sobras-titulo">Sobras de material</h1>
                    <p>Registre o material que sobrou de um Projeto/OS e devolva ao estoque quando ele voltar ao almoxarifado.</p>
                </div>
                <button type="button" onClick={recarregar} disabled={carregando}>Atualizar</button>
            </header>

            <div className="sobras-cards" aria-label="Sobras por situação">
                {situacoes.map((item) => (
                    <button
                        key={item.valor}
                        type="button"
                        className={`sobras-card-resumo ${item.valor}`}
                        aria-pressed={situacao === item.valor}
                        onClick={() => setSituacao(situacao === item.valor ? 'todas' : item.valor)}
                    >
                        <span>{item.titulo}</span>
                        <strong>{carregando && !sobras.length ? '—' : totais[item.valor]}</strong>
                        <small>{item.ajuda}</small>
                    </button>
                ))}
            </div>

            {aviso && (
                <p className={`sobras-aviso ${aviso.tipo}`} role={aviso.tipo === 'erro' ? 'alert' : 'status'}>
                    {aviso.texto}
                </p>
            )}

            {erro && (
                <div className="sobras-erro" role="alert">
                    <p>{erro}</p>
                    <button type="button" onClick={recarregar}>Tentar novamente</button>
                </div>
            )}

            <div className="sobras-grid">
                <form className="sobras-painel" onSubmit={registrar}>
                    <h2>Registrar sobra</h2>

                    <div className="sobras-campo">
                        <label htmlFor="sobra-material">Material *</label>
                        <select id="sobra-material" required value={form.materialId}
                            onChange={(e) => alterar('materialId', e.target.value)}>
                            <option value="">Selecione um material</option>
                            {materiais.map((material) => (
                                <option key={material.id} value={material.id}>
                                    {material.nome} ({material.unidadeMedida || 'un.'})
                                </option>
                            ))}
                        </select>
                    </div>

                    <div className="sobras-campo">
                        <label htmlFor="sobra-quantidade">Quantidade *</label>
                        <input id="sobra-quantidade" required type="number" min="1" step="1" value={form.quantidade}
                            onChange={(e) => alterar('quantidade', e.target.value)} />
                    </div>

                    <div className="sobras-campo">
                        <label htmlFor="sobra-projeto">Projeto/OS de origem *</label>
                        <select id="sobra-projeto" required value={form.projetoOsId}
                            onChange={(e) => alterar('projetoOsId', e.target.value)}>
                            <option value="">Selecione um Projeto/OS</option>
                            {projetos.map((projeto) => (
                                <option key={projeto.id} value={projeto.id}>{projeto.codigo} — {projeto.nome}</option>
                            ))}
                        </select>
                    </div>

                    <div className="sobras-campo">
                        <label htmlFor="sobra-observacao">Observação</label>
                        <textarea id="sobra-observacao" rows="3" maxLength="1000"
                            placeholder="Estado do material ou local de guarda."
                            value={form.observacao} onChange={(e) => alterar('observacao', e.target.value)} />
                    </div>

                    <p className="sobras-nota">
                        Registrar a sobra não altera o estoque. A devolução, na lista ao lado, adiciona a quantidade ao saldo.
                    </p>

                    <button type="submit" className="sobras-botao-principal"
                        disabled={salvando || carregando || !materiais.length || !projetos.length}>
                        {salvando ? 'Registrando...' : 'Registrar sobra'}
                    </button>
                </form>

                <section className="sobras-painel" aria-labelledby="sobras-lista-titulo">
                    <h2 id="sobras-lista-titulo">Sobras registradas</h2>

                    <div className="sobras-filtros">
                        <div>
                            <label htmlFor="sobras-busca">Pesquisar</label>
                            <input id="sobras-busca" type="search" value={busca} placeholder="Material ou Projeto/OS"
                                onChange={(e) => setBusca(e.target.value)} />
                        </div>
                        <div>
                            <label htmlFor="sobras-situacao">Situação</label>
                            <select id="sobras-situacao" value={situacao} onChange={(e) => setSituacao(e.target.value)}>
                                <option value="todas">Todas</option>
                                <option value="disponiveis">Disponíveis</option>
                                <option value="devolvidas">Devolvidas</option>
                            </select>
                        </div>
                    </div>

                    <div className="sobras-tabela" role="region" aria-label="Sobras registradas" tabIndex={0}>
                        <table>
                            <thead>
                                <tr>
                                    <th scope="col">Data</th>
                                    <th scope="col">Material</th>
                                    <th scope="col">Qtd.</th>
                                    <th scope="col">Projeto/OS</th>
                                    <th scope="col">Situação</th>
                                    <th scope="col">Ações</th>
                                </tr>
                            </thead>
                            <tbody>
                                {carregando && !sobras.length ? (
                                    <tr><td colSpan="6" className="sobras-vazio">Carregando sobras...</td></tr>
                                ) : filtradas.length === 0 ? (
                                    <tr><td colSpan="6" className="sobras-vazio">Nenhuma sobra encontrada.</td></tr>
                                ) : filtradas.map((sobra) => (
                                    <tr key={sobra.id}>
                                        <td>
                                            {formatarData(sobra.dataRegistro)}
                                            {sobra.responsavelNome && <small>{sobra.responsavelNome}</small>}
                                        </td>
                                        <td>
                                            <strong>{sobra.material?.nome || 'Material'}</strong>
                                            {sobra.observacao && <small>{sobra.observacao}</small>}
                                        </td>
                                        <td>{sobra.quantidade} {sobra.material?.unidadeMedida || ''}</td>
                                        <td>
                                            {sobra.projetoOs?.codigo || '—'}
                                            {sobra.projetoOs?.nome && <small>{sobra.projetoOs.nome}</small>}
                                        </td>
                                        <td>
                                            <span className={`sobras-situacao ${sobra.devolvida ? 'devolvida' : 'disponivel'}`}>
                                                {sobra.devolvida ? 'Devolvida' : 'Disponível'}
                                            </span>
                                            {sobra.devolvida && sobra.dataDevolucao && (
                                                <small>em {formatarData(sobra.dataDevolucao)}</small>
                                            )}
                                        </td>
                                        <td>
                                            {sobra.devolvida ? '—' : (
                                                <button type="button" disabled={devolvendoId !== null}
                                                    onClick={() => devolver(sobra)}>
                                                    {devolvendoId === sobra.id ? 'Devolvendo...' : 'Devolver'}
                                                </button>
                                            )}
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>

                    <p className="sobras-total" role="status">Exibindo {filtradas.length} de {sobras.length} sobras</p>
                </section>
            </div>
        </section>
    );
}

export default SobrasPage;
