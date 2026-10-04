import { useMemo, useState } from 'react';

import FiltroPainelSolicitacoes from '../components/Filters/FiltroPainelSolicitacoes';
import TabelaPainelSolicitacoes from '../components/Table/TabelaPainelSolicitacoes';
import ModalPainelSolicitacao from '../components/ModalPainelSolicitacao';

function PainelSolicitacoes({
    solicitacoes,
    salvarCotacao,
    abrirPaginaCotacao,
    abrirPaginaCompra,
}) {
    const [filtros, setFiltros] = useState({
        pesquisa: '',
        status: '',
        prioridade: '',
        dataInicial: '',
        dataFinal: '',
        setorProjeto: '',
    });

    const [paginaAtual, setPaginaAtual] = useState(1);

    const [solicitacaoSelecionada, setSolicitacaoSelecionada] =
        useState(null);

    const [tipoModal, setTipoModal] = useState(null);

    const usuarioLogado = JSON.parse(localStorage.getItem('usuario'));

    const podeCotar =
        usuarioLogado?.grupo?.nome === 'Comprador' ||
        usuarioLogado?.grupo?.nome === 'Administrador';

    const itensPorPagina = 6;

    const solicitacoesFiltradas = useMemo(() => {
        return solicitacoes.filter((solicitacao) => {

            const pesquisa = filtros.pesquisa
                .toLowerCase()
                .trim();

            const correspondePesquisa =
                pesquisa === '' ||
                String(solicitacao.id).includes(pesquisa) ||
                solicitacao.material
                    .toLowerCase()
                    .includes(pesquisa) ||
                solicitacao.solicitante?.nome
                    .toLowerCase()
                    .includes(pesquisa);

            const correspondeStatus =
                filtros.status === '' ||
                solicitacao.status === filtros.status;

            const correspondePrioridade =
                filtros.prioridade === '' ||
                solicitacao.prioridade === filtros.prioridade;

            const correspondeSetor =
                filtros.setorProjeto === '' ||
                solicitacao.setorProjeto ===
                    filtros.setorProjeto;

            const correspondeDataInicial =
                filtros.dataInicial === '' ||
                solicitacao.dataSolicitacao >=
                    filtros.dataInicial;

            const correspondeDataFinal =
                filtros.dataFinal === '' ||
                solicitacao.dataSolicitacao <=
                    filtros.dataFinal;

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
        Math.ceil(
            solicitacoesFiltradas.length /
                itensPorPagina
        )
    );

    const indiceInicial =
        (paginaAtual - 1) * itensPorPagina;

    const solicitacoesDaPagina =
        solicitacoesFiltradas.slice(
            indiceInicial,
            indiceInicial + itensPorPagina
        );

    function atualizarFiltros(novosFiltros) {
        setFiltros(novosFiltros);
        setPaginaAtual(1);
    }

    function limparFiltros() {
        setFiltros({
            pesquisa: '',
            status: '',
            prioridade: '',
            dataInicial: '',
            dataFinal: '',
            setorProjeto: '',
        });

        setPaginaAtual(1);
    }

    function abrirModal(solicitacao, tipo) {
        setSolicitacaoSelecionada(solicitacao);
        setTipoModal(tipo);
    }

    function fecharModal() {
        setSolicitacaoSelecionada(null);
        setTipoModal(null);
    }

    function confirmarCotacao(id, cotacao) {
        salvarCotacao(id, cotacao);
        fecharModal();
    }

    return (
        <>
            <section className="painel-principal">

                <div className="titulo-pagina">
                    <h1>
                        Painel de Solicitações
                    </h1>
                </div>

                <FiltroPainelSolicitacoes
                    filtros={filtros}
                    atualizarFiltros={atualizarFiltros}
                    limparFiltros={limparFiltros}
                />

                <TabelaPainelSolicitacoes
                    solicitacoes={solicitacoesDaPagina}
                    abrirModal={abrirModal}
                    abrirPaginaCotacao={
                        abrirPaginaCotacao
                    }
                    abrirPaginaCompra={abrirPaginaCompra}
                    podeCotar={podeCotar}
                    podeRegistrarCompra={podeCotar}
                />

                <div className="rodape-tabela">

                    <span>
                        Exibindo{' '}
                        {solicitacoesDaPagina.length} de{' '}
                        {solicitacoesFiltradas.length}{' '}
                        solicitações
                    </span>

                    <div className="pagination">

                        <button
                            type="button"
                            disabled={
                                paginaAtual === 1
                            }
                            onClick={() =>
                                setPaginaAtual(
                                    paginaAtual - 1
                                )
                            }
                        >
                            Anterior
                        </button>

                        <span className="pagina-atual">
                            {paginaAtual} / {totalPaginas}
                        </span>

                        <button
                            type="button"
                            disabled={
                                paginaAtual ===
                                totalPaginas
                            }
                            onClick={() =>
                                setPaginaAtual(
                                    paginaAtual + 1
                                )
                            }
                        >
                            Próxima
                        </button>

                    </div>

                </div>

            </section>

            {solicitacaoSelecionada && (
                <ModalPainelSolicitacao
                    solicitacao={
                        solicitacaoSelecionada
                    }
                    tipo={tipoModal}
                    fecharModal={fecharModal}
                    salvarCotacao={
                        confirmarCotacao
                    }
                />
            )}
        </>
    );
}

export default PainelSolicitacoes;