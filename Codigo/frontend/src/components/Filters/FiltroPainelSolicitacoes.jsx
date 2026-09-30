function FiltroPainelSolicitacoes({
    filtros,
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
                    <label>Pesquisar</label>

                    <input
                        type="text"
                        placeholder="Nº, material ou solicitante..."
                        value={filtros.pesquisa}
                        onChange={(e) =>
                            alterarCampo('pesquisa', e.target.value)
                        }
                    />
                </div>


                <div className="filtro">
                    <label>Status</label>

                    <select
                        value={filtros.status}
                        onChange={(e) =>
                            alterarCampo('status', e.target.value)
                        }
                    >
                        <option value="">Todos</option>
                        <option value="Pendente">Pendente</option>
                        <option value="Em análise">Em análise</option>
                        <option value="Cotado">Cotado</option>
                        <option value="Aguardando aprovação">
                            Aguardando aprovação
                        </option>
                        <option value="Compra realizada">
                            Compra realizada
                        </option>
                        <option value="Recebido">Recebido</option>
                        <option value="Entregue">Entregue</option>
                        <option value="Finalizado">Finalizado</option>
                    </select>
                </div>


                <div className="filtro">
                    <label>Prioridade</label>

                    <select
                        value={filtros.prioridade}
                        onChange={(e) =>
                            alterarCampo('prioridade', e.target.value)
                        }
                    >
                        <option value="">Todas</option>
                        <option value="Alta">Alta</option>
                        <option value="Média">Média</option>
                        <option value="Baixa">Baixa</option>
                    </select>
                </div>


                <div className="filtro">
                    <label>Período</label>

                    <div style={{ display: 'flex', gap: '4px' }}>

                        <input
                            type="date"
                            value={filtros.dataInicial}
                            onChange={(e) =>
                                alterarCampo(
                                    'dataInicial',
                                    e.target.value
                                )
                            }
                        />

                        <input
                            type="date"
                            value={filtros.dataFinal}
                            onChange={(e) =>
                                alterarCampo(
                                    'dataFinal',
                                    e.target.value
                                )
                            }
                        />

                    </div>
                </div>

            </div>


            <div className="filters-second-row">

                <div className="filtro">
                    <label>Setor / Projeto</label>

                    <select
                        value={filtros.setorProjeto}
                        onChange={(e) =>
                            alterarCampo(
                                'setorProjeto',
                                e.target.value
                            )
                        }
                    >
                        <option value="">Todos</option>

                        <option value="Reforma Galpão A">
                            Reforma Galpão A
                        </option>

                        <option value="Setor Manutenção">
                            Setor Manutenção
                        </option>

                        <option value="Linha de Montagem">
                            Linha de Montagem
                        </option>

                        <option value="Almoxarifado">
                            Almoxarifado
                        </option>

                        <option value="Subestação">
                            Subestação
                        </option>

                        <option value="Manutenção Predial">
                            Manutenção Predial
                        </option>

                    </select>

                </div>

            </div>


            <button
                className="btn-limpar"
                onClick={limparFiltros}
            >
                Limpar filtros
            </button>

        </section>
    );
}

export default FiltroPainelSolicitacoes;
