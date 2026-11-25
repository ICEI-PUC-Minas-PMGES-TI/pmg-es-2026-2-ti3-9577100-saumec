import Sidebar from './Sidebar';
import Header from './Header';

function Layout({ children, usuario, onNavegar, onSair, paginaAtual, onAbrirSolicitacao }) {
    return (
        <div className="app">

            <Header usuario={usuario} onSair={onSair} onAbrirSolicitacao={onAbrirSolicitacao} />

            <div className="layout">

                <Sidebar
                    usuario={usuario}
                    onNavegar={onNavegar}
                    onSair={onSair}
                    paginaAtual={paginaAtual}
                />

                <div className="main">

                    <main className="content">
                        {children}
                    </main>

                </div>

            </div>

        </div>
    );
}

export default Layout;
