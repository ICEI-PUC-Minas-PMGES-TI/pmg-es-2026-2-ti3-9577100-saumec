const perfisDeGarantia = new Set(['Comercial', 'Projetista', 'Gestor', 'Administrador']);

const paginasPorPerfil = {
    Funcionário: [
        'painel',
        'solicitacao-material',
        'catalogo-materiais',
        'apontamento-horas',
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
        'chamados-garantia',
        'orcamento-comercial',
        'kanban',
        'clientes',
        'painel',
        'catalogo-materiais',
    ],

    Projetista: [
        'chamados-garantia',
        'projetos-os',
        'prazos-internos',
        'kanban',
        'painel',
        'solicitacao-material',
        'catalogo-materiais',
        'apontamento-horas',
    ],

    Gestor: [
        'chamados-garantia',
        'acompanhamento-projetos',
        'consumo-projetos',
        'comparativo-projetos',
        'indicadores-compras',
        'historico',
        'projetos-os',
        'prazos-internos',
        'apontamento-horas',
        'kanban',
        'painel',
        'catalogo-materiais',
    ],

    Administrador: [
        'chamados-garantia',
        'acompanhamento-projetos',
        'consumo-projetos',
        'comparativo-projetos',
        'indicadores-compras',
        'historico',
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
        'apontamento-horas',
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

    if (pagina === 'chamados-garantia' && !perfisDeGarantia.has(obterPerfilUsuario(usuario))) {
        return false;
    }

    return obterPaginasPermitidas(usuario).includes(pagina);
}

// Primeira tela de cada perfil depois do login. A ordem das permissões
// que vem do backend não é garantida, e sem esta lista vários perfis
// caíam no Catálogo de materiais.
const paginaInicialPorPerfil = {
    Funcionário: 'painel',
    Comprador: 'painel',
    Almoxarifado: 'recebimento-materiais',
    Comercial: 'orcamento-comercial',
    Projetista: 'painel',
    Gestor: 'acompanhamento-projetos',
    Administrador: 'painel',
};

export function obterPaginaInicial(usuario) {
    const paginaDoPerfil =
        paginaInicialPorPerfil[obterPerfilUsuario(usuario)];

    // Usa a tela do perfil só se o grupo ainda tiver acesso a ela.
    if (paginaDoPerfil && usuarioPodeAcessar(usuario, paginaDoPerfil)) {
        return paginaDoPerfil;
    }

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
    { pagina: 'chamados-garantia', texto: 'Chamados de garantia' },
    { pagina: 'acompanhamento-projetos', texto: 'Acompanhamento de projetos' },
    { pagina: 'consumo-projetos', texto: 'Consumo por projeto' },
    { pagina: 'comparativo-projetos', texto: 'Comparativo do projeto' },
    { pagina: 'indicadores-compras', texto: 'Indicadores de compras' },
    { pagina: 'historico', texto: 'Histórico' },
    { pagina: 'projetos-os', texto: 'Projetos e OS' },
    { pagina: 'prazos-internos', texto: 'Prazos internos' },
    { pagina: 'apontamento-horas', texto: 'Apontamento de horas' },
    { pagina: 'painel', texto: 'Solicitações' },
    { pagina: 'solicitacao-material', texto: 'Nova solicitação' },
    { pagina: 'catalogo-materiais', texto: 'Catálogo de materiais' },
    { pagina: 'cotacao', texto: 'Cotações de compra' },
    { pagina: 'clientes', texto: 'Clientes' },
    { pagina: 'orcamento-comercial', texto: 'Orçamentos comerciais' },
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
    { pagina: 'chamados-garantia', texto: 'Chamados de garantia' },
    { pagina: 'acompanhamento-projetos', texto: 'Acompanhamento de projetos' },
    { pagina: 'consumo-projetos', texto: 'Consumo por projeto' },
    { pagina: 'comparativo-projetos', texto: 'Comparativo do projeto' },
    { pagina: 'indicadores-compras', texto: 'Indicadores de compras' },
    { pagina: 'historico', texto: 'Histórico de alterações' },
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
    { pagina: 'apontamento-horas', texto: 'Apontamento de horas' },
    { pagina: 'orcamento-comercial', texto: 'Orçamento comercial' },
    { pagina: 'kanban', texto: 'Painel Kanban' },
    { pagina: 'clientes', texto: 'Clientes' },
];

export function obterPaginasPadrao(perfil) {
    return paginasPorPerfil[perfil] || [];
}
