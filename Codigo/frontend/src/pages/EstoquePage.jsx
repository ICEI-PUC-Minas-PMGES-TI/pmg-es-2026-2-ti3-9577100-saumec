import { useEffect, useState } from 'react';

import {
    buscarEstoque,
    buscarMateriaisCatalogo,
    buscarProjetosOs,
    buscarSaldoEstoque,
    mensagemDeErro,
    registrarBaixaMaterial
} from '../services/solicitacoesApi';

import { baixarCsv, imprimirTela } from '../utils/exportacao';

import '../styles/padraoTelas.css';
import '../styles/estoquePage.css';

const itensPorPagina = 10;

const colunas = [
    { campo: 'material', texto: 'Material' },
    { campo: 'categoria', texto: 'Categoria' },
    { campo: 'unidade', texto: 'Unidade' },
    { campo: 'saldo', texto: 'Saldo atual', numero: true },
    { campo: 'ultimaMovimentacao', texto: 'Última movimentação' },
];

function formatarData(data) {
    if (!data) return '—';

    const [ano, mes, dia] = data.split('-');

    return `${dia}/${mes}/${ano}`;
}

function formatarQuantidade(valor) {
    return Number(valor || 0).toLocaleString('pt-BR');
}

function EstoquePage({ usuario }) {
    const podeRegistrarBaixa = ['Almoxarifado', 'Administrador']
        .includes(usuario?.grupo?.nome);
    const [termo, setTermo] = useState('');

    // Tudo o que é enviado para a API. A busca, a ordenação e a
    // paginação são feitas no servidor, que devolve só uma página.
    const [consulta, setConsulta] = useState({
        busca: '',
        ordenarPor: 'material',
        direcao: 'asc',
        pagina: 1,
    });

    const [resposta, setResposta] = useState(null);
    const [materiais, setMateriais] = useState([]);
    const [projetosOs, setProjetosOs] = useState([]);
    const [materialId, setMaterialId] = useState('');
    const [projetoOsId, setProjetoOsId] = useState('');
    const [quantidade, setQuantidade] = useState('');
    const [respostaSaldo, setRespostaSaldo] = useState(null);
    const [opcoesCarregadas, setOpcoesCarregadas] = useState(false);
    const [salvandoBaixa, setSalvandoBaixa] = useState(false);
    const [mensagemBaixa, setMensagemBaixa] = useState(null);
    const saldoAtual = respostaSaldo?.materialId === materialId
        ? respostaSaldo.saldo
        : null;
    const carregandoSaldo = Boolean(materialId)
        && respostaSaldo?.materialId !== materialId;

    // Espera o usuário parar de digitar para não chamar a API a cada tecla.
    useEffect(() => {
        const espera = setTimeout(() => {
            const busca = termo.trim();

            setConsulta((atual) =>
                atual.busca === busca
                    ? atual
                    : { ...atual, busca, pagina: 1 }
            );
        }, 300);

        return () => clearTimeout(espera);
    }, [termo]);

    useEffect(() => {
        let ativa = true;

        buscarEstoque({ ...consulta, tamanho: itensPorPagina })
            .then((dados) => {
                if (ativa) {
                    setResposta({ consulta, dados });
                }
            })
            .catch((erro) => {
                if (!ativa) {
                    return;
                }

                setResposta({
                    consulta,
                    erro: erro.response?.status === 403
                        ? 'Você não tem permissão para consultar o estoque.'
                        : 'Não foi possível carregar o estoque. Tente novamente.',
                });
            });

        return () => {
            ativa = false;
        };
    }, [consulta]);

    useEffect(() => {
        if (!podeRegistrarBaixa) {
            return undefined;
        }

        Promise.all([buscarMateriaisCatalogo(), buscarProjetosOs()])
            .then(([listaMateriais, listaProjetos]) => {
                setMateriais(listaMateriais.filter((material) => material.ativo));
                setProjetosOs(listaProjetos.filter((projeto) => projeto.ativo));
                setOpcoesCarregadas(true);
            })
            .catch((erro) => {
                setMensagemBaixa({
                    tipo: 'erro',
                    texto: mensagemDeErro(erro, 'Não foi possível carregar materiais e Projetos/OS.')
                });
                setOpcoesCarregadas(true);
            });
    }, [podeRegistrarBaixa]);

    useEffect(() => {
        if (!materialId) {
            return undefined;
        }

        let ativa = true;
        buscarSaldoEstoque(materialId)
            .then((saldo) => {
                if (ativa) {
                    setRespostaSaldo({ materialId, saldo });
                }
            })
            .catch((erro) => {
                if (ativa) {
                    const textoErro = mensagemDeErro(
                        erro,
                        'Não foi possível consultar o saldo do material.'
                    );
                    setRespostaSaldo({
                        materialId,
                        erro: textoErro
                    });
                    setMensagemBaixa({
                        tipo: 'erro',
                        texto: textoErro
                    });
                }
            });

        return () => {
            ativa = false;
        };
    }, [materialId]);

    // Enquanto a resposta da consulta atual não chega, a tela está carregando.
    const carregando = resposta?.consulta !== consulta;
    const erro = carregando ? '' : resposta?.erro;
    const dados = carregando || erro ? null : resposta.dados;

    // RF44 (T8): o CSV traz todas as páginas do resultado, com a busca e a
    // ordenação aplicadas, e não só a página exibida.
    const [exportando, setExportando] = useState(false);
    const [erroExportacao, setErroExportacao] = useState('');

    async function exportarCsv() {
        setExportando(true);
        setErroExportacao('');
        try {
            const itens = [];
            let pagina = 1;
            let totalPaginas = 1;
            do {
                const parte = await buscarEstoque({ ...consulta, pagina, tamanho: 100 });
                itens.push(...parte.itens);
                totalPaginas = parte.totalPaginas;
                pagina += 1;
            } while (pagina <= totalPaginas);

            baixarCsv(
                'estoque.csv',
                colunas.map((coluna) => coluna.texto),
                itens.map((item) => [
                    item.material,
                    item.categoria,
                    item.unidade,
                    item.saldo,
                    formatarData(item.ultimaMovimentacao),
                ]),
            );
        } catch (falha) {
            setErroExportacao(mensagemDeErro(falha, 'Não foi possível exportar o estoque.'));
        } finally {
            setExportando(false);
        }
    }

    function ordenarPor(campo) {
        setConsulta((atual) => ({
            ...atual,
            ordenarPor: campo,
            direcao:
                atual.ordenarPor === campo && atual.direcao === 'asc'
                    ? 'desc'
                    : 'asc',
            pagina: 1,
        }));
    }

    function irParaPagina(pagina) {
        setConsulta((atual) => ({ ...atual, pagina }));
    }

    function tentarNovamente() {
        setConsulta((atual) => ({ ...atual }));
    }

    function ordemDaColuna(campo) {
        if (consulta.ordenarPor !== campo) {
            return 'none';
        }

        return consulta.direcao === 'asc' ? 'ascending' : 'descending';
    }

    async function registrarBaixa(event) {
        event.preventDefault();

        const quantidadeNumerica = Number(quantidade);
        if (!materialId || !projetoOsId || !Number.isInteger(quantidadeNumerica)
                || quantidadeNumerica <= 0) {
            setMensagemBaixa({
                tipo: 'erro',
                texto: 'Selecione o material e o Projeto/OS e informe uma quantidade inteira maior que zero.'
            });
            return;
        }

        setSalvandoBaixa(true);
        setMensagemBaixa(null);
        try {
            await registrarBaixaMaterial({
                materialId: Number(materialId),
                quantidade: quantidadeNumerica,
                projetoOsId: Number(projetoOsId)
            });
            setQuantidade('');
            setMensagemBaixa({
                tipo: 'sucesso',
                texto: 'Baixa registrada. O saldo do estoque foi atualizado.'
            });
            setConsulta((atual) => ({ ...atual }));
        } catch (erro) {
            setMensagemBaixa({
                tipo: 'erro',
                texto: mensagemDeErro(erro, 'Não foi possível registrar a baixa.')
            });
            setSalvandoBaixa(false);
            return;
        }

        try {
            const novoSaldo = await buscarSaldoEstoque(materialId);
            setRespostaSaldo({ materialId, saldo: novoSaldo });
        } catch (erro) {
            setRespostaSaldo({
                materialId,
                erro: mensagemDeErro(erro, 'Consulte o estoque novamente.')
            });
            setMensagemBaixa({
                tipo: 'erro',
                texto: `Baixa registrada, mas não foi possível atualizar o saldo exibido. ${mensagemDeErro(erro, 'Consulte o estoque novamente.')}`
            });
        } finally {
            setSalvandoBaixa(false);
        }
    }

    return (
        <section className="tela-padrao estoque-page">

            <header className="tela-hero">
                <div>
                    <span className="tela-hero-label">Almoxarifado</span>
                    <h1>Consulta de Estoque</h1>
                </div>

                <div className="tela-hero-acoes nao-imprimir">
                    <button type="button" onClick={exportarCsv} disabled={exportando || !dados?.total}>
                        {exportando ? 'Exportando...' : 'Exportar CSV'}
                    </button>
                    <button type="button" onClick={imprimirTela}>
                        Imprimir PDF
                    </button>
                </div>
            </header>

            {erroExportacao && <p className="mensagem-formulario" role="alert">{erroExportacao}</p>}

            {podeRegistrarBaixa && (
                <form className="form-baixa-estoque nao-imprimir" onSubmit={registrarBaixa}>
                    <h2>Baixa de material</h2>
                    <p>Registre o consumo e vincule-o a um Projeto/OS ativo.</p>

                    {mensagemBaixa && (
                        <div
                            className={`mensagem-baixa-estoque ${mensagemBaixa.tipo}`}
                            role={mensagemBaixa.tipo === 'erro' ? 'alert' : 'status'}
                        >
                            {mensagemBaixa.texto}
                        </div>
                    )}

                    <div className="campos-baixa-estoque">
                        <div className="campo-baixa-estoque">
                            <label htmlFor="baixa-material">Material *</label>
                            <select
                                id="baixa-material"
                                value={materialId}
                                onChange={(event) => {
                                    setMaterialId(event.target.value);
                                    setMensagemBaixa(null);
                                }}
                                required
                                disabled={!opcoesCarregadas || materiais.length === 0 || salvandoBaixa}
                            >
                                <option value="">
                                    {!opcoesCarregadas ? 'Carregando materiais...' : 'Selecione um material'}
                                </option>
                                {materiais.map((material) => (
                                    <option key={material.id} value={material.id}>
                                        {material.nome} ({material.unidadeMedida})
                                    </option>
                                ))}
                            </select>
                            {materialId && (
                                <span className="saldo-disponivel-baixa">
                                    {carregandoSaldo
                                        ? 'Consultando saldo...'
                                        : saldoAtual !== null
                                            ? `Disponível: ${formatarQuantidade(saldoAtual)}`
                                            : 'Saldo indisponível'}
                                </span>
                            )}
                        </div>

                        <div className="campo-baixa-estoque">
                            <label htmlFor="baixa-quantidade">Quantidade *</label>
                            <input
                                id="baixa-quantidade"
                                type="number"
                                min="1"
                                step="1"
                                value={quantidade}
                                onChange={(event) => setQuantidade(event.target.value)}
                                required
                                disabled={salvandoBaixa}
                            />
                        </div>

                        <div className="campo-baixa-estoque">
                            <label htmlFor="baixa-projeto-os">Projeto/OS *</label>
                            <select
                                id="baixa-projeto-os"
                                value={projetoOsId}
                                onChange={(event) => setProjetoOsId(event.target.value)}
                                required
                                disabled={!opcoesCarregadas || projetosOs.length === 0 || salvandoBaixa}
                            >
                                <option value="">
                                    {!opcoesCarregadas ? 'Carregando Projetos/OS...' : 'Selecione um Projeto/OS'}
                                </option>
                                {projetosOs.map((projeto) => (
                                    <option key={projeto.id} value={projeto.id}>
                                        {projeto.codigo} — {projeto.nome}
                                    </option>
                                ))}
                            </select>
                        </div>

                        <button
                            type="submit"
                            className="btn-baixa-estoque"
                            disabled={!opcoesCarregadas || carregandoSaldo || salvandoBaixa
                                || (materialId !== '' && saldoAtual === null)}
                        >
                            {salvandoBaixa ? 'Registrando...' : 'Registrar baixa'}
                        </button>
                    </div>
                </form>
            )}

            <div className="tela-cartao">
                <h2 className="tela-cartao-titulo">Saldo dos materiais</h2>

                <section className="tela-barra busca-estoque">
                    <div className="tela-campo">
                    <label htmlFor="busca-estoque">Buscar material</label>

                    <input
                        id="busca-estoque"
                        type="text"
                        placeholder="Digite o nome do material ou a categoria..."
                        value={termo}
                        onChange={(e) => setTermo(e.target.value)}
                    />
                </div>
            </section>

            <div className="tela-tabela">

                <table className="tabela-estoque">

                    <thead>
                        <tr>
                            {colunas.map((coluna) => (
                                <th
                                    key={coluna.campo}
                                    className={coluna.numero ? 'coluna-numero' : ''}
                                    aria-sort={ordemDaColuna(coluna.campo)}
                                >
                                    <button
                                        type="button"
                                        className="btn-ordenar"
                                        onClick={() => ordenarPor(coluna.campo)}
                                    >
                                        {coluna.texto}

                                        <span className="seta-ordenacao">
                                            {ordemDaColuna(coluna.campo) === 'ascending' && '▲'}
                                            {ordemDaColuna(coluna.campo) === 'descending' && '▼'}
                                        </span>
                                    </button>
                                </th>
                            ))}
                        </tr>
                    </thead>

                    <tbody>

                        {carregando ? (

                            <tr>
                                <td colSpan="5" className="estoque-aviso">
                                    Carregando estoque...
                                </td>
                            </tr>

                        ) : erro ? (

                            <tr>
                                <td colSpan="5" className="estoque-aviso">
                                    {erro}

                                    <button
                                        type="button"
                                        className="btn-secundario"
                                        onClick={tentarNovamente}
                                    >
                                        Tentar novamente
                                    </button>
                                </td>
                            </tr>

                        ) : dados.itens.length === 0 ? (

                            <tr>
                                <td colSpan="5" className="estoque-aviso">
                                    Nenhum material encontrado.
                                </td>
                            </tr>

                        ) : (

                            dados.itens.map((item) => (

                                <tr key={item.materialId}>

                                    <td>
                                        <strong>{item.material}</strong>
                                    </td>

                                    <td>{item.categoria}</td>

                                    <td>{item.unidade}</td>

                                    <td
                                        className={`coluna-numero ${
                                            item.saldo > 0 ? 'saldo-positivo' : 'saldo-zero'
                                        }`}
                                    >
                                        {formatarQuantidade(item.saldo)}
                                    </td>

                                    <td>{formatarData(item.ultimaMovimentacao)}</td>

                                </tr>

                            ))

                        )}

                    </tbody>

                </table>

            </div>

            <div className="tela-rodape">

                <span>
                    {dados &&
                        `Exibindo ${dados.itens.length} de ${formatarQuantidade(dados.total)} materiais`}
                </span>

                <div className="pagination">

                    <button
                        type="button"
                        disabled={!dados || dados.pagina <= 1}
                        onClick={() => irParaPagina(dados.pagina - 1)}
                    >
                        Anterior
                    </button>

                    <span className="pagina-atual">
                        {dados ? `${dados.pagina} / ${dados.totalPaginas}` : '-'}
                    </span>

                    <button
                        type="button"
                        disabled={!dados || dados.pagina >= dados.totalPaginas}
                        onClick={() => irParaPagina(dados.pagina + 1)}
                    >
                        Próxima
                    </button>

                </div>

            </div>

            </div>

        </section>
    );
}

export default EstoquePage;
