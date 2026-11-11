
import { useEffect, useMemo, useState } from 'react';

import {
    buscarTodosGrupos,
    cadastrarGrupo,
    atualizarGrupo,
    mensagemDeErro,
} from '../../services/solicitacoesApi';

import ModalGrupo from '../../components/modal/ModalGrupo';

import '../../styles/usuariosPage.css';
import '../../styles/padraoTelas.css';

function GruposPage() {
    const [grupos, setGrupos] = useState([]);
    const [pesquisa, setPesquisa] = useState('');
    const [carregando, setCarregando] = useState(true);
    const [mensagem, setMensagem] = useState('');

    const [grupoSelecionado, setGrupoSelecionado] = useState(null);
    const [modalAberto, setModalAberto] = useState(false);

    // Carrega os grupos ao abrir a tela. A flag evita atualizar o estado
    // depois que a tela foi fechada.
    useEffect(() => {
        let ativo = true;

        buscarTodosGrupos()
            .then((dados) => {
                if (ativo) setGrupos(dados);
            })
            .catch((erro) => {
                if (ativo) {
                    setMensagem(
                        mensagemDeErro(
                            erro,
                            'Não foi possível carregar os grupos.'
                        )
                    );
                }
            })
            .finally(() => {
                if (ativo) setCarregando(false);
            });

        return () => {
            ativo = false;
        };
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
        <>
        <section className="tela-padrao grupos-page">
            <header className="tela-hero">
                <div>
                    <span className="tela-hero-label">Administração</span>
                    <h1>Gerenciamento de Grupos</h1>
                </div>
            </header>

            {mensagem && (
                <p className="mensagem-formulario" role="status">
                    {mensagem}
                </p>
            )}

            <div className="tela-cartao">
            <h2 className="tela-cartao-titulo">Grupos cadastrados</h2>

            <div className="tela-barra">
                <div className="tela-campo">
                    <label htmlFor="pesquisaGrupo">
                        Busca rápida
                    </label>

                    <input
                        id="pesquisaGrupo"
                        type="text"
                        placeholder="Buscar por ID ou nome do grupo..."
                        value={pesquisa}
                        onChange={(e) => setPesquisa(e.target.value)}
                    />
                </div>

                <div className="tela-barra-acoes">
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

            <div className="tela-tabela">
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

                                    <td>
                                        <span className={`tela-selo ${grupo.ativo ? 'ativo' : 'inativo'}`}>
                                            {grupo.ativo ? 'Sim' : 'Não'}
                                        </span>
                                    </td>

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

            <div className="tela-rodape">
                <span>
                    Exibindo {gruposFiltrados.length} grupos
                </span>

                <span>● ativo ○ inativo</span>
            </div>
            </div>
        </section>

            {modalAberto && (
                <ModalGrupo
                    key={grupoSelecionado?.id ?? 'novo'}
                    grupo={grupoSelecionado}
                    fecharModal={() => {
                        setModalAberto(false);
                        setGrupoSelecionado(null);
                    }}
                    salvarGrupo={handleSalvarGrupo}
                />
            )}
        </>
    );
}

export default GruposPage;