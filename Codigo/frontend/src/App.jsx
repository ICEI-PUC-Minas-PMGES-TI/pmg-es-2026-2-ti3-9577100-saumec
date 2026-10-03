import { useEffect, useState } from 'react';

import Layout from './components/Layout/Layout';

import LoginCadastro from './pages/LoginCadastro';
import PainelSolicitacoes from './pages/PainelSolicitacoes';
import SolicitacaoMaterial from './pages/SolicitacaoMaterial';
import CotacaoPage from './pages/Cotacao/CotacaoPage';
import CompraPage from './pages/Compra/CompraPage';
import UsuariosPage from './pages/UsuariosPage';
import FornecedoresPage from './pages/FornecedoresPage';
import CatalogoMateriaisPage from './pages/CatalogoMateriaisPage';
import RecebimentoMateriaisPage from './pages/RecebimentoMateriaisPage';
import EstoquePage from './pages/EstoquePage';
import {
    obterPaginaInicial,
    usuarioPodeAcessar
} from './auth/permissoes';

import { dadosPainelSolicitacoes } from './data/dadosPainelSolicitacoes';

import {
    buscarSolicitacoes,
    criarCotacao
} from './services/solicitacoesApi';

function App() {
    const [usuarioLogado, setUsuarioLogado] = useState(() =>
        JSON.parse(localStorage.getItem('usuario') || 'null')
    );
    const [paginaAtual, setPaginaAtual] = useState(() => {
        const usuarioSalvo =
            JSON.parse(localStorage.getItem('usuario') || 'null');

        return usuarioSalvo
            ? obterPaginaInicial(usuarioSalvo)
            : 'login';
    });

    const [solicitacoes, setSolicitacoes] = useState([]);

    const [solicitacaoSelecionada, setSolicitacaoSelecionada] =
        useState(null);

    const [modoDemonstracao, setModoDemonstracao] = useState(false);

    const estaLogado = paginaAtual !== 'login';

    useEffect(() => {
        // A API só responde depois do login, porque pede o token do usuário.
        if (!estaLogado) {
            return;
        }

        buscarSolicitacoes()
            .then((listaDoBackend) => {
                setSolicitacoes(listaDoBackend);
                setModoDemonstracao(false);
            })
            .catch(() => {
                setSolicitacoes(dadosPainelSolicitacoes);
                setModoDemonstracao(true);
            });
    }, [estaLogado]);

    function adicionarSolicitacao(solicitacaoCriada) {
        setSolicitacoes((listaAtual) => {

            if (solicitacaoCriada.id) {
                return [solicitacaoCriada, ...listaAtual];
            }

            let maiorNumero = 0;

            for (const solicitacao of listaAtual) {
                if (solicitacao.id > maiorNumero) {
                    maiorNumero = solicitacao.id;
                }
            }

            return [
                {
                    ...solicitacaoCriada,
                    id: maiorNumero + 1
                },
                ...listaAtual,
            ];
        });
    }

    async function salvarCotacao(id, cotacao) {
        try {
            const solicitacaoAtualizada =
                await criarCotacao(id, cotacao);

            trocarSolicitacao(
                id,
                solicitacaoAtualizada
            );

        } catch {
            setSolicitacoes((listaAtual) =>
                listaAtual.map((solicitacao) =>
                    solicitacao.id === id
                        ? {
                            ...solicitacao,
                            status: 'Cotado',
                            cotacao
                        }
                        : solicitacao
                )
            );
        }
    }

    function trocarSolicitacao(id, nova) {
        setSolicitacoes((listaAtual) =>
            listaAtual.map((solicitacao) =>
                solicitacao.id === id
                    ? nova
                    : solicitacao
            )
        );
    }

    function abrirPaginaCotacao(solicitacao) {
        setSolicitacaoSelecionada(solicitacao);
        setPaginaAtual('cotacao');
    }

    function navegarAposLogin(usuario) {
        setUsuarioLogado(usuario);
        setPaginaAtual(obterPaginaInicial(usuario));
    }

    function cadastrarUsuario() {
        // Backend de cadastro ainda não existe: por enquanto só
        // volta para a tela de login após "cadastrar".
        setPaginaAtual('login');
    }

    function irParaRecuperarSenha() {
        // Fluxo de recuperação de senha ainda não implementado.
    }

    const paginaRenderizada =
        estaLogado && !usuarioPodeAcessar(usuarioLogado, paginaAtual)
            ? obterPaginaInicial(usuarioLogado)
            : paginaAtual;

    if (paginaRenderizada === 'login') {
        return (
            <LoginCadastro
                cadastrarUsuario={cadastrarUsuario}
                irParaRecuperarSenha={irParaRecuperarSenha}
                navegarAposLogin={navegarAposLogin}
            />
        );
    }

    return (
        <Layout
            onNavegar={setPaginaAtual}
            paginaAtual={paginaRenderizada}
        >

            {modoDemonstracao && (
                <p className="aviso-demonstracao">
                    Backend desligado: as telas estão usando dados de exemplo.
                </p>
            )}

            {paginaRenderizada === 'solicitacao-material' ? (
    <SolicitacaoMaterial
        voltarParaPainel={() => setPaginaAtual('painel')}
        adicionarSolicitacao={adicionarSolicitacao}
    />
) : paginaRenderizada === 'cotacao' ? (
    <CotacaoPage solicitacao={solicitacaoSelecionada} />
) : paginaRenderizada === 'compras' ? (
    <CompraPage atualizarSolicitacao={trocarSolicitacao} />
) : paginaRenderizada === 'fornecedores' ? (
    <FornecedoresPage />
) : paginaRenderizada === 'catalogo-materiais' ? (
    <CatalogoMateriaisPage />
) : paginaRenderizada === 'recebimento-materiais' ? (
    <RecebimentoMateriaisPage />
) : paginaRenderizada === 'estoque' ? (
    <EstoquePage />
) : paginaRenderizada === 'usuarios' ? (
    <UsuariosPage />
) : (
    <PainelSolicitacoes
        solicitacoes={solicitacoes}
        salvarCotacao={salvarCotacao}
        abrirPaginaCotacao={abrirPaginaCotacao}
    />

            )}

        </Layout>
    );
}

export default App;
