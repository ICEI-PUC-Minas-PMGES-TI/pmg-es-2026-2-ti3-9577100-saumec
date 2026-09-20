function Sidebar() {
  return (
    <aside className="sidebar">

      <div className="logo">
        SAUMEC
      </div>

      <div className="menu-titulo">
        MENU
      </div>

      <nav>

        <a href="#">
          Dashboard
        </a>

        <a href="#" className="active">
          Solicitações
        </a>

        <a href="#">
          Nova solicitação
        </a>

        <a href="#">
          Orçamentos
        </a>

        <a href="#">
          Estoque
        </a>

        <a href="#">
          Projetos
        </a>

        <a href="#">
          Usuários
        </a>

        <a href="#">
          Sair
        </a>

      </nav>

    </aside>
  );
}

export default Sidebar;