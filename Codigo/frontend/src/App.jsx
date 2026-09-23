import { useEffect, useState } from 'react';

import Layout from './components/Layout/Layout';

import PainelSolicitacoes from './pages/PainelSolicitacoes';
import SolicitacaoMaterial from './pages/SolicitacaoMaterial';
import CotacaoPage from './pages/Cotacao/CotacaoPage';

import { dadosPainelSolicitacoes } from './data/dadosPainelSolicitacoes';

import {
    buscarSolicitacoes,
    criarCotacao,
    atualizarStatusSolicitacao
} from './services/solicitacoesApi';

function App() {
    const [paginaAtual, setPaginaAtual] = useState('painel');

    const [solicitacoes, setSolicitacoes] = useState([]);

    const [solicitacaoSelecionada, setSolicitacaoSelecionada] =
        useState(null);

    const [modoDemonstracao, setModoDemonstracao] = useState(false);

    useEffect(() => {
        buscarSolicitacoes()
            .then((listaDoBackend) => {
                setSolicitacoes(listaDoBackend);
                setModoDemonstracao(false);
            })
            .catch(() => {
                setSolicitacoes(dadosPainelSolicitacoes);
                setModoDemonstracao(true);
            });
    }, []);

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


    async function salvarStatus(id, status) {
        try {
            const solicitacaoAtualizada =
                await atualizarStatusSolicitacao(id, status);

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
                            status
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
                    voltarParaPainel={() =>
                        setPaginaAtual('painel')
                    }
                    adicionarSolicitacao={
                        adicionarSolicitacao
                    }
                />

            ) : paginaAtual === 'cotacao' ? (

                <CotacaoPage
                    solicitacao={solicitacaoSelecionada}
                />

            ) : (

                <PainelSolicitacoes
                solicitacoes={solicitacoes}
                salvarCotacao={salvarCotacao}
                salvarStatus={salvarStatus}
                abrirPaginaCotacao={
                    abrirPaginaCotacao
                }
                />

            )}

        </Layout>
    );
}

export default App;