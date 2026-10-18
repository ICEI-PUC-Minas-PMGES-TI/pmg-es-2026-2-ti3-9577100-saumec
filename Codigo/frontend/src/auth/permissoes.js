const paginasPorPerfil = {
    Funcionário: [
        'painel',
        'solicitacao-material',
        'catalogo-materiais',
    ],
    Comprador: [
        'painel',
        'catalogo-materiais',
        'cotacao',
        'compras',
        'fornecedores',
        'estoque',
    ],
    Almoxarifado: [
        'painel',
        'catalogo-materiais',
        'estoque',
        'recebimento-materiais',
    ],
    Comercial: [
        'orcamento-comercial',
        'kanban-orcamentos',
        'clientes',
        'painel',
        'catalogo-materiais',
    ],
    Projetista: ['projetos-os', 'prazos-internos', 'painel', 'solicitacao-material', 'catalogo-materiais'],
    Gestor: ['projetos-os', 'prazos-internos', 'painel', 'catalogo-materiais'],
    // O Administrador acessa todas as telas.
    Administrador: [
        'painel',
        'solicitacao-material',
        'catalogo-materiais',
        'cotacao',
        'compras',
        'fornecedores',
        'estoque',
        'recebimento-materiais',
        'usuarios',
        'projetos-os',
        'prazos-internos',
        'orcamento-comercial',
        'kanban-orcamentos',
        'clientes',
    ],
};

export function obterPerfilUsuario(usuario) {
    return usuario?.grupo?.nome || '';
}

export function obterPaginasPermitidas(usuario) {
    const perfil = obterPerfilUsuario(usuario);

    return paginasPorPerfil[perfil] || [];
}

export function usuarioPodeAcessar(usuario, pagina) {
    if (pagina === 'login') {
        return true;
    }

    return obterPaginasPermitidas(usuario).includes(pagina);
}

export function obterPaginaInicial(usuario) {
    return obterPaginasPermitidas(usuario)[0] || 'login';
}

// Itens do menu lateral que o usuário pode ver (mesma regra das páginas).
export function obterItensMenu(usuario) {
    return itensMenu.filter((item) => usuarioPodeAcessar(usuario, item.pagina));
}

// Comprador e Administrador veem a fila inteira e fazem cotação e compra.
export function podeComprar(usuario) {
    return ['Comprador', 'Administrador'].includes(obterPerfilUsuario(usuario));
}

// Todos consultam o catálogo; só Compras, Almoxarifado e Administrador alteram.
export function podeEditarCatalogo(usuario) {
    return ['Comprador', 'Almoxarifado', 'Administrador'].includes(obterPerfilUsuario(usuario));
}

export const itensMenu = [
    { pagina: 'projetos-os', texto: 'Projetos e OS' },
    { pagina: 'prazos-internos', texto: 'Prazos internos' },
    {
        pagina: 'painel',
        texto: 'Solicitações',
    },
    {
        pagina: 'solicitacao-material',
        texto: 'Nova solicitação',
    },
    {
        pagina: 'catalogo-materiais',
        texto: 'Catálogo de materiais',
    },
    {
        pagina: 'cotacao',
        texto: 'Cotações de compra',
    },
    {
        pagina: 'clientes',
        texto: 'Clientes',
    },
    {
        pagina: 'orcamento-comercial',
        texto: 'Novo orçamento',
    },
    {
        pagina: 'kanban-orcamentos',
        texto: 'Kanban de orçamentos',
    },
    {
        pagina: 'compras',
        texto: 'Compras',
    },
    {
        pagina: 'fornecedores',
        texto: 'Fornecedores',
    },
    {
        pagina: 'estoque',
        texto: 'Estoque',
    },
    {
        pagina: 'recebimento-materiais',
        texto: 'Recebimento',
    },
    {
        pagina: 'usuarios',
        texto: 'Usuários',
    },
];
