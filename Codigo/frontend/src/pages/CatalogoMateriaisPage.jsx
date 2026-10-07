import { useEffect, useMemo, useState } from 'react';

import {
    atualizarMaterialCatalogo,
    buscarMateriaisCatalogo,
    cadastrarMaterialCatalogo,
    excluirMaterialCatalogo,
    mensagemDeErro,
    semResposta
} from '../services/solicitacoesApi';
import {
    categoriasMaterial,
    unidadesMaterial
} from '../data/opcoesSolicitacaoMaterial';

import { podeEditarCatalogo } from '../auth/permissoes';

import '../styles/catalogoMateriaisPage.css';

const materiaisDemonstracao = [
    {
        id: 1,
        nome: 'Cabo elétrico 10 mm²',
        descricao: 'Cabo elétrico flexível para instalações industriais.',
        unidadeMedida: 'metros',
        categoria: 'Elétrica',
        ativo: true,
        observacao: 'Usado em reformas e manutenção predial.'
    },
    {
        id: 2,
        nome: 'Cimento CP-II',
        descricao: 'Cimento Portland CP-II para obras e reparos.',
        unidadeMedida: 'sacos',
        categoria: 'Construção',
        ativo: true,
        observacao: 'Saco de 50 kg.'
    },
    {
        id: 3,
        nome: 'Luvas nitrílicas',
        descricao: 'Luvas de proteção nitrílicas para manutenção.',
        unidadeMedida: 'pares',
        categoria: 'EPI',
        ativo: true,
        observacao: 'Priorizar tamanhos M e G.'
    }
];

const formularioInicial = {
    id: null,
    nome: '',
    descricao: '',
    unidadeMedida: '',
    categoria: '',
    ativo: true,
    observacao: ''
};

// Todos consultam; só Compras, Almoxarifado e Administrador alteram (T4).
function CatalogoMateriaisPage({ usuario }) {
    const podeEditar = podeEditarCatalogo(usuario);

    const [materiais, setMateriais] = useState([]);
    const [formulario, setFormulario] = useState(formularioInicial);
    const [pesquisa, setPesquisa] = useState('');
    const [mensagem, setMensagem] = useState('');
    const [carregando, setCarregando] = useState(true);
    const [modoDemonstracao, setModoDemonstracao] = useState(false);

    const editando = formulario.id !== null;

    useEffect(() => {
        buscarMateriaisCatalogo()
            .then((dados) => {
                setMateriais(dados);
                setModoDemonstracao(false);
            })
            .catch((erro) => {
                if (!semResposta(erro)) {
                    setMensagem(mensagemDeErro(erro, 'Não foi possível carregar o catálogo.'));
                    return;
                }

                setMateriais(materiaisDemonstracao);
                setModoDemonstracao(true);
                setMensagem('Backend desligado: catálogo usando dados de exemplo.');
            })
            .finally(() => {
                setCarregando(false);
            });
    }, []);

    const materiaisFiltrados = useMemo(() => {
        const termo = pesquisa.toLowerCase().trim();

        if (!termo) {
            return materiais;
        }

        return materiais.filter((material) =>
            String(material.id).includes(termo) ||
            material.nome?.toLowerCase().includes(termo) ||
            material.descricao?.toLowerCase().includes(termo) ||
            material.unidadeMedida?.toLowerCase().includes(termo) ||
            material.categoria?.toLowerCase().includes(termo)
        );
    }, [materiais, pesquisa]);

    function atualizarCampo(event) {
        const { name, value, type, checked } = event.target;

        setFormulario((dadosAtuais) => ({
            ...dadosAtuais,
            [name]: type === 'checkbox' ? checked : value
        }));
        setMensagem('');
    }

    function editarMaterial(material) {
        setFormulario({
            id: material.id,
            nome: material.nome || '',
            descricao: material.descricao || '',
            unidadeMedida: material.unidadeMedida || '',
            categoria: material.categoria || '',
            ativo: material.ativo,
            observacao: material.observacao || ''
        });
        setMensagem('');
    }

    function cancelarEdicao() {
        setFormulario(formularioInicial);
        setMensagem('');
    }

    function validarFormulario() {
        return formulario.nome.trim()
            && formulario.descricao.trim()
            && formulario.unidadeMedida.trim()
            && formulario.categoria.trim();
    }

    async function salvarMaterial(event) {
        event.preventDefault();

        if (!validarFormulario()) {
            setMensagem('Preencha nome, descrição, unidade de medida e categoria antes de salvar.');
            return;
        }

        const dados = {
            nome: formulario.nome,
            descricao: formulario.descricao,
            unidadeMedida: formulario.unidadeMedida,
            categoria: formulario.categoria,
            ativo: formulario.ativo,
            observacao: formulario.observacao
        };

        if (modoDemonstracao) {
            salvarMaterialLocal(dados);
            return;
        }

        try {
            const materialSalvo = editando
                ? await atualizarMaterialCatalogo(formulario.id, dados)
                : await cadastrarMaterialCatalogo(dados);

            setMateriais((listaAtual) => {
                if (editando) {
                    return listaAtual.map((material) =>
                        material.id === materialSalvo.id
                            ? materialSalvo
                            : material
                    );
                }

                return [...listaAtual, materialSalvo]
                    .sort((um, outro) => um.nome.localeCompare(outro.nome));
            });

            setFormulario(formularioInicial);
            setMensagem(editando
                ? 'Material atualizado com sucesso.'
                : 'Material cadastrado com sucesso.');
        } catch (erro) {
            setMensagem(
                mensagemDeErro(erro, 'Não foi possível salvar o material. Verifique os dados e tente novamente.')
            );
        }
    }

    function salvarMaterialLocal(dados) {
        setMateriais((listaAtual) => {
            if (editando) {
                return listaAtual.map((material) =>
                    material.id === formulario.id
                        ? { ...dados, id: formulario.id }
                        : material
                );
            }

            const maiorId = listaAtual.reduce(
                (maior, material) => Math.max(maior, material.id || 0),
                0
            );

            return [...listaAtual, { ...dados, id: maiorId + 1 }]
                .sort((um, outro) => um.nome.localeCompare(outro.nome));
        });

        setFormulario(formularioInicial);
        setMensagem(editando
            ? 'Material atualizado nos dados de exemplo.'
            : 'Material cadastrado nos dados de exemplo.');
    }

    async function removerMaterial(material) {
        const confirmar = window.confirm(
            `Deseja excluir o material ${material.nome}?`
        );

        if (!confirmar) {
            return;
        }

        if (modoDemonstracao) {
            setMateriais((listaAtual) =>
                listaAtual.filter((item) => item.id !== material.id)
            );
            setMensagem('Material removido dos dados de exemplo.');
            cancelarEdicao();
            return;
        }

        try {
            await excluirMaterialCatalogo(material.id);
            setMateriais((listaAtual) =>
                listaAtual.filter((item) => item.id !== material.id)
            );
            setMensagem('Material excluído com sucesso.');

            if (formulario.id === material.id) {
                setFormulario(formularioInicial);
            }
        } catch (erro) {
            setMensagem(mensagemDeErro(erro, 'Não foi possível excluir o material.'));
        }
    }

    return (
        <section className="catalogo-materiais-page">
            <div className="quote-header">
                <div>
                    <span className="quote-page-label">
                        Catálogo de materiais
                    </span>

                    <h1>
                        Cadastro de Materiais
                    </h1>
                </div>
            </div>

            {mensagem && <p className="mensagem-formulario">{mensagem}</p>}

            <div className={podeEditar ? 'catalogo-grid' : 'catalogo-grid catalogo-somente-consulta'}>
                {podeEditar && (
                <form className="quote-section" onSubmit={salvarMaterial}>
                    <div className="quote-section-title">
                        {editando ? 'Editar material' : 'Novo material'}
                    </div>

                    <div className="quote-form">
                        <div className="quote-field">
                            <label htmlFor="nome">Nome do material *</label>
                            <input
                                id="nome"
                                name="nome"
                                type="text"
                                value={formulario.nome}
                                onChange={atualizarCampo}
                                placeholder="Ex.: Cabo elétrico 10 mm²"
                            />
                        </div>

                        <div className="quote-field catalogo-spaced-field">
                            <label htmlFor="descricao">Descrição *</label>
                            <textarea
                                id="descricao"
                                name="descricao"
                                rows="4"
                                value={formulario.descricao}
                                onChange={atualizarCampo}
                                placeholder="Descreva o material para facilitar solicitações e compras."
                            />
                        </div>

                        <div className="quote-form-row catalogo-form-row">
                            <div className="quote-field">
                                <label htmlFor="unidadeMedida">Unidade de medida *</label>
                                <select
                                    id="unidadeMedida"
                                    name="unidadeMedida"
                                    value={formulario.unidadeMedida}
                                    onChange={atualizarCampo}
                                >
                                    <option value="">Selecione</option>
                                    {unidadesMaterial.map((unidade) => (
                                        <option key={unidade} value={unidade}>
                                            {unidade}
                                        </option>
                                    ))}
                                </select>
                            </div>

                            <div className="quote-field">
                                <label htmlFor="categoria">Categoria *</label>
                                <select
                                    id="categoria"
                                    name="categoria"
                                    value={formulario.categoria}
                                    onChange={atualizarCampo}
                                >
                                    <option value="">Selecione</option>
                                    {categoriasMaterial.map((categoria) => (
                                        <option key={categoria} value={categoria}>
                                            {categoria}
                                        </option>
                                    ))}
                                </select>
                            </div>
                        </div>

                        <label className="catalogo-checkbox">
                            <input
                                name="ativo"
                                type="checkbox"
                                checked={formulario.ativo}
                                onChange={atualizarCampo}
                            />
                            Material ativo
                        </label>

                        <div className="quote-field catalogo-spaced-field">
                            <label htmlFor="observacao">Observação</label>
                            <textarea
                                id="observacao"
                                name="observacao"
                                rows="3"
                                value={formulario.observacao}
                                onChange={atualizarCampo}
                                placeholder="Inclua observações internas, especificações ou restrições."
                            />
                        </div>

                        <div className="quote-form-actions catalogo-actions">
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
                                {editando ? 'Salvar alterações' : 'Cadastrar material'}
                            </button>
                        </div>
                    </div>
                </form>
                )}

                <div className="quote-section">
                    <div className="quote-section-title">
                        Materiais cadastrados
                    </div>

                    <div className="catalogo-lista-topo">
                        <div className="busca-box">
                            <label htmlFor="pesquisaMaterial">BUSCA RÁPIDA</label>
                            <input
                                id="pesquisaMaterial"
                                type="text"
                                placeholder="Buscar por nome, descrição, unidade ou categoria..."
                                value={pesquisa}
                                onChange={(event) => setPesquisa(event.target.value)}
                            />
                        </div>
                    </div>

                    <div className="quote-table-container">
                        <table className="quote-table catalogo-table">
                            <thead>
                                <tr>
                                    {podeEditar && <th>Ações</th>}
                                    <th>Material</th>
                                    <th>Descrição</th>
                                    <th>Unidade</th>
                                    <th>Categoria</th>
                                    <th>Status</th>
                                </tr>
                            </thead>

                            <tbody>
                                {carregando ? (
                                    <tr>
                                        <td colSpan={podeEditar ? 6 : 5} className="catalogo-empty">
                                            Carregando materiais...
                                        </td>
                                    </tr>
                                ) : materiaisFiltrados.length === 0 ? (
                                    <tr>
                                        <td colSpan={podeEditar ? 6 : 5} className="catalogo-empty">
                                            Nenhum material encontrado.
                                        </td>
                                    </tr>
                                ) : (
                                    materiaisFiltrados.map((material) => (
                                        <tr key={material.id}>
                                            {podeEditar && (
                                            <td>
                                                <div className="catalogo-table-actions">
                                                    <button
                                                        type="button"
                                                        className="quote-button quote-button-small"
                                                        onClick={() => editarMaterial(material)}
                                                    >
                                                        Editar
                                                    </button>

                                                    <button
                                                        type="button"
                                                        className="quote-button quote-button-small quote-button-secondary"
                                                        onClick={() => removerMaterial(material)}
                                                    >
                                                        Excluir
                                                    </button>
                                                </div>
                                            </td>
                                            )}
                                            <td>
                                                <strong>{material.nome}</strong>
                                            </td>
                                            <td className="catalogo-descricao">
                                                {material.descricao}
                                            </td>
                                            <td>{material.unidadeMedida}</td>
                                            <td>{material.categoria}</td>
                                            <td>
                                                <span className={material.ativo
                                                    ? 'catalogo-status ativo'
                                                    : 'catalogo-status inativo'}
                                                >
                                                    {material.ativo ? 'Ativo' : 'Inativo'}
                                                </span>
                                            </td>
                                        </tr>
                                    ))
                                )}
                            </tbody>
                        </table>
                    </div>

                    <div className="catalogo-total">
                        Exibindo {materiaisFiltrados.length} materiais
                    </div>
                </div>
            </div>
        </section>
    );
}

export default CatalogoMateriaisPage;
