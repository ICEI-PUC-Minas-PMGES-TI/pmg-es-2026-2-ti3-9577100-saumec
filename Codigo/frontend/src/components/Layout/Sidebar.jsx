function Sidebar({ onNavegar, paginaAtual }) {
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
                        paginaAtual === 'cotacao' ? 'active' : ''
                    }
                    onClick={() => onNavegar('cotacao')}
                >
                    Orçamentos
                </button>
                
            

                <button type="button">
                    Estoque
                </button>

                <button type="button">
                    Projetos
                </button>

                <button 
                    type="button"
                    className={paginaAtual === 'usuarios' ? 'ativo' : ''}
                    onClick={() => onNavegar('usuarios')}
                    >
                    Usuários
                </button>

                <button 
                    type="button"
                    onClick={() => onNavegar('login')}
                >
                    Sair
                </button>

            </nav>

        </aside>
    );
}

export default Sidebar;