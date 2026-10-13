
import { useEffect, useMemo, useState } from 'react';

import {
    buscarTodosGrupos,
    cadastrarGrupo,
    atualizarGrupo,
    mensagemDeErro,
} from '../../services/solicitacoesApi';

import ModalGrupo from '../../components/modal/ModalGrupo';

import '../../styles/usuariosPage.css';

function GruposPage() {
    const [grupos, setGrupos] = useState([]);
    const [pesquisa, setPesquisa] = useState('');
    const [carregando, setCarregando] = useState(true);
    const [mensagem, setMensagem] = useState('');

    const [grupoSelecionado, setGrupoSelecionado] = useState(null);
    const [modalAberto, setModalAberto] = useState(false);

    async function carregarGrupos() {
        try {
            const dados = await buscarTodosGrupos();
            setGrupos(dados);
        } catch (erro) {
            setMensagem(
                mensagemDeErro(
                    erro,
                    'Não foi possível carregar os grupos.'
                )
            );
        } finally {
            setCarregando(false);
        }
    }

    useEffect(() => {
        carregarGrupos();
    }, []);

    const gruposFiltrados = useMemo(() => {
        const termo = pesquisa.trim().toLowerCase();

        if (!termo) {
            return grupos;
        }

        return grupos.filter(
            (grupo) =>
                String(grupo.id).includes(termo) ||
                grupo.nome?.toLowerCase().includes(termo)
        );
    }, [grupos, pesquisa]);

    async function handleSalvarGrupo(dados) {
        try {
            let grupoSalvo;

            if (dados.id) {
                grupoSalvo = await atualizarGrupo(dados.id, {
                    nome: dados.nome,
                    ativo: dados.ativo,
                    paginasPermitidas: dados.paginasPermitidas,
                });

                setGrupos((anteriores) =>
                    anteriores.map((grupo) =>
                        grupo.id === grupoSalvo.id
                            ? grupoSalvo
                            : grupo
                    )
                );

                setMensagem(
                    `Grupo ${grupoSalvo.nome} atualizado com sucesso.`
                );
            } else {
                grupoSalvo = await cadastrarGrupo({
                    nome: dados.nome,
                    ativo: dados.ativo,
                    paginasPermitidas: dados.paginasPermitidas,
                });

                setGrupos((anteriores) => [
                    ...anteriores,
                    grupoSalvo,
                ]);

                setMensagem(
                    `Grupo ${grupoSalvo.nome} cadastrado com sucesso.`
                );
            }

            setModalAberto(false);
            setGrupoSelecionado(null);

            return null;
        } catch (erro) {
            return mensagemDeErro(
                erro,
                'Não foi possível salvar o grupo.'
            );
        }
    }

    return (
        <section className="painel-principal">
            <div className="titulo-pagina">
                <h1>Gerenciamento de Grupos</h1>
            </div>

            {mensagem && (
                <p className="mensagem-formulario" role="status">
                    {mensagem}
                </p>
            )}

            <div className="barra-acoes-usuarios">
                <div className="busca-box">
                    <label htmlFor="pesquisaGrupo">
                        BUSCA RÁPIDA
                    </label>

                    <input
                        id="pesquisaGrupo"
                        type="text"
                        placeholder="Buscar por ID ou nome do grupo..."
                        value={pesquisa}
                        onChange={(e) => setPesquisa(e.target.value)}
                    />
                </div>

                <div className="botoes-topo">
                    <button
                        type="button"
                        className="btn-confirmar"
                        onClick={() => {
                            setGrupoSelecionado(null);
                            setModalAberto(true);
                        }}
                    >
                        + Novo Grupo
                    </button>
                </div>
            </div>

            <div className="table-container">
                <table className="tabela-usuarios">
                    <thead>
                        <tr>
                            <th>Ações</th>
                            <th>ID</th>
                            <th>Nome do Grupo</th>
                            <th>Telas Permitidas</th>
                            <th>Ativo</th>
                            <th style={{ textAlign: 'center' }}>
                                Status
                            </th>
                        </tr>
                    </thead>

                    <tbody>
                        {carregando ? (
                            <tr>
                                <td colSpan="6" style={{ textAlign: 'center', padding: '20px' }}>
                                    Carregando grupos...
                                </td>
                            </tr>
                        ) : gruposFiltrados.length === 0 ? (
                            <tr>
                                <td colSpan="6" style={{ textAlign: 'center', padding: '20px' }}>
                                    Nenhum grupo encontrado.
                                </td>
                            </tr>
                        ) : (
                            gruposFiltrados.map((grupo) => (
                                <tr key={grupo.id}>
                                    <td>
                                        <button
                                            type="button"
                                            className="btn-view"
                                            onClick={() => {
                                                setGrupoSelecionado(grupo);
                                                setModalAberto(true);
                                            }}
                                        >
                                            Editar
                                        </button>
                                    </td>

                                    <td>#{grupo.id}</td>

                                    <td>
                                        <strong>{grupo.nome}</strong>
                                    </td>

                                    <td>
                                        {grupo.paginasPermitidas?.length ?? 0}
                                    </td>

                                    <td>{grupo.ativo ? 'Sim' : 'Não'}</td>

                                    <td style={{ textAlign: 'center' }}>
                                        <span
                                            className={`indicador-status ${
                                                grupo.ativo ? 'ativo' : 'inativo'
                                            }`}
                                            title={grupo.ativo ? 'Grupo ativo' : 'Grupo inativo'}
                                        />
                                    </td>
                                </tr>
                            ))
                        )}
                    </tbody>
                </table>
            </div>

            <div className="rodape-tabela">
                <span>
                    Exibindo {gruposFiltrados.length} grupos
                </span>

                <span>● ativo ○ inativo</span>
            </div>

            {modalAberto && (
                <ModalGrupo
                    grupo={grupoSelecionado}
                    fecharModal={() => {
                        setModalAberto(false);
                        setGrupoSelecionado(null);
                    }}
                    salvarGrupo={handleSalvarGrupo}
                />
            )}
        </section>
    );
}

export default GruposPage;