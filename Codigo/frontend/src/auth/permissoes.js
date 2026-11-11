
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
        'sobras',
    ],

    Comercial: [
        'orcamento-comercial',
        'kanban',
        'clientes',
        'painel',
        'catalogo-materiais',
    ],

    Projetista: [
        'projetos-os',
        'prazos-internos',
        'kanban',
        'painel',
        'solicitacao-material',
        'catalogo-materiais',
    ],

    Gestor: [
        'acompanhamento-projetos',
        'indicadores-compras',
        'projetos-os',
        'prazos-internos',
        'kanban',
        'painel',
        'catalogo-materiais',
    ],

    Administrador: [
        'acompanhamento-projetos',
        'indicadores-compras',
        'painel',
        'solicitacao-material',
        'catalogo-materiais',
        'cotacao',
        'compras',
        'fornecedores',
        'estoque',
        'recebimento-materiais',
        'sobras',
        'usuarios',
        'grupos',
        'projetos-os',
        'prazos-internos',
        'orcamento-comercial',
        'kanban',
        'clientes',
    ],
};

export function obterPerfilUsuario(usuario) {
    return usuario?.grupo?.nome || '';
}

export function obterPaginasPermitidas(usuario) {
    const paginasDoGrupo = usuario?.grupo?.paginasPermitidas;

    // Prioriza as permissões configuradas no backend.
    if (Array.isArray(paginasDoGrupo)) {
        return paginasDoGrupo;
    }

    // Compatibilidade com usuários cujo grupo ainda não
    // possui a lista de permissões carregada.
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

// Itens do menu lateral seguem as permissões do usuário.
export function obterItensMenu(usuario) {
    return itensMenu.filter((item) =>
        usuarioPodeAcessar(usuario, item.pagina)
    );
}

// Pode comprar se o grupo tiver acesso à cotação ou às compras.
export function podeComprar(usuario) {
    return (
        usuarioPodeAcessar(usuario, 'cotacao') ||
        usuarioPodeAcessar(usuario, 'compras')
    );
}

// Consulta ao catálogo é ampla, mas só Comprador, Almoxarifado e
// Administrador podem alterá-lo (criar, editar e excluir materiais).
export function podeEditarCatalogo(usuario) {
    return ['Comprador', 'Almoxarifado', 'Administrador'].includes(
        obterPerfilUsuario(usuario)
    );
}

export const itensMenu = [
    { pagina: 'acompanhamento-projetos', texto: 'Acompanhamento de projetos' },
    { pagina: 'indicadores-compras', texto: 'Indicadores de compras' },
    { pagina: 'projetos-os', texto: 'Projetos e OS' },
    { pagina: 'prazos-internos', texto: 'Prazos internos' },
    { pagina: 'painel', texto: 'Solicitações' },
    { pagina: 'solicitacao-material', texto: 'Nova solicitação' },
    { pagina: 'catalogo-materiais', texto: 'Catálogo de materiais' },
    { pagina: 'cotacao', texto: 'Cotações de compra' },
    { pagina: 'clientes', texto: 'Clientes' },
    { pagina: 'orcamento-comercial', texto: 'Novo orçamento' },
    { pagina: 'kanban', texto: 'Painel Kanban' },
    { pagina: 'compras', texto: 'Compras' },
    { pagina: 'fornecedores', texto: 'Fornecedores' },
    { pagina: 'estoque', texto: 'Estoque' },
    { pagina: 'recebimento-materiais', texto: 'Recebimento' },
    { pagina: 'sobras', texto: 'Sobras' },
    { pagina: 'usuarios', texto: 'Usuários' },
    { pagina: 'grupos', texto: 'Grupos' },
];


export const paginasDisponiveis = [
    { pagina: 'acompanhamento-projetos', texto: 'Acompanhamento de projetos' },
    { pagina: 'indicadores-compras', texto: 'Indicadores de compras' },
    { pagina: 'painel', texto: 'Solicitações' },
    { pagina: 'solicitacao-material', texto: 'Nova solicitação' },
    { pagina: 'catalogo-materiais', texto: 'Catálogo de materiais' },
    { pagina: 'cotacao', texto: 'Cotações de compra' },
    { pagina: 'compras', texto: 'Compras' },
    { pagina: 'fornecedores', texto: 'Fornecedores' },
    { pagina: 'estoque', texto: 'Estoque' },
    { pagina: 'recebimento-materiais', texto: 'Recebimento de materiais' },
    { pagina: 'sobras', texto: 'Sobras' },
    { pagina: 'usuarios', texto: 'Usuários' },
    { pagina: 'grupos', texto: 'Grupos' },
    { pagina: 'projetos-os', texto: 'Projetos e OS' },
    { pagina: 'prazos-internos', texto: 'Prazos internos' },
    { pagina: 'orcamento-comercial', texto: 'Orçamento comercial' },
    { pagina: 'kanban', texto: 'Painel Kanban' },
    { pagina: 'clientes', texto: 'Clientes' },
];

export function obterPaginasPadrao(perfil) {
    return paginasPorPerfil[perfil] || [];
}
