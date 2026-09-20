function Header() {
    return (
        <header className="header">

            <div className="header-titulo">
                <h1>
                    Painel de Solicitações
                </h1>

                <p>
                    Acompanhe o andamento das solicitações de compra.
                </p>
            </div>

            <div className="user-box">

                <span>
                    Usuário: João Silva
                </span>

                {/*         
        <span>
        Usuário: {usuario.nome}
        </span> */}


                <button className="btn-perfil">
                    Perfil
                </button>

            </div>

        </header>
    );
}

export default Header;

