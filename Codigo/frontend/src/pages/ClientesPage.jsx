import { useEffect, useMemo, useState } from 'react';

import {
    atualizarCliente,
    buscarClientes,
    cadastrarCliente,
    excluirCliente,
    mensagemDeErro
} from '../services/solicitacoesApi';

import '../styles/fornecedoresPage.css';
import '../styles/clientesPage.css';

const formularioInicial = {
    id: null,
    nome: '',
    cpfCnpj: '',
    contato: '',
    telefone: '',
    email: '',
    cidade: '',
    ativo: true,
    observacao: ''
};

function ClientesPage() {
    const [clientes, setClientes] = useState([]);
    const [formulario, setFormulario] = useState(formularioInicial);
    const [pesquisa, setPesquisa] = useState('');
    const [mensagem, setMensagem] = useState('');
    const [carregando, setCarregando] = useState(true);
    const [salvando, setSalvando] = useState(false);

    const editando = formulario.id !== null;

    useEffect(() => {
        buscarClientes()
            .then(setClientes)
            .catch((erro) => {
                setMensagem(mensagemDeErro(erro, 'Não foi possível carregar os clientes.'));
            })
            .finally(() => setCarregando(false));
    }, []);

    const clientesFiltrados = useMemo(() => {
        const termo = pesquisa.toLowerCase().trim();
        const termoDigitos = termo.replace(/\D/g, '');

        if (!termo) {
            return clientes;
        }

        return clientes.filter((cliente) =>
            cliente.nome?.toLowerCase().includes(termo) ||
            cliente.cpfCnpj?.toLowerCase().includes(termo) ||
            (termoDigitos && cliente.cpfCnpj?.replace(/\D/g, '').includes(termoDigitos)) ||
            cliente.contato?.toLowerCase().includes(termo) ||
            cliente.email?.toLowerCase().includes(termo) ||
            cliente.cidade?.toLowerCase().includes(termo)
        );
    }, [clientes, pesquisa]);

    function atualizarCampo(event) {
        const { name, value, type, checked } = event.target;

        setFormulario((dadosAtuais) => ({
            ...dadosAtuais,
            [name]: type === 'checkbox' ? checked : value
        }));
        setMensagem('');
    }

    function editarCliente(cliente) {
        setFormulario({
            id: cliente.id,
            nome: cliente.nome || '',
            cpfCnpj: cliente.cpfCnpj || '',
            contato: cliente.contato || '',
            telefone: cliente.telefone || '',
            email: cliente.email || '',
            cidade: cliente.cidade || '',
            ativo: cliente.ativo,
            observacao: cliente.observacao || ''
        });
        setMensagem('');
    }

    function cancelarEdicao() {
        setFormulario(formularioInicial);
        setMensagem('');
    }

    async function salvarCliente(event) {
        event.preventDefault();

        if (!formulario.nome.trim() || !formulario.cpfCnpj.trim()) {
            setMensagem('Preencha o nome e o CPF/CNPJ do cliente antes de salvar.');
            return;
        }

        const digitos = formulario.cpfCnpj.replace(/\D/g, '');
        if (digitos.length !== 11 && digitos.length !== 14) {
            setMensagem('Informe um CPF com 11 dígitos ou um CNPJ com 14 dígitos.');
            return;
        }

        const dados = {
            nome: formulario.nome,
            cpfCnpj: formulario.cpfCnpj,
            contato: formulario.contato,
            telefone: formulario.telefone,
            email: formulario.email,
            cidade: formulario.cidade,
            ativo: formulario.ativo,
            observacao: formulario.observacao
        };

        setSalvando(true);
        try {
            const clienteSalvo = editando
                ? await atualizarCliente(formulario.id, dados)
                : await cadastrarCliente(dados);

            setClientes((listaAtual) => {
                const semOAntigo = listaAtual.filter((cliente) => cliente.id !== clienteSalvo.id);

                return [...semOAntigo, clienteSalvo]
                    .sort((um, outro) => um.nome.localeCompare(outro.nome, 'pt-BR'));
            });

            setFormulario(formularioInicial);
            setMensagem(editando
                ? 'Cliente atualizado com sucesso.'
                : 'Cliente cadastrado com sucesso.');
        } catch (erro) {
            setMensagem(mensagemDeErro(erro, 'Não foi possível salvar o cliente. Verifique os dados e tente novamente.'));
        } finally {
            setSalvando(false);
        }
    }

    async function removerCliente(cliente) {
        if (!window.confirm(`Deseja excluir o cliente ${cliente.nome}?`)) {
            return;
        }

        try {
            await excluirCliente(cliente.id);
            setClientes((listaAtual) => listaAtual.filter((item) => item.id !== cliente.id));
            setMensagem('Cliente excluído com sucesso.');

            if (formulario.id === cliente.id) {
                setFormulario(formularioInicial);
            }
        } catch (erro) {
            setMensagem(mensagemDeErro(erro, 'Não foi possível excluir o cliente.'));
        }
    }

    return (
        <section className="fornecedores-page clientes-page">
            <div className="quote-header">
                <div>
                    <span className="quote-page-label">Comercial</span>
                    <h1>Cadastro de Clientes</h1>
                </div>
            </div>

            {mensagem && <p className="mensagem-formulario" role="status">{mensagem}</p>}

            <div className="fornecedores-grid">
                <form className="quote-section" onSubmit={salvarCliente}>
                    <div className="quote-section-title">
                        {editando ? 'Editar cliente' : 'Novo cliente'}
                    </div>

                    <fieldset className="quote-form clientes-campos" disabled={salvando}>
                        <div className="quote-field clientes-campo-largo">
                            <label htmlFor="cliente-nome">Nome / razão social *</label>
                            <input
                                id="cliente-nome"
                                name="nome"
                                type="text"
                                maxLength={150}
                                value={formulario.nome}
                                onChange={atualizarCampo}
                                placeholder="Nome do cliente ou da empresa"
                            />
                        </div>

                        <div className="quote-form-row fornecedores-form-row">
                            <div className="quote-field">
                                <label htmlFor="cliente-documento">CPF/CNPJ *</label>
                                <input
                                    id="cliente-documento"
                                    name="cpfCnpj"
                                    type="text"
                                    maxLength={18}
                                    value={formulario.cpfCnpj}
                                    onChange={atualizarCampo}
                                    placeholder="Somente números ou com máscara"
                                />
                            </div>

                            <div className="quote-field">
                                <label htmlFor="cliente-contato">Contato</label>
                                <input
                                    id="cliente-contato"
                                    name="contato"
                                    type="text"
                                    maxLength={100}
                                    value={formulario.contato}
                                    onChange={atualizarCampo}
                                    placeholder="Pessoa responsável"
                                />
                            </div>
                        </div>

                        <div className="quote-form-row fornecedores-form-row">
                            <div className="quote-field">
                                <label htmlFor="cliente-telefone">Telefone</label>
                                <input
                                    id="cliente-telefone"
                                    name="telefone"
                                    type="text"
                                    maxLength={20}
                                    value={formulario.telefone}
                                    onChange={atualizarCampo}
                                    placeholder="(00) 0000-0000"
                                />
                            </div>

                            <div className="quote-field">
                                <label htmlFor="cliente-email">E-mail</label>
                                <input
                                    id="cliente-email"
                                    name="email"
                                    type="email"
                                    maxLength={120}
                                    value={formulario.email}
                                    onChange={atualizarCampo}
                                    placeholder="contato@cliente.com"
                                />
                            </div>
                        </div>

                        <div className="quote-form-row fornecedores-form-row">
                            <div className="quote-field">
                                <label htmlFor="cliente-cidade">Cidade</label>
                                <input
                                    id="cliente-cidade"
                                    name="cidade"
                                    type="text"
                                    maxLength={100}
                                    value={formulario.cidade}
                                    onChange={atualizarCampo}
                                />
                            </div>

                            <label className="fornecedor-checkbox">
                                <input
                                    name="ativo"
                                    type="checkbox"
                                    checked={formulario.ativo}
                                    onChange={atualizarCampo}
                                />
                                Cliente ativo
                            </label>
                        </div>

                        <div className="quote-field">
                            <label htmlFor="cliente-observacao">Observação</label>
                            <textarea
                                id="cliente-observacao"
                                name="observacao"
                                rows="3"
                                maxLength={1000}
                                value={formulario.observacao}
                                onChange={atualizarCampo}
                                placeholder="Tipo de produção, linha de envase ou observações comerciais."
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
                                {salvando ? 'Salvando...' : editando ? 'Salvar alterações' : 'Cadastrar cliente'}
                            </button>
                        </div>
                    </fieldset>
                </form>

                <div className="quote-section">
                    <div className="quote-section-title">Clientes cadastrados</div>

                    <div className="fornecedores-lista-topo">
                        <div className="busca-box">
                            <label htmlFor="pesquisaCliente">BUSCA RÁPIDA</label>
                            <input
                                id="pesquisaCliente"
                                type="text"
                                placeholder="Buscar por nome, CPF/CNPJ, contato ou cidade..."
                                value={pesquisa}
                                onChange={(event) => setPesquisa(event.target.value)}
                            />
                        </div>
                    </div>

                    <div className="quote-table-container">
                        <table className="quote-table clientes-table">
                            <thead>
                                <tr>
                                    <th>Ações</th>
                                    <th>Cliente</th>
                                    <th>CPF/CNPJ</th>
                                    <th>Contato</th>
                                    <th>Status</th>
                                </tr>
                            </thead>

                            <tbody>
                                {carregando ? (
                                    <tr>
                                        <td colSpan="5" className="fornecedores-empty">Carregando clientes...</td>
                                    </tr>
                                ) : clientesFiltrados.length === 0 ? (
                                    <tr>
                                        <td colSpan="5" className="fornecedores-empty">Nenhum cliente encontrado.</td>
                                    </tr>
                                ) : (
                                    clientesFiltrados.map((cliente) => (
                                        <tr key={cliente.id}>
                                            <td>
                                                <div className="fornecedores-table-actions">
                                                    <button
                                                        type="button"
                                                        className="quote-button quote-button-small"
                                                        onClick={() => editarCliente(cliente)}
                                                    >
                                                        Editar
                                                    </button>

                                                    <button
                                                        type="button"
                                                        className="quote-button quote-button-small quote-button-secondary"
                                                        onClick={() => removerCliente(cliente)}
                                                    >
                                                        Excluir
                                                    </button>
                                                </div>
                                            </td>
                                            <td>
                                                <strong>{cliente.nome}</strong>
                                                {cliente.cidade && (
                                                    <span className="fornecedor-email">{cliente.cidade}</span>
                                                )}
                                            </td>
                                            <td>{cliente.cpfCnpj}</td>
                                            <td>
                                                <span className="fornecedor-telefone">{cliente.contato || '-'}</span>
                                                <span className="fornecedor-email">
                                                    {[cliente.telefone, cliente.email].filter(Boolean).join(' · ') || '-'}
                                                </span>
                                            </td>
                                            <td>
                                                <span className={cliente.ativo
                                                    ? 'fornecedor-status ativo'
                                                    : 'fornecedor-status inativo'}
                                                >
                                                    {cliente.ativo ? 'Ativo' : 'Inativo'}
                                                </span>
                                            </td>
                                        </tr>
                                    ))
                                )}
                            </tbody>
                        </table>
                    </div>

                    <div className="fornecedores-total">
                        Exibindo {clientesFiltrados.length} clientes
                    </div>
                </div>
            </div>
        </section>
    );
}

export default ClientesPage;
