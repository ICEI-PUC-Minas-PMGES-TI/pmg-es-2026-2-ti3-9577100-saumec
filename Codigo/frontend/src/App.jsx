import { useEffect, useState } from 'react';

import Layout from './components/Layout/Layout';

import PainelSolicitacoes from './pages/PainelSolicitacoes';
import SolicitacaoMaterial from './pages/SolicitacaoMaterial';
import CotacaoPage from './pages/Cotacao/CotacaoPage';

import { dadosPainelSolicitacoes } from './data/dadosPainelSolicitacoes';
import {
    buscarSolicitacoes,
    criarCotacao
} from './services/solicitacoesApi';

function App() {
    const [paginaAtual, setPaginaAtual] = useState('painel');

    const [solicitacoes, setSolicitacoes] = useState([]);

    // Fica true quando o backend nao respondeu e a tela esta usando
    // a lista de exemplo que existe dentro do proprio React.
    const [modoDemonstracao, setModoDemonstracao] = useState(false);

    // Roda uma vez, quando a tela abre: tenta buscar os dados no backend.
    useEffect(() => {
        buscarSolicitacoes()
            .then((listaDoBackend) => {
                setSolicitacoes(listaDoBackend);
                setModoDemonstracao(false);
            })
            .catch(() => {
                // Backend desligado ou com erro: seguimos com os dados locais.
                setSolicitacoes(dadosPainelSolicitacoes);
                setModoDemonstracao(true);
            });
    }, []);

    function adicionarSolicitacao(solicitacaoCriada) {
        setSolicitacoes((listaAtual) => {

            // Com backend, o numero vem pronto. Sem backend, criamos um
            // numero na sequencia do maior que ja existe na lista.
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
                { ...solicitacaoCriada, id: maiorNumero + 1 },
                ...listaAtual,
            ];
        });
    }

    async function salvarCotacao(id, cotacao) {
        try {
            const solicitacaoAtualizada = await criarCotacao(id, cotacao);

            trocarSolicitacao(id, solicitacaoAtualizada);
        } catch {
            // Sem backend, a cotacao vale so enquanto a tela estiver aberta.
            setSolicitacoes((listaAtual) =>
                listaAtual.map((solicitacao) =>
                    solicitacao.id === id
                        ? { ...solicitacao, status: 'Cotado', cotacao }
                        : solicitacao
                )
            );
        }
    }

    function trocarSolicitacao(id, nova) {
        setSolicitacoes((listaAtual) =>
            listaAtual.map((solicitacao) =>
                solicitacao.id === id ? nova : solicitacao
            )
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

                <CotacaoPage/>

            ) : (

                <PainelSolicitacoes
                    solicitacoes={solicitacoes}
                    salvarCotacao={salvarCotacao}
                />

            )}

        </Layout>
    );
}

export default App;