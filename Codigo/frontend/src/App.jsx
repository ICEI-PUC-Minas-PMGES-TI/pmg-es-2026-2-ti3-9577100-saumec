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

import { dadosPainelSolicitacoes } from './data/dadosPainelSolicitacoes';

import {
    buscarSolicitacoes,
    criarCotacao
} from './services/solicitacoesApi';

function App() {
    const [paginaAtual, setPaginaAtual] = useState('login');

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

    function entrar() {
        // Backend de autenticação ainda não existe: por enquanto
        // qualquer envio do formulário libera o acesso ao painel.
        setPaginaAtual('painel');
    }

    function cadastrarUsuario() {
        // Backend de cadastro ainda não existe: por enquanto só
        // volta para a tela de login após "cadastrar".
        setPaginaAtual('login');
    }

    function irParaRecuperarSenha() {
        // Fluxo de recuperação de senha ainda não implementado.
    }

    if (paginaAtual === 'login') {
        return (
            <LoginCadastro
                entrar={entrar}
                cadastrarUsuario={cadastrarUsuario}
                irParaRecuperarSenha={irParaRecuperarSenha}
                navegarComoFuncionario={() =>
                    setPaginaAtual('painel')
                }
            />
        );
    }

    return (
        <Layout
            onNavegar={setPaginaAtual}
            paginaAtual={paginaAtual}
        >

            {modoDemonstracao && (
                <p className="aviso-demonstracao">
                    Backend desligado: as telas estão usando dados de exemplo.
                </p>
            )}

            {paginaAtual === 'solicitacao-material' ? (
    <SolicitacaoMaterial
        voltarParaPainel={() => setPaginaAtual('painel')}
        adicionarSolicitacao={adicionarSolicitacao}
    />
) : paginaAtual === 'cotacao' ? (
    <CotacaoPage solicitacao={solicitacaoSelecionada} />
) : paginaAtual === 'compras' ? (
    <CompraPage atualizarSolicitacao={trocarSolicitacao} />
) : paginaAtual === 'fornecedores' ? (
    <FornecedoresPage />
) : paginaAtual === 'catalogo-materiais' ? (
    <CatalogoMateriaisPage />
) : paginaAtual === 'recebimento-materiais' ? (
    <RecebimentoMateriaisPage />
) : paginaAtual === 'usuarios' ? (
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
