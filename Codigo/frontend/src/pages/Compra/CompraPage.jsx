import { useEffect, useState } from 'react';

import Compra from './Compra';
import CompraForm from './CompraForm';
import TabelaCompra from '../../components/Table/TabelaCompra';

import {
    buscarOrcamentosAprovados,
    registrarCompra
} from '../../services/solicitacoesApi';

import '../../styles/cotacao.css';
import '../../styles/compra.css';

const dadosIniciais = {
    dataPedido: '',
    confirmacaoFornecedor: '',
    valorUnitarioFinal: '',
    previsaoEntrega: '',
    observacao: '',
    justificativaDivergencia: '',
};

function CompraPage({ atualizarSolicitacao }) {
    const [orcamentos, setOrcamentos] = useState([]);
    const [orcamentoSelecionado, setOrcamentoSelecionado] = useState(null);
    const [dados, setDados] = useState(dadosIniciais);
    const [mensagem, setMensagem] = useState('');

    useEffect(() => {
        buscarOrcamentosAprovados()
            .then((listaDoBackend) => {
                setOrcamentos(listaDoBackend);
            })
            .catch(() => {
                setMensagem(
                    'Não foi possível carregar os orçamentos aprovados.'
                );
            });
    }, []);

    const quantidade = orcamentoSelecionado?.quantidade || 0;
    const valorAprovado = orcamentoSelecionado?.cotacao.valor || 0;
    const valorFinal = Number(dados.valorUnitarioFinal);
    const valorTotal = valorFinal * quantidade;
    const temDivergencia = valorFinal > valorAprovado;
    const diferencaTotal = (valorFinal - valorAprovado) * quantidade;

    function selecionarOrcamento(orcamento) {
        setOrcamentoSelecionado(orcamento);
        setDados({
            ...dadosIniciais,
            valorUnitarioFinal: String(orcamento.cotacao.valor),
        });
        setMensagem('');
    }

    function atualizarCampo(event) {
        const { name, value } = event.target;

        setDados((dadosAtuais) => ({
            ...dadosAtuais,
            [name]: value,
        }));
        setMensagem('');
    }

    function validarFormulario() {
        const camposObrigatorios = [
            'dataPedido',
            'valorUnitarioFinal',
            'previsaoEntrega',
        ];

        if (temDivergencia) {
            camposObrigatorios.push('justificativaDivergencia');
        }

        return camposObrigatorios.every((campo) => String(dados[campo]).trim());
    }

    function cancelar() {
        setOrcamentoSelecionado(null);
        setDados(dadosIniciais);
        setMensagem('');
    }

    async function registrar(event) {
        event.preventDefault();

        if (!validarFormulario()) {
            setMensagem('Preencha todos os campos obrigatórios antes de registrar.');
            return;
        }

        const novaCompra = {
            ...dados,
            valorUnitarioFinal: valorFinal,
            justificativaDivergencia: temDivergencia
                ? dados.justificativaDivergencia
                : null,
            solicitacao: {
                id: orcamentoSelecionado.id,
            },
        };

        try {
            const compraSalva = await registrarCompra(novaCompra);

            atualizarSolicitacao(
                compraSalva.solicitacao.id,
                compraSalva.solicitacao
            );

            setOrcamentos((listaAtual) =>
                listaAtual.filter(
                    (orcamento) => orcamento.id !== orcamentoSelecionado.id
                )
            );

            setOrcamentoSelecionado(null);
            setDados(dadosIniciais);
            setMensagem(
                `Compra registrada com sucesso. Pedido ${compraSalva.numeroPedido}.`
            );
        } catch (erro) {
            setMensagem(
                erro.response?.data?.erro ||
                    'Não foi possível registrar a compra. Tente novamente.'
            );
        }
    }

    return (
        <section className="compra-page">

            <div className="quote-header">

                <div>

                    <span className="quote-page-label">
                        Compras
                    </span>

                    <h1>
                        Registro de Compra
                    </h1>

                </div>

            </div>

            {mensagem && <p className="mensagem-formulario">{mensagem}</p>}

            <TabelaCompra
                orcamentos={orcamentos}
                orcamentoSelecionado={orcamentoSelecionado}
                selecionarOrcamento={selecionarOrcamento}
            />

            {orcamentoSelecionado && (
                <form onSubmit={registrar}>

                    <Compra orcamento={orcamentoSelecionado} />

                    <CompraForm
                        dados={dados}
                        atualizarCampo={atualizarCampo}
                        valorTotal={valorTotal}
                        temDivergencia={temDivergencia}
                        diferencaTotal={diferencaTotal}
                    />

                    <div className="compra-previa-status">
                        <span>
                            Solicitação #
                            {String(orcamentoSelecionado.id).padStart(3, '0')}:
                        </span>

                        <span className="compra-status-atual">
                            {orcamentoSelecionado.status}
                        </span>

                        <span>→</span>

                        <span className="compra-status-novo">
                            Compra realizada
                        </span>
                    </div>

                    <div className="quote-bottom-actions">

                        <button
                            type="button"
                            className="quote-button quote-button-secondary"
                            onClick={cancelar}
                        >
                            Cancelar
                        </button>

                        <button
                            type="submit"
                            className="quote-button"
                        >
                            Registrar compra
                        </button>

                    </div>

                </form>
            )}

        </section>
    );
}

export default CompraPage;
