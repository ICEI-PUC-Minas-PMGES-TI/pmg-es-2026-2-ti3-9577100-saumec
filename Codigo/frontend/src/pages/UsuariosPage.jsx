import { useEffect, useMemo, useState } from 'react';

import {
    atualizarUsuario,
    buscarTodosUsuarios,
    cadastrarUsuario,
    buscarTodosGrupos,
    mensagemDeErro,
} from '../services/solicitacoesApi';

import ModalEditarUsuario from '../components/modal/ModalEditarUsuario';
import ModalNovoUsuario from '../components/modal/ModalNovoUsuario';

import '../styles/usuariosPage.css';
import '../styles/padraoTelas.css';

function UsuariosPage() {
    const [usuarios, setUsuarios] = useState([]);
    const [grupos, setGrupos] = useState([]);

    const [pesquisa, setPesquisa] = useState('');
    const [carregando, setCarregando] = useState(true);
    const [mensagem, setMensagem] = useState('');

    // Controle dos Pop-ups
    const [usuarioSelecionado, setUsuarioSelecionado] = useState(null);
    const [modalNovoAberto, setModalNovoAberto] = useState(false);

    useEffect(() => {

        // Busca todos os usuários
        buscarTodosUsuarios()
            .then((dados) => {
                setUsuarios(dados);
            })
            .catch((erro) => {
                setMensagem(mensagemDeErro(erro, 'Não foi possível carregar os usuários.'));
            })
            .finally(() => {
                setCarregando(false);
            });

        // Busca todos os grupos cadastrados no backend
        buscarTodosGrupos()
            .then((dados) => {
                setGrupos(dados);
            })
            .catch((erro) => {
                setMensagem(mensagemDeErro(erro, 'Não foi possível carregar os grupos.'));
            });

    }, []);

    const usuariosFiltrados = useMemo(() => {
        const termo = pesquisa.toLowerCase().trim();

        if (!termo) {
            return usuarios;
        }

        return usuarios.filter(
            (u) =>
                String(u.id).includes(termo) ||
                (u.nome && u.nome.toLowerCase().includes(termo)) ||
                (u.email && u.email.toLowerCase().includes(termo)) ||
                (u.grupo?.nome && u.grupo.nome.toLowerCase().includes(termo))
        );
    }, [usuarios, pesquisa]);

    // As duas funções abaixo devolvem a mensagem de erro (ou nada, se deu certo)
    // para a janela mostrar sem fechar.
    async function handleCadastrarNovoUsuario(novoUsuario) {
        try {
            const usuarioCriado = await cadastrarUsuario(novoUsuario);

            setUsuarios((prev) => [...prev, usuarioCriado]);
            setModalNovoAberto(false);
            setMensagem(`Usuário ${usuarioCriado.nome} cadastrado com sucesso.`);
            return null;
        } catch (erro) {
            return mensagemDeErro(erro, 'Não foi possível realizar o cadastro.');
        }
    }

    async function handleSalvarEdicao(dadosAtualizados) {
        try {
            const usuarioAtualizado = await atualizarUsuario(
                dadosAtualizados.id,
                {
                    nome: dadosAtualizados.nome,
                    email: dadosAtualizados.email,
                    ativo: dadosAtualizados.ativo,
                    grupo: {
                        id: dadosAtualizados.grupoId
                    },
                    senha: dadosAtualizados.novaSenha,
                }
            );

            setUsuarios((prev) =>
                prev.map((u) =>
                    u.id === usuarioAtualizado.id
                        ? usuarioAtualizado
                        : u
                )
            );

            setUsuarioSelecionado(null);
            setMensagem(`Usuário ${usuarioAtualizado.nome} atualizado.`);
            return null;
        } catch (erro) {
            return mensagemDeErro(erro, 'Não foi possível salvar as alterações.');
        }
    }

    // Baixa um arquivo CSV (abre no Excel) com os usuários exibidos na tabela
    function exportarUsuarios() {

        const linhas = [
            ['ID', 'Nome completo', 'E-mail', 'Grupo', 'Ativo'],

            ...usuariosFiltrados.map((u) => [
                u.id,
                u.nome,
                u.email,
                u.grupo?.nome || '',
                u.ativo ? 'Sim' : 'Não',
            ]),
        ];

        const conteudo = linhas
            .map((linha) =>
                linha
                    .map((valor) =>
                        `"${String(valor ?? '').replace(/"/g, '""')}"`
                    )
                    .join(';')
            )
            .join('\n');

        // O caractere BOM (código 0xFEFF)
        // faz o Excel reconhecer os acentos
        const arquivo = new Blob(
            [
                String.fromCharCode(0xfeff) + conteudo
            ],
            {
                type: 'text/csv;charset=utf-8'
            }
        );

        const link = document.createElement('a');

        link.href = URL.createObjectURL(arquivo);
        link.download = 'usuarios.csv';

        link.click();

        // Revogar na hora cancela o download em alguns navegadores (Firefox).
        setTimeout(() => URL.revokeObjectURL(link.href), 1000);
    }

    return (
        <>
        <section className="tela-padrao usuarios-page">

            <header className="tela-hero">
                <div>
                    <span className="tela-hero-label">Administração</span>
                    <h1>Gerenciamento de Usuários</h1>
                </div>
            </header>

            {mensagem && <p className="mensagem-formulario" role="status">{mensagem}</p>}

            <div className="tela-cartao">

            <h2 className="tela-cartao-titulo">Usuários cadastrados</h2>

            <div className="tela-barra">

                <div className="tela-campo">
                    <label htmlFor="pesquisaUsuario">Busca rápida</label>

                    <input
                        id="pesquisaUsuario"
                        type="text"
                        placeholder="Buscar por ID, Nome, E-mail ou Grupo..."
                        value={pesquisa}
                        onChange={(e) => setPesquisa(e.target.value)}
                    />
                </div>

                <div className="tela-barra-acoes">

                    <button
                        type="button"
                        className="btn-secundario"
                        onClick={exportarUsuarios}
                    >
                        Exportar CSV
                    </button>

                    <button
                        type="button"
                        className="btn-confirmar"
                        onClick={() => setModalNovoAberto(true)}
                    >
                        + Novo Usuário
                    </button>

                </div>

            </div>

            <div className="tela-tabela">

                <table className="tabela-usuarios">

                    <thead>
                        <tr>
                            <th>Ações</th>
                            <th>ID</th>
                            <th>Nome Completo</th>
                            <th>E-mail</th>
                            <th>Grupo</th>
                            <th>Ativo</th>
                            <th style={{ textAlign: 'center' }}>
                                Status
                            </th>
                        </tr>
                    </thead>

                    <tbody>

                        {carregando ? (

                            <tr>
                                <td
                                    colSpan="7"
                                    style={{
                                        textAlign: 'center',
                                        padding: '20px'
                                    }}
                                >
                                    Carregando usuários...
                                </td>
                            </tr>

                        ) : usuariosFiltrados.length === 0 ? (

                            <tr>
                                <td
                                    colSpan="7"
                                    style={{
                                        textAlign: 'center',
                                        padding: '20px'
                                    }}
                                >
                                    Nenhum usuário encontrado.
                                </td>
                            </tr>

                        ) : (

                            usuariosFiltrados.map((u) => (

                                <tr key={u.id}>

                                    <td>

                                        <button
                                            type="button"
                                            className="btn-view"
                                            onClick={() =>
                                                setUsuarioSelecionado(u)
                                            }
                                        >
                                            Editar
                                        </button>

                                    </td>

                                    <td>
                                        #{u.id}
                                    </td>

                                    <td>
                                        <strong>
                                            {u.nome || 'Sem Nome'}
                                        </strong>
                                    </td>

                                    <td>
                                        {u.email}
                                    </td>

                                    <td>
                                        {u.grupo?.nome || 'Sem Grupo'}
                                    </td>

                                    <td>
                                        <span className={`tela-selo ${u.ativo ? 'ativo' : 'inativo'}`}>
                                            {u.ativo ? 'Sim' : 'Não'}
                                        </span>
                                    </td>

                                    <td style={{ textAlign: 'center' }}>

                                        <span
                                            className={`indicador-status ${
                                                u.ativo
                                                    ? 'ativo'
                                                    : 'inativo'
                                            }`}
                                            title={
                                                u.ativo
                                                    ? 'Usuário Ativo'
                                                    : 'Usuário Inativo'
                                            }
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
                    Exibindo {usuariosFiltrados.length} usuários
                </span>

                <span>
                    ● ativo ○ inativo
                </span>

            </div>

            </div>

        </section>

            {/* Modal para Editar Usuário Existente */}
            {usuarioSelecionado && (

                <ModalEditarUsuario
                    usuario={usuarioSelecionado}
                    grupos={grupos}
                    fecharModal={() =>
                        setUsuarioSelecionado(null)
                    }
                    salvarUsuario={handleSalvarEdicao}
                />

            )}

            {/* Modal para Cadastrar Novo Usuário */}
            {modalNovoAberto && (

                <ModalNovoUsuario
                    grupos={grupos}
                    fecharModal={() =>
                        setModalNovoAberto(false)
                    }
                    salvarNovoUsuario={
                        handleCadastrarNovoUsuario
                    }
                />

            )}
        </>
    );
}

export default UsuariosPage;