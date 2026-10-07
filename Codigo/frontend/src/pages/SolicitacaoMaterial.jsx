import { useEffect, useState } from 'react';
import FormularioSolicitacaoMaterial from '../components/FormularioSolicitacaoMaterial';
import {
    buscarMateriaisCatalogo,
    criarSolicitacao,
    mensagemDeErro
} from '../services/solicitacoesApi';

const CHAVE_RASCUNHO = 'rascunhoSolicitacaoMaterial';

const dadosIniciais = {
    materialId: '',
    setorProjeto: '',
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
    const [mensagem, setMensagem] = useState(
        rascunho ? 'Rascunho recuperado. Revise os dados e envie quando estiver pronto.' : ''
    );
    const [enviando, setEnviando] = useState(false);

    // Só materiais ativos do catálogo podem ser solicitados.
    useEffect(() => {
        buscarMateriaisCatalogo()
            .then((lista) => setMateriais(lista.filter((material) => material.ativo)))
            .catch((erro) => {
                setMensagem(mensagemDeErro(erro, 'Não foi possível carregar o catálogo de materiais.'));
            });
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
            'setorProjeto',
            'quantidade',
            'prioridade',
            'dataNecessidade',
            'justificativa',
        ];

        return camposObrigatorios.every((campo) => String(dados[campo]).trim());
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

        if (!validarFormulario()) {
            setMensagem('Preencha todos os campos obrigatórios antes de enviar.');
            return;
        }

        const novaSolicitacao = {
            materialCatalogo: { id: Number(dados.materialId) },
            setorProjeto: dados.setorProjeto,
            quantidade: Number(dados.quantidade),
            prioridade: dados.prioridade,
            dataNecessidade: dados.dataNecessidade,
            justificativa: dados.justificativa,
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
        <section className="solicitacao-material">
            <div className="solicitacao-material-titulo">
                <h1>Nova solicitação de material</h1>
                <p>Escolha o material no catálogo e informe a quantidade, o destino e o prazo.</p>
            </div>

            {mensagem && <p className="mensagem-formulario" role="status">{mensagem}</p>}

            <FormularioSolicitacaoMaterial
                dados={dados}
                materiais={materiais}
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
