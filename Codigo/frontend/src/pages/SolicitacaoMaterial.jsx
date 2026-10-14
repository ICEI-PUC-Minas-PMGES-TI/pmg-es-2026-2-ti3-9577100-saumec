import { useEffect, useState } from 'react';
import FormularioSolicitacaoMaterial from '../components/FormularioSolicitacaoMaterial';
import {
    buscarMateriaisCatalogo,
    buscarProjetosOs,
    criarSolicitacao,
    mensagemDeErro
} from '../services/solicitacoesApi';

import { hojeISO } from '../utils/formatacao';
import { prioridadesSolicitacao } from '../data/opcoesSolicitacaoMaterial';
import '../styles/formulariosProjeto.css';

const CHAVE_RASCUNHO = 'rascunhoSolicitacaoMaterial';

const dadosIniciais = {
    materialId: '',
    projetoOsId: '',
    quantidade: '',
    prioridade: '',
    dataNecessidade: '',
    justificativa: '',
    observacoes: '',
    anexo: null,
};

function lerRascunho() {
    try {
        const salvo = JSON.parse(localStorage.getItem(CHAVE_RASCUNHO) || 'null');
        return salvo ? { ...dadosIniciais, ...salvo, anexo: null } : null;
    } catch {
        return null;
    }
}

function SolicitacaoMaterial({ voltarParaPainel, adicionarSolicitacao }) {
    const [rascunho] = useState(lerRascunho);
    const [dados, setDados] = useState(() => rascunho || dadosIniciais);
    const [materiais, setMateriais] = useState([]);
    const [projetos, setProjetos] = useState([]);
    const [carregando, setCarregando] = useState(true);
    const [mensagem, setMensagem] = useState(
        rascunho ? 'Rascunho recuperado. Revise os dados e envie quando estiver pronto.' : ''
    );
    const [enviando, setEnviando] = useState(false);

    // Só materiais ativos do catálogo podem ser solicitados.
    useEffect(() => {
        Promise.all([buscarMateriaisCatalogo(), buscarProjetosOs()])
            .then(([listaMateriais, listaProjetos]) => {
                setMateriais(listaMateriais.filter(material => material.ativo));
                setProjetos(listaProjetos.filter(projeto => projeto.ativo));
            })
            .catch((erro) => {
                setMensagem(mensagemDeErro(erro, 'Não foi possível carregar os materiais e projetos/OS.'));
            }).finally(() => setCarregando(false));
    }, []);

    const materialEscolhido = materiais.find(
        (material) => String(material.id) === String(dados.materialId)
    );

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
            'materialId',
            'projetoOsId',
            'quantidade',
            'prioridade',
            'dataNecessidade',
            'justificativa',
        ];

        if (!camposObrigatorios.every(campo => String(dados[campo] ?? '').trim())) {
            return 'Preencha todos os campos obrigatórios, incluindo Projeto/OS e prazo desejado.';
        }
        if (!materialEscolhido || !projetos.some(p => String(p.id) === String(dados.projetoOsId))) {
            return 'Selecione material e Projeto/OS ativos nas listas disponíveis.';
        }
        const quantidade = Number(dados.quantidade);
        if (!Number.isSafeInteger(quantidade) || quantidade < 1 || quantidade > 2147483647) {
            return 'Informe uma quantidade inteira maior que zero (até 2147483647).';
        }
        if (!prioridadesSolicitacao.includes(dados.prioridade)) return 'Selecione uma prioridade válida.';
        if (!/^\d{4}-\d{2}-\d{2}$/.test(dados.dataNecessidade) || dados.dataNecessidade < hojeISO()) {
            return 'Informe um prazo desejado a partir de hoje.';
        }
        return '';
    }

    function salvarRascunho() {
        localStorage.setItem(
            CHAVE_RASCUNHO,
            JSON.stringify({ ...dados, anexo: null })
        );
        setMensagem('Rascunho salvo neste navegador. Ele ainda não foi enviado para Compras.');
    }

    function descartarRascunho() {
        localStorage.removeItem(CHAVE_RASCUNHO);
        setDados(dadosIniciais);
        setMensagem('Rascunho descartado.');
    }

    async function enviarSolicitacao(event) {
        event.preventDefault();

        if (enviando || carregando) return;
        const erroValidacao = validarFormulario();
        if (erroValidacao) {
            setMensagem(erroValidacao);
            return;
        }

        const novaSolicitacao = {
            materialCatalogo: { id: Number(dados.materialId) },
            projetoOs: { id: Number(dados.projetoOsId) },
            quantidade: Number(dados.quantidade),
            prioridade: dados.prioridade,
            dataNecessidade: dados.dataNecessidade,
            justificativa: dados.justificativa.trim(),
            descricao: dados.justificativa,
            observacao: dados.observacoes,
            anexo: dados.anexo?.name || null,
        };

        setEnviando(true);

        try {
            // O backend devolve a solicitação já com número, data e status.
            const solicitacaoSalva = await criarSolicitacao(novaSolicitacao);

            adicionarSolicitacao(solicitacaoSalva);
            setDados(dadosIniciais);
            localStorage.removeItem(CHAVE_RASCUNHO);
            setMensagem(
                `Solicitação #${String(solicitacaoSalva.id).padStart(3, '0')} enviada com sucesso.`
            );
        } catch (erro) {
            // Nada é "salvo" só na tela: o usuário vê o motivo e pode corrigir.
            setMensagem(mensagemDeErro(erro, 'Não foi possível enviar a solicitação.'));
        } finally {
            setEnviando(false);
        }
    }

    return (
        <section className="solicitacao-material formulario-projeto-page">
            <div className="solicitacao-material-titulo">
                <span className="formulario-page-label">Gestão de compras</span>
                <h1>Solicitação de compra</h1>
                <p>Escolha o material e o Projeto/OS; informe a quantidade e o prazo desejado.</p>
            </div>

            {mensagem && <p className="mensagem-formulario" role="status">{mensagem}</p>}

            {carregando && <p className="formulario-carregando" role="status">Carregando materiais e projetos/OS...</p>}
            {!carregando && !projetos.length && <p className="mensagem-formulario">Nenhum Projeto/OS ativo disponível. Verifique o cadastro de projetos antes de solicitar a compra.</p>}

            <FormularioSolicitacaoMaterial
                dados={dados}
                materiais={materiais}
                projetos={projetos}
                carregando={carregando}
                materialEscolhido={materialEscolhido}
                enviando={enviando}
                temRascunho={Boolean(localStorage.getItem(CHAVE_RASCUNHO))}
                atualizarCampo={atualizarCampo}
                salvarRascunho={salvarRascunho}
                descartarRascunho={descartarRascunho}
                enviarSolicitacao={enviarSolicitacao}
            />

            <button
                type="button"
                className="link-voltar-painel"
                onClick={voltarParaPainel}
            >
                Voltar para o painel de solicitações
            </button>
        </section>
    );
}

export default SolicitacaoMaterial;
