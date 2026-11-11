import { useEffect, useMemo, useState } from 'react';

import FiltroPainelSolicitacoes from '../components/Filters/FiltroPainelSolicitacoes';
import TabelaPainelSolicitacoes from '../components/Table/TabelaPainelSolicitacoes';
import ModalPainelSolicitacao from '../components/ModalPainelSolicitacao';
import { podeComprar, usuarioPodeAcessar } from '../auth/permissoes';
import { buscarAlertasSaldo } from '../services/solicitacoesApi';

import '../styles/padraoTelas.css';

const filtrosIniciais = {
    pesquisa: '',
    status: '',
    prioridade: '',
    dataInicial: '',
    dataFinal: '',
    setorProjeto: '',
};

function PainelSolicitacoes({
    usuario,
    solicitacoes,
    erro,
    abrirPaginaCotacao,
    abrirPaginaCompra,
}) {
    const [filtros, setFiltros] = useState(filtrosIniciais);

    const [paginaAtual, setPaginaAtual] = useState(1);

    const [solicitacaoSelecionada, setSolicitacaoSelecionada] =
        useState(null);

    const acoesDeCompra = podeComprar(usuario);

    // RF30 (T4): aviso de saldo em estoque, só para quem compra. O aviso
    // não bloqueia a cotação; se a consulta falhar, o painel segue normal.
    const veAlertas = acoesDeCompra && usuarioPodeAcessar(usuario, 'estoque');
    const [alertasSaldo, setAlertasSaldo] = useState({});

    useEffect(() => {
        if (!veAlertas) {
            return undefined;
        }

        let ativo = true;

        buscarAlertasSaldo()
            .then((alertas) => {
                if (!ativo) return;
                const porSolicitacao = {};
                alertas.forEach((alerta) => {
                    porSolicitacao[alerta.solicitacaoId] = alerta;
                });
                setAlertasSaldo(porSolicitacao);
            })
            .catch(() => {
                if (ativo) setAlertasSaldo({});
            });

        return () => {
            ativo = false;
        };
    }, [veAlertas, solicitacoes]);

    const itensPorPagina = 6;

    const solicitacoesFiltradas = useMemo(() => {
        const pesquisa = filtros.pesquisa.toLowerCase().trim();

        return solicitacoes.filter((solicitacao) => {

            const correspondePesquisa =
                pesquisa === '' ||
                String(solicitacao.id).includes(pesquisa) ||
                (solicitacao.material || '').toLowerCase().includes(pesquisa) ||
                (solicitacao.solicitante?.nome || '').toLowerCase().includes(pesquisa);

            const correspondeStatus =
                filtros.status === '' ||
                solicitacao.status === filtros.status;

            const correspondePrioridade =
                filtros.prioridade === '' ||
                solicitacao.prioridade === filtros.prioridade;

            const correspondeSetor =
                filtros.setorProjeto === '' ||
                solicitacao.setorProjeto === filtros.setorProjeto;

            const correspondeDataInicial =
                filtros.dataInicial === '' ||
                solicitacao.dataSolicitacao >= filtros.dataInicial;

            const correspondeDataFinal =
                filtros.dataFinal === '' ||
                solicitacao.dataSolicitacao <= filtros.dataFinal;

            return (
                correspondePesquisa &&
                correspondeStatus &&
                correspondePrioridade &&
                correspondeSetor &&
                correspondeDataInicial &&
                correspondeDataFinal
            );
        });
    }, [solicitacoes, filtros]);

    const totalPaginas = Math.max(
        1,
        Math.ceil(solicitacoesFiltradas.length / itensPorPagina)
    );

    const indiceInicial = (paginaAtual - 1) * itensPorPagina;

    const solicitacoesDaPagina = solicitacoesFiltradas.slice(
        indiceInicial,
        indiceInicial + itensPorPagina
    );

    function atualizarFiltros(novosFiltros) {
        setFiltros(novosFiltros);
        setPaginaAtual(1);
    }

    function limparFiltros() {
        setFiltros(filtrosIniciais);
        setPaginaAtual(1);
    }

    return (
        <>
            <section className="painel-principal painel-solicitacoes tela-padrao">

                <header className="tela-hero">
                    <div>
                        <span className="tela-hero-label">Gestão de compras</span>
                        <h1>
                            {acoesDeCompra ? 'Painel de Solicitações' : 'Minhas Solicitações'}
                        </h1>
                    </div>
                </header>

                {erro && <p className="mensagem-formulario" role="alert">{erro}</p>}

                <FiltroPainelSolicitacoes
                    filtros={filtros}
                    setoresProjetos={[...new Set(solicitacoes.map(s => s.setorProjeto).filter(Boolean))]}
                    atualizarFiltros={atualizarFiltros}
                    limparFiltros={limparFiltros}
                />

                <div className="tela-cartao">

                <TabelaPainelSolicitacoes
                    solicitacoes={solicitacoesDaPagina}
                    alertasSaldo={veAlertas ? alertasSaldo : {}}
                    abrirDetalhes={setSolicitacaoSelecionada}
                    abrirPaginaCotacao={abrirPaginaCotacao}
                    abrirPaginaCompra={abrirPaginaCompra}
                    podeCotar={acoesDeCompra}
                    podeRegistrarCompra={acoesDeCompra}
                />

                <div className="tela-rodape">

                    <span>
                        Exibindo{' '}
                        {solicitacoesDaPagina.length} de{' '}
                        {solicitacoesFiltradas.length}{' '}
                        solicitações
                    </span>

                    <div className="pagination">

                        <button
                            type="button"
                            disabled={paginaAtual === 1}
                            onClick={() => setPaginaAtual(paginaAtual - 1)}
                        >
                            Anterior
                        </button>

                        <span className="pagina-atual">
                            {paginaAtual} / {totalPaginas}
                        </span>

                        <button
                            type="button"
                            disabled={paginaAtual === totalPaginas}
                            onClick={() => setPaginaAtual(paginaAtual + 1)}
                        >
                            Próxima
                        </button>

                    </div>

                </div>

                </div>

            </section>

            {solicitacaoSelecionada && (
                <ModalPainelSolicitacao
                    solicitacao={solicitacaoSelecionada}
                    fecharModal={() => setSolicitacaoSelecionada(null)}
                />
            )}
        </>
    );
}

export default PainelSolicitacoes;
