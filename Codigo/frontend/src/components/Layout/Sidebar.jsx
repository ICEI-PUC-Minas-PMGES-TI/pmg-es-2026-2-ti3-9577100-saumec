function Sidebar({ onNavegar, paginaAtual }) {
    const usuario = JSON.parse(localStorage.getItem('usuario') || 'null');
    const ehComprador = usuario?.grupo?.nome === 'Comprador';
    const ehAdministrador = usuario?.grupo?.nome === 'Administrador';
    const ehAlmoxarifado = usuario?.grupo?.nome === 'Almoxarifado';

    function sair() {
        localStorage.removeItem('usuario');
        localStorage.removeItem('token');
        onNavegar('login');
    }

    return (
        <aside className="sidebar">

            <div className="menu-titulo">
                MENU
            </div>

            <nav>

                <button type="button" onClick={() => onNavegar('painel')}>
                    Dashboard
                </button>

                <button
                    type="button"
                    className={paginaAtual === 'painel' ? 'active' : ''}
                    onClick={() => onNavegar('painel')}
                >
                    Solicitações
                </button>

                <button
                    type="button"
                    className={
                        paginaAtual === 'solicitacao-material' ? 'active' : ''
                    }
                    onClick={() => onNavegar('solicitacao-material')}
                >
                    Nova solicitação
                </button>

                <button
                    type="button"
                    className={
                        paginaAtual === 'catalogo-materiais' ? 'active' : ''
                    }
                    onClick={() => onNavegar('catalogo-materiais')}
                >
                    Catálogo de materiais
                </button>

                <button
                    type="button"
                    className={
                        paginaAtual === 'cotacao' ? 'active' : ''
                    }
                    onClick={() => onNavegar('cotacao')}
                >
                    Orçamentos
                </button>

                {ehComprador && (
                    <>
                        <button
                            type="button"
                            className={
                                paginaAtual === 'compras' ? 'active' : ''
                            }
                            onClick={() => onNavegar('compras')}
                        >
                            Compras
                        </button>

                        <button
                            type="button"
                            className={
                                paginaAtual === 'fornecedores' ? 'active' : ''
                            }
                            onClick={() => onNavegar('fornecedores')}
                        >
                            Fornecedores
                        </button>
                    </>
                )}
                
            

                {ehAlmoxarifado && (
                    <button
                        type="button"
                        className={
                            paginaAtual === 'recebimento-materiais' ? 'active' : ''
                        }
                        onClick={() => onNavegar('recebimento-materiais')}
                    >
                        Recebimento
                    </button>
                )}

                <button type="button">
                    Projetos
                </button>

                {ehAdministrador && (
                    <button
                        type="button"
                        className={paginaAtual === 'usuarios' ? 'active' : ''}
                        onClick={() => onNavegar('usuarios')}
                        >
                        Usuários
                    </button>
                )}

                <button 
                    type="button"
                    onClick={sair}
                >
                    Sair
                </button>

            </nav>

        </aside>
    );
}

export default Sidebar;
