import { useEffect, useMemo, useState } from 'react';

import {
    atualizarFornecedor,
    buscarFornecedores,
    cadastrarFornecedor,
    excluirFornecedor,
    mensagemDeErro,
    semResposta
} from '../services/solicitacoesApi';

import '../styles/fornecedoresPage.css';

const fornecedoresDemonstracao = [
    {
        id: 1,
        nome: 'Eletro Sul Materiais',
        cnpj: '12.345.678/0001-90',
        telefone: '(31) 3333-1000',
        email: 'compras@eletrosul.com',
        categoria: 'Elétrica',
        ativo: true,
        observacao: 'Fornecedor recorrente de cabos e disjuntores.'
    },
    {
        id: 2,
        nome: 'Construminas Atacado',
        cnpj: '23.456.789/0001-01',
        telefone: '(31) 3333-2000',
        email: 'vendas@construminas.com',
        categoria: 'Construção',
        ativo: true,
        observacao: 'Prazo médio de entrega de 7 dias.'
    },
    {
        id: 3,
        nome: 'Protec EPI',
        cnpj: '34.567.890/0001-12',
        telefone: '(31) 3333-3000',
        email: 'atendimento@protecepi.com',
        categoria: 'EPI',
        ativo: false,
        observacao: 'Manter inativo até nova avaliação comercial.'
    }
];

const formularioInicial = {
    id: null,
    nome: '',
    cnpj: '',
    telefone: '',
    email: '',
    categoria: '',
    ativo: true,
    observacao: ''
};

function FornecedoresPage() {
    const [fornecedores, setFornecedores] = useState([]);
    const [formulario, setFormulario] = useState(formularioInicial);
    const [pesquisa, setPesquisa] = useState('');
    const [mensagem, setMensagem] = useState('');
    const [carregando, setCarregando] = useState(true);
    const [modoDemonstracao, setModoDemonstracao] = useState(false);

    const editando = formulario.id !== null;

    useEffect(() => {
        buscarFornecedores()
            .then((dados) => {
                setFornecedores(dados);
                setModoDemonstracao(false);
            })
            .catch((erro) => {
                if (!semResposta(erro)) {
                    setMensagem(mensagemDeErro(erro, 'Não foi possível carregar os fornecedores.'));
                    return;
                }

                setFornecedores(fornecedoresDemonstracao);
                setModoDemonstracao(true);
                setMensagem('Backend desligado: fornecedores usando dados de exemplo.');
            })
            .finally(() => {
                setCarregando(false);
            });
    }, []);

    const fornecedoresFiltrados = useMemo(() => {
        const termo = pesquisa.toLowerCase().trim();

        if (!termo) {
            return fornecedores;
        }

        return fornecedores.filter((fornecedor) =>
            String(fornecedor.id).includes(termo) ||
            fornecedor.nome?.toLowerCase().includes(termo) ||
            fornecedor.cnpj?.toLowerCase().includes(termo) ||
            fornecedor.email?.toLowerCase().includes(termo) ||
            fornecedor.categoria?.toLowerCase().includes(termo)
        );
    }, [fornecedores, pesquisa]);

    function atualizarCampo(event) {
        const { name, value, type, checked } = event.target;

        setFormulario((dadosAtuais) => ({
            ...dadosAtuais,
            [name]: type === 'checkbox' ? checked : value
        }));
        setMensagem('');
    }

    function editarFornecedor(fornecedor) {
        setFormulario({
            id: fornecedor.id,
            nome: fornecedor.nome || '',
            cnpj: fornecedor.cnpj || '',
            telefone: fornecedor.telefone || '',
            email: fornecedor.email || '',
            categoria: fornecedor.categoria || '',
            ativo: fornecedor.ativo,
            observacao: fornecedor.observacao || ''
        });
        setMensagem('');
    }

    function cancelarEdicao() {
        setFormulario(formularioInicial);
        setMensagem('');
    }

    function validarFormulario() {
        return formulario.nome.trim()
            && formulario.cnpj.trim()
            && formulario.categoria.trim();
    }

    async function salvarFornecedor(event) {
        event.preventDefault();

        if (!validarFormulario()) {
            setMensagem('Preencha nome, CNPJ e categoria antes de salvar.');
            return;
        }

        const dados = {
            nome: formulario.nome,
            cnpj: formulario.cnpj,
            telefone: formulario.telefone,
            email: formulario.email,
            categoria: formulario.categoria,
            ativo: formulario.ativo,
            observacao: formulario.observacao
        };

        if (modoDemonstracao) {
            salvarFornecedorLocal(dados);
            return;
        }

        try {
            const fornecedorSalvo = editando
                ? await atualizarFornecedor(formulario.id, dados)
                : await cadastrarFornecedor(dados);

            setFornecedores((listaAtual) => {
                if (editando) {
                    return listaAtual.map((fornecedor) =>
                        fornecedor.id === fornecedorSalvo.id
                            ? fornecedorSalvo
                            : fornecedor
                    );
                }

                return [...listaAtual, fornecedorSalvo]
                    .sort((um, outro) => um.nome.localeCompare(outro.nome));
            });

            setFormulario(formularioInicial);
            setMensagem(editando
                ? 'Fornecedor atualizado com sucesso.'
                : 'Fornecedor cadastrado com sucesso.');
        } catch (erro) {
            setMensagem(
                mensagemDeErro(erro, 'Não foi possível salvar o fornecedor. Verifique os dados e tente novamente.')
            );
        }
    }

    function salvarFornecedorLocal(dados) {
        setFornecedores((listaAtual) => {
            if (editando) {
                return listaAtual.map((fornecedor) =>
                    fornecedor.id === formulario.id
                        ? { ...dados, id: formulario.id }
                        : fornecedor
                );
            }

            const maiorId = listaAtual.reduce(
                (maior, fornecedor) => Math.max(maior, fornecedor.id || 0),
                0
            );

            return [...listaAtual, { ...dados, id: maiorId + 1 }]
                .sort((um, outro) => um.nome.localeCompare(outro.nome));
        });

        setFormulario(formularioInicial);
        setMensagem(editando
            ? 'Fornecedor atualizado nos dados de exemplo.'
            : 'Fornecedor cadastrado nos dados de exemplo.');
    }

    async function removerFornecedor(fornecedor) {
        const confirmar = window.confirm(
            `Deseja excluir o fornecedor ${fornecedor.nome}?`
        );

        if (!confirmar) {
            return;
        }

        if (modoDemonstracao) {
            setFornecedores((listaAtual) =>
                listaAtual.filter((item) => item.id !== fornecedor.id)
            );
            setMensagem('Fornecedor removido dos dados de exemplo.');
            cancelarEdicao();
            return;
        }

        try {
            await excluirFornecedor(fornecedor.id);
            setFornecedores((listaAtual) =>
                listaAtual.filter((item) => item.id !== fornecedor.id)
            );
            setMensagem('Fornecedor excluído com sucesso.');

            if (formulario.id === fornecedor.id) {
                setFormulario(formularioInicial);
            }
        } catch (erro) {
            setMensagem(mensagemDeErro(erro, 'Não foi possível excluir o fornecedor.'));
        }
    }

    return (
        <section className="fornecedores-page">
            <div className="quote-header">
                <div>
                    <span className="quote-page-label">
                        Fornecedores
                    </span>

                    <h1>
                        Cadastro de Fornecedores
                    </h1>
                </div>
            </div>

            {mensagem && <p className="mensagem-formulario">{mensagem}</p>}

            <div className="fornecedores-grid">
                <form className="quote-section" onSubmit={salvarFornecedor}>
                    <div className="quote-section-title">
                        {editando ? 'Editar fornecedor' : 'Novo fornecedor'}
                    </div>

                    <div className="quote-form">
                        <div className="quote-form-row fornecedores-form-row">
                            <div className="quote-field">
                                <label htmlFor="nome">Nome *</label>
                                <input
                                    id="nome"
                                    name="nome"
                                    type="text"
                                    value={formulario.nome}
                                    onChange={atualizarCampo}
                                    placeholder="Nome do fornecedor"
                                />
                            </div>

                            <div className="quote-field">
                                <label htmlFor="cnpj">CNPJ *</label>
                                <input
                                    id="cnpj"
                                    name="cnpj"
                                    type="text"
                                    value={formulario.cnpj}
                                    onChange={atualizarCampo}
                                    placeholder="00.000.000/0000-00"
                                />
                            </div>
                        </div>

                        <div className="quote-form-row fornecedores-form-row">
                            <div className="quote-field">
                                <label htmlFor="telefone">Telefone</label>
                                <input
                                    id="telefone"
                                    name="telefone"
                                    type="text"
                                    value={formulario.telefone}
                                    onChange={atualizarCampo}
                                    placeholder="(00) 0000-0000"
                                />
                            </div>

                            <div className="quote-field">
                                <label htmlFor="email">E-mail</label>
                                <input
                                    id="email"
                                    name="email"
                                    type="email"
                                    value={formulario.email}
                                    onChange={atualizarCampo}
                                    placeholder="contato@fornecedor.com"
                                />
                            </div>
                        </div>

                        <div className="quote-form-row fornecedores-form-row">
                            <div className="quote-field">
                                <label htmlFor="categoria">Categoria *</label>
                                <select
                                    id="categoria"
                                    name="categoria"
                                    value={formulario.categoria}
                                    onChange={atualizarCampo}
                                >
                                    <option value="">Selecione</option>
                                    <option value="Construção">Construção</option>
                                    <option value="Elétrica">Elétrica</option>
                                    <option value="EPI">EPI</option>
                                    <option value="Ferramentas">Ferramentas</option>
                                    <option value="Manutenção">Manutenção</option>
                                    <option value="Outros">Outros</option>
                                </select>
                            </div>

                            <label className="fornecedor-checkbox">
                                <input
                                    name="ativo"
                                    type="checkbox"
                                    checked={formulario.ativo}
                                    onChange={atualizarCampo}
                                />
                                Fornecedor ativo
                            </label>
                        </div>

                        <div className="quote-field">
                            <label htmlFor="observacao">Observação</label>
                            <textarea
                                id="observacao"
                                name="observacao"
                                rows="4"
                                value={formulario.observacao}
                                onChange={atualizarCampo}
                                placeholder="Condições comerciais, prazo médio ou observações internas."
                            />
                        </div>

                        <div className="quote-form-actions fornecedores-actions">
                            {editando && (
                                <button
                                    type="button"
                                    className="quote-button quote-button-secondary"
                                    onClick={cancelarEdicao}
                                >
                                    Cancelar
                                </button>
                            )}

                            <button type="submit" className="quote-button">
                                {editando ? 'Salvar alterações' : 'Cadastrar fornecedor'}
                            </button>
                        </div>
                    </div>
                </form>

                <div className="quote-section">
                    <div className="quote-section-title">
                        Fornecedores cadastrados
                    </div>

                    <div className="fornecedores-lista-topo">
                        <div className="busca-box">
                            <label htmlFor="pesquisaFornecedor">BUSCA RÁPIDA</label>
                            <input
                                id="pesquisaFornecedor"
                                type="text"
                                placeholder="Buscar por nome, CNPJ, e-mail ou categoria..."
                                value={pesquisa}
                                onChange={(event) => setPesquisa(event.target.value)}
                            />
                        </div>
                    </div>

                    <div className="quote-table-container">
                        <table className="quote-table fornecedores-table">
                            <thead>
                                <tr>
                                    <th>Ações</th>
                                    <th>Nome</th>
                                    <th>CNPJ</th>
                                    <th>Categoria</th>
                                    <th>Contato</th>
                                    <th>Status</th>
                                </tr>
                            </thead>

                            <tbody>
                                {carregando ? (
                                    <tr>
                                        <td colSpan="6" className="fornecedores-empty">
                                            Carregando fornecedores...
                                        </td>
                                    </tr>
                                ) : fornecedoresFiltrados.length === 0 ? (
                                    <tr>
                                        <td colSpan="6" className="fornecedores-empty">
                                            Nenhum fornecedor encontrado.
                                        </td>
                                    </tr>
                                ) : (
                                    fornecedoresFiltrados.map((fornecedor) => (
                                        <tr key={fornecedor.id}>
                                            <td>
                                                <div className="fornecedores-table-actions">
                                                    <button
                                                        type="button"
                                                        className="quote-button quote-button-small"
                                                        onClick={() => editarFornecedor(fornecedor)}
                                                    >
                                                        Editar
                                                    </button>

                                                    <button
                                                        type="button"
                                                        className="quote-button quote-button-small quote-button-secondary"
                                                        onClick={() => removerFornecedor(fornecedor)}
                                                    >
                                                        Excluir
                                                    </button>
                                                </div>
                                            </td>
                                            <td>
                                                <strong>{fornecedor.nome}</strong>
                                            </td>
                                            <td>{fornecedor.cnpj}</td>
                                            <td>{fornecedor.categoria}</td>
                                            <td>
                                                <span className="fornecedor-telefone">{fornecedor.telefone || '-'}</span>
                                                <span className="fornecedor-email">
                                                    {fornecedor.email || '-'}
                                                </span>
                                            </td>
                                            <td>
                                                <span className={fornecedor.ativo
                                                    ? 'fornecedor-status ativo'
                                                    : 'fornecedor-status inativo'}
                                                >
                                                    {fornecedor.ativo ? 'Ativo' : 'Inativo'}
                                                </span>
                                            </td>
                                        </tr>
                                    ))
                                )}
                            </tbody>
                        </table>
                    </div>

                    <div className="fornecedores-total">
                        Exibindo {fornecedoresFiltrados.length} fornecedores
                    </div>
                </div>
            </div>
        </section>
    );
}

export default FornecedoresPage;
