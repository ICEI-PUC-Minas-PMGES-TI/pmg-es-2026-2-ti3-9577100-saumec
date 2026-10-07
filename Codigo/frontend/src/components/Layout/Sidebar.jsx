import { obterItensMenu } from '../../auth/permissoes';

// Os itens vêm de auth/permissoes.js — a mesma regra que libera as páginas.
function Sidebar({ usuario, onNavegar, onSair, paginaAtual }) {
    return (
        <aside className="sidebar">

            <div className="menu-titulo">
                MENU
            </div>

            <nav>

                {obterItensMenu(usuario).map((item) => (
                    <button
                        key={item.pagina}
                        type="button"
                        className={paginaAtual === item.pagina ? 'active' : ''}
                        onClick={() => onNavegar(item.pagina)}
                    >
                        {item.texto}
                    </button>
                ))}

                <button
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
