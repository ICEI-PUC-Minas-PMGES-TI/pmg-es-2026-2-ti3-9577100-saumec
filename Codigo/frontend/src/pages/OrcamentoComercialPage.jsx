import { useEffect, useState } from 'react';

import {
    buscarClientes,
    buscarMateriaisCatalogo,
    cadastrarOrcamentoComercial,
    mensagemDeErro
} from '../services/solicitacoesApi';

import '../styles/orcamentoComercial.css';

const clientesDemonstracao = [
    {
        id: 999001,
        nome: 'Construtora Horizonte (demonstração)',
        cnpjCpf: '12.345.678/0001-90',
        contato: 'contato@horizonte.example'
    },
    {
        id: 999002,
        nome: 'Indústria Vale Verde (demonstração)',
        cnpjCpf: '98.765.432/0001-10',
        contato: '(31) 3333-4444'
    }
];

const materialVazio = { materialCatalogoId: '', quantidade: '1' };

const formularioInicial = {
    clienteId: '',
    levantamentoTecnico: '',
    materiaisPrevistos: [{ ...materialVazio }],
    prazoEstimadoDias: '',
    precoEstimado: ''
};

function documentoDoCliente(cliente) {
    return cliente.cnpjCpf || cliente.cpfCnpj || cliente.documento
        || cliente.cnpj || cliente.cpf || '';
}

function contatoDoCliente(cliente) {
    return cliente.contato || cliente.telefone || cliente.email || '';
}

function OrcamentoComercialPage({ abrirKanban }) {
    const [clientes, setClientes] = useState([]);
    const [materiaisCatalogo, setMateriaisCatalogo] = useState([]);
    const [formulario, setFormulario] = useState(formularioInicial);
    const [erro, setErro] = useState('');
    const [clientesDemonstrativos, setClientesDemonstrativos] = useState(false);
    const [carregando, setCarregando] = useState(true);
    const [salvando, setSalvando] = useState(false);

    useEffect(() => {
        async function carregarDados() {
            try {
                const listaMateriais = await buscarMateriaisCatalogo();
                setMateriaisCatalogo(listaMateriais.filter((material) => material.ativo));

                try {
                    const listaClientes = await buscarClientes();
                    setClientes(listaClientes);
                } catch (falhaClientes) {
                    if (falhaClientes.response?.status !== 404) {
                        throw falhaClientes;
                    }

                    setClientes(clientesDemonstracao);
                    setClientesDemonstrativos(true);
                }
            } catch (falha) {
                setErro(mensagemDeErro(falha, 'Não foi possível carregar os dados do orçamento.'));
            } finally {
                setCarregando(false);
            }
        }

        carregarDados();
    }, []);

    function atualizarCampo(event) {
        const { name, value } = event.target;
        setFormulario((atual) => ({ ...atual, [name]: value }));
        setErro('');
    }

    function atualizarMaterial(indice, campo, valor) {
        setFormulario((atual) => ({
            ...atual,
            materiaisPrevistos: atual.materiaisPrevistos.map((material, posicao) =>
                posicao === indice ? { ...material, [campo]: valor } : material
            )
        }));
        setErro('');
    }

    function adicionarMaterial() {
        setFormulario((atual) => ({
            ...atual,
            materiaisPrevistos: [...atual.materiaisPrevistos, { ...materialVazio }]
        }));
    }

    function removerMaterial(indice) {
        setFormulario((atual) => ({
            ...atual,
            materiaisPrevistos: atual.materiaisPrevistos.filter(
                (_, posicao) => posicao !== indice
            )
        }));
    }

    async function salvar(event) {
        event.preventDefault();
        setErro('');

        const cliente = clientes.find(
            (item) => String(item.id) === formulario.clienteId
        );

        if (!cliente) {
            setErro('Selecione um cliente cadastrado.');
            return;
        }

        const idsMateriais = formulario.materiaisPrevistos.map(
            (item) => item.materialCatalogoId
        );
        if (idsMateriais.some((id) => !id) || new Set(idsMateriais).size !== idsMateriais.length) {
            setErro('Selecione materiais diferentes do catálogo em cada linha.');
            return;
        }

        setSalvando(true);
        try {
            await cadastrarOrcamentoComercial({
                clienteId: Number(cliente.id),
                clienteNome: cliente.nome,
                clienteDocumento: documentoDoCliente(cliente),
                clienteContato: contatoDoCliente(cliente),
                levantamentoTecnico: formulario.levantamentoTecnico,
                materiaisPrevistos: formulario.materiaisPrevistos.map((item) => ({
                    materialCatalogoId: Number(item.materialCatalogoId),
                    quantidade: Number(item.quantidade)
                })),
                prazoEstimadoDias: Number(formulario.prazoEstimadoDias),
                precoEstimado: Number(formulario.precoEstimado)
            });

            setFormulario(formularioInicial);
            abrirKanban();
        } catch (falha) {
            setErro(mensagemDeErro(falha, 'Não foi possível salvar o orçamento.'));
        } finally {
            setSalvando(false);
        }
    }

    return (
        <section className="orcamento-comercial-page">
            <header className="orcamento-comercial-header">
                <div>
                    <span className="orcamento-comercial-eyebrow">COMERCIAL</span>
                    <h1>Orçamento comercial</h1>
                    <p>Registre uma nova proposta comercial.</p>
                </div>
                <button
                    className="orcamento-botao secundario"
                    type="button"
                    onClick={abrirKanban}
                >
                    Ver Kanban
                </button>
            </header>

            {erro && <p className="orcamento-mensagem erro" role="alert">{erro}</p>}
            {clientesDemonstrativos && (
                <p className="orcamento-aviso" role="status">
                    O módulo de Clientes (T1) ainda não está disponível. Selecione um cliente
                    demonstrativo; ele será substituído pela lista cadastrada quando a API T1
                    estiver integrada.
                </p>
            )}

            <section className="orcamento-painel">
                <h2>Novo orçamento</h2>
                <form className="orcamento-formulario" onSubmit={salvar}>
                    <div className="orcamento-campo">
                        <label htmlFor="orcamento-cliente">Cliente *</label>
                        <select
                            id="orcamento-cliente"
                            name="clienteId"
                            value={formulario.clienteId}
                            onChange={atualizarCampo}
                            required
                        >
                            <option value="">Selecione um cliente</option>
                            {clientes.map((cliente) => (
                                <option key={cliente.id} value={cliente.id}>
                                    {cliente.nome}{documentoDoCliente(cliente)
                                        ? ` — ${documentoDoCliente(cliente)}` : ''}
                                </option>
                            ))}
                        </select>
                    </div>

                    <div className="orcamento-campo">
                        <label htmlFor="levantamento-tecnico">Levantamento técnico *</label>
                        <textarea
                            id="levantamento-tecnico"
                            name="levantamentoTecnico"
                            rows="4"
                            maxLength="4000"
                            value={formulario.levantamentoTecnico}
                            onChange={atualizarCampo}
                            placeholder="Descreva o escopo, as condições do local e os requisitos técnicos."
                            required
                        />
                    </div>

                    <fieldset className="orcamento-materiais">
                        <legend>Materiais previstos *</legend>
                        {formulario.materiaisPrevistos.map((material, indice) => (
                            <div className="orcamento-material-linha" key={indice}>
                                <div className="orcamento-campo">
                                    <label htmlFor={`material-${indice}`}>Material do catálogo</label>
                                    <select
                                        id={`material-${indice}`}
                                        value={material.materialCatalogoId}
                                        onChange={(event) => atualizarMaterial(
                                            indice, 'materialCatalogoId', event.target.value
                                        )}
                                        required
                                    >
                                        <option value="">Selecione um material</option>
                                        {materiaisCatalogo.map((item) => (
                                            <option key={item.id} value={item.id}>
                                                {item.nome} ({item.unidadeMedida})
                                            </option>
                                        ))}
                                    </select>
                                </div>
                                <div className="orcamento-campo orcamento-quantidade">
                                    <label htmlFor={`quantidade-${indice}`}>Quantidade</label>
                                    <input
                                        id={`quantidade-${indice}`}
                                        type="number"
                                        min="1"
                                        step="1"
                                        value={material.quantidade}
                                        onChange={(event) => atualizarMaterial(
                                            indice, 'quantidade', event.target.value
                                        )}
                                        required
                                    />
                                </div>
                                <button
                                    className="orcamento-remover-material"
                                    type="button"
                                    onClick={() => removerMaterial(indice)}
                                    disabled={formulario.materiaisPrevistos.length === 1}
                                    aria-label={`Remover material ${indice + 1}`}
                                >
                                    Remover
                                </button>
                            </div>
                        ))}
                        <button
                            className="orcamento-botao secundario"
                            type="button"
                            onClick={adicionarMaterial}
                        >
                            Adicionar material
                        </button>
                    </fieldset>

                    <div className="orcamento-dados-comerciais">
                        <div className="orcamento-campo">
                            <label htmlFor="prazo-estimado">Prazo estimado (dias) *</label>
                            <input
                                id="prazo-estimado"
                                name="prazoEstimadoDias"
                                type="number"
                                min="1"
                                step="1"
                                value={formulario.prazoEstimadoDias}
                                onChange={atualizarCampo}
                                required
                            />
                        </div>
                        <div className="orcamento-campo">
                            <label htmlFor="preco-estimado">Preço estimado (R$) *</label>
                            <input
                                id="preco-estimado"
                                name="precoEstimado"
                                type="number"
                                min="0.01"
                                step="0.01"
                                value={formulario.precoEstimado}
                                onChange={atualizarCampo}
                                required
                            />
                        </div>
                    </div>

                    <div className="orcamento-acoes">
                        <button
                            className="orcamento-botao principal"
                            type="submit"
                            disabled={salvando || carregando || materiaisCatalogo.length === 0}
                        >
                            {salvando ? 'Salvando...' : 'Salvar orçamento'}
                        </button>
                    </div>
                </form>
            </section>

        </section>
    );
}

export default OrcamentoComercialPage;
