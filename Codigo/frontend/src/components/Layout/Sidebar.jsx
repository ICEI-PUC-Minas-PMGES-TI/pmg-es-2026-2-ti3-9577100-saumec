import { obterItensMenu } from '../../auth/permissoes';

// Os itens vêm de auth/permissoes.js — a mesma regra que libera as páginas.
function Sidebar({ usuario, onNavegar, onSair, paginaAtual }) {
    return (
        <aside className="sidebar">
            <div className="sidebar-heading">
                Área de trabalho
            </div>

            <nav aria-label="Navegação principal">
                {obterItensMenu(usuario).map((item) => (
                    <button
                        key={item.pagina}
                        type="button"
                        className={`sidebar-link${paginaAtual === item.pagina ? ' active' : ''}`}
                        aria-current={paginaAtual === item.pagina ? 'page' : undefined}
                        onClick={() => onNavegar(item.pagina)}
                    >
                        {item.texto}
                    </button>
                ))}

                <button
                    className="sidebar-link sidebar-logout"
                    type="button"
                    onClick={onSair}
                >
                    Sair
                </button>
            </nav>
        </aside>
    );
}

export default Sidebar;
