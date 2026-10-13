
import { useState } from 'react';
import '../../styles/modalEditarUsuario.css';

const telasDisponiveis = [
    { pagina: 'painel', texto: 'Solicitações' },
    { pagina: 'solicitacao-material', texto: 'Nova solicitação' },
    { pagina: 'catalogo-materiais', texto: 'Catálogo de materiais' },
    { pagina: 'cotacao', texto: 'Orçamentos' },
    { pagina: 'compras', texto: 'Compras' },
    { pagina: 'fornecedores', texto: 'Fornecedores' },
    { pagina: 'estoque', texto: 'Estoque' },
    { pagina: 'recebimento-materiais', texto: 'Recebimento' },
    { pagina: 'usuarios', texto: 'Usuários' },
    { pagina: 'grupos', texto: 'Grupos' },
];

function ModalGrupo({ grupo, fecharModal, salvarGrupo }) {
    const editando = Boolean(grupo);

    const [nome, setNome] = useState(grupo?.nome || '');
    const [ativo, setAtivo] = useState(grupo?.ativo ?? true);
    const [paginasPermitidas, setPaginasPermitidas] = useState(
        grupo?.paginasPermitidas || []
    );
    const [erro, setErro] = useState('');
    const [salvando, setSalvando] = useState(false);

    function alternarPagina(pagina) {
        setPaginasPermitidas((anteriores) =>
            anteriores.includes(pagina)
                ? anteriores.filter((item) => item !== pagina)
                : [...anteriores, pagina]
        );
    }

    async function handleSubmit(event) {
        event.preventDefault();

        if (!nome.trim()) {
            setErro('Informe o nome do grupo.');
            return;
        }

        setErro('');
        setSalvando(true);

        try {
            const mensagemErro = await salvarGrupo({
                ...(editando ? { id: grupo.id } : {}),
                nome: nome.trim(),
                ativo,
                paginasPermitidas,
            });

            if (mensagemErro) {
                setErro(mensagemErro);
            }
        } catch {
            setErro('Não foi possível salvar o grupo.');
        } finally {
            setSalvando(false);
        }
    }

    return (
        <div className="modal-overlay">
            <div className="modal-container modal-editar-usuario">
                <div className="modal-header">
                    <h2>
                        {editando
                            ? `Editar Grupo #${grupo.id}`
                            : 'Cadastrar Novo Grupo'}
                    </h2>

                    <button
                        type="button"
                        className="btn-fechar"
                        onClick={fecharModal}
                        aria-label="Fechar"
                    >
                        &times;
                    </button>
                </div>

                <form onSubmit={handleSubmit} className="modal-body">
                    {erro && (
                        <span className="mensagem-erro" role="alert">
                            {erro}
                        </span>
                    )}

                    <div className="form-group">
                        <label htmlFor="nomeGrupo">NOME DO GRUPO *</label>

                        <input
                            id="nomeGrupo"
                            type="text"
                            placeholder="Ex.: Engenharia/Projetista"
                            value={nome}
                            onChange={(event) => setNome(event.target.value)}
                            required
                            maxLength={100}
                        />
                    </div>

                    <div className="form-group row-toggle">
                        <label className="switch-label">
                            <span>Status do grupo:</span>

                            <div className="switch-wrapper">
                                <input
                                    type="checkbox"
                                    checked={ativo}
                                    onChange={(event) =>
                                        setAtivo(event.target.checked)
                                    }
                                />
                                <span className="slider round"></span>
                            </div>

                            <strong
                                className={
                                    ativo
                                        ? 'status-text-ativo'
                                        : 'status-text-inativo'
                                }
                            >
                                {ativo ? 'Ativo' : 'Inativo'}
                            </strong>
                        </label>
                    </div>

                    <div className="form-group">
                        <label>TELAS PERMITIDAS</label>

                        <p>
                            Selecione as telas que os usuários deste grupo
                            poderão acessar.
                        </p>

                        <div className="lista-permissoes">
                            {telasDisponiveis.map((tela) => (
                                <label
                                    key={tela.pagina}
                                    className="permissao-item"
                                >
                                    <input
                                        type="checkbox"
                                        checked={paginasPermitidas.includes(
                                            tela.pagina
                                        )}
                                        onChange={() =>
                                            alternarPagina(tela.pagina)
                                        }
                                    />

                                    <span>{tela.texto}</span>
                                </label>
                            ))}
                        </div>
                    </div>

                    <div className="modal-actions">
                        <button
                            type="button"
                            className="btn-secundario"
                            onClick={fecharModal}
                            disabled={salvando}
                        >
                            Cancelar
                        </button>

                        <button
                            type="submit"
                            className="btn-confirmar"
                            disabled={salvando}
                        >
                            {salvando
                                ? 'Salvando...'
                                : editando
                                    ? 'Salvar Alterações'
                                    : 'Cadastrar Grupo'}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
}

export default ModalGrupo;