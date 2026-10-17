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
        'grupos',
    ],
};

export function obterPerfilUsuario(usuario) {
    return usuario?.grupo?.nome || '';
}

export function obterPaginasPermitidas(usuario) {
    return usuario?.grupo?.paginasPermitidas ?? [];
}

export function usuarioPodeAcessar(usuario, pagina) {
    const paginasPermitidas = obterPaginasPermitidas(usuario);

    return paginasPermitidas.includes(pagina);
}

export function obterPaginaInicial(usuario) {
    return obterPaginasPermitidas(usuario)[0] || 'login';
}

// Itens do menu lateral que o usuário pode ver (mesma regra das páginas).
export function obterItensMenu(usuario) {
    return itensMenu.filter((item) => usuarioPodeAcessar(usuario, item.pagina));
}

// Comprar se o grupo tiver acesso à cotação ou à tela de compras.
export function podeComprar(usuario) {
    return (
        usuarioPodeAcessar(usuario, 'cotacao') ||
        usuarioPodeAcessar(usuario, 'compras')
    );
}

// Editar o catálogo se o grupo tiver acesso à tela do catálogo.
export function podeEditarCatalogo(usuario) {
    return usuarioPodeAcessar(usuario, 'catalogo-materiais');
}

export const itensMenu = [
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
        texto: 'Orçamentos',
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

    {
        pagina: 'grupos',
        texto: 'Grupos',
    },
];
