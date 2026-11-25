import { useEffect, useState } from 'react';

import Compra from './Compra';
import CompraForm from './CompraForm';
import TabelaCompra from '../../components/Table/TabelaCompra';

import {
    buscarOrcamentosAprovados,
    mensagemDeErro,
    registrarCompra
} from '../../services/solicitacoesApi';
import { STATUS } from '../../data/statusSolicitacao';
import { formatarData, formatarMoeda, hojeISO } from '../../utils/formatacao';
import { baixarCsv, imprimirTela } from '../../utils/exportacao';

import '../../styles/cotacao.css';
import '../../styles/padraoTelas.css';
import '../../styles/compra.css';

const dadosIniciais = {
    dataPedido: '',
    confirmacaoFornecedor: '',
    valorUnitarioFinal: '',
    previsaoEntrega: '',
    observacao: '',
    justificativaDivergencia: '',
};

// orcamentoInicial: solicitação escolhida no painel ("Registrar Compra"),
// que já vem selecionada quando a lista carrega.
function CompraPage({ orcamentoInicial, atualizarSolicitacao }) {
    const [orcamentos, setOrcamentos] = useState([]);
    const [orcamentoSelecionado, setOrcamentoSelecionado] = useState(null);
    const [dados, setDados] = useState(dadosIniciais);
    const [mensagem, setMensagem] = useState('');

    useEffect(() => {
        buscarOrcamentosAprovados()
            .then((listaDoBackend) => {
                setOrcamentos(listaDoBackend);

                const inicial = listaDoBackend.find(
                    (orcamento) => orcamento.id === orcamentoInicial?.id
                );

                if (inicial) {
                    selecionarOrcamento(inicial);
                }
            })
            .catch((erro) => {
                setMensagem(
                    mensagemDeErro(erro, 'Não foi possível carregar os orçamentos aprovados.')
                );
            });
        // Só ao abrir a tela: a escolha seguinte é feita na tabela.
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    // RF44 (T8): a lista da tela, com os orçamentos aprovados aguardando compra.
    function exportarCsv() {
        const codigo = (id) => String(id).padStart(3, '0');
        baixarCsv(
            'compras.csv',
            ['Orçamento', 'Solicitação', 'Material', 'Fornecedor', 'Valor aprovado', 'Prazo', 'Aprovado em'],
            orcamentos.map((o) => [
                `ORC-${codigo(o.id)}`,
                `#${codigo(o.id)}`,
                o.material,
                o.cotacao?.fornecedor || '',
                formatarMoeda((o.cotacao?.valor || 0) * (o.quantidade || 0)),
                o.cotacao?.prazoEntrega != null ? `${o.cotacao.prazoEntrega} dias` : '',
                formatarData(o.cotacao?.dataAprovacao),
            ]),
        );
    }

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
            dataPedido: hojeISO(),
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
                mensagemDeErro(erro, 'Não foi possível registrar a compra. Tente novamente.')
            );
        }
    }

    return (
        <section className="compra-page tela-padrao">

            <div className="quote-header">

                <div>

                    <span className="quote-page-label">
                        Compras
                    </span>

                    <h1>
                        Registro de Compra
                    </h1>

                </div>

                <div className="tela-hero-acoes nao-imprimir">
                    <button type="button" onClick={exportarCsv} disabled={!orcamentos.length}>
                        Exportar CSV
                    </button>
                    <button type="button" onClick={imprimirTela}>
                        Imprimir PDF
                    </button>
                </div>

            </div>

            {mensagem && <p className="mensagem-formulario">{mensagem}</p>}

            <TabelaCompra
                orcamentos={orcamentos}
                orcamentoSelecionado={orcamentoSelecionado}
                selecionarOrcamento={selecionarOrcamento}
            />

            {orcamentoSelecionado && (
                <form className="nao-imprimir" onSubmit={registrar}>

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
                            {STATUS.COMPRA_REALIZADA}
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
