import { useMemo, useState } from 'react';

import FiltrosSolicitacoes from '../components/Filters/FiltroSolicitacoes';
import TabelaSolicitacoes from '../components/Table/TabelaSolicitacoes';
import ModalSolicitacao from '../components/ModalSolicitacao';
import '../styles/solicitacoes.css';


// Dados simulados.
// Posteriormente, serão substituídos por dados vindos do backend Java.
const solicitacoesIniciais = [
  {
    id: 23,
    material: 'Cabo elétrico',
    descricao: 'Cabo elétrico flexível 2,5 mm²',
    solicitante: 'João Silva',
    setorProjeto: 'Reforma Galpão A',
    dataSolicitacao: '2026-09-12',
    prioridade: 'Alta',
    status: 'Pendente',
    quantidade: 100,
    unidade: 'metros',
    observacao: 'Material necessário para a reforma.',
  },
  {
    id: 22,
    material: 'Tinta acrílica',
    descricao: 'Tinta acrílica branca para parede',
    solicitante: 'Maria Souza',
    setorProjeto: 'Setor Manutenção',
    dataSolicitacao: '2026-09-11',
    prioridade: 'Média',
    status: 'Em análise',
    quantidade: 20,
    unidade: 'latas',
    observacao: 'Utilizar tinta de boa resistência.',
  },
  {
    id: 21,
    material: 'Parafuso sextavado',
    descricao: 'Parafuso sextavado zincado',
    solicitante: 'Carlos Lima',
    setorProjeto: 'Linha de Montagem',
    dataSolicitacao: '2026-09-10',
    prioridade: 'Baixa',
    status: 'Cotado',
    quantidade: 500,
    unidade: 'unidades',
    observacao: 'Verificar medidas antes da compra.',
  },
  {
    id: 20,
    material: 'Luvas de proteção',
    descricao: 'Luvas de proteção para manutenção',
    solicitante: 'Ana Reis',
    setorProjeto: 'Almoxarifado',
    dataSolicitacao: '2026-09-08',
    prioridade: 'Alta',
    status: 'Aguardando aprovação',
    quantidade: 50,
    unidade: 'pares',
    observacao: '',
  },
  {
    id: 19,
    material: 'Cimento CP-II',
    descricao: 'Cimento Portland CP-II',
    solicitante: 'João Silva',
    setorProjeto: 'Reforma Galpão A',
    dataSolicitacao: '2026-09-05',
    prioridade: 'Média',
    status: 'Compra realizada',
    quantidade: 30,
    unidade: 'sacos',
    observacao: '',
  },
  {
    id: 18,
    material: 'Disjuntor 40A',
    descricao: 'Disjuntor bipolar 40 amperes',
    solicitante: 'Paulo Dias',
    setorProjeto: 'Subestação',
    dataSolicitacao: '2026-09-02',
    prioridade: 'Baixa',
    status: 'Recebido',
    quantidade: 10,
    unidade: 'unidades',
    observacao: '',
  },
  {
    id: 17,
    material: 'Lâmpada LED',
    descricao: 'Lâmpada LED 20W',
    solicitante: 'Fernanda Alves',
    setorProjeto: 'Manutenção Predial',
    dataSolicitacao: '2026-09-01',
    prioridade: 'Média',
    status: 'Finalizado',
    quantidade: 25,
    unidade: 'unidades',
    observacao: '',
  },
];

function Solicitacoes() {
  const [solicitacoes, setSolicitacoes] = useState(solicitacoesIniciais);

  const [filtros, setFiltros] = useState({
    pesquisa: '',
    status: '',
    prioridade: '',
    dataInicial: '',
    dataFinal: '',
    setorProjeto: '',
  });

  const [paginaAtual, setPaginaAtual] = useState(1);

  const [solicitacaoSelecionada, setSolicitacaoSelecionada] = useState(null);

  const [tipoModal, setTipoModal] = useState(null);

  const itensPorPagina = 6;

  // Filtra as solicitações conforme os campos preenchidos.
  const solicitacoesFiltradas = useMemo(() => {
    return solicitacoes.filter((solicitacao) => {
      const pesquisa = filtros.pesquisa.toLowerCase().trim();

      const correspondePesquisa =
        pesquisa === '' ||
        String(solicitacao.id).includes(pesquisa) ||
        solicitacao.material.toLowerCase().includes(pesquisa) ||
        solicitacao.solicitante.toLowerCase().includes(pesquisa);

      const correspondeStatus =
        filtros.status === '' ||
        solicitacao.status === filtros.status;

      const correspondePrioridade =
        filtros.prioridade === '' ||
        solicitacao.prioridade === filtros.prioridade;

      const correspondeSetor =
        filtros.setorProjeto === '' ||
        solicitacao.setorProjeto === filtros.setorProjeto;

      const correspondeDataInicial =
        filtros.dataInicial === '' ||
        solicitacao.dataSolicitacao >= filtros.dataInicial;

      const correspondeDataFinal =
        filtros.dataFinal === '' ||
        solicitacao.dataSolicitacao <= filtros.dataFinal;

      return (
        correspondePesquisa &&
        correspondeStatus &&
        correspondePrioridade &&
        correspondeSetor &&
        correspondeDataInicial &&
        correspondeDataFinal
      );
    });
  }, [solicitacoes, filtros]);

  const totalPaginas = Math.max(
    1,
    Math.ceil(solicitacoesFiltradas.length / itensPorPagina)
  );

  const indiceInicial = (paginaAtual - 1) * itensPorPagina;

  const solicitacoesDaPagina = solicitacoesFiltradas.slice(
    indiceInicial,
    indiceInicial + itensPorPagina
  );

  function atualizarFiltros(novosFiltros) {
    setFiltros(novosFiltros);
    setPaginaAtual(1);
  }

  function limparFiltros() {
    setFiltros({
      pesquisa: '',
      status: '',
      prioridade: '',
      dataInicial: '',
      dataFinal: '',
      setorProjeto: '',
    });

    setPaginaAtual(1);
  }

  function abrirModal(solicitacao, tipo) {
    setSolicitacaoSelecionada(solicitacao);
    setTipoModal(tipo);
  }

  function fecharModal() {
    setSolicitacaoSelecionada(null);
    setTipoModal(null);
  }

  // Atualização temporária do status.
  // No futuro, essa operação será realizada pela API Java.
  function salvarCotacao(id, cotacao) {
    setSolicitacoes((listaAtual) =>
      listaAtual.map((solicitacao) =>
        solicitacao.id === id
          ? {
              ...solicitacao,
              status: 'Cotado',
              cotacao,
            }
          : solicitacao
      )
    );

    fecharModal();
  }

  return (
  <>
    <section className="painel-principal">

      <FiltrosSolicitacoes
        filtros={filtros}
        atualizarFiltros={atualizarFiltros}
        limparFiltros={limparFiltros}
      />

      <TabelaSolicitacoes
        solicitacoes={solicitacoesDaPagina}
        abrirModal={abrirModal}
      />

      <div className="rodape-tabela">

        <span>
          Exibindo {solicitacoesDaPagina.length} de{' '}
          {solicitacoesFiltradas.length} solicitações
        </span>

        <div className="pagination">

          <button
            disabled={paginaAtual === 1}
            onClick={() =>
              setPaginaAtual(paginaAtual - 1)
            }
          >
            Anterior
          </button>

          <span className="pagina-atual">
            {paginaAtual} / {totalPaginas}
          </span>

          <button
            disabled={paginaAtual === totalPaginas}
            onClick={() =>
              setPaginaAtual(paginaAtual + 1)
            }
          >
            Próxima
          </button>

        </div>

      </div>

    </section>

    {solicitacaoSelecionada && (
      <ModalSolicitacao
        solicitacao={solicitacaoSelecionada}
        tipo={tipoModal}
        fecharModal={fecharModal}
        salvarCotacao={salvarCotacao}
      />
    )}
  </>
);
}

export default Solicitacoes;