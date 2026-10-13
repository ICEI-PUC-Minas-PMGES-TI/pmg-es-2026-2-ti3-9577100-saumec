import { useEffect, useState } from 'react';

import { buscarOrcamentosComerciais, mensagemDeErro } from '../services/solicitacoesApi';
import { formatarMoeda } from '../utils/formatacao';

import '../styles/orcamentoComercial.css';

function OrcamentoKanbanPage({ abrirFormulario }) {
    const [orcamentos, setOrcamentos] = useState([]);
    const [erro, setErro] = useState('');
    const [carregando, setCarregando] = useState(true);

    useEffect(() => {
        buscarOrcamentosComerciais()
            .then(setOrcamentos)
            .catch((falha) => {
                setErro(mensagemDeErro(
                    falha,
                    'Não foi possível carregar os orçamentos comerciais.'
                ));
            })
            .finally(() => setCarregando(false));
    }, []);

    return (
        <section className="orcamento-comercial-page">
            <header className="orcamento-comercial-header">
                <div>
                    <span className="orcamento-comercial-eyebrow">KANBAN COMERCIAL</span>
                    <h1>Pipeline de orçamentos</h1>
                    <p>Acompanhe os orçamentos registrados por etapa.</p>
                </div>
                <button
                    className="orcamento-botao principal"
                    type="button"
                    onClick={abrirFormulario}
                >
                    Novo orçamento
                </button>
            </header>

            {erro && <p className="orcamento-mensagem erro" role="alert">{erro}</p>}

            <section className="orcamento-kanban" aria-labelledby="titulo-kanban-orcamento">
                <div className="orcamento-kanban-titulo">
                    <div>
                        <span className="orcamento-comercial-eyebrow">PIPELINE</span>
                        <h2 id="titulo-kanban-orcamento">Orçamentos comerciais</h2>
                    </div>
                    <span className="orcamento-contagem">{orcamentos.length} cartões</span>
                </div>
                <div className="orcamento-coluna">
                    <div className="orcamento-coluna-titulo">
                        <h3>Orçamento</h3>
                        <span>{orcamentos.length}</span>
                    </div>
                    {carregando ? (
                        <p className="orcamento-vazio">Carregando orçamentos...</p>
                    ) : orcamentos.length === 0 ? (
                        <p className="orcamento-vazio">Nenhum orçamento nesta etapa.</p>
                    ) : orcamentos.map((orcamento) => (
                        <article className="orcamento-cartao" key={orcamento.id}>
                            <div className="orcamento-cartao-topo">
                                <span>ORC-{String(orcamento.id).padStart(3, '0')}</span>
                                <span>{orcamento.etapa}</span>
                            </div>
                            <h4>{orcamento.clienteNome}</h4>
                            <p className="orcamento-cartao-preco">
                                {formatarMoeda(orcamento.precoEstimado)}
                            </p>
                            <p>Prazo estimado: {orcamento.prazoEstimadoDias} dias</p>
                            <ul>
                                {(orcamento.materiaisPrevistos || []).map((item) => (
                                    <li key={item.id}>
                                        {item.materialCatalogo?.nome || 'Material'} — {item.quantidade}
                                        {' '}{item.materialCatalogo?.unidadeMedida || ''}
                                    </li>
                                ))}
                            </ul>
                            <p className="orcamento-cartao-levantamento">
                                {orcamento.levantamentoTecnico}
                            </p>
                        </article>
                    ))}
                </div>
            </section>
        </section>
    );
}

export default OrcamentoKanbanPage;
