import { useEffect, useState } from 'react';

import { buscarEstoque } from '../services/solicitacoesApi';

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

function EstoquePage() {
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

    // Enquanto a resposta da consulta atual não chega, a tela está carregando.
    const carregando = resposta?.consulta !== consulta;
    const erro = carregando ? '' : resposta?.erro;
    const dados = carregando || erro ? null : resposta.dados;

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

    return (
        <section className="tela-padrao estoque-page">

            <header className="tela-hero">
                <div>
                    <span className="tela-hero-label">Almoxarifado</span>
                    <h1>Consulta de Estoque</h1>
                </div>
            </header>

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
