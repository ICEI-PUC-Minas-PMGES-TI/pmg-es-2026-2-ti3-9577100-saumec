import { useCallback, useEffect, useState } from 'react';

import CotacaoForm from './CotacaoForm';
import TabelaCotacao from '../../components/Table/TabelaCotacao';
import Cotacao from './Cotacao';
import { STATUS, aceitaCotacao } from '../../data/statusSolicitacao';
import { formatarData } from '../../utils/formatacao';

import {
    aprovarCotacao,
    buscarCotacoes,
    buscarFornecedores,
    buscarSolicitacoes,
    mensagemDeErro,
    registrarCotacao
} from '../../services/solicitacoesApi';

import '../../styles/cotacao.css';
import '../../styles/padraoTelas.css';

// Sem solicitação escolhida: lista as que aguardam cotação.
function ListaParaCotar({ selecionarSolicitacao }) {
    const [pendentes, setPendentes] = useState(null);
    const [mensagem, setMensagem] = useState('');

    useEffect(() => {
        buscarSolicitacoes()
            .then((lista) => setPendentes(lista.filter((item) => aceitaCotacao(item.status))))
            .catch((erro) => {
                setPendentes([]);
                setMensagem(mensagemDeErro(erro, 'Não foi possível carregar as solicitações.'));
            });
    }, []);

    return (
        <section className="quote-section">
            <div className="quote-section-title">
                Solicitações aguardando cotação ou aprovação
            </div>

            {mensagem && <p className="mensagem-formulario" role="alert">{mensagem}</p>}

            <div className="quote-table-container">
                <table className="quote-table">
                    <thead>
                        <tr>
                            <th>Nº</th>
                            <th>Material</th>
                            <th>Quantidade</th>
                            <th>Prioridade</th>
                            <th>Necessária para</th>
                            <th>Status</th>
                            <th>Ação</th>
                        </tr>
                    </thead>
                    <tbody>
                        {pendentes === null ? (
                            <tr><td colSpan="7" className="tela-vazio">Carregando...</td></tr>
                        ) : pendentes.length === 0 ? (
                            <tr><td colSpan="7" className="tela-vazio">Nenhuma solicitação aguardando cotação.</td></tr>
                        ) : (
                            pendentes.map((solicitacao) => (
                                <tr key={solicitacao.id}>
                                    <td>#{String(solicitacao.id).padStart(3, '0')}</td>
                                    <td>{solicitacao.material}</td>
                                    <td>{solicitacao.quantidade} {solicitacao.unidade}</td>
                                    <td>{solicitacao.prioridade}</td>
                                    <td>{formatarData(solicitacao.dataNecessidade)}</td>
                                    <td><span className="tela-selo">{solicitacao.status}</span></td>
                                    <td>
                                        <button
                                            type="button"
                                            className="quote-button quote-button-small"
                                            onClick={() => selecionarSolicitacao(solicitacao)}
                                        >
                                            Cotar
                                        </button>
                                    </td>
                                </tr>
                            ))
                        )}
                    </tbody>
                </table>
            </div>
        </section>
    );
}

function CotacaoPage({
    solicitacao,
    selecionarSolicitacao,
    atualizarSolicitacao,
    abrirPaginaCompra,
    voltar,
}) {
    const [atual, setAtual] = useState(solicitacao);
    const [cotacoes, setCotacoes] = useState([]);
    const [fornecedores, setFornecedores] = useState([]);
    const [selecionada, setSelecionada] = useState(null);
    const [mensagem, setMensagem] = useState('');

    // Mantém a tela em sincronia quando outra solicitação é escolhida.
    const [idAnterior, setIdAnterior] = useState(solicitacao?.id);
    if (solicitacao?.id !== idAnterior) {
        setIdAnterior(solicitacao?.id);
        setAtual(solicitacao);
        setSelecionada(null);
        setMensagem('');
    }

    const carregarCotacoes = useCallback((id) => {
        buscarCotacoes(id)
            .then(setCotacoes)
            .catch((erro) => setMensagem(mensagemDeErro(erro, 'Não foi possível carregar as cotações.')));
    }, []);

    useEffect(() => {
        if (!solicitacao) return;

        carregarCotacoes(solicitacao.id);

        buscarFornecedores()
            .then((lista) => setFornecedores(lista.filter((fornecedor) => fornecedor.ativo)))
            .catch((erro) => setMensagem(mensagemDeErro(erro, 'Não foi possível carregar os fornecedores.')));
    }, [solicitacao, carregarCotacoes]);

    if (!atual) {
        return (
            <section className="cotacao-page tela-padrao">
                <div className="quote-header">
                    <div>
                        <span className="quote-page-label">Orçamentos</span>
                        <h1>Cotação de solicitações</h1>
                    </div>
                </div>

                <ListaParaCotar selecionarSolicitacao={selecionarSolicitacao} />
            </section>
        );
    }

    const aindaCotavel = aceitaCotacao(atual.status);
    const aprovada = atual.status === STATUS.APROVADO;

    async function salvarCotacao(dados) {
        try {
            await registrarCotacao(atual.id, dados);
            const atualizada = { ...atual, status: STATUS.COTADO };
            setAtual(atualizada);
            atualizarSolicitacao(atual.id, atualizada);
            carregarCotacoes(atual.id);
            setMensagem('Cotação registrada.');
            return true;
        } catch (erro) {
            setMensagem(mensagemDeErro(erro, 'Não foi possível registrar a cotação.'));
            return false;
        }
    }

    async function aprovar() {
        if (!selecionada) {
            setMensagem('Escolha na tabela a cotação que será aprovada.');
            return;
        }

        try {
            const atualizada = await aprovarCotacao(atual.id, selecionada);
            setAtual(atualizada);
            atualizarSolicitacao(atual.id, atualizada);
            carregarCotacoes(atual.id);
            setMensagem('Cotação aprovada. A solicitação já pode ter a compra registrada.');
        } catch (erro) {
            setMensagem(mensagemDeErro(erro, 'Não foi possível aprovar a cotação.'));
        }
    }

    return (
        <section className="cotacao-page tela-padrao">

            <div className="quote-header">
                <div>
                    <span className="quote-page-label">Orçamentos</span>
                    <h1>Cotação da solicitação #{String(atual.id).padStart(3, '0')}</h1>
                </div>
            </div>

            {mensagem && <p className="mensagem-formulario" role="status">{mensagem}</p>}

            <Cotacao solicitacao={atual} />

            <TabelaCotacao
                cotacoes={cotacoes}
                quantidade={atual.quantidade}
                selecionada={selecionada}
                selecionar={setSelecionada}
                podeEscolher={aindaCotavel}
            />

            {aindaCotavel && (
                <CotacaoForm
                    fornecedores={fornecedores}
                    quantidade={atual.quantidade}
                    salvar={salvarCotacao}
                />
            )}

            <div className="quote-bottom-actions">

                <button
                    type="button"
                    className="quote-button quote-button-secondary"
                    onClick={voltar}
                >
                    Voltar ao painel
                </button>

                {aindaCotavel && (
                    <button
                        type="button"
                        className="quote-button"
                        onClick={aprovar}
                        disabled={cotacoes.length === 0}
                    >
                        Aprovar cotação selecionada
                    </button>
                )}

                {aprovada && (
                    <button
                        type="button"
                        className="quote-button"
                        onClick={() => abrirPaginaCompra(atual)}
                    >
                        Registrar compra
                    </button>
                )}

            </div>

        </section>
    );
}

export default CotacaoPage;
