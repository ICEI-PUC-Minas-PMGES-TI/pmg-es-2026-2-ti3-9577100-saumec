import { useState } from 'react';
import Layout from './components/Layout/Layout'
import PainelSolicitacoes from './pages/PainelSolicitacoes';
import SolicitacaoMaterial from './pages/SolicitacaoMaterial';
import { dadosPainelSolicitacoes } from './data/dadosPainelSolicitacoes';

function App() {
    const [paginaAtual, setPaginaAtual] = useState('painel');
    const [solicitacoes, setSolicitacoes] = useState(dadosPainelSolicitacoes);

    function adicionarSolicitacao(solicitacao) {
        setSolicitacoes((listaAtual) => [
            { ...solicitacao, id: Date.now() },
            ...listaAtual,
        ]);
    }

    return (
        <Layout onNavegar={setPaginaAtual} paginaAtual={paginaAtual}>
            {paginaAtual === 'solicitacao-material' ? (
                <SolicitacaoMaterial
                    voltarParaPainel={() => setPaginaAtual('painel')}
                    adicionarSolicitacao={adicionarSolicitacao}
                />
            ) : (
                <PainelSolicitacoes solicitacoesRecebidas={solicitacoes} />
            )}
        </Layout>
    );
}

export default App;