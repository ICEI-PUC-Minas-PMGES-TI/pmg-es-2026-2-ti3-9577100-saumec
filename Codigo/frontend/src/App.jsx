import { useCallback, useEffect, useState } from 'react';

import Layout from './components/Layout/Layout';

import LoginCadastro from './pages/LoginCadastro';
import PainelSolicitacoes from './pages/PainelSolicitacoes';
import SolicitacaoMaterial from './pages/SolicitacaoMaterial';
import CotacaoPage from './pages/Cotacao/CotacaoPage';
import CompraPage from './pages/Compra/CompraPage';
import UsuariosPage from './pages/UsuariosPage';
import GruposPage from './pages/Grupos/GruposPage';
import FornecedoresPage from './pages/FornecedoresPage';
import CatalogoMateriaisPage from './pages/CatalogoMateriaisPage';
import RecebimentoMateriaisPage from './pages/RecebimentoMateriaisPage';
import EstoquePage from './pages/EstoquePage';
import OrcamentoComercialPage from './pages/OrcamentoComercialPage';
import ProjetosOsPage from './pages/ProjetosOsPage';
import ApontamentoHorasPage from './pages/ApontamentoHorasPage';
import ClientesPage from './pages/ClientesPage';
import PrazosInternosPage from './pages/PrazosInternosPage';
import PainelKanbanPage from './pages/PainelKanbanPage';
import AcompanhamentoProjetosPage from './pages/AcompanhamentoProjetosPage';
import IndicadoresComprasPage from './pages/IndicadoresComprasPage';
import ConsumoProjetoPage from './pages/ConsumoProjetoPage';
import ComparativoProjetoPage from './pages/ComparativoProjetoPage';
import SobrasPage from './pages/SobrasPage';
import HistoricoPage from './pages/HistoricoPage';
import ChamadosGarantiaPage from './pages/ChamadosGarantiaPage';

import {
    obterPaginaInicial,
    usuarioPodeAcessar,
} from './auth/permissoes';

import { dadosPainelSolicitacoes } from './data/dadosPainelSolicitacoes';

import {
    buscarSolicitacoes,
    mensagemDeErro,
    sairDoSistema,
    semResposta,
} from './services/solicitacoesApi';

function lerUsuarioSalvo() {
    try {
        return JSON.parse(localStorage.getItem('usuario') || 'null');
    } catch {
        return null;
    }
}

function App() {
    const [usuarioLogado, setUsuarioLogado] = useState(lerUsuarioSalvo);

    const [paginaAtual, setPaginaAtual] = useState(() => {
        const usuarioSalvo = lerUsuarioSalvo();

        return usuarioSalvo
            ? obterPaginaInicial(usuarioSalvo)
            : 'login';
    });

    const [solicitacoes, setSolicitacoes] = useState([]);
    const [erroSolicitacoes, setErroSolicitacoes] = useState('');

    // Solicitação selecionada para cotação ou compra.
    const [solicitacaoSelecionada, setSolicitacaoSelecionada] =
        useState(null);

    const [criarOrcamentoAoAbrir, setCriarOrcamentoAoAbrir] = useState(false);

    // RF23 (T7): solicitação escolhida em uma notificação, aberta nos detalhes do painel.
    const [solicitacaoNotificada, setSolicitacaoNotificada] = useState(null);
    const [modoDemonstracao, setModoDemonstracao] = useState(false);

    const estaLogado = Boolean(usuarioLogado) && paginaAtual !== 'login';
    const noPainel = paginaAtual === 'painel';

    const carregarSolicitacoes = useCallback(() => {
        buscarSolicitacoes()
            .then((listaDoBackend) => {
                setSolicitacoes(listaDoBackend);
                setModoDemonstracao(false);
                setErroSolicitacoes('');
            })
            .catch((erro) => {
                // Usa dados de exemplo somente quando a API não responde.
                if (semResposta(erro)) {
                    setSolicitacoes(dadosPainelSolicitacoes);
                    setModoDemonstracao(true);
                    setErroSolicitacoes('');
                    return;
                }

                setModoDemonstracao(false);
                setErroSolicitacoes(
                    mensagemDeErro(
                        erro,
                        'Não foi possível carregar as solicitações.'
                    )
                );
            });
    }, []);

    // Atualiza as solicitações sempre que o painel é aberto.
    useEffect(() => {
        if (estaLogado && noPainel) {
            carregarSolicitacoes();
        }
    }, [estaLogado, noPainel, carregarSolicitacoes]);

    function adicionarSolicitacao(solicitacaoCriada) {
        setSolicitacoes((listaAtual) => [
            solicitacaoCriada,
            ...listaAtual,
        ]);
    }

    function trocarSolicitacao(id, nova) {
        setSolicitacoes((listaAtual) =>
            listaAtual.map((solicitacao) =>
                solicitacao.id === id ? nova : solicitacao
            )
        );
    }

    function abrirPaginaCotacao(solicitacao) {
        setSolicitacaoSelecionada(solicitacao);
        setPaginaAtual('cotacao');
    }

    function abrirPaginaCompra(solicitacao) {
        setSolicitacaoSelecionada(solicitacao);
        setPaginaAtual('compras');
    }

    // Navegação pelo menu: limpa a solicitação selecionada.
    function navegar(pagina, criarOrcamento = false) {
        setCriarOrcamentoAoAbrir(criarOrcamento);
        setSolicitacaoSelecionada(null);
        setPaginaAtual(pagina);
    }

    function abrirSolicitacaoNotificada(id) {
        setSolicitacaoNotificada(id);
        if (paginaAtual === 'painel') {
            carregarSolicitacoes();
        } else {
            navegar('painel');
        }
    }

    function navegarAposLogin(usuario) {
        setUsuarioLogado(usuario);
        setPaginaAtual(obterPaginaInicial(usuario));
    }

    async function sair() {
        try {
            await sairDoSistema();
        } catch {
            // Encerra a sessão local mesmo se a API estiver indisponível.
        }

        localStorage.removeItem('usuario');
        localStorage.removeItem('token');

        setUsuarioLogado(null);
        setSolicitacoes([]);
        setSolicitacaoSelecionada(null);
        setSolicitacaoNotificada(null);
        setModoDemonstracao(false);
        setErroSolicitacoes('');
        setPaginaAtual('login');
    }

    // Impede a renderização de páginas sem permissão.
    const paginaRenderizada =
        estaLogado && !usuarioPodeAcessar(usuarioLogado, paginaAtual)
            ? obterPaginaInicial(usuarioLogado)
            : paginaAtual;

    if (paginaRenderizada === 'login' || !usuarioLogado) {
        return (
            <LoginCadastro navegarAposLogin={navegarAposLogin} />
        );
    }

    return (
        <Layout
            usuario={usuarioLogado}
            onNavegar={navegar}
            onSair={sair}
            paginaAtual={paginaRenderizada}
            onAbrirSolicitacao={abrirSolicitacaoNotificada}
        >
            {modoDemonstracao && (
                <p className="aviso-demonstracao">
                    Backend desligado: as telas estão usando dados de exemplo.
                </p>
            )}

            {paginaRenderizada === 'solicitacao-material' ? (
                <SolicitacaoMaterial
                    voltarParaPainel={() => navegar('painel')}
                    adicionarSolicitacao={adicionarSolicitacao}
                />
            ) : paginaRenderizada === 'cotacao' ? (
                <CotacaoPage
                    solicitacao={solicitacaoSelecionada}
                    selecionarSolicitacao={abrirPaginaCotacao}
                    atualizarSolicitacao={trocarSolicitacao}
                    abrirPaginaCompra={abrirPaginaCompra}
                    voltar={() => navegar('painel')}
                />
            ) : paginaRenderizada === 'compras' ? (
                <CompraPage
                    orcamentoInicial={solicitacaoSelecionada}
                    atualizarSolicitacao={trocarSolicitacao}
                />
            ) : paginaRenderizada === 'fornecedores' ? (
                <FornecedoresPage />
            ) : paginaRenderizada === 'catalogo-materiais' ? (
                <CatalogoMateriaisPage usuario={usuarioLogado} />
            ) : paginaRenderizada === 'recebimento-materiais' ? (
                <RecebimentoMateriaisPage />
            ) : paginaRenderizada === 'estoque' ? (
                <EstoquePage usuario={usuarioLogado} />
            ) : paginaRenderizada === 'sobras' ? (
                <SobrasPage />
            ) : paginaRenderizada === 'orcamento-comercial' ? (
                <OrcamentoComercialPage
                    abrirKanban={() => navegar('kanban')}
                    criarAoAbrir={criarOrcamentoAoAbrir}
                />
            ) : paginaRenderizada === 'kanban' ? (
                <PainelKanbanPage
                    usuario={usuarioLogado}
                    abrirFormulario={() => navegar('orcamento-comercial', true)}
                />
            ) : paginaRenderizada === 'clientes' ? (
                <ClientesPage />
            ) : paginaRenderizada === 'acompanhamento-projetos' ? (
                <AcompanhamentoProjetosPage />
            ) : paginaRenderizada === 'chamados-garantia' ? (
                <ChamadosGarantiaPage usuario={usuarioLogado} />
            ) : paginaRenderizada === 'consumo-projetos' ? (
                <ConsumoProjetoPage />
            ) : paginaRenderizada === 'comparativo-projetos' ? (
                <ComparativoProjetoPage />
            ) : paginaRenderizada === 'indicadores-compras' ? (
                <IndicadoresComprasPage />
            ) : paginaRenderizada === 'historico' ? (
                <HistoricoPage />
            ) : paginaRenderizada === 'projetos-os' ? (
                <ProjetosOsPage />
            ) : paginaRenderizada === 'apontamento-horas' ? (
                <ApontamentoHorasPage usuario={usuarioLogado} />
            ) : paginaRenderizada === 'prazos-internos' ? (
                <PrazosInternosPage />
            ) : paginaRenderizada === 'usuarios' ? (
                <UsuariosPage />
            ) : paginaRenderizada === 'grupos' ? (
                <GruposPage />
            ) : (
                <PainelSolicitacoes
                    usuario={usuarioLogado}
                    solicitacoes={solicitacoes}
                    erro={erroSolicitacoes}
                    abrirPaginaCotacao={abrirPaginaCotacao}
                    abrirPaginaCompra={abrirPaginaCompra}
                    solicitacaoNotificada={solicitacaoNotificada}
                    aoAbrirNotificada={() => setSolicitacaoNotificada(null)}
                />
            )}
        </Layout>
    );
}

export default App;
