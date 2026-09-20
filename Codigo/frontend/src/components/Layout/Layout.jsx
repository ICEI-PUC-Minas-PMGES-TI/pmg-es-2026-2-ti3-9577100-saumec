import Sidebar from './Sidebar';
import Header from './Header';

function Layout({ children, onNavegar, paginaAtual }) {
    return (
        <div className="app">

            <Header />

            <div className="layout">

                <Sidebar onNavegar={onNavegar} paginaAtual={paginaAtual} />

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

