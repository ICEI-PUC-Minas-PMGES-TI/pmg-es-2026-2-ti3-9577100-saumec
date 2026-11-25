import { useEffect, useState } from 'react';
import DesfechoOrcamento, { DesfechoEtiqueta } from './DesfechoOrcamento';
import { desfechosOrcamento, numeroDoOrcamento } from '../data/desfechosOrcamento';
import { buscarOrcamentosComerciais, mensagemDeErro, salvarDesfechoOrcamento } from '../services/solicitacoesApi';
import { formatarMoeda } from '../utils/formatacao';

export default function ListaOrcamentos() {
    const [orcamentos, setOrcamentos] = useState([]);
    const [filtro, setFiltro] = useState('');
    const [aberto, setAberto] = useState(null);
    const [erro, setErro] = useState('');
    const [carregando, setCarregando] = useState(true);

    useEffect(() => {
        buscarOrcamentosComerciais()
            .then(setOrcamentos)
            .catch((falha) => setErro(mensagemDeErro(falha, 'Não foi possível carregar os orçamentos.')))
            .finally(() => setCarregando(false));
    }, []);

    const filtrados = orcamentos.filter((orcamento) => !filtro || filtro === orcamento.desfecho);

    function atualizarOrcamento(atualizado) {
        setOrcamentos((lista) => lista.map((orcamento) =>
            orcamento.id === atualizado.id ? atualizado : orcamento
        ));
        if (filtro && filtro !== atualizado.desfecho) setFiltro('');
    }

    return (
        <section className="tela-cartao orcamento-registros">
            <header className="orcamento-registros-topo">
                <h2>Orçamentos registrados</h2>
                <label className="orcamento-campo">
                    Filtrar por desfecho
                    <select value={filtro} onChange={(event) => {
                        setFiltro(event.target.value);
                        setAberto(null);
                    }}>
                        <option value="">Todos os desfechos</option>
                        {Object.entries(desfechosOrcamento).map(([valor, texto]) => (
                            <option key={valor} value={valor}>{texto}</option>
                        ))}
                    </select>
                </label>
            </header>
            {carregando && <p className="orcamento-registros-mensagem" role="status">Carregando orçamentos…</p>}
            {erro && <p className="orcamento-registros-mensagem desfecho-erro" role="alert">{erro}</p>}
            {!carregando && !erro && filtrados.length === 0 && (
                <p className="orcamento-registros-mensagem">
                    {orcamentos.length ? 'Nenhum orçamento com este desfecho.' : 'Nenhum orçamento cadastrado.'}
                </p>
            )}
            <ul className="orcamento-registros-lista">
                {filtrados.map((orcamento) => (
                    <li key={orcamento.id}>
                        <div className="orcamento-registro">
                            <div className="orcamento-registro-cliente">
                                <span>{numeroDoOrcamento(orcamento.id)} · {orcamento.etapa}</span>
                                <h3>{orcamento.clienteNome}</h3>
                            </div>
                            <span className="orcamento-registro-valor">{formatarMoeda(orcamento.precoEstimado)}</span>
                            <DesfechoEtiqueta desfecho={orcamento.desfecho} />
                            {orcamento.etapa === 'Orçamento' && (
                                <button type="button" className="orcamento-botao"
                                    aria-expanded={aberto === orcamento.id}
                                    onClick={() => setAberto(aberto === orcamento.id ? null : orcamento.id)}
                                >
                                    {aberto === orcamento.id ? 'Fechar edição' : 'Editar desfecho'}
                                </button>
                            )}
                        </div>
                        {orcamento.motivoPerda && aberto !== orcamento.id && (
                            <p className="desfecho-motivo"><strong>Motivo da perda</strong> {orcamento.motivoPerda}</p>
                        )}
                        {aberto === orcamento.id && orcamento.etapa === 'Orçamento' && (
                            <DesfechoOrcamento orcamento={orcamento} salvarDesfecho={salvarDesfechoOrcamento}
                                aoSalvar={atualizarOrcamento} />
                        )}
                    </li>
                ))}
            </ul>
        </section>
    );
}
