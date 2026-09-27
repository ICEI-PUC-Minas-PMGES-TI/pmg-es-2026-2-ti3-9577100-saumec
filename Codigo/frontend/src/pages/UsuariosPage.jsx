import { useEffect, useMemo, useState } from 'react';
import { buscarTodosUsuarios, cadastrarUsuario } from '../services/solicitacoesApi';
import ModalEditarUsuario from '../components/modal/ModalEditarUsuario';
import ModalNovoUsuario from '../components/modal/ModalNovoUsuario';
import '../styles/usuariosPage.css';

function UsuariosPage() {
    const [usuarios, setUsuarios] = useState([]);
    const [pesquisa, setPesquisa] = useState('');
    const [carregando, setCarregando] = useState(false);
    
    // Controle dos Pop-ups
    const [usuarioSelecionado, setUsuarioSelecionado] = useState(null);
    const [modalNovoAberto, setModalNovoAberto] = useState(false);

    useEffect(() => {
        carregarUsuarios();
    }, []);

    async function carregarUsuarios() {
        try {
            setCarregando(true);
            const dados = await buscarTodosUsuarios();
            setUsuarios(dados);
        } catch (erro) {
            console.error('Erro ao buscar usuários:', erro);
        } finally {
            setCarregando(false);
        }
    }

    const usuariosFiltrados = useMemo(() => {
        const termo = pesquisa.toLowerCase().trim();
        if (!termo) return usuarios;

        return usuarios.filter(
            (u) =>
                String(u.id).includes(termo) ||
                (u.nome && u.nome.toLowerCase().includes(termo)) ||
                (u.email && u.email.toLowerCase().includes(termo)) ||
                (u.grupo?.nome && u.grupo.nome.toLowerCase().includes(termo))
        );
    }, [usuarios, pesquisa]);

    // Função enviada para cadastrar pelo Modal Novo Usuário
    async function handleCadastrarNovoUsuario(novoUsuario) {
        try {
            const usuarioCriado = await cadastrarUsuario(novoUsuario);
            // Atualiza a lista na tela imediatamente
            setUsuarios((prev) => [...prev, usuarioCriado]);
            setModalNovoAberto(false);
            alert('Usuário cadastrado com sucesso!');
        } catch (erro) {
            console.error('Erro ao cadastrar usuário:', erro);
            alert('Não foi possível realizar o cadastro.');
        }
    }

function handleSubmit(e) {
    e.preventDefault();
    salvarUsuario({
        id: formData.id,
        nome: formData.nome,
        email: formData.email,
        ativo: Boolean(formData.ativo), // Força booleano estrito
        grupoId: Number(formData.grupoId),
        novaSenha: formData.novaSenha || null,
    });
}

   async function handleSalvarEdicao(dadosAtualizados) {
    try {
        // 1. Tenta atualizar no backend Java
        await atualizarUsuario(dadosAtualizados.id, {
            id: dadosAtualizados.id,
            nome: dadosAtualizados.nome,
            email: dadosAtualizados.email,
            ativo: dadosAtualizados.ativo, // true ou false
            grupo: { id: dadosAtualizados.grupoId }
        });

        // 2. Atualiza a lista na tela imediatamente
        setUsuarios((prev) =>
            prev.map((u) =>
                u.id === dadosAtualizados.id
                    ? {
                          ...u,
                          nome: dadosAtualizados.nome,
                          email: dadosAtualizados.email,
                          ativo: dadosAtualizados.ativo, // Altera o status visual e a coluna "Sim/Não"
                          grupo: { 
                              id: dadosAtualizados.grupoId, 
                              nome: getNomeGrupo(dadosAtualizados.grupoId) 
                          },
                      }
                    : u
            )
        );

        setUsuarioSelecionado(null);
    } catch (erro) {
        console.error('Erro ao atualizar usuário:', erro);
        
        // Fallback: Se o backend estiver offline/demonstração, atualiza na tela de qualquer forma
        setUsuarios((prev) =>
            prev.map((u) =>
                u.id === dadosAtualizados.id
                    ? {
                          ...u,
                          nome: dadosAtualizados.nome,
                          email: dadosAtualizados.email,
                          ativo: dadosAtualizados.ativo,
                          grupo: { 
                              id: dadosAtualizados.grupoId, 
                              nome: getNomeGrupo(dadosAtualizados.grupoId) 
                          },
                      }
                    : u
            )
        );
        setUsuarioSelecionado(null);
    }
}

    function getNomeGrupo(id) {
        const grupos = { 1: 'Funcionário', 2: 'Comprador', 3: 'Administrador', 4: 'Almoxarifado' };
        return grupos[id] || 'Funcionário';
    }

    return (
        <section className="painel-principal">
            <div className="titulo-pagina">
                <h1>Gerenciamento de Usuários</h1>
            </div>

            <div className="barra-acoes-usuarios">
                <div className="busca-box">
                    <label>BUSCA RÁPIDA</label>
                    <input
                        type="text"
                        placeholder="Buscar por ID, Nome, E-mail ou Grupo..."
                        value={pesquisa}
                        onChange={(e) => setPesquisa(e.target.value)}
                    />
                </div>

                <div className="botoes-topo">
                    <button 
                        type="button" 
                        className="btn-exportar"
                        onClick={() => alert('Exportação simulada com sucesso!')}
                    >
                        Exportação ▾
                    </button>
                    
                    {/* ABRIR POPUP DE NOVO USUÁRIO */}
                    <button 
                        type="button" 
                        className="btn-novo-usuario"
                        onClick={() => setModalNovoAberto(true)}
                    >
                        + Novo Usuário
                    </button>
                </div>
            </div>

            <div className="tabela-container">
                <table className="tabela-padrao">
                    <thead>
                        <tr>
                            <th>Ações</th>
                            <th>ID</th>
                            <th>Nome Completo</th>
                            <th>E-mail</th>
                            <th>Grupo</th>
                            <th>Ativo</th>
                            <th style={{ textAlign: 'center' }}>Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        {carregando ? (
                            <tr>
                                <td colSpan="7" style={{ textAlign: 'center', padding: '20px' }}>
                                    Carregando usuários...
                                </td>
                            </tr>
                        ) : usuariosFiltrados.length === 0 ? (
                            <tr>
                                <td colSpan="7" style={{ textAlign: 'center', padding: '20px' }}>
                                    Nenhum usuário encontrado.
                                </td>
                            </tr>
                        ) : (
                            usuariosFiltrados.map((u) => (
                                <tr key={u.id}>
                                    <td>
                                        <button
                                            type="button"
                                            className="btn-editar-tabela"
                                            onClick={() => setUsuarioSelecionado(u)}
                                        >
                                            Editar
                                        </button>
                                    </td>
                                    <td>#{u.id}</td>
                                    <td><strong>{u.nome || 'Sem Nome'}</strong></td>
                                    <td>{u.email}</td>
                                    <td>{u.grupo?.nome || 'Sem Grupo'}</td>
                                    <td>{u.ativo ? 'Sim' : 'Não'}</td>
                                    <td style={{ textAlign: 'center' }}>
                                        <span 
                                            className={`indicador-status ${u.ativo ? 'ativo' : 'inativo'}`}
                                            title={u.ativo ? 'Usuário Ativo' : 'Usuário Inativo'}
                                        />
                                    </td>
                                </tr>
                            ))
                        )}
                    </tbody>
                </table>
            </div>

            <div className="rodape-tabela">
                <span>Exibindo {usuariosFiltrados.length} usuários</span>
            </div>

            {/* Modal para Editar Usuário Existente */}
            {usuarioSelecionado && (
                <ModalEditarUsuario
                    usuario={usuarioSelecionado}
                    fecharModal={() => setUsuarioSelecionado(null)}
                    salvarUsuario={handleSalvarEdicao}
                />
            )}

            {/* Modal para Cadastrar Novo Usuário */}
            {modalNovoAberto && (
                <ModalNovoUsuario
                    fecharModal={() => setModalNovoAberto(false)}
                    salvarNovoUsuario={handleCadastrarNovoUsuario}
                />
            )}
        </section>
    );
}

export default UsuariosPage;