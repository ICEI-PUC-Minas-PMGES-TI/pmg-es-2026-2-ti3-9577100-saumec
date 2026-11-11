import { listaStatus } from '../../data/statusSolicitacao';
import { prioridadesSolicitacao } from '../../data/opcoesSolicitacaoMaterial';

function FiltroPainelSolicitacoes({
    filtros,
    setoresProjetos,
    atualizarFiltros,
    limparFiltros,
}) {

    function alterarCampo(campo, valor) {
        atualizarFiltros({
            ...filtros,
            [campo]: valor,
        });
    }

    return (
        <section className="filters">

            <div className="filters-grid">

                <div className="filtro">
                    <label htmlFor="filtro-pesquisa">Pesquisar</label>

                    <input
                        id="filtro-pesquisa"
                        type="text"
                        placeholder="Nº, material ou solicitante..."
                        value={filtros.pesquisa}
                        onChange={(e) => alterarCampo('pesquisa', e.target.value)}
                    />
                </div>


                <div className="filtro">
                    <label htmlFor="filtro-status">Status</label>

                    <select
                        id="filtro-status"
                        value={filtros.status}
                        onChange={(e) => alterarCampo('status', e.target.value)}
                    >
                        <option value="">Todos</option>
                        {listaStatus.map((status) => (
                            <option key={status} value={status}>{status}</option>
                        ))}
                    </select>
                </div>


                <div className="filtro">
                    <label htmlFor="filtro-prioridade">Prioridade</label>

                    <select
                        id="filtro-prioridade"
                        value={filtros.prioridade}
                        onChange={(e) => alterarCampo('prioridade', e.target.value)}
                    >
                        <option value="">Todas</option>
                        {[...prioridadesSolicitacao].reverse().map((prioridade) => (
                            <option key={prioridade} value={prioridade}>{prioridade}</option>
                        ))}
                    </select>
                </div>


                <div className="filtro">
                    <label htmlFor="filtro-data-inicial">Período</label>

                    <div className="filtro-periodo">

                        <input
                            id="filtro-data-inicial"
                            type="date"
                            aria-label="Data inicial"
                            value={filtros.dataInicial}
                            onChange={(e) => alterarCampo('dataInicial', e.target.value)}
                        />

                        <input
                            type="date"
                            aria-label="Data final"
                            value={filtros.dataFinal}
                            onChange={(e) => alterarCampo('dataFinal', e.target.value)}
                        />

                    </div>
                </div>

            </div>


            <div className="filters-second-row">

                <div className="filtro">
                    <label htmlFor="filtro-setor">Projeto/OS / setor</label>

                    <select
                        id="filtro-setor"
                        value={filtros.setorProjeto}
                        onChange={(e) => alterarCampo('setorProjeto', e.target.value)}
                    >
                        <option value="">Todos</option>
                        {setoresProjetos.map((setor) => (
                            <option key={setor} value={setor}>{setor}</option>
                        ))}
                    </select>

                </div>

                <div className="filtro filtro-acoes">
                    <button
                        type="button"
                        className="btn-limpar"
                        onClick={limparFiltros}
                    >
                        Limpar filtros
                    </button>
                </div>

            </div>

        </section>
    );
}

export default FiltroPainelSolicitacoes;
