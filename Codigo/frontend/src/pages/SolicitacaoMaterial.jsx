import { useEffect, useState } from 'react';
import FormularioSolicitacaoMaterial from '../components/FormularioSolicitacaoMaterial';
import { criarSolicitacao } from '../services/solicitacoesApi';

const dadosIniciais = {
    material: '',
    categoria: '',
    setorProjeto: '',
    quantidade: '',
    unidade: '',
    prioridade: '',
    dataNecessidade: '',
    justificativa: '',
    observacoes: '',
    anexo: null,
};

function SolicitacaoMaterial({ voltarParaPainel, adicionarSolicitacao }) {
    const [dados, setDados] = useState(dadosIniciais);
    const [mensagem, setMensagem] = useState('');

    useEffect(() => {
        const rascunhoSalvo = localStorage.getItem(
            'rascunhoSolicitacaoMaterial'
        );

        if (!rascunhoSalvo) {
            return;
        }

        try {
            const rascunho = JSON.parse(rascunhoSalvo);

            setDados((dadosAtuais) => ({
                ...dadosAtuais,
                ...rascunho,
                anexo: null,
            }));

            setMensagem('Rascunho carregado.');
        } catch {
            localStorage.removeItem('rascunhoSolicitacaoMaterial');
        }
    }, []);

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
            'material',
            'categoria',
            'setorProjeto',
            'quantidade',
            'unidade',
            'prioridade',
            'dataNecessidade',
            'justificativa',
        ];

        const camposPreenchidos = camposObrigatorios.every((campo) =>
            String(dados[campo]).trim()
        );

        const quantidadeValida = Number(dados.quantidade) > 0;

        return camposPreenchidos && quantidadeValida;
    }

    function salvarRascunho() {
        localStorage.setItem(
            'rascunhoSolicitacaoMaterial',
            JSON.stringify({
                ...dados,
                anexo: dados.anexo?.name || null,
            })
        );
        setMensagem('Rascunho salvo. Ele ainda não foi enviado para Compras.');
    }

    async function enviarSolicitacao(event) {
        event.preventDefault();

        if (!validarFormulario()) {
            setMensagem('Preencha todos os campos obrigatórios antes de enviar.');
            return;
        }

        const novaSolicitacao = {
            ...dados,
            descricao: dados.justificativa,
            observacao: dados.observacoes,
            quantidade: Number(dados.quantidade),
            status: 'Pendente',
            solicitante: 'João Silva',
            dataSolicitacao: new Date().toISOString().slice(0, 10),
            anexo: dados.anexo?.name || null,
        };

        try {
            const solicitacaoSalva = await criarSolicitacao(novaSolicitacao);

            adicionarSolicitacao(solicitacaoSalva);
            setMensagem('Solicitação enviada com sucesso.');
        } catch {
            adicionarSolicitacao(novaSolicitacao);
            setMensagem(
                'Backend desligado: a solicitação foi criada apenas nesta tela.'
            );
        }

        setDados(dadosIniciais);
        localStorage.removeItem('rascunhoSolicitacaoMaterial');
    }

    return (
        <section className="solicitacao-material">
            <div className="solicitacao-material-titulo">
                <h1>Nova solicitação de material</h1>
                <p>Informe os dados do material que precisa ser comprado.</p>
            </div>

            {mensagem && <p className="mensagem-formulario">{mensagem}</p>}

            <FormularioSolicitacaoMaterial
                dados={dados}
                atualizarCampo={atualizarCampo}
                salvarRascunho={salvarRascunho}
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
